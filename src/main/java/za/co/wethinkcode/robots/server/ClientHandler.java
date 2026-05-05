package za.co.wethinkcode.robots.server;

import java.io.*;
import java.net.Socket;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.node.*;
import za.co.wethinkcode.robots.Protocol.ProtocolHandler;
import za.co.wethinkcode.robots.robot.RobotImpl;
import za.co.wethinkcode.robots.world.World;

public class ClientHandler implements Runnable {
    private final Socket socket;
    private final World world;
    private final ObjectMapper mapper = new ObjectMapper();
    private final ProtocolHandler protocolHandler;

    public ClientHandler(Socket socket, World world) {
        this.socket = socket;
        this.world = world;
        this.protocolHandler = new ProtocolHandler(world);
    }

    @Override
    public void run() {
        try (
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                PrintWriter out = new PrintWriter(socket.getOutputStream(), true)
        ) {
            String line;
            while ((line = in.readLine()) != null) {
                System.out.println("Server: Received -> " + line);
                ObjectNode response = mapper.createObjectNode();

                try {
                    // Convert plain text commands to JSON
                    if (!line.trim().startsWith("{")) {
                        line = convertPlainTextToJson(line);
                    }

                    JsonNode command = mapper.readTree(line);
                    String cmd = command.get("command").asText().toLowerCase();

                    // Handle server-specific commands
                    switch (cmd) {
                        case "quit":
                            response = handleQuitCommand();
                            out.println(response.toString());
                            return;
                        default:
                            response = protocolHandler.handleRequest(command);
                    }
                } catch (IOException e) {
                    response = protocolHandler.errorResponse("Could not parse arguments");
                }
                out.println(response.toString());
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private String convertPlainTextToJson(String line) {
        String[] tokens = line.trim().split("\\s+");
        ObjectNode commandJson = mapper.createObjectNode();

        try {
            switch (tokens[0].toLowerCase()) {
                case "launch":
                    if (tokens.length < 5) throw new IllegalArgumentException();
                    commandJson.put("robot", tokens[1]);
                    commandJson.put("command", "launch");
                    ArrayNode args = commandJson.putArray("arguments");
                    args.add(tokens[2]);  // robot kind
                    args.add(Integer.parseInt(tokens[3]));  // max shields
                    args.add(Integer.parseInt(tokens[4]));  // max shots
                    break;

                case "forward":
                case "back":
                    commandJson.put("robot", tokens[1]);
                    commandJson.put("command", tokens[0].toLowerCase());
                    ArrayNode steps = commandJson.putArray("arguments");
                    steps.add(Integer.parseInt(tokens[2]));
                    break;

                default:
                    throw new IllegalArgumentException("Unknown command");
            }
        } catch (Exception e) {
            return "{ \"result\": \"ERROR\", \"data\": { \"message\": \"Invalid command format\" } }";
        }
        return commandJson.toString();
    }



    private ObjectNode handleRobotsCommand() {
        ObjectNode response = mapper.createObjectNode();
        response.put("result", "OK");
        ArrayNode robots = response.putArray("data");
        world.getAllRobots().forEach(robot ->
                robots.add(robot.getName() + " at " + robot.getPosition())
        );
        return response;
    }

    private ObjectNode handleQuitCommand() {
        ObjectNode response = mapper.createObjectNode();
        response.put("result", "Goodbye");
        return response;
    }
}
