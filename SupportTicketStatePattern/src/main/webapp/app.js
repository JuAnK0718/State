'use strict';

// ── API base URL ─────────────────────────────────────────────────────────────
const API_URL = 'api/tickets';

// ── DOM references ───────────────────────────────────────────────────────────
const createForm       = document.getElementById('form-create');
const inputTitle       = document.getElementById('input-title');
const inputDescription = document.getElementById('input-description');
const inputReportedBy  = document.getElementById('input-reported-by');
const selectPriority   = document.getElementById('select-priority');
const ticketList       = document.getElementById('ticket-list');
const btnRefresh       = document.getElementById('btn-refresh');
const notificationBar  = document.getElementById('notification-bar');
const notificationText = document.getElementById('notification-text');

// ── Priority display labels (Spanish) ────────────────────────────────────────
const PRIORITY_LABELS = {
    Low:      'Baja',
    Medium:   'Media',
    High:     'Alta',
    Critical: 'Crítica'
};

// ── State display labels (Spanish) ───────────────────────────────────────────
const STATE_LABELS = {
    OPEN:        'Abierto',
    IN_PROGRESS: 'En Progreso',
    ON_HOLD:     'En Espera',
    RESOLVED:    'Resuelto',
    CLOSED:      'Cerrado'
};

// ============================================================================
// Notification bar
// ============================================================================

/**
 * Shows a message in the notification bar at the bottom of the page.
 *
 * @param {string}  message  - Text to display
 * @param {boolean} isError  - When true, applies the error style
 */
function showNotification(message, isError = false) {
    notificationText.textContent = message;
    notificationBar.classList.remove('hidden', 'error');
    if (isError) {
        notificationBar.classList.add('error');
    }
}

// ============================================================================
// API helpers
// ============================================================================

/**
 * Sends a JSON request to the API and returns the parsed response body.
 * On network failure, shows a connection error in the notification bar
 * and re-throws so callers can stop execution.
 *
 * @param {string} url     - Request URL
 * @param {string} method  - HTTP method (GET, POST, PUT)
 * @param {object} [body]  - Optional request payload (will be JSON-encoded)
 * @returns {Promise<object|Array>} Parsed JSON response
 */
async function apiRequest(url, method = 'GET', body = null) {
    const options = {
        method,
        headers: { 'Content-Type': 'application/json' }
    };
    if (body !== null) {
        options.body = JSON.stringify(body);
    }

    let response;
    try {
        response = await fetch(url, options);
    } catch (networkError) {
        showNotification('Error de conexión con el servidor.', true);
        throw networkError;
    }

    const data = await response.json();
    return data;
}

// ============================================================================
// Ticket list rendering
// ============================================================================

/**
 * Fetches all tickets from the API and renders them in the ticket list section.
 */
async function loadTickets() {
    try {
        const tickets = await apiRequest(API_URL);
        renderTicketList(Array.isArray(tickets) ? tickets : []);
    } catch (err) {
        // Network error already shown by apiRequest
    }
}

/**
 * Renders an array of ticket DTOs as cards inside the ticket list container.
 *
 * @param {Array<object>} tickets - Array of ticket DTO objects
 */
function renderTicketList(tickets) {
    if (tickets.length === 0) {
        ticketList.innerHTML =
            '<p class="empty-msg">No hay tickets registrados.</p>';
        return;
    }

    ticketList.innerHTML = tickets.map(buildTicketCard).join('');

    // Attach action button listeners after the DOM is updated
    ticketList.querySelectorAll('[data-action]').forEach(btn => {
        btn.addEventListener('click', handleActionClick);
    });
}

/**
 * Builds the HTML string for a single ticket card.
 *
 * @param {object} ticket - Ticket DTO
 * @returns {string} HTML string for the card
 */
function buildTicketCard(ticket) {
    const priorityKey   = ticket.priority || '';
    const stateKey      = ticket.stateName || '';
    const priorityLabel = PRIORITY_LABELS[priorityKey] || priorityKey;
    const stateLabel    = STATE_LABELS[stateKey] || stateKey;
    const agentDisplay  = ticket.agentName || 'Sin asignar';

    // Conditional extra fields
    const holdReasonHtml = stateKey === 'ON_HOLD' && ticket.holdReason
        ? `<p class="ticket-field"><span>Motivo de espera:</span> ${escapeHtml(ticket.holdReason)}</p>`
        : '';

    const resolutionHtml = (stateKey === 'RESOLVED' || stateKey === 'CLOSED') && ticket.resolution
        ? `<p class="ticket-field"><span>Resolución:</span> ${escapeHtml(ticket.resolution)}</p>`
        : '';

    return `
        <div class="ticket-card">
            <div class="ticket-card-header">
                <span class="ticket-id">${escapeHtml(ticket.ticketId)}</span>
                <span class="badge badge-state-${stateKey}">${stateLabel}</span>
            </div>

            <p class="ticket-title">${escapeHtml(ticket.title)}</p>

            <p class="ticket-field">${escapeHtml(ticket.description)}</p>

            <p class="ticket-field">
                <span>Reportado por:</span> ${escapeHtml(ticket.reportedBy)}
            </p>
            <p class="ticket-field">
                <span>Agente Asignado:</span> ${escapeHtml(agentDisplay)}
            </p>
            <p class="ticket-field">
                <span>Prioridad:</span>
                <span class="badge badge-priority-${priorityKey}">${priorityLabel}</span>
            </p>
            <p class="ticket-field">
                <span>Última actualización:</span> ${escapeHtml(ticket.updatedAt || '')}
            </p>

            ${holdReasonHtml}
            ${resolutionHtml}

            ${buildActionButtons(ticket)}
        </div>
    `;
}

