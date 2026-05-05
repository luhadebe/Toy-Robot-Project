package za.co.wethinkcode.robots.commands;

import za.co.wethinkcode.robots.client.Client;
import za.co.wethinkcode.robots.robot.Robot;

public class FireCommand extends Command {
    /**
     * The FireCommand instructs the robot to shoot at other robots in the world.
     * It sends the command as a JSON string to the server for execution.
     */
    public FireCommand(){
        super("fire");
    }

    @Override
    public boolean execute(Robot target) {
        /**
         * Executes the fire command, making the robot shoot.
         *
         * @param target The Robot to do shooting.
         * @return true after successfully sending the command to the server.
         */

        target.setJsonString(target.getName(),getCommandName(),new Object[]{});
        Client.sendMessageToServer(target.getJsonString());

        return true;
    }
}
