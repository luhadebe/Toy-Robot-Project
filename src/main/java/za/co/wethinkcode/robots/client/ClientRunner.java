package za.co.wethinkcode.robots.client;
import za.co.wethinkcode.robots.commands.Command;
import za.co.wethinkcode.robots.robot.Robot;

import java.util.Scanner;

import static java.lang.System.in;

/** The ClientRunner class orchestrates the interaction between the user and a robot client.
 * It handles input from the user, processes commands, and interacts with the Robot object to
 * execute various commands. The class manages the communication flow, including command parsing,
 * validation, and the robot's response to commands.
 */

public class ClientRunner {
    static Scanner scanner;
/**
 * The main method that starts the ClientRunner, handles the initial robot launch command,
 * and proceeds to interact with the robot based on subsequent user input.
 *
 * The method starts by prompting the user to enter a launch command, processes it, and
 * instantiates a new Robot object. It then enters a loop where it continuously asks the user
 * for further instructions until a command terminates the loop. Each user instruction is
 * parsed and executed through the {@link Command} class and handled by the robot.
 *
 * @param args command-line arguments (not used in this implementation)
 * */
    public static void main(String[] args) {
        scanner = new Scanner(in);


        String launchCommand = getInput("Enter launch command: launch <type> <name>");
        String robotName = "";
        try{
            String[] parts = launchCommand.trim().split(" ");
            if(parts.length <2 || !parts[0].equalsIgnoreCase("launch")){
                throw new IllegalArgumentException("Your first command should be launch.");
            }
            robotName = parts[2];
        }catch(Exception e){
            System.out.println("Invalid command first command");

        }

        Robot robot = new Robot(robotName);

        Command command;

        boolean shouldContinue = true;
        try {
            Command firstCommand = Command.createCommand(launchCommand);
            shouldContinue = robot.handleCommand(firstCommand);
        }catch (Exception e){
            System.out.println("Error while handling the first command: "+e.getMessage());
        }

        while(shouldContinue){
            String instruction = getInput(robot.getName() + "> What must I do next?");
            try {
                command = Command.createCommand(instruction);
                shouldContinue = robot.handleCommand(command);


            } catch (Exception e) {
                System.out.println("Oops: " + e.getMessage());
            }
        }

    }

    private static String getInput(String prompt) {
        System.out.println(prompt);
        String input = scanner.nextLine();
        while (input.isBlank()) {
            System.out.println(prompt);
            input = scanner.nextLine();
        }
        return input;
    }
}



