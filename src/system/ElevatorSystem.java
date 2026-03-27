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

    private void validateRequest(Request request) {
        int pickup = request.pickupFloor();
        int destination = request.destinationFloor();

        if (pickup < 0 || pickup > maxFloor || destination < 0 || destination > maxFloor) {
            throw new InvalidFloorException("Invalid floor number. Must be between 0 and " + maxFloor);
        }
    }

    public void assignElevator(Request request) {

        validateRequest(request);

        if (request.pickupFloor() == request.destinationFloor()) {
            System.out.println(">>> DISPATCHER: No need to assign this request: PickUp is the same as destination");
            return;
        }

        Elevator bestElevator = findOptimalElevator(request);

        if (bestElevator==null){
            bestElevator = findLeastBusyElevator();
        }

        System.out.println(">>> DISPATCHER: Assigned Elevator [" + bestElevator.getId() + 
                           "] to request (from " + request.pickupFloor() + " to " + request.destinationFloor() + ")");     
        
        bestElevator.addRequest(request);
        
    }

    private Elevator findOptimalElevator(Request request){
        Elevator best = null;
        int minDist = Integer.MAX_VALUE;

        for (Elevator elevator : elevators) {
            if (elevator.isSuitableFor(request)) {
                int distance = Math.abs(elevator.getCurrentFloor() - request.pickupFloor());
                if (distance < minDist) {
                    minDist = distance;
                    best = elevator;
                }
            }
        }
        return best;
    }
    
    private Elevator findLeastBusyElevator() {
        Elevator leastBusy = elevators.get(0);
        for (Elevator elevator : elevators) {
            if (elevator.getDestinations().size() < leastBusy.getDestinations().size()) {
                leastBusy = elevator;
            }
        }
        return leastBusy;
    }
}