package com.support.service;

import com.support.context.Ticket;
import com.support.model.Priority;
import com.support.model.TicketDTO;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * TicketService — application-layer service responsible for managing the
 * full lifecycle of {@link Ticket} objects.
 *
 * <p>Responsibilities (SRP):</p>
 * <ul>
 *   <li>Ticket creation with auto-generated, zero-padded IDs.</li>
 *   <li>Dispatching state-transition actions and capturing their console output.</li>
 *   <li>Querying the in-memory store.</li>
 *   <li>Mapping domain objects to {@link TicketDTO}s.</li>
 * </ul>
 *
 * <p>Has no knowledge of HTTP or presentation concerns.</p>
 */
public class TicketService {

    /** Date/time format used when serializing timestamps inside DTOs. */
    private static final DateTimeFormatter DATE_FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /** Monotonically increasing counter used to generate ticket IDs. */
    private final AtomicInteger idCounter = new AtomicInteger(0);

    /**
     * In-memory ticket store.
     * {@link LinkedHashMap} preserves insertion order, which is used when
     * returning tickets ordered by creation time.
     */
    private final Map<String, Ticket> ticketStore = new LinkedHashMap<>();

    // -------------------------------------------------------------------------
    // Public API
    // -------------------------------------------------------------------------

    /**
     * Creates a new ticket, persists it, and returns its DTO.
     *
     * <p>The ticket ID is generated as {@code "TKT-"} followed by a 6-digit
     * zero-padded counter (e.g. {@code TKT-000001}).
     * If {@code priority} does not match any {@link Priority} constant
     * (case-insensitive), it defaults to {@link Priority#LOW}.</p>
     *
     * @param title       short description of the issue
     * @param description detailed description of the issue
     * @param reportedBy  name of the user who reported the issue
     * @param priority    priority string (e.g. {@code "HIGH"}); defaults to LOW if invalid
     * @return DTO of the newly created ticket with {@code lastMessage} set to
     *         {@code "Ticket created successfully."}
     */
    public TicketDTO createTicket(String title, String description,
                                  String reportedBy, String priority) {
        // Generate zero-padded ID
        String ticketId = String.format("TKT-%06d", idCounter.incrementAndGet());

        // Parse priority, defaulting to LOW on any invalid input
        Priority parsedPriority;
        try {
            parsedPriority = Priority.valueOf(priority.toUpperCase());
        } catch (IllegalArgumentException | NullPointerException e) {
            parsedPriority = Priority.LOW;
        }

        Ticket ticket = new Ticket(ticketId, title, description, reportedBy, parsedPriority);
        ticketStore.put(ticketId, ticket);

        return toDTO(ticket, "Ticket created successfully.");
    }

    /**
     * Dispatches a lifecycle action on the specified ticket and returns the
     * updated DTO.
     *
     * <p>The console output produced by the state class (via
     * {@code System.out.println}) is captured by temporarily redirecting
     * {@code System.out} to a {@link ByteArrayOutputStream}. The captured
     * text (trimmed) becomes the {@code lastMessage} of the returned DTO.</p>
     *
     * <p>Supported actions (case-insensitive):</p>
     * <ul>
     *   <li>{@code "assign"}  — calls {@link Ticket#assign(String)} with {@code extraParam}</li>
     *   <li>{@code "hold"}    — calls {@link Ticket#hold(String)} with {@code extraParam}</li>
     *   <li>{@code "resume"}  — calls {@link Ticket#resume()}</li>
     *   <li>{@code "resolve"} — calls {@link Ticket#resolve(String)} with {@code extraParam}</li>
     *   <li>{@code "close"}   — calls {@link Ticket#close()}</li>
     *   <li>{@code "cancel"}  — calls {@link Ticket#cancel()}</li>
     * </ul>
     *
     * @param ticketId   identifier of the ticket to act upon
     * @param action     action name (case-insensitive)
     * @param extraParam optional parameter used by assign / hold / resolve
     * @return updated DTO with {@code lastMessage} set to the captured console
     *         output, or a not-found DTO if the ticket does not exist
     */
    public TicketDTO performAction(String ticketId, String action, String extraParam) {
        Ticket ticket = ticketStore.get(ticketId);
        if (ticket == null) {
            return notFoundDTO(ticketId);
        }

        String captured = captureOutput(() -> dispatchAction(ticket, action, extraParam));

        // If nothing was printed (e.g. unknown action handled inline), fall back
        // to the inline message already set; otherwise use the captured output.
        String lastMessage = captured.isEmpty()
                ? "Unknown action: " + action
                : captured;

        return toDTO(ticket, lastMessage);
    }

