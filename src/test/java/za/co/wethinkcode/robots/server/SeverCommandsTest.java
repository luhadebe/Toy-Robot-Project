package za.co.wethinkcode.robots.server;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class SeverCommandsTest {
    private final ByteArrayOutputStream outContent = new ByteArrayOutputStream();
    private final PrintStream originalOut = System.out;

    private Server server;

    @BeforeEach
    void setUp() {
        System.setOut(new PrintStream(outContent));
        server = new Server();
    }

    @AfterEach
    void tearDown() {
        System.setOut(originalOut);
    }

    @Test
    void testRobotsCommand() throws Exception {
        server.handleServerCommand("robots");

        String output = outContent.toString().trim();

        ObjectMapper mapper = new ObjectMapper();
        JsonNode response = mapper.readTree(output);

        assertEquals("OK", response.get("result").asText());
        assertTrue(response.has("data"));
        assertTrue(response.get("data").has("robots"));
    }

    @Test
    void testDumpCommand() throws Exception {
        server.handleServerCommand("dump");

        String output = outContent.toString().trim();

        ObjectMapper mapper = new ObjectMapper();
        JsonNode response = mapper.readTree(output);

        assertEquals("OK", response.get("result").asText());
        assertTrue(response.has("data"));

        JsonNode data = response.get("data");

        assertTrue(data.has("world_size"));
        assertTrue(data.get("world_size").isTextual());

        assertTrue(data.has("robots"));
        assertTrue(data.get("robots").isArray());

        assertTrue(data.has("obstacles"));
        assertTrue(data.get("obstacles").isArray());
    }

    @Test
    void testUnknownCommand() throws Exception {
        server.handleServerCommand("nonsense");

        String output = outContent.toString().trim();
        assertTrue(output.contains("Unknown command"));
    }

    @Test
    void testQuitCommand() throws Exception {
        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outContent));

        TestableServer testServer = new TestableServer();
        testServer.handleServerCommand("quit");

        String output = outContent.toString().trim();
        assertTrue(output.contains("Shutting down the server..."));
        assertTrue(testServer.shutdownCalled);
    }

}
