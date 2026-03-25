// Plik: src/system/ElevatorSystem.java
package system;

import model.Elevator;
import model.Request;
import utils.ElevatorStatus;

import java.util.ArrayList;
import java.util.List;

import exceptions.InvalidFloorException;

public class ElevatorSystem {
    
    private final List<Elevator> elevators;
    private final int maxFloor;


    public ElevatorSystem(int numberOfElevators, int maxFloor) {
        this.maxFloor = maxFloor;
        this.elevators = new ArrayList<>();
        for (int i = 1; i <= numberOfElevators; i++) {
            this.elevators.add(new Elevator(i));
        }
    }

    public List<Elevator> getElevators() {return this.elevators;}

    public void simulateStep() {
        System.out.println("\n--- [ SIMULATION STEP ] ---");
        for (Elevator elevator : elevators) {
            elevator.simulateStep();
        }
    }

    public void printSystemStatus() {
        System.out.println("\n--- [ SYSTEM STATUS ] ---");
        for (Elevator elevator : elevators) {
            System.out.println(elevator);
        }
    }

    public void assignElevator(Request request) {
        Elevator bestElevator = null;
        int minDistance = Integer.MAX_VALUE;

        int pickup = request.pickupFloor();
        int destination = request.destinationFloor();

        if (pickup < 0 || pickup > maxFloor || destination < 0 || destination > maxFloor) {
            throw new InvalidFloorException(
                "Invalid floor number"
            );
        }

        if (pickup == destination){
            System.out.println(">>> DISPATCHER: No need to assign this request: PichUp is the same as destination");
            return;
        }

        for (Elevator elevator : elevators) {
            int currentFloor = elevator.getCurrentFloor();
            ElevatorStatus status = elevator.getStatus();
            
            // Obliczamy fizyczną odległość windy od pasażera
            int distance = Math.abs(currentFloor - pickup);

            boolean isIdle = (status == ElevatorStatus.STANDING_STILL);
            boolean isMovingUpTowardsUs = (status == ElevatorStatus.GOING_UP && currentFloor < pickup);
            boolean isMovingDownTowardsUs = (status == ElevatorStatus.GOING_DOWN && currentFloor > pickup);


            if (isIdle || isMovingUpTowardsUs || isMovingDownTowardsUs) {
                if (distance < minDistance) {
                    minDistance = distance;
                    bestElevator = elevator;
                }
            }
        }

        if (bestElevator == null) {
            bestElevator = elevators.get(0);
            for (Elevator elevator : elevators) {
                if (elevator.getDestinations().size() < bestElevator.getDestinations().size()) {
                    bestElevator = elevator;
                }
            }
        }

        System.out.println(">>> DISPATCHER: Assigned Elevator [" + bestElevator.getId() + "] to request (from " + pickup + " to " + destination + ")");     

        bestElevator.addRequest(request);
    }
}