package za.co.wethinkcode.robots.commands;

import za.co.wethinkcode.robots.client.Client;
import za.co.wethinkcode.robots.robot.Robot;

public class ForwardCommand extends Command {
    /**
     * The ForwardCommand instructs a Robot to move forward by a specified number of steps.
     * It sends the movement command as a JSON string to the server for execution.
     */

    public ForwardCommand(String argument){
        /**
         * @param argument The number of steps to move forward.
         */
        super("forward",argument);
    }

    @Override
    public boolean execute(Robot target) {
        /**
         * Executes the forward command, moving the robot forward by the specified number of steps.
         *
         * @param target The Robot to move forward.
         * @return true after successfully sending the command to the server.
         */
        int nrSteps = Integer.parseInt(getArgument());
        target.setJsonString(target.getName(),getCommandName(),new Object[]{nrSteps});
        Client.sendMessageToServer(target.getJsonString());
        return true;
    }
}

