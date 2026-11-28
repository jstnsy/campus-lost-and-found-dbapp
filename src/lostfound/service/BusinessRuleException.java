package lostfound.service;

// Thrown when an action breaks a rule of the lost-and-found process.
// The message is written for the person using the screen.
public class BusinessRuleException extends Exception {
    public BusinessRuleException(String message) {
        super(message);
    }
}