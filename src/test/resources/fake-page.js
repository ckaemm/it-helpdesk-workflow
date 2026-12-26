// A very small page for DashboardPageScriptTest. It has only what the dashboard script uses.
const elements = {};
const requests = [];

function newElement() {
  return {
    textContent: '',
    hidden: false,
    value: 'TECHNICIAN',
    children: [],
    listeners: {},
    append(...items) { this.children.push(...items); },
    replaceChildren(...items) { this.children = items; },
    addEventListener(type, listener) { this.listeners[type] = listener; }
  };
}

const document = {
  getElementById: id => elements[id] ??= newElement(),
  createElement: newElement
};

// The test decides when each request gets its answer.
function fetch() {
  return new Promise((resolve, reject) => requests.push({resolve, reject}));
}

function clickRefresh() {
  elements.refresh.listeners.click();
}

function answer(index, newTickets, urgentTickets = []) {
  const summary = {
    byStatus: {NEW: newTickets},
    byPriority: {UNCLASSIFIED: newTickets},
    bySlaState: {BREACHED: 0},
    onHoldBySlaState: {BREACHED: 0},
    urgentTickets,
    byTechnician: {},
    unassigned: newTickets
  };
  requests[index].resolve({ok: true, json: async () => summary});
}

function fail(index) {
  requests[index].reject(new Error('no connection'));
}

function shownNewTickets() {
  return Number(elements.status.children[0].children[1].textContent);
}

// The text of the last cell of the first urgent ticket.
function lastUrgentCell() {
  return elements.urgent.children[0].children.at(-1).textContent;
}
