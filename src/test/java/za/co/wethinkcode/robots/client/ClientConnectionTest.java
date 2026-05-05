package za.co.wethinkcode.robots.client;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import za.co.wethinkcode.robots.server.Server;

import static org.junit.jupiter.api.Assertions.*;

import java.io.*;
import java.net.Socket;

public class ClientConnectionTest {
    @BeforeAll
    public static void startServer() {
        new Thread(() -> {
            try {
                Server.main(new String[]{});
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();

        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    @BeforeEach
    public void resetServerWorld() {
        try (
                Socket socket = new Socket("localhost", 5020);
                PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))
        ) {
            String resetCommand = "{\"robot\":\"admin\",\"command\":\"reset\",\"arguments\":[]}";
            out.println(resetCommand);
            String response = in.readLine();
            System.out.println("Reset response: " + response);
        } catch (IOException e) {
            System.err.println("Failed to reset server state: " + e.getMessage());
        }
    }

    /**
     * Checks that sending a simple message does not throw any exceptions.
     */
    @Test
    public void testSendMessage() {
        String dummyLaunchCommand =  "launch Dummy tank 5 10";

        assertDoesNotThrow(() -> Client.sendMessageToServer(dummyLaunchCommand));
    }

    /**
     * Checks if the client can connect to the server and send a message without throwing an exception.
     */
    @Test
    public void testClientCanConnectAndSendMessage() {
        String jsonString =  "launch TestBot sniper 6 12";

        try {
            Client.sendMessageToServer(jsonString);
            assertTrue(true);
        } catch (Exception e) {
            fail("Client failed to connect or send data: " + e.getMessage());
        }
    }

    /**
     * This one actually connects to a real server, sends a launch command and checks the response.
     */
    @Test
    public void testLaunchCommandToServer() {
        String jsonLaunchCommand = "launch ServerLaunchBot sniper 5 10";

        try (
                Socket socket = new Socket("localhost", 5020);
                PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))
        ) {
            out.println(jsonLaunchCommand);

            String response = in.readLine();
            assertNotNull(response, "Server should respond.");

            System.out.println("Server responded: " + response);

            assertTrue(response.contains("\"result\":"), "Response should include a result key");
            assertTrue(response.contains("\"position\""), "Server response should contain position data.");

        } catch (IOException e) {
            fail("Could not connect to server: " + e.getMessage());
        }
    }


    /**
     * Sends invalid JSON structure to the server and expects no crash.
     */
    @Test
    public void testCompletelyInvalidJsonStructure() {
        String badJson = "totally not JSON";

        assertDoesNotThrow(() -> Client.sendMessageToServer(badJson));
    }

    /**
     * Checks that ClientRunner handles a basic valid flow:
     * - user inputs robot name
     * - user launches
     * - user shuts down
     */
    @Test
    public void testClientRunnerHandlesBasicFlow() {
        String input = String.join(System.lineSeparator(),
                "launch tank TestBot",
                "quit"
        );

        InputStream originalIn =System.in;
       System.setIn(new ByteArrayInputStream(input.getBytes()));

        assertDoesNotThrow(() -> ClientRunner.main(new String[]{}));
        System.setIn(originalIn);
    }

    @Test
    public void testForwardCommandHandling() {
        String input = String.join(System.lineSeparator(),
                "launch sniper ForwardBot",
                "forward 4",
                "quit"
        );

        InputStream originalIn =System.in;
        System.setIn(new ByteArrayInputStream(input.getBytes()));

        assertDoesNotThrow(() -> ClientRunner.main(new String[]{}));
        System.setIn(originalIn);
    }

    /**
     * Checks that ClientRunner does not crash when the user inputs an invalid command.
     */
    @Test
    public void testInvalidCommandHandling() {
        String input = String.join(System.lineSeparator(),
                "launch sniper BadBot",
                "invalid-command",
                "quit"
        );

        InputStream originalIn =System.in;
        System.setIn(new ByteArrayInputStream(input.getBytes()));

        assertDoesNotThrow(() -> ClientRunner.main(new String[]{}));
        System.setIn(originalIn);
    }

}

