// Plik: src/Main.java
import system.ElevatorSystem;
import model.Request;
import java.util.Scanner;
import exceptions.InvalidFloorException;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.print("Enter the number of elevators: ");
        int numberOfElevators = Integer.parseInt(scanner.nextLine());

        System.out.print("Enter the maximum floor number: ");
        int maxFloor = Integer.parseInt(scanner.nextLine());

        ElevatorSystem system = new ElevatorSystem(numberOfElevators, maxFloor);
        
        boolean isRunning = true;

        System.out.println("=====================================");
        System.out.println("    ELEVATOR SYSTEM SIMULATOR (v1.0) ");
        System.out.println("=====================================");
        System.out.println(" CONTROLS:");
        System.out.println(" [Enter] - Next simulation step");
        System.out.println(" [n]     - Add a new passenger");
        System.out.println(" [q]     - Quit program");
        System.out.println("=====================================");
        
        system.printSystemStatus();

        while (isRunning) {
            System.out.print("\nAction ([Enter]=step simulation, n=new_user, q=quit) > ");
            
            String choice = scanner.nextLine().trim().toLowerCase();

            switch (choice) {
                case "" -> {
                    system.simulateStep();
                    system.printSystemStatus();
                }
                case "n" -> {
                    try {
                        System.out.print("Select your pickUp floor: ");
                        int pickup = Integer.parseInt(scanner.nextLine());
                        
                        System.out.print("Select your destination floor: ");
                        int destination = Integer.parseInt(scanner.nextLine());

                        Request request = new Request(pickup, destination);
                        system.assignElevator(request);
                        
                        system.printSystemStatus();

                    } catch (NumberFormatException e) {
                        System.out.println("ERROR: you need to put integer");
                    } catch (InvalidFloorException e){
                        System.out.println("ERROR: " + e.getMessage());
                    }
                }
                case "q" -> {
                    System.out.println("Closing...");
                    isRunning = false; 
                }
                default -> {
                    System.out.println("ERROR: Unknown command");
                }
            }
        }
        
        scanner.close();
    }
}