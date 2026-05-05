package za.co.wethinkcode.robots.commands;

import za.co.wethinkcode.robots.client.Client;
import za.co.wethinkcode.robots.robot.Robot;

public class RepairCommand extends Command {
    /**
     * The RepairCommand instructs the robot to repair its shields.
     * It sends the command as a JSON string to the server for execution.
     */
    public RepairCommand(){
        super("repair");
    }

    @Override
    public boolean execute(Robot target) {
        /**
         * Executes the repair command, making the robot reload its shields.
         *
         * @param target The Robot to send the repair command.
         * @return true after successfully sending the command to the server.
         */

        target.setJsonString(target.getName(),getCommandName(),new Object[]{});
        Client.sendMessageToServer(target.getJsonString());

        return true;
    }
}
