package za.co.wethinkcode.robots.commands;

import za.co.wethinkcode.robots.client.Client;
import za.co.wethinkcode.robots.robot.Robot;

public class QuitCommand extends Command {
    /**
     * The QuitCommand instructs the robot to quit the game and exit the world.
     * It sends the command as a JSON string to the server for execution.
     */
    public QuitCommand(){
        super("quit");
    }

    @Override
    public boolean execute(Robot target) {
        /**
         * Executes the quit command, making the robot exit the world.
         *
         * @param target The Robot to send the look command.
         * @return false after successfully sending the command to the server.
         */

        target.setJsonString(target.getName(),"quit",new Object[]{});
        Client.sendMessageToServer(target.getJsonString());

        return false;
    }
}
