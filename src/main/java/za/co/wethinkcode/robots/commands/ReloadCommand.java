package za.co.wethinkcode.robots.commands;

import za.co.wethinkcode.robots.client.Client;
import za.co.wethinkcode.robots.robot.Robot;

public class ReloadCommand extends Command {
    /**
     * The ReloadCommand instructs the robot to reload its shots/weapons.
     * It sends the command as a JSON string to the server for execution.
     */
    public ReloadCommand(){
        super("reload");
    }

    @Override
    public boolean execute(Robot target) {
        /**
         * Executes the reload command, making the robot reload its shots.
         *
         * @param target The Robot to send the reload command.
         * @return true after successfully sending the command to the server.
         */

        target.setJsonString(target.getName(),getCommandName(),new Object[]{});
        Client.sendMessageToServer(target.getJsonString());

        return true;
    }
}
