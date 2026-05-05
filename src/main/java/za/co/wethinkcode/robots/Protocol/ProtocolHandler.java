package za.co.wethinkcode.robots.Protocol;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import za.co.wethinkcode.robots.robot.RobotImpl.*;
import za.co.wethinkcode.robots.server.Position;
import za.co.wethinkcode.robots.world.Obstacle;
import za.co.wethinkcode.robots.world.Obstacle.*;
import za.co.wethinkcode.robots.world.World;


import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import za.co.wethinkcode.robots.robot.RobotImpl;
import za.co.wethinkcode.robots.world.World;

import za.co.wethinkcode.robots.robotworlds.Direction.Direction;

public class ProtocolHandler {
    private final ObjectMapper mapper = new ObjectMapper();
    private final World world;



    public ProtocolHandler(World world) {
        this.world = world;
    }

    //    public ObjectNode handleRequest(JsonNode request) {
//        // Main entry point for processing requests
//    }
//
    private ObjectNode handleLaunch(String robotName, JsonNode arguments) {
        ObjectNode response = mapper.createObjectNode();

        // Validate launch arguments
        if (arguments.size() != 3) {
            return errorResponse("Could not parse arguments");
        }
        if (!arguments.get(0).isTextual() || !arguments.get(1).isInt() || !arguments.get(2).isInt()) {
            return errorResponse("Could not parse arguments");
        }

        String kind = arguments.get(0).asText();
        int maxShields = arguments.get(1).asInt();
        int maxShots = arguments.get(2).asInt();

        // Check for existing robot
        if (world.getRobot(robotName) != null) {
            return errorResponse("Too many of you in this world");
        }

        // Obtain launch position
        Position startPosition = world.getLaunchPosition();
        if (startPosition == null) {
            return errorResponse("No more space in this world");
        }

        try {
            // Create robot with parameters from arguments
            RobotImpl robot = new RobotImpl(
                    robotName,
                    startPosition,
                    maxShields,
                    maxShots,
                    world.getReloadTime(),  // Use world's configured reload time
                    world.getRepairTime()   // Use world's configured repair time
            );

            if (!world.addRobot(robot)) {
                return errorResponse("No more space in this world");
            }

            // Build successful response
            response.put("result", "OK");
            ObjectNode data = response.putObject("data");
            data.putArray("position").add(startPosition.getX()).add(startPosition.getY());
            data.put("visibility", world.getVisibilityRange());
            data.put("reload", robot.getReloadTime());
            data.put("repair", robot.getRepairTime());
            data.put("shields", maxShields);

            response.set("state", buildState(robot));

        } catch (Exception e) {
            // Handle exceptions during robot creation
            return errorResponse("Error launching robot: " + e.getMessage());
        }

        return response;
    }

    private ObjectNode buildState(RobotImpl robot) {
        ObjectNode state = mapper.createObjectNode();
        state.putArray("position")
                .add(robot.getPosition().getX())
                .add(robot.getPosition().getY());
        state.put("direction", robot.getDirection().name());
        state.put("shields", robot.getShields());
        state.put("shots", robot.getShots());
        state.put("status", robot.getStatus());
        return state;
    }

    public ObjectNode errorResponse(String message) {
        ObjectNode response = mapper.createObjectNode();
        ObjectNode data = response.putObject("data");
        data.put("message", message);
        response.put("result", "ERROR");
        return response;
    }

    //
    private ObjectNode handleMovement(String command, RobotImpl robot, JsonNode arguments) {
        // Validate arguments
        if (arguments.size() != 1 || !arguments.get(0).isInt()) {
            return errorResponse("Could not parse arguments");
        }

        int steps = arguments.get(0).asInt();
        if (steps <= 0) {
            return errorResponse("Steps must be a positive integer");
        }

        // Calculate target position
        Position targetPosition = calculateTargetPosition(robot.getPosition(), robot.getDirection(), command, steps);

        Position finalPosition = world.moveRobot(robot, targetPosition);
        if (finalPosition == null) {
            // Handle robot destruction
            ObjectNode response = mapper.createObjectNode();
            response.put("result", "OK");
            response.putObject("data")
                    .put("message", "Fell into pit and destroyed");
            return response;
        }

        // Check for obstruction and update position
        //Position finalPosition = world.moveRobot(robot, targetPosition);
        robot.setPosition(finalPosition);
        ObjectNode response = mapper.createObjectNode();
        response.put("result", "OK");
        ObjectNode data = response.putObject("data");

        if (finalPosition.equals(targetPosition)) {
            data.put("message", "Done");
        } else {
            data.put("message", "Obstructed");
        }

        response.set("state", buildState(robot));

        return response;
    }

