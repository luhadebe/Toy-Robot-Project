package za.co.wethinkcode.robots.commands;

import za.co.wethinkcode.robots.client.Client;
import za.co.wethinkcode.robots.robot.Robot;

public class LookCommand extends Command {
    /**
     * The LookCommand instructs the robot to look at all the contents of the world that are within it's given visibility range.
     * It sends the command as a JSON string to the server for execution.
     */
    public LookCommand(){
        super("look");
    }

    @Override
    public boolean execute(Robot target) {
        /**
         * Executes the look command, making the robot look around the world.
         *
         * @param target The Robot to send the look command.
         * @return true after successfully sending the command to the server.
         */

        target.setJsonString(target.getName(),getCommandName(),new Object[]{});
        Client.sendMessageToServer(target.getJsonString());

        return true;
    }
}
