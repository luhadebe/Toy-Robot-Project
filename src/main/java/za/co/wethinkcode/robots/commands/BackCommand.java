package za.co.wethinkcode.robots.commands;

import za.co.wethinkcode.robots.client.Client;
import za.co.wethinkcode.robots.robot.Robot;

public class BackCommand extends Command {
    /**
     * The BackCommand instructs a Robot to move backwards by a specified number of steps.
     * It sends the movement command as a JSON string to the server for execution.
     */

     public BackCommand(String argument){
        /**
         * @param argument The number of steps to move backwards.
         */
        super("back",argument);
    }

    @Override
    public boolean execute(Robot target) {

        /**
         * Executes the back command, moving the robot backwards by the specified number of steps.
         *
         * @param target The Robot to move backwards.
         * @return true after successfully sending the command to the server.
         */
        int nrSteps = Integer.parseInt(getArgument());
        target.setJsonString(target.getName(),getCommandName(),new Object[]{nrSteps});
        Client.sendMessageToServer(target.getJsonString());
        return true;
    }
}