    private Position calculateTargetPosition(Position current, Direction dir, String command, int steps) {
        int x = current.getX();
        int y = current.getY();
        int stepAdjust = command.equals("forward") ? 1 : -1;

        switch (dir) {
            case NORTH: y += steps * stepAdjust; break;
            case SOUTH: y -= steps * stepAdjust; break;
            case EAST:  x += steps * stepAdjust; break;
            case WEST:  x -= steps * stepAdjust; break;
        }

        return new Position(x, y);
    }
    //    private ObjectNode errorResponse(String message) {
//        // Standard error formatter
//    }
    public ObjectNode handleLook(RobotImpl currentRobot) {
        ObjectNode response = mapper.createObjectNode();
        if (currentRobot == null) return errorResponse("Robot not launched");
        response.put("result", "OK");
        ObjectNode data = response.putObject("data");
        data.put("direction", currentRobot.getDirection().name());

        ArrayNode visibleArray = mapper.createArrayNode();
        world.getVisibleObjects(currentRobot).forEach(visibleArray::add);
        data.set("objects", visibleArray);


        return response;
    }

    public ObjectNode handleRobots() {
        ArrayNode robotsArray = mapper.createArrayNode();
        for (RobotImpl robot : world.getAllRobots()) {
            ObjectNode robotNode = mapper.createObjectNode();
            robotNode.put("name", robot.getName());
            robotNode.put("shields", robot.getShields());
            robotNode.put("shots", robot.getShots());
            robotNode.put("status", robot.getStatus());

            ArrayNode pos = mapper.createArrayNode();
            pos.add(robot.getPosition().getX());
            pos.add(robot.getPosition().getY());
            robotNode.set("position", pos);

            robotNode.put("direction", robot.getDirection().toString());
            robotsArray.add(robotNode);
        }

        ObjectNode response = mapper.createObjectNode();
        response.put("result", "OK");
        response.set("data", mapper.createObjectNode().set("robots", robotsArray));
        return response;
    }


    public ObjectNode handleDump() {
        ObjectNode response = mapper.createObjectNode();
        response.put("result", "OK");

        ObjectNode data = response.putObject("data");
        data.put("world_size", world.getWidth() + "x" + world.getHeight());

        // Robots
        ArrayNode robotArray = mapper.createArrayNode();
        for (RobotImpl robot : world.getAllRobots()) {
            ObjectNode robotNode = mapper.createObjectNode();
            robotNode.put("name", robot.getName());

            // Handle position safely
            Position position = robot.getPosition();
            if (position != null) {
                ArrayNode posArray = mapper.createArrayNode()
                        .add(position.getX())
                        .add(position.getY());
                robotNode.set("position", posArray);
            } else {
                robotNode.putNull("position");
            }

            robotNode.put("direction", robot.getDirection().toString());
            robotArray.add(robotNode);
        }
        data.set("robots", robotArray);

        // Obstacles
        ArrayNode obstacleArray = mapper.createArrayNode();
        for (Obstacle obs : world.getObstacles()) {
            ObjectNode obsNode = mapper.createObjectNode();
            obsNode.put("type", obs.getType().name());
            obsNode.set("top_left", createPositionArray(obs.getX1(), obs.getY1()));
            obsNode.set("bottom_right", createPositionArray(obs.getX2(), obs.getY2()));
            obstacleArray.add(obsNode);
        }
        data.set("obstacles", obstacleArray);

        return response;
    }

    // Helper method for position arrays
    private ArrayNode createPositionArray(int x, int y) {
        return mapper.createArrayNode().add(x).add(y);
    }

    private JsonNode createPositionArray(Position position) {
        return null;
    }

