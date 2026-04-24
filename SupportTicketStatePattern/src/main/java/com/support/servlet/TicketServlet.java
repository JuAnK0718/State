package com.support.servlet;

import com.support.model.TicketDTO;
import com.support.service.TicketService;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * TicketServlet — HTTP entry point for the Support Ticket REST API.
 *
 * <p>Mapped to {@code /api/tickets}. All request bodies and responses use
 * {@code application/json; charset=UTF-8}. No external JSON library is used;
 * request bodies are parsed manually and responses are produced via
 * {@link TicketDTO#toJson()}.</p>
 *
 * <h2>Endpoints</h2>
 * <pre>
 *   GET  /api/tickets
 *       Returns a JSON array of all tickets (newest first).
 *
 *   GET  /api/tickets?id={ticketId}
 *       Returns the JSON of a single ticket, or 404 if not found.
 *
 *   POST /api/tickets
 *       Body: { "title": "...", "description": "...",
 *               "reportedBy": "...", "priority": "LOW|MEDIUM|HIGH|CRITICAL" }
 *       Creates a ticket and returns 201 with the created DTO JSON.
 *       Returns 400 if "title" is missing or blank.
 *
 *   PUT  /api/tickets
 *       Body: { "ticketId": "...", "action": "assign|hold|resume|resolve|close|cancel",
 *               "extraParam": "..." }
 *       Performs the lifecycle action and returns 200 with the updated DTO JSON.
 *       Returns 400 if "ticketId" or "action" is missing.
 *       Returns 404 if the ticket is not found.
 * </pre>
 *
 * <p>This servlet is solely responsible for HTTP concerns (SRP); all business
 * logic is delegated to {@link TicketService}.</p>
 */
@WebServlet("/api/tickets")
public class TicketServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    /** Single shared service instance — owns the in-memory ticket store. */
    private final TicketService ticketService = new TicketService();

    // -------------------------------------------------------------------------
    // GET
    // -------------------------------------------------------------------------

    /**
     * Handles GET requests.
     *
     * <ul>
     *   <li>With {@code ?id=} query parameter — returns a single ticket or 404.</li>
     *   <li>Without query parameter — returns all tickets as a JSON array.</li>
     * </ul>
     *
     * @param req  the HTTP request
     * @param resp the HTTP response
     * @throws IOException if writing the response fails
     */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {

        String ticketId = req.getParameter("id");

        if (ticketId != null && !ticketId.isBlank()) {
            // Single-ticket lookup
            TicketDTO dto = ticketService.getTicket(ticketId.trim());
            if ("Ticket not found.".equals(dto.getLastMessage())) {
                writeError(resp, HttpServletResponse.SC_NOT_FOUND, "Ticket not found.");
            } else {
                writeJson(resp, HttpServletResponse.SC_OK, dto.toJson());
            }
        } else {
            // All tickets — build a JSON array from individual toJson() calls
            List<TicketDTO> tickets = ticketService.getAllTickets();
            StringBuilder sb = new StringBuilder("[");
            for (int i = 0; i < tickets.size(); i++) {
                sb.append(tickets.get(i).toJson());
                if (i < tickets.size() - 1) {
                    sb.append(",");
                }
            }
            sb.append("]");
            writeJson(resp, HttpServletResponse.SC_OK, sb.toString());
        }
    }

    // -------------------------------------------------------------------------
    // POST — create ticket
    // -------------------------------------------------------------------------

    /**
     * Handles POST requests to create a new ticket.
     *
     * <p>Expected JSON body fields:</p>
     * <ul>
     *   <li>{@code title} (required)</li>
     *   <li>{@code description} (optional, defaults to empty string)</li>
     *   <li>{@code reportedBy} (optional, defaults to {@code "Anonymous"})</li>
     *   <li>{@code priority} (optional, defaults to {@code "LOW"})</li>
     * </ul>
     *
     * @param req  the HTTP request
     * @param resp the HTTP response
     * @throws IOException if reading the request or writing the response fails
     */
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {

        Map<String, String> body = parseJsonBody(req);
        if (body == null) {
            writeError(resp, HttpServletResponse.SC_BAD_REQUEST,
                    "Malformed JSON body.");
            return;
        }

        String title       = body.get("title");
        String description = body.getOrDefault("description", "");
        String reportedBy  = body.getOrDefault("reportedBy", "Anonymous");
        String priority    = body.getOrDefault("priority", "LOW");

        if (title == null || title.isBlank()) {
            writeError(resp, HttpServletResponse.SC_BAD_REQUEST,
                    "Field 'title' is required.");
            return;
        }

        TicketDTO created = ticketService.createTicket(
                title.trim(), description.trim(), reportedBy.trim(), priority.trim());

        writeJson(resp, HttpServletResponse.SC_CREATED, created.toJson());
    }

    // -------------------------------------------------------------------------
    // PUT — lifecycle action
    // -------------------------------------------------------------------------

    /**
     * Handles PUT requests to perform a lifecycle action on an existing ticket.
     *
     * <p>Expected JSON body fields:</p>
     * <ul>
     *   <li>{@code ticketId} (required)</li>
     *   <li>{@code action} — one of {@code assign}, {@code hold}, {@code resume},
     *       {@code resolve}, {@code close}, {@code cancel} (required)</li>
     *   <li>{@code extraParam} — agent name / hold reason / resolution text;
     *       send an empty string for actions that do not need it (optional)</li>
     * </ul>
     *
     * @param req  the HTTP request
     * @param resp the HTTP response
     * @throws IOException if reading the request or writing the response fails
     */
    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {

        Map<String, String> body = parseJsonBody(req);
        if (body == null) {
            writeError(resp, HttpServletResponse.SC_BAD_REQUEST,
                    "Malformed JSON body.");
            return;
        }

        String ticketId   = body.get("ticketId");
        String action     = body.get("action");
        String extraParam = body.getOrDefault("extraParam", "");

        if (ticketId == null || ticketId.isBlank()) {
            writeError(resp, HttpServletResponse.SC_BAD_REQUEST,
                    "Field 'ticketId' is required.");
            return;
        }
        if (action == null || action.isBlank()) {
            writeError(resp, HttpServletResponse.SC_BAD_REQUEST,
                    "Field 'action' is required.");
            return;
        }

        TicketDTO result = ticketService.performAction(
                ticketId.trim(), action.trim().toLowerCase(), extraParam.trim());

        if ("Ticket not found.".equals(result.getLastMessage())) {
            writeError(resp, HttpServletResponse.SC_NOT_FOUND, "Ticket not found.");
            return;
        }

        writeJson(resp, HttpServletResponse.SC_OK, result.toJson());
    }

    // -------------------------------------------------------------------------
    // Manual JSON body parser
    // -------------------------------------------------------------------------

    /**
     * Reads the request body and extracts string key-value pairs from a flat
     * JSON object without using any external library.
     *
     * <p>Supports only flat objects whose values are JSON strings or
     * {@code null}. Sufficient for all endpoints in this servlet.</p>
     *
     * <p>Example input: {@code {"title":"Login bug","priority":"HIGH"}}</p>
     *
     * @param req the HTTP request to read from
     * @return a mutable map of field names to string values, or {@code null}
     *         if the body is empty or cannot be parsed as a JSON object
     * @throws IOException if reading the request body fails
     */
    private Map<String, String> parseJsonBody(HttpServletRequest req)
            throws IOException {

        // Read the entire body into a single string
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = req.getReader()) {
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
        }

        String raw = sb.toString().trim();
        if (raw.isEmpty() || !raw.startsWith("{") || !raw.endsWith("}")) {
            return null;
        }

        // Strip the outer braces and parse "key": "value" pairs
        String inner = raw.substring(1, raw.length() - 1).trim();
        Map<String, String> result = new HashMap<>();

        // Iterate through comma-separated entries
        int i = 0;
        while (i < inner.length()) {
            // Skip whitespace and commas between entries
            while (i < inner.length()
                    && (inner.charAt(i) == ',' || Character.isWhitespace(inner.charAt(i)))) {
                i++;
            }
            if (i >= inner.length()) break;

            // Expect opening quote of key
            if (inner.charAt(i) != '"') return null;
            i++; // skip opening quote

            // Read key
            int keyStart = i;
            while (i < inner.length() && inner.charAt(i) != '"') {
                i++;
            }
            String key = inner.substring(keyStart, i);
            i++; // skip closing quote of key

            // Skip whitespace and colon
            while (i < inner.length()
                    && (inner.charAt(i) == ':' || Character.isWhitespace(inner.charAt(i)))) {
                i++;
            }
            if (i >= inner.length()) return null;

            // Read value — either a quoted string or null
            String value;
            if (inner.charAt(i) == '"') {
                i++; // skip opening quote
                StringBuilder valSb = new StringBuilder();
                while (i < inner.length()) {
                    char c = inner.charAt(i);
                    if (c == '\\' && i + 1 < inner.length()) {
                        // Handle escape sequences
                        char next = inner.charAt(i + 1);
                        switch (next) {
                            case '"'  -> valSb.append('"');
                            case '\\' -> valSb.append('\\');
                            case 'n'  -> valSb.append('\n');
                            case 'r'  -> valSb.append('\r');
                            case 't'  -> valSb.append('\t');
                            default   -> { valSb.append('\\'); valSb.append(next); }
                        }
                        i += 2;
                    } else if (c == '"') {
                        i++; // skip closing quote
                        break;
                    } else {
                        valSb.append(c);
                        i++;
                    }
                }
                value = valSb.toString();
            } else if (inner.startsWith("null", i)) {
                value = null;
                i += 4;
            } else {
                // Unexpected token — skip to next comma
                while (i < inner.length() && inner.charAt(i) != ',') i++;
                continue;
            }

            result.put(key, value);
        }

        return result;
    }

    // -------------------------------------------------------------------------
    // Response helpers
    // -------------------------------------------------------------------------

    /**
     * Writes a raw JSON string to the response with the given HTTP status.
     *
     * @param resp      the HTTP response
     * @param status    HTTP status code
     * @param jsonBody  pre-built JSON string to write
     * @throws IOException if writing fails
     */
    private void writeJson(HttpServletResponse resp, int status, String jsonBody)
            throws IOException {
        resp.setStatus(status);
        resp.setContentType("application/json; charset=UTF-8");
        resp.setCharacterEncoding("UTF-8");
        PrintWriter writer = resp.getWriter();
        writer.write(jsonBody);
        writer.flush();
    }

    /**
     * Writes a JSON error object {@code {"error":"<message>"}} with the given
     * HTTP status.
     *
     * @param resp    the HTTP response
     * @param status  HTTP status code
     * @param message error description
     * @throws IOException if writing fails
     */
    private void writeError(HttpServletResponse resp, int status, String message)
            throws IOException {
        String escaped = message.replace("\\", "\\\\").replace("\"", "\\\"");
        writeJson(resp, status, "{\"error\": \"" + escaped + "\"}");
    }
}
