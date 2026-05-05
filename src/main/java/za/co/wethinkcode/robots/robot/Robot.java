package za.co.wethinkcode.robots.robot;

import org.json.JSONArray;
import org.json.JSONObject;
import za.co.wethinkcode.robots.commands.Command;
import za.co.wethinkcode.robots.server.Position;
import za.co.wethinkcode.robots.world.World;

public class Robot {
    /** This handles getting the robot's information,
     * it's name
     * direction
     * position
     * make
     * Consider using different classes for different types of robots that extend this robot class but for now just work with this one.
     * Builds json
     */
    private String name;
    private String jsonString;
    private Position position;

    public Robot(String name){
        this.name = name;
        this.position = new Position(0, 0);// Start at center
    }

    public String getName(){return this.name;}


    public void setJsonString(String name, String commandName,Object[] arguments ){
        JSONObject json = new JSONObject();
        json.put("robot",name);
        json.put("command",commandName);
        json.put("arguments", new JSONArray(arguments));

        this.jsonString = json.toString();
    }

    public String getJsonString(){
        return this.jsonString;
    }

    public boolean handleCommand(Command command){
        return command.execute(this);
    }
    public Position getPosition() {
        return position;
    }

}
