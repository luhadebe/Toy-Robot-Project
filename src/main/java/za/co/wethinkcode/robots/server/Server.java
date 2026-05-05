package za.co.wethinkcode.robots.server;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import za.co.wethinkcode.flow.Recorder;
import java.io.*;
import java.net.*;
import java.util.Scanner;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.List;
import java.util.ArrayList;

import za.co.wethinkcode.robots.Protocol.ProtocolHandler;
import za.co.wethinkcode.robots.world.World;

import za.co.wethinkcode.robots.world.Obstacle;

import java.io.*;
import java.net.*;


public class Server {
    public static final int PORT = 5020;
    private static Scanner scanner;
    private final World world;
    private final ProtocolHandler protocolHandler;

    public Server(){
        this.world = new World();
        this.protocolHandler = new ProtocolHandler(world);
    }


    public static void main(String[] args){
        new Recorder().logRun();
//        World world = new World();

        scanner = new Scanner(System.in);
        Server server = new Server();
        server.startServerInputThread();

        ExecutorService pool = Executors.newCachedThreadPool();
        String welcomeText= """
                    WELCOME TO ROBOT WORLDS!!!
                    1. First use the launch command to put your robot into the world. 
                    2. Then you will have access to the following commands: 
                       -look
                       -state
                       -quit
                       -reload
                       -repair
                       -fire
                       -turn left/right
                       -forward/back 
                       -robots
                    3. ENJOY AND TRY NOT TO GET SHOT!!!      
                    """;
        System.out.println(welcomeText);

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("Server started on port " + PORT);



            while (true) {
                Socket clientSocket = serverSocket.accept();
                pool.execute(new ClientHandler(clientSocket, server.world));
            }

            //pool.shutdown();
        } catch (IOException e) {
            e.printStackTrace();

        }
    }
    private static String getInput(String prompt) {
        System.out.println(prompt);
        String input = scanner.nextLine();
        while (input.isBlank()) {
            System.out.println(prompt);
            input = scanner.nextLine();
        }
        return input;
    }
    /**
     * Starts a new thread that continuously listens for input from the server user.
     */
    private void startServerInputThread() {
        new Thread(() -> {
            while (true) {
                String serverCommand = getInput("");
                try {
                    handleServerCommand(serverCommand);
                } catch (JsonProcessingException e) {
                    throw new RuntimeException(e);
                }
            }
        }).start();
    }

    /**
     * Handles the input command received from the server's user input.
     * This method can be expanded to perform specific server-side actions.
     *
     * @param command The command entered by the server user.
     */
    public void handleServerCommand(String command) throws JsonProcessingException {
        ObjectMapper mapper = new ObjectMapper();

        switch (command.toLowerCase()) {
            case "quit":
                shutdown();  // call shutdown method
                break;
            case "dump":
                ObjectNode dumpresponse = protocolHandler.handleDump();
                System.out.println(mapper.writerWithDefaultPrettyPrinter().writeValueAsString(dumpresponse));
                break;
            case "robots":
                ObjectNode robotsresponse = protocolHandler.handleRobots();
                System.out.println(mapper.writerWithDefaultPrettyPrinter().writeValueAsString(robotsresponse));
                break;
            default:
                System.out.println("Unknown command: " + command);
                break;
        }
    }

    void shutdown() {
        System.out.println("Shutting down the server...");
        System.exit(0);
    }


    // The following initialisation is REQUIRED for `flow` monitoring.
    // DO NOT REMOVE OR MODIFY THIS CODE.
    static {
        new Recorder().logRun();
    }


}
