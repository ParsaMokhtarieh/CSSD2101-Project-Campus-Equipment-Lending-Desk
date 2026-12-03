"use strict";

const $ = (selector) => document.querySelector(selector);
const chosen = new Map();            // assetId -> member id picked in that card's dropdown
let state = { today: "", assets: [], members: [] };
let toastTimer;

function toast(message, isError) {
  const box = $("#toast");
  box.textContent = message;
  box.className = "show" + (isError ? " error" : "");
  clearTimeout(toastTimer);
  toastTimer = setTimeout(() => { box.className = ""; }, 3500);
}

/** Build a DOM element. Text is always added as text nodes, never as HTML, so user input cannot inject markup. */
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

/** Call the Java server. On success the server returns the whole new state, which we render. */
async function call(path, data, successMessage) {
  try {
    const response = await fetch(path, data ? { method: "POST", body: new URLSearchParams(data) } : undefined);
    const body = await response.json();
    if (!response.ok) {
      toast(body.error || "Request failed", true);
      return false;
    }
    state = body;
    render();
    if (successMessage) toast(successMessage);
    return true;
  } catch (err) {
    toast("Cannot reach the server", true);
    return false;
  }
}

const nameOf = (id) => (state.members.find((m) => m.id === id) || { name: id }).name;

function memberSelect(asset) {
  const select = el("select", {
    "aria-label": "Member for " + asset.name,
    onchange: (e) => chosen.set(asset.id, e.target.value),
  });
  select.append(el("option", { value: "" }, "Choose member…"));
  for (const m of state.members) {
    const option = el("option", { value: m.id }, m.name);
    option.selected = chosen.get(asset.id) === m.id;
    select.append(option);
  }
  return select;
}

function card(asset) {
  const kind = asset.status === "ON_LOAN" ? (asset.overdue ? "overdue" : "loan")
             : asset.status === "RESERVED" ? "reserved" : "available";
  const label = { available: "Available", reserved: "Reserved", loan: "On loan", overdue: "Overdue" }[kind];
  const select = memberSelect(asset);

  const needMember = (path, message) => () => {
    if (!select.value) return toast("Choose a member first", true);
    call(path, { asset: asset.id, member: select.value }, message);
  };

  const actions = el("div", { class: "actions" }, select,
    el("button", { class: "ghost", onclick: needMember("/api/reserve", "Reserved " + asset.name) }, "Reserve"));
  if (asset.status === "ON_LOAN") {
    actions.append(
      el("button", { class: "ghost", onclick: () => call("/api/renew", { asset: asset.id }, "Renewed " + asset.name) }, "Renew"),
      el("button", { onclick: () => call("/api/return", { asset: asset.id }, "Returned " + asset.name) }, "Return"));
  } else {
    actions.append(el("button", { onclick: needMember("/api/checkout", "Checked out " + asset.name) }, "Check out"));
  }

  const details = [];
  if (asset.holder) {
    details.push(el("p", { class: "meta" },
      "Borrowed by " + nameOf(asset.holder) + " · due " + asset.dueOn +
      (asset.renewals ? " · renewed " + asset.renewals + "×" : "")));
  }
  if (asset.queue.length) {
    details.push(el("div", { class: "queue" }, "Waiting:",
      ...asset.queue.map((id, i) => el("span", { class: "chip" }, (i + 1) + ". " + nameOf(id)))));
  }

  return el("article", { class: "card" + (asset.overdue ? " is-overdue" : "") },
    el("div", { class: "row" },
      el("div", {}, el("h3", {}, asset.name), el("p", { class: "meta" }, asset.id + " · " + asset.policy + " policy")),
      el("span", { class: "badge " + kind }, label)),
    ...details, actions);
}

function render() {
  $("#today").textContent = state.today;
  const grid = $("#assets");
  grid.replaceChildren(...(state.assets.length
    ? state.assets.map(card)
    : [el("p", { class: "empty" }, "No equipment registered yet.")]));
}

function wireForm(selector, path, message) {
  const form = $(selector);
  form.addEventListener("submit", async (e) => {
    e.preventDefault();
    if (await call(path, Object.fromEntries(new FormData(form)), message)) form.reset();
  });
}

wireForm("#member-form", "/api/members", "Member added");
wireForm("#asset-form", "/api/assets", "Equipment added");
document.querySelectorAll("[data-days]").forEach((button) =>
  button.addEventListener("click", () => call("/api/advance", { days: button.dataset.days }, "Moved forward " + button.dataset.days + " day(s)")));

call("/api/state");
