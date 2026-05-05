package za.co.wethinkcode.robots.server;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.junit.jupiter.api.*;

import java.io.*;
import java.net.Socket;

import static org.junit.jupiter.api.Assertions.*;
import static za.co.wethinkcode.robots.server.ServerTest.serverThread;

/**
 * Unit tests for verifying the JSON response messages of the robot server.
 * These tests ensure that each command (e.g., launch, move, turn, look) produces
 * a JSON response that matches the specified protocol.

 * Test cases include:

 * Successful and failed robot launches
 * Movement and obstruction handling
 * State reporting and visibility
 * Turn, repair, reload, and fire commands
 * All responses are validated as raw JSON strings against expected values.
 */

public class CommandResponseTest {

    private static Socket socket;
    private static BufferedWriter out;
    private static BufferedReader in;
    private static final ObjectMapper MAPPER = new ObjectMapper();

    @BeforeAll
    static void startServer() {
        serverThread = new Thread(() -> Server.main(null));
        serverThread.setDaemon(true);
        serverThread.start();

        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
    @BeforeEach
    void setup() throws IOException {
        try {
            socket = new Socket("localhost", Server.PORT);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream()));
        } catch (IOException e) {
            throw new RuntimeException("Failed to connect to server. Is it running on port?", e);
        }
    }

    @AfterEach
    void teardown() throws IOException {
        if (out != null) {
            out.write("{\"command\":\"quit\"}\n");
            out.flush();
        }
        if (socket != null) {
            socket.close();
        }
    }
    private String launchRobot(String name) throws IOException {
        String request = String.format("{\"robot\":\"%s\",\"arguments\":[\"sniper\",5,5],\"command\":\"launch\"}", name);
        out.write(request + "\n");
        out.flush();
        String response = in.readLine();
        MAPPER.readTree(response);
        return name;
    }

    @Test
    public void testLaunchSuccess() throws IOException {
        String request = "{\"robot\":\"Hal\",\"arguments\":[\"sniper\",5,5],\"command\":\"launch\"}";
        out.write(request + "\n");
        out.flush();

        JsonNode actual = MAPPER.readTree(in.readLine());

        assertEquals("OK", actual.get("result").asText());
        assertTrue(actual.has("data"));
        assertTrue(actual.has("state"));

        JsonNode data = actual.get("data");
        assertTrue(data.has("position"));
        assertTrue(data.has("visibility"));
        assertTrue(data.has("reload"));
        assertTrue(data.has("repair"));
        assertTrue(data.has("shields"));

        JsonNode state = actual.get("state");
        assertTrue(state.has("position"));
        assertTrue(state.has("direction"));
        assertTrue(state.has("shields"));
        assertTrue(state.has("shots"));
        assertTrue(state.has("status"));
    }

    @Test
    public void testStateResponse() throws IOException {
        launchRobot("lu");

        String stateRequest = "{\"robot\":\"lu\",\"arguments\":[],\"command\":\"state\"}";
        out.write(stateRequest + "\n");
        out.flush();
        JsonNode actual = MAPPER.readTree(in.readLine());


        assertEquals("OK", actual.get("result").asText());

        assertTrue(actual.has("state"));
        JsonNode state = actual.get("state");

        assertTrue(state.has("position"));
        assertTrue(state.has("direction"));
        assertTrue(state.has("shields"));
        assertTrue(state.has("shots"));
        assertTrue(state.has("status"));
    }

    @Test
    public void testLookResponse() throws IOException {
        launchRobot("bonga");

        out.write("{\"robot\":\"bonga\",\"command\":\"look\",\"arguments\":[]}\n");
        out.flush();
        JsonNode actual = MAPPER.readTree(in.readLine());

        assertEquals("OK", actual.get("result").asText());
        assertTrue(actual.get("data").has("objects"));
        assertTrue(actual.get("data").get("objects").isArray());
    }

    @Test
    public void testMoveForwardResponse() throws IOException {
        launchRobot("amo");

        out.write("{\"robot\":\"amo\",\"command\":\"forward\",\"arguments\":[1]}\n");
        out.flush();
        JsonNode actual = MAPPER.readTree(in.readLine());

        assertEquals("OK", actual.get("result").asText());
        assertTrue(actual.get("data").has("message"));
        assertTrue(actual.has("state"));
    }

    @Test
    public void testMoveBackResponse() throws IOException {
        launchRobot("nonjabulo");

        out.write("{\"robot\":\"nonjabulo\",\"command\":\"back\",\"arguments\":[1]}\n");
        out.flush();
        JsonNode actual = MAPPER.readTree(in.readLine());

        assertEquals("OK", actual.get("result").asText());
        assertTrue(actual.get("data").has("message"));
        assertTrue(actual.has("state"));
    }

    @Test
    public void testTurnResponse() throws IOException {
        launchRobot("thor");

        out.write("{\"robot\":\"thor\",\"command\":\"turn\",\"arguments\":[\"left\"]}\n");
        out.flush();
        JsonNode actual = MAPPER.readTree(in.readLine());

        assertEquals("OK", actual.get("result").asText());
        assertEquals("Done", actual.get("data").get("message").asText());
        assertTrue(actual.get("state").has("direction"));
    }

    @Test
    public void testRepairResponse() throws IOException {
        launchRobot("cyborg");

        out.write("{\"robot\":\"cyborg\",\"command\":\"repair\",\"arguments\":[]}\n");
        out.flush();
        JsonNode actual = MAPPER.readTree(in.readLine());

        assertEquals("OK", actual.get("result").asText());
        assertEquals("Repairing", actual.get("data").get("message").asText());
        assertEquals("REPAIR", actual.get("state").get("status").asText());
    }

    @Test
    public void testReloadResponse() throws IOException {
        launchRobot("flash");

        out.write("{\"robot\":\"flash\",\"command\":\"reload\",\"arguments\":[]}\n");
        out.flush();
        JsonNode actual = MAPPER.readTree(in.readLine());

        assertEquals("OK", actual.get("result").asText());
        assertEquals("Reloading", actual.get("data").get("message").asText());
        assertEquals("RELOAD", actual.get("state").get("status").asText());
    }

    @Test
    public void testFireResponse() throws IOException {
        launchRobot("hulk");


        out.write("{\"robot\":\"hulk\",\"command\":\"fire\",\"arguments\":[]}\n");
        out.flush();
        JsonNode actual = MAPPER.readTree(in.readLine());

        assertEquals("OK", actual.get("result").asText());
        String message = actual.get("data").get("message").asText();
        assertTrue(message.equals("Hit") || message.equals("Miss"));
        assertTrue(actual.get("state").has("shots"));
    }
}