    private ObjectNode handleRepair(RobotImpl robot) {


        // Validate robot status
        if (robot.getStatus().equals("REPAIR")) {
            return errorResponse("Already repairing");
        }

        // Start repair process
        robot.startRepair();

        // Build response
        ObjectNode response = mapper.createObjectNode();
        response.put("result", "OK");
        ObjectNode data = response.putObject("data");
        data.put("message", "Repairing");
        response.set("state", buildState(robot));
        return response;
    }
    private ObjectNode handleTurn(RobotImpl robot, JsonNode arguments) {
        // Validate arguments
        if (arguments.size() != 1 || !arguments.get(0).isTextual()) {
            return errorResponse("Could not parse arguments");
        }

        String direction = arguments.get(0).asText().toLowerCase();
        if (!direction.equals("left") && !direction.equals("right")) {
            return errorResponse("Invalid direction. Use 'left' or 'right'");
        }

        // Update robot direction
        if (direction.equals("left")) {
            robot.turnLeft();
        } else {
            robot.turnRight();
        }

        // Build response
        ObjectNode response = mapper.createObjectNode();
        response.put("result", "OK");
        response.putObject("data").put("message", "Done");
        response.set("state", buildState(robot));

        return response;
    }
    private ObjectNode handleReload(RobotImpl robot) {
        // Check if already reloading
        if (robot.getStatus().equals("RELOAD")) {
            return errorResponse("Already reloading");
        }

        // Start reload
        robot.startReload();

        ObjectNode response = mapper.createObjectNode();
        response.put("result", "OK");
        response.putObject("data").put("message", "Reloading");

        response.set("state", buildState(robot));

        return response;
    }
    private ObjectNode handleFire(RobotImpl robot) {
        ObjectNode response = mapper.createObjectNode();
        ObjectNode data = response.putObject("data");

        // Validate firing conditions
        if (robot.getShots() <= 0) {
            return errorResponse("No shots left");
        }
        if (!robot.getStatus().equals("NORMAL")) {
            return errorResponse("Cannot fire while " + robot.getStatus());
        }

        // Fire the shot
        robot.fireShot();

        // Check for hits
        Map.Entry<RobotImpl, Integer> hitResult = world.checkShotCollision(
                robot.getPosition(),
                robot.getDirection()
        );

        if (hitResult != null) {
            RobotImpl hitRobot = hitResult.getKey();
            int distance = hitResult.getValue();

            // Build hit response
            data.put("message", "Hit");
            data.put("distance", distance);
            data.put("robot", hitRobot.getName());
            data.set("state", buildState(hitRobot));

            // Apply damage
            hitRobot.reduceShield(1);
            if (hitRobot.isDead()) {
                world.removeRobot(hitRobot.getName());
            }
        } else {
            data.put("message", "Miss");
        }

        // Build final response
        response.put("result", "OK");
        response.set("state", buildState(robot));
        return response;
    }

    public ObjectNode handleRequest(JsonNode request) {
        try {
            String command = request.get("command").asText().toLowerCase();
            String robotName = request.get("robot").asText();
            JsonNode arguments = request.get("arguments");

            if (command.equals("launch")) {
                return handleLaunch(robotName, arguments);
            }

            RobotImpl robot = world.getRobot(robotName);

            if (robot == null) {
                return errorResponse("Robot not found");
            }

            switch (command) {

                case "state":
                    return handleState(robotName);
                case "look":
                    return handleLook(robot);
                case "forward":
                case "back":
                    return handleMovement(command, robot, arguments);
                case "turn":
                    return handleTurn(robot, arguments);
                case "repair": return handleRepair(robot);
                case "reload": return handleReload(robot);
                case "fire":
                    return handleFire(robot);
                case "robots":
                    return handleRobots();
                case "dump":
                    return handleDump();
                default:
                    return errorResponse("Unsupported command");
            }
        } catch (IllegalArgumentException e) {
            return errorResponse("Invalid command: " + e.getMessage());
        } catch (Exception e) {
            e.printStackTrace(); // Log the exception for debugging
            return errorResponse("Could not parse request");
        }
    }

    private ObjectNode handleState(String robotName) {
        RobotImpl robot = world.getRobot(robotName);
        if (robot == null) {
            return errorResponse("Robot not found");
        }

        ObjectNode response = mapper.createObjectNode();
        response.put("result", "OK");
        response.set("state", buildState(robot));

        return response;
    }
}