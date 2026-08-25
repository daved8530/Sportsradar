package com.sportradar.scoreboard;

/**
 * Thrown when an operation targets a match that does not exist in the scoreboard.
 *
 * <p>This is an unchecked exception; callers are not required to declare or catch it,
 * but should guard against it when passing externally sourced {@link Match} references.
 */
public class MatchNotFoundException extends RuntimeException {

    /**
     * Constructs a new exception with the given detail message.
     *
     * @param message description of which match was not found
     */
    public MatchNotFoundException(String message) {
        super(message);
    }
}
