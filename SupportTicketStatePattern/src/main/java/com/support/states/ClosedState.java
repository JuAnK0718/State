package com.support.states;

import com.support.context.Ticket;
import com.support.state.TicketState;

/**
 * ClosedState — represents a ticket that has been permanently closed.
 *
 * <p>No further transitions are permitted from this state. Every operation
 * prints an error message indicating that the ticket is closed.</p>
 */
public class ClosedState implements TicketState {

    private static final String ERROR_MSG =
            "Error: This ticket is closed. No further actions are allowed.";

    /**
     * Not allowed — ticket is closed.
     *
     * @param ticket    the ticket being acted upon
     * @param agentName ignored
     */
    @Override
    public void assign(Ticket ticket, String agentName) {
        System.out.println(ERROR_MSG);
    }

    /**
     * Not allowed — ticket is closed.
     *
     * @param ticket the ticket being acted upon
     * @param reason ignored
     */
    @Override
    public void hold(Ticket ticket, String reason) {
        System.out.println(ERROR_MSG);
    }

    /**
     * Not allowed — ticket is closed.
     *
     * @param ticket the ticket being acted upon
     */
    @Override
    public void resume(Ticket ticket) {
        System.out.println(ERROR_MSG);
    }

    /**
     * Not allowed — ticket is closed.
     *
     * @param ticket     the ticket being acted upon
     * @param resolution ignored
     */
    @Override
    public void resolve(Ticket ticket, String resolution) {
        System.out.println(ERROR_MSG);
    }

    /**
     * Not allowed — ticket is closed.
     *
     * @param ticket the ticket being acted upon
     */
    @Override
    public void close(Ticket ticket) {
        System.out.println(ERROR_MSG);
    }

    /**
     * Not allowed — ticket is closed.
     *
     * @param ticket the ticket being acted upon
     */
    @Override
    public void cancel(Ticket ticket) {
        System.out.println(ERROR_MSG);
    }

    /**
     * {@inheritDoc}
     *
     * @return {@code "CLOSED"}
     */
    @Override
    public String getStateName() {
        return "CLOSED";
    }
}
