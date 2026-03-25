// File: test/ElevatorTest.java
package tests;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import model.Elevator;
import model.Request;
import utils.ElevatorStatus;

public class ElevatorTest {

    @Nested
    class BasicStateChanges {

        @ParameterizedTest(name = "Elevator at floor {0}, request from {1} to {2} -> Status changes to {3}")
        @CsvSource({
            "0, 5, 10, GOING_UP",    // Elevator below pickup floor
            "10, 2, 0, GOING_DOWN",  // Elevator above pickup floor
            "5, 5, 8, STANDING_STILL",     // Elevator exactly at pickup floor (opening doors)
            "5, 5, 2, STANDING_STILL"    // Elevator exactly at pickup floor (opening doors)
        })
        void shouldChangeStatusCorrectlyWhenAwaken(int currentFloor, int pickup, int destination, ElevatorStatus expectedStatus) {
            Elevator elevator = new Elevator(1);
            elevator.setCurrentFloor(currentFloor);
            
            elevator.addRequest(new Request(pickup, destination));
            
            assertEquals(expectedStatus, elevator.getStatus());
        }

        @Test
        void shouldChangeStatusToStandingStillWhenLastDestinationIsReached() {
            Elevator elevator = new Elevator(0);
            elevator.addRequest(new Request(0, 1)); 

            elevator.simulateStep(); // open doors at pickup floor
            elevator.simulateStep(); // go to floor 1
            elevator.simulateStep(); // open doors and let passenger out
            elevator.simulateStep(); // close doors, no destinations -> STANDING_STILL

            assertEquals(ElevatorStatus.STANDING_STILL, elevator.getStatus());
        }
    }

    @Nested
    class MovementAndRoutingSimulations {

        @Test
        void shouldDeliverMultiplePassengersWhenMovingUpward() {
            Elevator elevator = new Elevator(0);
            elevator.addRequest(new Request(1, 3));
            elevator.addRequest(new Request(2, 4));

            assertEquals(0, elevator.getCurrentFloor());
            assertEquals(ElevatorStatus.GOING_UP, elevator.getStatus());

            elevator.simulateStep(); // go to floor 1
            assertEquals(1, elevator.getCurrentFloor());
            
            elevator.simulateStep(); // open doors
            elevator.simulateStep(); // go to floor 2
            assertEquals(2, elevator.getCurrentFloor());
            
            elevator.simulateStep(); // open doors
            elevator.simulateStep(); // go to floor 3
            assertEquals(3, elevator.getCurrentFloor());
            
            elevator.simulateStep(); // open doors (first passenger leaves)
            elevator.simulateStep(); // go to floor 4
            assertEquals(4, elevator.getCurrentFloor());
            
            elevator.simulateStep(); // open doors (second passenger leaves) and stop
            assertEquals(ElevatorStatus.STANDING_STILL, elevator.getStatus());
        }

        @Test
        void shouldDeliverMultiplePassengersWhenMovingDownward() {
            Elevator elevator = new Elevator(0);
            elevator.setCurrentFloor(6);

            elevator.addRequest(new Request(5, 0));
            elevator.addRequest(new Request(3, 0));
            
            assertEquals(6, elevator.getCurrentFloor());
            assertEquals(ElevatorStatus.GOING_DOWN, elevator.getStatus());

            elevator.simulateStep(); // go to floor 5
            elevator.simulateStep(); // open doors for passenger 1
            elevator.simulateStep(); // go to floor 4
            elevator.simulateStep(); // go to floor 3
            elevator.simulateStep(); // open doors for passenger 2
            elevator.simulateStep(); // go to floor 2
            elevator.simulateStep(); // go to floor 1
            elevator.simulateStep(); // go to floor 0
            elevator.simulateStep(); // let both out, stop

            assertEquals(0, elevator.getCurrentFloor());
            assertEquals(ElevatorStatus.STANDING_STILL, elevator.getStatus());
        }

        @Test
        void shouldServePassengersInBothDirectionsWhenGivenMixedRequests() {
            Elevator elevator = new Elevator(0);
            elevator.addRequest(new Request(1, 3));
            elevator.addRequest(new Request(2, 0)); // This passenger is unlucky, will go up first
            
            assertEquals(0, elevator.getCurrentFloor());
            assertEquals(ElevatorStatus.GOING_UP, elevator.getStatus());

            elevator.simulateStep(); // to floor 1
            elevator.simulateStep(); // doors
            elevator.simulateStep(); // to floor 2
            elevator.simulateStep(); // doors (passenger going down enters)
            elevator.simulateStep(); // to floor 3
            elevator.simulateStep(); // doors (passenger going up leaves)

            // Change direction
            assertEquals(3, elevator.getCurrentFloor());
            assertEquals(ElevatorStatus.GOING_DOWN, elevator.getStatus());

            elevator.simulateStep(); // to floor 2
            elevator.simulateStep(); // to floor 1
            elevator.simulateStep(); // to floor 0
            elevator.simulateStep(); // doors and finish

            assertEquals(0, elevator.getCurrentFloor());
            assertEquals(ElevatorStatus.STANDING_STILL, elevator.getStatus());
        }

        @Test 
        void shouldFinishCurrentDirectionBeforeReversingWhenOppositeRequestAdded() {
            Elevator elevator = new Elevator(0);
            elevator.addRequest(new Request(0, 4));

            elevator.simulateStep(); // doors
            elevator.simulateStep(); // to floor 1
            elevator.simulateStep(); // to floor 2

            // Inject new request WHILE moving!
            elevator.addRequest(new Request(3, 1));

            elevator.simulateStep(); // to floor 3
            elevator.simulateStep(); // open doors (picks up new passenger)
            
            // Even though the new passenger wants to go down (to 1), the elevator CONTINUES up to 4
            elevator.simulateStep(); // to floor 4
            assertEquals(4, elevator.getCurrentFloor());

            elevator.simulateStep();
            
            assertEquals(ElevatorStatus.GOING_DOWN, elevator.getStatus()); 

            elevator.simulateStep(); // to floor 3
            elevator.simulateStep(); // to floor 2
            elevator.simulateStep(); // to floor 1
            elevator.simulateStep(); // stops at 1

            assertEquals(1, elevator.getCurrentFloor());
            assertEquals(ElevatorStatus.STANDING_STILL, elevator.getStatus());
        }
    }

    @Nested
    class EdgeCases {

        @Test
        void shouldStopAtPickupFloorWhenPickupEqualsDestination() {
            Elevator elevator = new Elevator(0);
            elevator.setCurrentFloor(2);
            
            elevator.addRequest(new Request(3, 3));

            assertEquals(2, elevator.getCurrentFloor());
            assertEquals(ElevatorStatus.GOING_UP, elevator.getStatus());

            elevator.simulateStep();
            assertEquals(3, elevator.getCurrentFloor());
            
            elevator.simulateStep();
            assertEquals(3, elevator.getCurrentFloor());
            
            elevator.simulateStep();
            assertEquals(3, elevator.getCurrentFloor());
            assertEquals(ElevatorStatus.STANDING_STILL, elevator.getStatus());
        }
    }
}