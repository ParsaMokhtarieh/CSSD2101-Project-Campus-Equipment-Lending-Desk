"use strict";

const KEY = "lending-desk-demo-v1";
const $ = (selector) => document.querySelector(selector);
const chosen = new Map();
let toastTimer;

function isoToday() { return new Date().toLocaleDateString("en-CA"); }

function addDays(iso, days) {
  const d = new Date(iso + "T00:00:00Z");
  d.setUTCDate(d.getUTCDate() + days);
  return d.toISOString().slice(0, 10);
}

function sample() {
  return {
    today: isoToday(),
    items: [
      { id: "E001", name: "Laptop", description: "Dell student laptop", status: "AVAILABLE", reservedFor: null },
      { id: "E002", name: "Calculator", description: "Scientific calculator", status: "AVAILABLE", reservedFor: null },
      { id: "E003", name: "Camera", description: "Digital photography camera", status: "AVAILABLE", reservedFor: null },
    ],
    people: [{ id: "S001", name: "Alex Smith" }, { id: "S002", name: "Jordan Lee" }],
    loans: [],
    reservations: [],
  };
}

function load() {
  try {
    const raw = localStorage.getItem(KEY);
    if (raw) return JSON.parse(raw);
  } catch (err) { /* storage unavailable: fall back to sample data */ }
  return sample();
}

function save() {
  try { localStorage.setItem(KEY, JSON.stringify(state)); } catch (err) { /* ignore */ }
}

let state = load();

const findItem = (id) => state.items.find((i) => i.id === id);
const nameOf = (id) => (state.people.find((p) => p.id === id) || { name: id }).name;
const activeLoan = (item) => state.loans.find((l) => l.itemId === item.id && !l.returnedDate);
const activeReservation = (item) => state.reservations.find((r) => r.itemId === item.id && r.status === "ACTIVE");
const isOverdue = (loan) => !loan.returnedDate && state.today > loan.dueDate;

function reserve(item, personId) {
  if (item.status !== "AVAILABLE") {
    const loan = activeLoan(item);
    if (loan && loan.personId === personId) throw new Error("This person already has the item on loan.");
    if (item.reservedFor === personId) throw new Error("This person has already reserved the item.");
    throw new Error("Item is not available for reservation.");
  }
  item.status = "RESERVED";
  item.reservedFor = personId;
  state.reservations.push({
    itemId: item.id, personId, date: state.today, expires: addDays(state.today, 7), status: "ACTIVE",
  });
}

function checkOut(item, personId, days) {
  if (!Number.isInteger(days) || days < 1 || days > 60) throw new Error("Loan length must be 1 to 60 days.");
  if (item.status === "ON_LOAN") throw new Error("Item is already borrowed.");
  if (item.status === "RESERVED" && item.reservedFor !== personId) throw new Error("Item is reserved for another person.");
  const reservation = activeReservation(item);
  if (reservation && (state.today < reservation.date || state.today > reservation.expires)) {
    throw new Error("The reservation has expired. Cancel it first.");
  }
  state.loans.push({
    itemId: item.id, personId, loanDate: state.today, dueDate: addDays(state.today, days), returnedDate: null,
  });
  item.status = "ON_LOAN";
  item.reservedFor = null;
  if (reservation) reservation.status = "FULFILLED";
}

function returnItem(item) {
  const loan = activeLoan(item);
  if (!loan) throw new Error("Item is not currently on loan.");
  loan.returnedDate = state.today;
  item.status = "AVAILABLE";
}

function cancelReservation(item) {
  const reservation = activeReservation(item);
  if (!reservation) throw new Error("Item is not currently reserved.");
  reservation.status = "CANCELLED";
  item.status = "AVAILABLE";
  item.reservedFor = null;
}

function addPerson({ id, name }) {
  id = (id || "").trim();
  name = (name || "").trim();
  if (!id) throw new Error("Person ID cannot be blank.");
  if (!name) throw new Error("Person name cannot be blank.");
  if (state.people.some((p) => p.id.toLowerCase() === id.toLowerCase())) throw new Error("Person ID already exists");
  state.people.push({ id, name });
}

function addItem({ id, name, description }) {
  id = (id || "").trim();
  name = (name || "").trim();
  if (!id) throw new Error("Item ID cannot be blank.");
  if (!name) throw new Error("Item name cannot be blank.");
  if (state.items.some((i) => i.id.toLowerCase() === id.toLowerCase())) throw new Error("Equipment ID already exists");
  state.items.push({ id, name, description: (description || "").trim(), status: "AVAILABLE", reservedFor: null });
}

function toast(message, isError) {
  const box = $("#toast");
  box.textContent = message;
  box.className = "show" + (isError ? " error" : "");
  clearTimeout(toastTimer);
  toastTimer = setTimeout(() => { box.className = ""; }, 3500);
}

function act(fn, message) {
  try {
    fn();
    save();
    render();
    if (message) toast(message);
    return true;
  } catch (err) {
    toast(err.message, true);
    return false;
  }
}

