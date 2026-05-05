package za.co.wethinkcode.robots.commands;

import za.co.wethinkcode.robots.robot.*;

public abstract class Command {
    /**
     *   This class serves as an abstract base for various command types.
     *   It includes attributes for the command name, arguments, and specific robot properties.
     *   Subclasses implement the execute method to define the specific behavior of each command.
     */
    private final String name;
    private String argument;
    private String make;
    private String robotName;
    private final int sniperShield = 3;
    private final int tankShield =5;
    private final int scoutShield = 1;
    private final int sniperShots = 10;
    private final int tankShots=5;
    private final int scoutShots=3;

/**
 * Abstract method to be implemented by subclasses to execute the command on a given robot.
 *
 * @param target The robot on which the command will be executed.
 * @return True if the command executed successfully, otherwise false.
 * */

    public abstract  boolean execute(Robot target);

    public Command(String name){
        this.name = name.trim().toLowerCase();
        this.argument ="";

    }

    public Command(String name, String argument){
        this(name);
        this.argument=argument.trim();

    }

    public Command(String name, String make, String robotName){
        this(name);
        this.make=make.trim();
        this.robotName = robotName.trim();


    }

    public String getCommandName(){return this.name;}

    public String getArgument(){return this.argument;}

    public String getRobotName(){return this.robotName;}

    public String getMake(){return this.make;}

    public int getScoutShield() {
        return this.scoutShield;
    }

    public int getScoutShots() {
        return this.scoutShots;
    }

    public int getSniperShield() {
        return this.sniperShield;
    }

    public int getSniperShots() {
        return this.sniperShots;
    }

    public int getTankShield() {
        return this.tankShield;
    }

    public int getTankShots() {
        return this.tankShots;
    }

    public static Command createCommand(String command ){
        String[] args = command.toLowerCase().trim().split(" ");
        switch(args[0]){
            case "look":
                return new LookCommand();
            case "launch":
                return new LaunchCommand(args[1],args[2]);
            case "state":
                return new StateCommand();
            case "quit", "off":
                return new QuitCommand();
            case "forward":
                return new ForwardCommand(args[1]);
            case "back":
                return new BackCommand(args[1]);
            case "turn":
                return new TurnCommand(args[1]);
            case "fire":
                return new FireCommand();
            case "repair":
                return new RepairCommand();
            case "reload":
                return new ReloadCommand();


            default:
                throw new IllegalArgumentException("Unsupported command: "+ command);

        }
    }

}

