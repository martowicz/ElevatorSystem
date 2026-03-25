package exceptions;

public class InvalidFloorException extends IllegalArgumentException {
    public InvalidFloorException(String message){
        super(message);
    }
}

