package za.co.wethinkcode.robots.commands;

import za.co.wethinkcode.robots.client.Client;
import za.co.wethinkcode.robots.robot.Robot;

import java.util.Objects;

public class LaunchCommand extends Command {

    /**
     * The LaunchCommand class represents the command used to launch a robot into the world.
     * It includes the robot's name, make (type), and its attributes like shield strength and shot count.
     *
     * Supported robot makes: sniper, tank, scout.
     * The command sends a JSON-formatted message to the server containing these details.
     */

    public LaunchCommand(String make, String robotName){

        /**
         * Constructs a new LaunchCommand with the specified robot make and name.
         *
         * @param make The type of robot to launch (e.g., "sniper", "tank", or "scout").
         * @param robotName The unique name of the robot to launch.
         */
        super("launch",make,robotName);
    }

    @Override
    public boolean execute(Robot target) {
        /**
         * Executes the launch command by setting the appropriate JSON data on the target robot
         * and sending it to the server.
         *
         * @param target The robot object that is being launched.
         * @return true indicating the command executed successfully.
         */

        if (Objects.equals(getMake(), "sniper")){
            target.setJsonString(getRobotName(),getCommandName(),new Object[]{getMake(), getSniperShield(), getSniperShots()});
        } else if (Objects.equals(getMake(), "tank")) {
            target.setJsonString(getRobotName(),getCommandName(),new Object[]{getMake(), getTankShield(), getTankShots()});
        }
        else if (Objects.equals(getMake(), "scout")) {
            target.setJsonString(getRobotName(),getCommandName(),new Object[]{getMake(), getScoutShield(), getScoutShots()});
        }

        Client.sendMessageToServer(target.getJsonString());
        return true;
    }

}

