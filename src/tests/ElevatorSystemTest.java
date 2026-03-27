package tests;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import model.Elevator;
import model.Request;
import utils.ElevatorStatus;
import system.ElevatorSystem;
import exceptions.InvalidFloorException;

public class ElevatorSystemTest {

    @Nested
    class InitializationTests {
        
        @Test
        void shouldInitializeSpecifiedNumberOfElevators() {
            ElevatorSystem system = new ElevatorSystem(3, 20);
            
            Elevator el1 = system.getElevators().get(0);
            Elevator el2 = system.getElevators().get(1);
            Elevator el3 = system.getElevators().get(2);

            assertEquals(3, system.getElevators().size(), "System should contain exactly 3 elevators");

            assertEquals(ElevatorStatus.STANDING_STILL, el1.getStatus());
            assertEquals(ElevatorStatus.STANDING_STILL, el2.getStatus());
            assertEquals(ElevatorStatus.STANDING_STILL, el3.getStatus());
        }
    }

    @Nested
    class RoutingAndDispatchingTests {

        @Test
        void shouldAssignRequestToClosestElevator() {
            ElevatorSystem system = new ElevatorSystem(2, 20);
            Elevator el1 = system.getElevators().get(0);
            Elevator el2 = system.getElevators().get(1);

            el2.setCurrentFloor(10);

            system.assignElevator(new Request(6, 0));
            system.simulateStep();

            assertEquals(ElevatorStatus.STANDING_STILL, el1.getStatus());
            assertEquals(ElevatorStatus.GOING_DOWN, el2.getStatus());
        }

        @Test
        void shouldNotAssignRequestToElevatorMovingAwayFromPickup() {
            ElevatorSystem system = new ElevatorSystem(2, 20);
            Elevator el1 = system.getElevators().get(0);
            Elevator el2 = system.getElevators().get(1);

            el2.setCurrentFloor(5);
            system.assignElevator(new Request(5, 15));
            system.simulateStep();

            system.assignElevator(new Request(4, 10));
            system.simulateStep();

            assertEquals(ElevatorStatus.GOING_UP, el1.getStatus(), "Idle elevator should be chosen over one moving away");
        }

        @Test
        void shouldAssignToOptimalElevatorWhenBothAreMovingAway() {
            ElevatorSystem system = new ElevatorSystem(2, 20);
            Elevator el1 = system.getElevators().get(0);
            Elevator el2 = system.getElevators().get(1);

            el1.setCurrentFloor(7);
            el2.setCurrentFloor(3);

            system.assignElevator(new Request(7, 10));
            system.assignElevator(new Request(3, 0));
            system.simulateStep();

            assertEquals(ElevatorStatus.GOING_UP, el1.getStatus());
            assertEquals(ElevatorStatus.GOING_DOWN, el2.getStatus());

            system.assignElevator(new Request(5, 1));

            boolean el1GotTask = el1.getDestinations().contains(5);
            boolean el2GotTask = el2.getDestinations().contains(5);

            assertTrue(el1GotTask || el2GotTask, "One elevator must be assigned to the request");
            assertFalse(el1GotTask && el2GotTask, "Task cannot be duplicated");
        }

        @Test
        void shouldPreventScenicRouteByCheckingPassengerDirection() {
            ElevatorSystem system = new ElevatorSystem(2, 20);
            Elevator el1 = system.getElevators().get(0);
            Elevator el2 = system.getElevators().get(1);

            el1.setCurrentFloor(0);
            el2.setCurrentFloor(10);

            // el1 starts moving UP from 0 to 10
            system.assignElevator(new Request(0, 10));
            system.simulateStep(); // el1 is now at 1, going UP

            // Passenger at floor 5 wants to go DOWN to 0
            // el1 is below the passenger and moving towards them, BUT passenger wants to go opposite way.
            system.assignElevator(new Request(5, 0));
            
            assertFalse(el1.getDestinations().contains(5), "el1 should ignore this request because passenger wants to go DOWN");
            assertTrue(el2.getDestinations().contains(5), "Idle el2 should be chosen over el1 to prevent a scenic route");
        }

        @Test
        void shouldMergeRequestsWhenSamePickUpPointIsCalled() {
            ElevatorSystem system = new ElevatorSystem(2, 20);
            Elevator el1 = system.getElevators().get(0);
            Elevator el2 = system.getElevators().get(1);

            // Thundering Herd
            system.assignElevator(new Request(5, 8));
            system.assignElevator(new Request(5, 10));

            boolean el1GotTask = el1.getDestinations().contains(5);
            boolean el2GotTask = el2.getDestinations().contains(5);

            assertTrue(el1GotTask || el2GotTask);
            assertFalse(el1GotTask && el2GotTask, "System should merge requests to avoid dispatching multiple elevators");
        }
    }

    @Nested
    class InputValidationTests {

        @ParameterizedTest(name = "Should throw InvalidFloorException for request from floor {0} to {1}")
        @CsvSource({
            "21, 5",
            "5, 25",
            "5, -1",
            "-5, 10",
            "99, -99"
        })
        void shouldThrowExceptionForOutOfBoundsRequests(int pickup, int destination) {
            ElevatorSystem system = new ElevatorSystem(1, 20);

            assertThrows(InvalidFloorException.class, () -> {
                system.assignElevator(new Request(pickup, destination));
            });
        }

        @Test
        void shouldNotThrowExceptionForValidBoundaries() {
            ElevatorSystem system = new ElevatorSystem(1, 20);

            assertDoesNotThrow(() -> {
                system.assignElevator(new Request(0, 20));
            });
        }
    }
}