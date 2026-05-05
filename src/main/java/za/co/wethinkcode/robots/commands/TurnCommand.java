package za.co.wethinkcode.robots.commands;

import za.co.wethinkcode.robots.client.Client;
import za.co.wethinkcode.robots.robot.Robot;

public class TurnCommand extends Command {
    /**
     * The TurnCommand instructs a Robot turn either left or right.
     * It sends the movement command as a JSON string to the server for execution.
     */

    public TurnCommand(String argument){

        /**
         * @param argument Left/Right.
         */super("turn",argument);
    }

    @Override
    public boolean execute(Robot target) {
        /**
         * Executes the turn command, turning the robot either left or right.
         *
         * @param target The Robot to turn.
         * @return true after successfully sending the command to the server.
         */
        target.setJsonString(target.getName(),getCommandName(),new Object[]{getArgument()});
        Client.sendMessageToServer(target.getJsonString());
        return true;
    }
}
