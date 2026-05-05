package za.co.wethinkcode.robots.commands;

import za.co.wethinkcode.robots.client.Client;
import za.co.wethinkcode.robots.robot.Robot;

public class StateCommand extends Command {
    /**
     * The StateCommand instructs the robot to request its state in the world.
     * It sends the command as a JSON string to the server for execution.
     */
    public StateCommand(){
         super("look");
    }

     @Override
     public boolean execute(Robot target) {
         /**
          * Executes the state command, making the robot request its state in the world.
          *
          * @param target The Robot to send the state command.
          * @return true after successfully sending the command to the server.
          */
         target.setJsonString(target.getName(),"state",new Object[]{});
         Client.sendMessageToServer(target.getJsonString());
          return true;
     }
}
