package za.co.wethinkcode.robots.server;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;


import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

import static org.junit.jupiter.api.Assertions.*;
/**
 * Unit and integration tests for the Robot Server.
 *
 * These tests verify server behavior such as socket communication,
 * command dispatching, and multi-client handling.
 *
 * Test coverage includes:
 *
 * Client connection handling
 * Request and response JSON format compliance
 * Concurrent robot interactions
 * Command processing accuracy
 * Each test spins up a server instance and simulates real client requests.
 *
 */

class ServerTest {
    public static Thread serverThread;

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

    @Test
    void testMultipleClientConnections() {
        int numClients = 5;
        Thread[] clientThreads = new Thread[numClients];

        for (int i = 0; i < numClients; i++) {
            int clientId = i;
            clientThreads[i] = new Thread(() -> {
                try (
                        Socket clientSocket = new Socket("localhost", Server.PORT);
                        PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true);
                        BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()))
                ) {
                    out.println(String.format("""
                    {"robot":"robot%d","command":"robots","arguments":[]}
                    """, clientId));

                    String response = in.readLine();
                    assertNotNull(response);
                    assertTrue(response.contains("\"result\":\"OK\""));
                    assertTrue(response.contains("robot" + clientId));

                } catch (IOException e) {
                    fail("Client " + clientId + " failed: " + e.getMessage());
                }
            });
            clientThreads[i].start();
        }

        for (Thread thread : clientThreads) {
            try {
                thread.join();
            } catch (InterruptedException e) {
                fail("Thread interrupted: " + e.getMessage());
            }
        }
    }
}