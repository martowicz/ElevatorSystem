package model;

import utils.ElevatorStatus;
import java.util.TreeSet;
import java.util.ArrayList;
import java.util.List;

public class Elevator {
    
    private final int id;
    private int currentFloor;
    private ElevatorStatus status;
    private TreeSet<Integer> destinations;
    
    private List<Request> waitingRequests;

    public Elevator(int id) {
        this.id = id;
        this.currentFloor = 0;
        this.status = ElevatorStatus.STANDING_STILL;
        this.destinations = new TreeSet<>();
        this.waitingRequests = new ArrayList<>();
    }

    public int getId() { return id; }
    public int getCurrentFloor() { return currentFloor; }
    public void setCurrentFloor(int floor) {currentFloor = floor;}
    public ElevatorStatus getStatus() { return status; }
    public void setStatus(ElevatorStatus status) {this.status = status;}
    public TreeSet<Integer> getDestinations() { return destinations; }

    public void addRequest(Request request) {
        this.waitingRequests.add(request);
        
        int pickup = request.pickupFloor();
        this.destinations.add(pickup);
        
        //Elevator wake up
        if (this.status == ElevatorStatus.STANDING_STILL) {
            if (pickup > this.currentFloor) {
                this.status = ElevatorStatus.GOING_UP;
            } else if (pickup < this.currentFloor) {
                this.status = ElevatorStatus.GOING_DOWN;
            }
        }
    }

    public void simulateStep() {
        if (destinations.isEmpty()) {
            this.status = ElevatorStatus.STANDING_STILL;
            return;
        }

        if (destinations.contains(currentFloor)) {
            System.out.println("--> Elevator [" + id + "] opens door on floor: " + currentFloor);
            destinations.remove(currentFloor); 

            List<Request> boarded = new ArrayList<>();
            for (Request req : waitingRequests) {
                if (req.pickupFloor() == currentFloor) {
                    if (req.pickupFloor() != req.destinationFloor()) destinations.add(req.destinationFloor()); 
                    boarded.add(req);
                }
            }
            waitingRequests.removeAll(boarded);
            
            if (destinations.isEmpty()) this.status = ElevatorStatus.STANDING_STILL;
            
            else if (this.status == ElevatorStatus.STANDING_STILL) {
                Integer higher = destinations.higher(currentFloor);
                Integer lower = destinations.lower(currentFloor);
                
                if (higher != null && lower != null) {
                    this.status = (higher - currentFloor <= currentFloor - lower) ? 
                                  ElevatorStatus.GOING_UP : ElevatorStatus.GOING_DOWN;
                } else if (higher != null) {
                    this.status = ElevatorStatus.GOING_UP;
                } else {
                    this.status = ElevatorStatus.GOING_DOWN;
                }
            } 
            else if (this.status == ElevatorStatus.GOING_UP && destinations.higher(currentFloor) == null) {
                this.status = ElevatorStatus.GOING_DOWN;
            } 
            else if (this.status == ElevatorStatus.GOING_DOWN && destinations.lower(currentFloor) == null) {
                this.status = ElevatorStatus.GOING_UP;
            }
            return; 
        }

        //Nothing to do on this floor, going up
        if (status == ElevatorStatus.GOING_UP) {
            currentFloor++;
        } 
        
        //Nothing to do on this floor, going down
        else if (status == ElevatorStatus.GOING_DOWN) {
            currentFloor--;
        }
    }

    public boolean isSuitableFor(Request request) {
        if (status == ElevatorStatus.STANDING_STILL) {
            return true;
        }

        int pickup = request.pickupFloor();
        int destination = request.destinationFloor();
        boolean passengerGoingUp = destination > pickup;

        boolean isMovingUpTowardsUs = (status == ElevatorStatus.GOING_UP) && 
                                      (currentFloor < pickup) && 
                                      (passengerGoingUp);

        boolean isMovingDownTowardsUs = (status == ElevatorStatus.GOING_DOWN) && 
                                        (currentFloor > pickup) && 
                                        (!passengerGoingUp);

        return isMovingUpTowardsUs || isMovingDownTowardsUs;
    }

    @Override
    public String toString() {
        return String.format("Elevator [%d] | Floor: %2d | Status: %-14s | Next Stops: %s", 
                             id, currentFloor, status, destinations);
    }
}