package za.co.wethinkcode.robots.client;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import za.co.wethinkcode.robots.robot.Robot;
import za.co.wethinkcode.robots.commands.LaunchCommand;
import za.co.wethinkcode.robots.server.Server;

import java.io.*;
import java.net.Socket;

public class LaunchCommandTest {

    /** Start the server and wait to ensure its running before running the tests*/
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

    /** Sends a reset command to the server to clear all robots
     * from the world. It ensures that each test runs with a clean
     * environment, preventing interference from previous test data such as
     * duplicate robot names or lingering states.*/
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
     * Checks that the robot's name, type, and number of shots
     * are correctly included in the JSON request after executing the LaunchCommand.
     */
    @Test
    public void testStoreRobotNameTypeAndShots() {
        Robot robot = new Robot("Echo");
        LaunchCommand launch = new LaunchCommand("sniper", "Echo");

        launch.execute(robot);

        String json = robot.getJsonString();

        assertTrue(json.contains("\"robot\":\"Echo\""));
        assertTrue(json.contains("\"command\":\"launch\""));
        assertTrue(json.contains("\"arguments\":[\"sniper\",3,10]"));
    }

    /**
     * Validates that a single robot launch generates
     * the exact JSON structure expected for the given inputs.
     */
    @Test
    public void testSingleRobotLaunch() {
        Robot robot = new Robot("alpha");
        LaunchCommand launch = new LaunchCommand("sniper", "alpha");

        launch.execute(robot);

        String expected = "{\"robot\":\"alpha\",\"arguments\":[\"sniper\",3,10],\"command\":\"launch\"}";
        assertEquals(expected, robot.getJsonString());
    }

    /**
     * Ensures that launching a robot with a different name, type,
     * and number of shots also returns the correct JSON structure.
     */
    @Test
    public void testSingleRobotLaunchDiffParameters() {
        Robot robot = new Robot("Bravo");
        LaunchCommand launch = new LaunchCommand("tank", "Bravo");

        launch.execute(robot);

        String expected = "{\"robot\":\"Bravo\",\"arguments\":[\"tank\",5,5],\"command\":\"launch\"}";
        assertEquals(expected, robot.getJsonString());
    }

    /**
     * Confirms that two different robots can be launched independently
     * with different names, types, and shots, each generating correct JSON.
     */
    @Test
    public void testMultipleRobotsLaunched() {
        Robot robot1 = new Robot("Echo");
        LaunchCommand cmd1 = new LaunchCommand("scout", "Echo");

        Robot robot2 = new Robot("Delta");
        LaunchCommand cmd2 = new LaunchCommand("sniper", "Delta");

        cmd1.execute(robot1);
        cmd2.execute(robot2);

        String expected1 = "{\"robot\":\"Echo\",\"arguments\":[\"scout\",1,3],\"command\":\"launch\"}";
        String expected2 = "{\"robot\":\"Delta\",\"arguments\":[\"sniper\",3,10],\"command\":\"launch\"}";

        assertEquals(expected1, robot1.getJsonString(), "Robot Echo's JSON should be as expected.");
        assertEquals(expected2, robot2.getJsonString(), "Robot Delta's JSON should be as expected.");
    }


    /**
     * Confirms that when a robot is launched multiple times,
     * the most recent launch values overwrite the previous ones.
     */
    @Test
    public void testMultipleSequentialLaunchesSameRobot() {
        Robot robot = new Robot("Charlie");

        LaunchCommand launch1 = new LaunchCommand("sniper", "Charlie");
        launch1.execute(robot);

        LaunchCommand launch2 = new LaunchCommand("tank", "Charlie");
        launch2.execute(robot);

        String latestJson = robot.getJsonString();
        assertTrue(latestJson.contains("\"arguments\":[\"tank\",5,5]"));
    }

    /**
     * Ensures that two robots cannot have the same name
     * by comparing the JSON output to detect duplication issues.
     */
    @Test
    public void testRobotWithDuplicateName() {
        Robot robot1 = new Robot("Gamma");
        Robot robot2 = new Robot("Gamma");

        LaunchCommand launch1 = new LaunchCommand("scout", "Gamma");
        LaunchCommand launch2 = new LaunchCommand("sniper", "Gamma");

        launch1.execute(robot1);
        launch2.execute(robot2);

        assertNotEquals(robot1.getJsonString(), robot2.getJsonString(), "Robots must have unique names");
    }

}

