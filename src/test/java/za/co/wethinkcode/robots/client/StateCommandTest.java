package za.co.wethinkcode.robots.client;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import za.co.wethinkcode.robots.commands.LaunchCommand;
import za.co.wethinkcode.robots.robot.Robot;
import za.co.wethinkcode.robots.commands.StateCommand;
import za.co.wethinkcode.robots.server.Server;

import static org.junit.jupiter.api.Assertions.*;

public class StateCommandTest {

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

    /**
     * Checks that the state command builds correct JSON format with empty arguments.
     */
    @Test
    public void generatesCorrectStateJson() {
        Robot robot = new Robot("StatusBot");
        StateCommand state = new StateCommand();

        state.execute(robot);

        String json = robot.getJsonString();

        assertTrue(json.contains("\"robot\":\"StatusBot\""));
        assertTrue(json.contains("\"command\":\"state\""));
        assertTrue(json.contains("\"arguments\":[]"));
    }

    /**
     * Checks if the state command works on a robot that has not been launched.
     */
    @Test
    public void stateCommandOnUnlaunchedRobot() {
        Robot robot = new Robot("IdleBot");
        StateCommand state = new StateCommand();

        state.execute(robot);

        String json = robot.getJsonString();
        assertTrue(json.contains("\"command\":\"state\""), "State command should still be executable pre-launch.");
    }

    /**
     * Checks the state command after a robot has launched.
     */
    @Test
    public void stateCommandAfterLaunch() {
        Robot robot = new Robot("Launcho");
        LaunchCommand launch = new LaunchCommand("sniper", "Launcho");

        launch.execute(robot);
        StateCommand state = new StateCommand();
        state.execute(robot);

        String json = robot.getJsonString();
        assertTrue(json.contains("\"robot\":\"Launcho\""));
        assertTrue(json.contains("\"command\":\"state\""));
    }

    /**
     * Test multiple robots using state command simultaneously.
     */
    @Test
    public void multipleRobotsUsingState() {
        Robot r1 = new Robot("StatusOne");
        Robot r2 = new Robot("StatusTwo");

        LaunchCommand launch1 = new LaunchCommand("tank", "StatusOne");
        LaunchCommand launch2 = new LaunchCommand("scout", "StatusTwo");

        launch1.execute(r1);
        launch2.execute(r2);

        StateCommand cmd1 = new StateCommand();
        StateCommand cmd2 = new StateCommand();

        cmd1.execute(r1);
        cmd2.execute(r2);

        assertTrue(r1.getJsonString().contains("\"robot\":\"StatusOne\""));
        assertTrue(r2.getJsonString().contains("\"robot\":\"StatusTwo\""));
    }

    /**
     * Test state command builds even if robot state attributes haven't been implemented.
     */
    @Test
    public void stateWithDefaultValues() {
        Robot r = new Robot("Blanko");

        LaunchCommand launch = new LaunchCommand("sniper", "Blanko");
        launch.execute(r);

        StateCommand cmd = new StateCommand();
        cmd.execute(r);

        String json = r.getJsonString();
        assertTrue(json.contains("\"robot\":\"Blanko\""));
        assertTrue(json.contains("\"arguments\":[]"), "Arguments should be empty if no state is provided.");
    }

}