    /**
     * Returns the DTO for a single ticket.
     *
     * @param ticketId identifier of the ticket to retrieve
     * @return DTO of the ticket, or a not-found DTO if it does not exist
     */
    public TicketDTO getTicket(String ticketId) {
        Ticket ticket = ticketStore.get(ticketId);
        if (ticket == null) {
            return notFoundDTO(ticketId);
        }
        return toDTO(ticket, null);
    }

    /**
     * Returns all tickets as DTOs, ordered by creation time (newest first).
     *
     * @return list of all ticket DTOs, most recently created first
     */
    public List<TicketDTO> getAllTickets() {
        // ticketStore preserves insertion order (oldest first); reverse for newest first
        List<Ticket> tickets = new ArrayList<>(ticketStore.values());
        List<TicketDTO> result = new ArrayList<>();
        for (int i = tickets.size() - 1; i >= 0; i--) {
            result.add(toDTO(tickets.get(i), null));
        }
        return result;
    }

    // -------------------------------------------------------------------------
    // Private helpers
    // -------------------------------------------------------------------------

    /**
     * Dispatches the given action string to the appropriate {@link Ticket} method.
     * For unknown actions, prints a message to {@code System.out} so it is
     * captured by the caller.
     *
     * @param ticket     target ticket
     * @param action     action name (case-insensitive)
     * @param extraParam optional parameter for parameterised actions
     */
    private void dispatchAction(Ticket ticket, String action, String extraParam) {
        switch (action.toLowerCase()) {
            case "assign"  -> ticket.assign(extraParam);
            case "hold"    -> ticket.hold(extraParam);
            case "resume"  -> ticket.resume();
            case "resolve" -> ticket.resolve(extraParam);
            case "close"   -> ticket.close();
            case "cancel"  -> ticket.cancel();
            default        -> System.out.println("Unknown action: " + action);
        }
    }

    /**
     * Redirects {@code System.out} to a buffer, runs {@code action}, restores
     * {@code System.out}, and returns the trimmed captured output.
     *
     * @param action the code whose console output should be captured
     * @return trimmed string of everything printed to {@code System.out}
     */
    private String captureOutput(Runnable action) {
        PrintStream originalOut = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try {
            System.setOut(new PrintStream(buffer));
            action.run();
        } finally {
            // Always restore System.out, even if an exception is thrown
            System.setOut(originalOut);
        }
        return buffer.toString().trim();
    }

    /**
     * Builds a minimal DTO carrying only a "not found" message.
     *
     * @param ticketId the ID that was not found
     * @return DTO with {@code lastMessage} set to {@code "Ticket not found."}
     */
    private TicketDTO notFoundDTO(String ticketId) {
        TicketDTO dto = new TicketDTO();
        dto.setTicketId(ticketId);
        dto.setLastMessage("Ticket not found.");
        return dto;
    }

    /**
     * Maps all fields of a {@link Ticket} domain object to a {@link TicketDTO}.
     *
     * @param ticket      source ticket
     * @param lastMessage message to attach (may be {@code null})
     * @return fully populated DTO
     */
    private TicketDTO toDTO(Ticket ticket, String lastMessage) {
        return new TicketDTO(
                ticket.getTicketId(),
                ticket.getTitle(),
                ticket.getDescription(),
                ticket.getReportedBy(),
                ticket.getAgentName(),
                ticket.getHoldReason(),
                ticket.getResolution(),
                ticket.getPriority().getLabel(),
                ticket.getStateName(),
                ticket.getCreatedAt().format(DATE_FMT),
                ticket.getUpdatedAt().format(DATE_FMT),
                lastMessage
        );
    }
}