/**
 * Builds the action buttons HTML for a ticket based on its current state.
 *
 * @param {object} ticket - Ticket DTO
 * @returns {string} HTML string for the actions section
 */
function buildActionButtons(ticket) {
    const id    = ticket.ticketId;
    const state = ticket.stateName;

    if (state === 'CLOSED') {
        return '<p class="ticket-closed-label">Ticket cerrado</p>';
    }

    let buttons = '';

    if (state === 'OPEN') {
        buttons += actionButton(id, 'assign', 'Asignar Agente',  'btn-assign');
        buttons += actionButton(id, 'cancel', 'Cancelar Ticket', 'btn-cancel');
    }

    if (state === 'IN_PROGRESS') {
        buttons += actionButton(id, 'hold',    'Poner en Espera',  'btn-hold');
        buttons += actionButton(id, 'resolve', 'Resolver Ticket',  'btn-resolve');
        buttons += actionButton(id, 'cancel',  'Cancelar Ticket',  'btn-cancel');
    }

    if (state === 'ON_HOLD') {
        buttons += actionButton(id, 'resume', 'Reanudar Ticket', 'btn-resume');
        buttons += actionButton(id, 'cancel', 'Cancelar Ticket', 'btn-cancel');
    }

    if (state === 'RESOLVED') {
        buttons += actionButton(id, 'close', 'Cerrar Ticket', 'btn-close');
    }

    return `<div class="ticket-actions">${buttons}</div>`;
}

/**
 * Returns the HTML for a single action button.
 *
 * @param {string} ticketId  - Ticket identifier stored in data attribute
 * @param {string} action    - Action name stored in data attribute
 * @param {string} label     - Button visible text (Spanish)
 * @param {string} cssClass  - Additional CSS class for styling
 * @returns {string} HTML button string
 */
function actionButton(ticketId, action, label, cssClass) {
    return `<button class="btn ${cssClass}"
                    data-ticket-id="${escapeHtml(ticketId)}"
                    data-action="${action}"
                    type="button">
                ${label}
            </button>`;
}

// ============================================================================
// Action handling
// ============================================================================

/**
 * Handles a click on any action button inside a ticket card.
 * Prompts the user for extra input when required, then calls the API.
 *
 * @param {MouseEvent} event - The click event
 */
async function handleActionClick(event) {
    const btn      = event.currentTarget;
    const ticketId = btn.dataset.ticketId;
    const action   = btn.dataset.action;

    let extraParam = '';

    // Actions that require user input via prompt
    if (action === 'assign') {
        const input = window.prompt('Ingrese el nombre del agente:');
        if (input === null) return; // user cancelled
        extraParam = input.trim();
    } else if (action === 'hold') {
        const input = window.prompt('Ingrese el motivo de la espera:');
        if (input === null) return;
        extraParam = input.trim();
    } else if (action === 'resolve') {
        const input = window.prompt('Ingrese la descripción de la resolución:');
        if (input === null) return;
        extraParam = input.trim();
    }

    await performTicketAction(ticketId, action, extraParam);
}

/**
 * Sends a PUT request to perform a lifecycle action on a ticket,
 * then refreshes the ticket list and updates the notification bar.
 *
 * @param {string} ticketId   - Target ticket identifier
 * @param {string} action     - Action name (assign | hold | resume | resolve | close | cancel)
 * @param {string} extraParam - Additional parameter (agent name, reason, resolution, or empty)
 */
async function performTicketAction(ticketId, action, extraParam) {
    try {
        const result = await apiRequest(API_URL, 'PUT', {
            ticketId,
            action,
            extraParam
        });
        showNotification(result.lastMessage || 'Acción realizada.');
        await loadTickets();
    } catch (err) {
        // Network error already shown by apiRequest
    }
}

// ============================================================================
// Create ticket
// ============================================================================

/**
 * Handles the create-ticket form submission.
 * Validates required fields, sends a POST request, and refreshes the list.
 *
 * @param {SubmitEvent} event - The form submit event
 */
async function handleCreateTicket(event) {
    event.preventDefault();

    const title       = inputTitle.value.trim();
    const description = inputDescription.value.trim();
    const reportedBy  = inputReportedBy.value.trim();
    const priority    = selectPriority.value;

    if (!title || !description || !reportedBy) {
        showNotification('Por favor, complete todos los campos obligatorios.', true);
        return;
    }

    try {
        const result = await apiRequest(API_URL, 'POST', {
            title,
            description,
            reportedBy,
            priority
        });
        showNotification(result.lastMessage || 'Ticket creado exitosamente.');
        createForm.reset();
        await loadTickets();
    } catch (err) {
        // Network error already shown by apiRequest
    }
}

// ============================================================================
// Utility
// ============================================================================

/**
 * Escapes HTML special characters to prevent XSS when inserting user data
 * into the DOM via innerHTML.
 *
 * @param {string} str - Raw string
 * @returns {string} HTML-escaped string
 */
function escapeHtml(str) {
    return String(str)
        .replace(/&/g, '&amp;')
        .replace(/</g, '&lt;')
        .replace(/>/g, '&gt;')
        .replace(/"/g, '&quot;')
        .replace(/'/g, '&#39;');
}

// ============================================================================
// Event listeners & initialisation
// ============================================================================

createForm.addEventListener('submit', handleCreateTicket);
btnRefresh.addEventListener('click', loadTickets);

// Load tickets on page load
loadTickets();