function el(tag, props = {}, ...children) {
  const node = document.createElement(tag);
  for (const [key, value] of Object.entries(props)) {
    if (key === "class") node.className = value;
    else if (key.startsWith("on")) node.addEventListener(key.slice(2), value);
    else node.setAttribute(key, value);
  }
  node.append(...children.filter((c) => c !== null && c !== undefined));
  return node;
}

function personSelect(item) {
  const select = el("select", {
    "aria-label": "Person for " + item.name,
    onchange: (e) => chosen.set(item.id, e.target.value),
  });
  select.append(el("option", { value: "" }, "Choose person…"));
  for (const p of state.people) {
    const option = el("option", { value: p.id }, p.name);
    option.selected = chosen.get(item.id) === p.id;
    select.append(option);
  }
  return select;
}

function card(item) {
  const loan = activeLoan(item);
  const overdue = loan && isOverdue(loan);
  const kind = item.status === "ON_LOAN" ? (overdue ? "overdue" : "loan")
             : item.status === "RESERVED" ? "reserved" : "available";
  const label = { available: "Available", reserved: "Reserved", loan: "On loan", overdue: "Overdue" }[kind];
  const select = personSelect(item);

  const withPerson = (fn, message) => () => {
    if (!select.value) return toast("Choose a person first", true);
    act(() => fn(item, select.value), message);
  };

  const actions = el("div", { class: "actions" });
  if (item.status !== "ON_LOAN") actions.append(select);
  if (item.status === "AVAILABLE") {
    actions.append(
      el("button", { class: "ghost", onclick: withPerson(reserve, "Reserved " + item.name) }, "Reserve"),
      el("button", { onclick: withPerson((i, p) => checkOut(i, p, Number($("#days").value)), "Checked out " + item.name) }, "Check out"));
  } else if (item.status === "RESERVED") {
    actions.append(
      el("button", { onclick: withPerson((i, p) => checkOut(i, p, Number($("#days").value)), "Checked out " + item.name) }, "Check out"),
      el("button", { class: "ghost", onclick: () => act(() => cancelReservation(item), "Reservation cancelled") }, "Cancel reservation"));
  } else {
    actions.append(el("button", { onclick: () => act(() => returnItem(item), "Returned " + item.name) }, "Return"));
  }

  const details = [];
  if (loan) details.push(el("p", { class: "meta" }, "Borrowed by " + nameOf(loan.personId) + " · due " + loan.dueDate));
  if (item.reservedFor) details.push(el("p", { class: "meta" }, "Reserved for " + nameOf(item.reservedFor)));

  return el("article", { class: "card" + (overdue ? " is-overdue" : "") },
    el("div", { class: "row" },
      el("div", {}, el("h3", {}, item.name),
        el("p", { class: "meta" }, item.id + (item.description ? " · " + item.description : ""))),
      el("span", { class: "badge " + kind }, label)),
    ...details, actions);
}

function table(headers, rows, emptyText) {
  if (!rows.length) return el("p", { class: "empty" }, emptyText);
  return el("table", {},
    el("thead", {}, el("tr", {}, ...headers.map((h) => el("th", {}, h)))),
    el("tbody", {}, ...rows.map((r) => el("tr", {}, ...r.map((c) => el("td", {}, c))))));
}

function render() {
  $("#today").textContent = state.today;
  $("#items").replaceChildren(...(state.items.length
    ? state.items.map(card)
    : [el("p", { class: "empty" }, "No equipment registered.")]));

  $("#loans").replaceChildren(table(
    ["Equipment", "Borrower", "Loaned", "Due", "Status"],
    state.loans.map((l) => [
      (findItem(l.itemId) || { name: l.itemId }).name, nameOf(l.personId), l.loanDate, l.dueDate,
      l.returnedDate ? "Returned " + l.returnedDate : isOverdue(l) ? "Overdue" : "Active",
    ]),
    "No loans recorded."));

  $("#reservations").replaceChildren(table(
    ["Equipment", "Person", "Reserved", "Expires", "Status"],
    state.reservations.map((r) => [
      (findItem(r.itemId) || { name: r.itemId }).name, nameOf(r.personId), r.date, r.expires, r.status,
    ]),
    "No reservations recorded."));
}

function wireForm(selector, fn, message) {
  const form = $(selector);
  form.addEventListener("submit", (e) => {
    e.preventDefault();
    if (act(() => fn(Object.fromEntries(new FormData(form))), message)) form.reset();
  });
}

wireForm("#person-form", addPerson, "Person registered");
wireForm("#item-form", addItem, "Equipment added");

document.querySelectorAll("[data-days]").forEach((button) =>
  button.addEventListener("click", () =>
    act(() => { state.today = addDays(state.today, Number(button.dataset.days)); },
        "Moved forward " + button.dataset.days + " day(s)")));

$("#reset").addEventListener("click", () => {
  if (confirm("Reset all demo data?")) {
    state = sample();
    chosen.clear();
    save();
    render();
    toast("Demo data reset");
  }
});

render();
