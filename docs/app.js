import { DISCOUNTS, INGREDIENTS, bill, checkout, drawingFor, money, parseMoney, receipt, today, when } from "./cafe.js";
import { DRAWINGS, MENU } from "./data.js";

const SHELVES = [["HOT_COFFEE", "Hot coffee"], ["COLD_DRINK", "Cold drinks"], ["BAKERY", "Bakery"]];
const PEOPLE = { manager: { name: "Nadia Karim", screens: ["counter", "orders", "today", "menu"] }, barista: { name: "Rafi Hasan", screens: ["counter", "orders"] } };
const TITLES = { counter: "Counter", orders: "Orders", today: "Today", menu: "Menu" };
const COLOURS = {
  cobalt: "#1b3ea6", enamel: "#ffffff", ice: "#ffffffb0", crust: "#e3a04c", paper: "#dfe7f8", cocoa: "#6b3a22", milkDrop: "#fbf3e6", cream: "#fbeecb", berry: "#5a4a9c", berryDark: "#35296f",
  espresso: "#3b1d11", milk: "#f3e3cc", foam: "#fffaf0", vanilla: "#f5d989", caramel: "#cf7f2e", chocolate: "#6b3a22", water: "#bfe0ea", matcha: "#86a23f", tonic: "#d5edf0", coldbrew: "#2a150d",
};
const $ = (selector, from = document) => from.querySelector(selector);
const main = $("#main");
const text = (value) => String(value).replace(/[&<>"]/g, (c) => ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;" })[c]);
const say = (message) => { $("#say").textContent = message; };

/* ---------- what is remembered ---------- */
const KEY = "brew-and-bean-2";
const fresh = () => ({ menu: structuredClone(MENU), orders: [], who: "manager" });
let shop = fresh();
try { shop = { ...shop, ...JSON.parse(localStorage.getItem(KEY)) }; } catch { /* private window: start fresh */ }
const keep = () => { try { localStorage.setItem(KEY, JSON.stringify(shop)); } catch { /* nothing to keep it in */ } };

let cart = new Map();
let draft = { customer: "", discount: "NONE", cash: "" };
let paidOrder = null;
let chosenOrder = null;
let editing = null;

/* ---------- drawings ---------- */
let clip = 0;
function drawing(item) {
  const recipe = item.recipe ?? [];
  const sum = recipe.reduce((n, layer) => n + layer.parts, 0);
  const shapes = DRAWINGS[drawingFor(item)].map(({ role, fill, width, path }) => {
    const colour = fill === "milk" ? COLOURS.milkDrop : COLOURS[fill] ?? "none";
    if (!role.startsWith("inside")) return `<path d="${path}" fill="${colour}"${width ? ` stroke="${COLOURS.cobalt}" stroke-width="${width}" stroke-linecap="round" stroke-linejoin="round"` : ""}/>`;
    const [, top, bottom] = role.split(" ").map(Number);
    let y = bottom;
    const layers = recipe.map(({ ingredient, parts }) => {
      const height = sum ? ((bottom - top) * parts) / sum : 0;
      y -= height;
      return `<rect x="0" y="${y.toFixed(2)}" width="120" height="${(height + 0.6).toFixed(2)}" fill="${COLOURS[ingredient] ?? "#c9b8a8"}"/>`;
    });
    const id = `cup${clip++}`;
    return `<path d="${path}" fill="${colour}"/><clipPath id="${id}"><path d="${path}"/></clipPath><g clip-path="url(#${id})">${layers.join("")}</g>`;
  });
  return `<svg viewBox="0 0 120 120" aria-hidden="true">${shapes.join("")}</svg>`;
}

/* ---------- counter ---------- */
const lines = () => [...cart].map(([id, quantity]) => ({ ...shop.menu.find((i) => i.id === id), quantity })).filter((l) => l.id);
const left = (item) => (!item.onSale ? "Not on sale" : item.stock === 0 ? "Sold out" : item.stock <= 10 ? `Only ${item.stock} left` : item.note);

function shelves() {
  return SHELVES.map(([category, title]) => {
    const items = shop.menu.filter((i) => i.category === category);
    if (!items.length) return "";
    return `<section class="shelf"><h2>${title}</h2><ul>${items.map((i) => {
      const count = cart.get(i.id) ?? 0;
      return `<li><button type="button" class="item" data-add="${text(i.id)}" ${i.onSale && i.stock ? "" : "disabled"} aria-label="Add ${text(i.name)}, ${money(i.price)}${count ? `, ${count} in the order` : ""}">
        <span class="stand">${drawing(i)}</span>${count ? `<span class="badge">${count}</span>` : ""}
        <span class="tag"><span>${text(i.name)}</span><span>${money(i.price)}</span></span><span class="note">${text(left(i))}</span></button></li>`;
    }).join("")}</ul></section>`;
  }).join("");
}

function order() {
  if (paidOrder) {
    return `<h2 tabindex="-1" id="order-title">Paid, ${money(paidOrder.bill.change)} change</h2><div style="margin-top:18px">${paper(paidOrder)}</div>
      <div class="row"><button type="button" class="second" data-save="${paidOrder.code}">Save receipt</button><button type="button" class="second" data-print>Print</button></div>
      <button type="button" class="main-button" data-next>Next customer</button>`;
  }
  const list = lines();
  if (!list.length) return `<h2 tabindex="-1" id="order-title">New order</h2><p class="empty">Tap a drink or a pastry to add it.</p>`;
  return `<h2 tabindex="-1" id="order-title">New order</h2><ul class="lines">${list.map((l) => `<li><b>${text(l.name)}</b>
      <span class="step"><button type="button" data-less="${text(l.id)}" aria-label="One ${text(l.name)} fewer">−</button><span>${l.quantity}</span><button type="button" data-add="${text(l.id)}" aria-label="One more ${text(l.name)}">+</button></span>
      <output>${money(l.price * l.quantity)}</output></li>`).join("")}</ul>
    <label class="field">Name for the cup<input name="customer" value="${text(draft.customer)}" maxlength="40" autocomplete="off" placeholder="Walk-in"></label>
    <fieldset class="choice"><legend>Discount</legend>${Object.entries(DISCOUNTS).map(([key, d]) => `<label><input type="radio" name="discount" value="${key}" ${draft.discount === key ? "checked" : ""}><span>${key === "NONE" ? "None" : d.label.split(",")[0]}<small>${d.percent ? `${d.percent}% off` : "Full price"}</small></span></label>`).join("")}</fieldset>
    <dl class="sums" id="sums"></dl>
    <label class="field">Cash received<input name="cash" value="${text(draft.cash)}" inputmode="decimal" autocomplete="off" placeholder="0.00"></label>
    <div class="quick" id="quick"></div>
    <p class="problem" id="problem" role="alert"></p>
    <button type="button" class="main-button" data-pay>Take payment</button>`;
}

const paper = (o) => `<pre class="print" tabindex="0" aria-label="Receipt ${o.code}">${text(receipt(o))}</pre>`;

function sums() {
  bar();
  const box = $("#sums");
  if (!box) return;
  const paid = parseMoney(draft.cash);
  const b = bill(lines(), draft.discount, paid ?? 0);
  const rows = [["Subtotal", b.subtotal], ...(b.off ? [[b.discountLabel, -b.off]] : []), ["Tax 5%", b.tax]];
  box.innerHTML = rows.map(([k, v]) => `<dt>${k}</dt><dd>${money(v)}</dd>`).join("") + `<dt class="big">Total</dt><dd class="big">${money(b.total)}</dd>` + (paid !== null && b.change >= 0 ? `<dt>Change</dt><dd>${money(b.change)}</dd>` : "");
  const notes = [b.total, ...[500, 1000, 2000, 5000, 10000].filter((n) => n > b.total).slice(0, 3)];
  $("#quick").innerHTML = notes.map((n, i) => `<button type="button" data-cash="${(n / 100).toFixed(2)}">${i ? `$${n / 100}` : "Exact"}</button>`).join("");
}

function counter() {
  main.innerHTML = `<div class="split"><div id="shelves">${shelves()}</div><section class="paper" id="order" aria-labelledby="order-title">${order()}</section></div><button type="button" class="go" data-go></button>`;
  watcher.disconnect();
  watcher.observe($("#order"));
  refresh(false);
}

/** On a phone the order is below the shelves, so a bar leads to it until it is on screen. */
let orderOnScreen = false;
function bar() {
  const units = [...cart.values()].reduce((a, b) => a + b, 0);
  const go = $(".go");
  if (!go) return;
  go.classList.toggle("show", units > 0 && !paidOrder && !orderOnScreen);
  go.innerHTML = units ? `<span>${units} ${units === 1 ? "item" : "items"}</span><span>Review order, ${money(bill(lines(), draft.discount, 0).total)}</span>` : "";
  document.body.classList.toggle("has-order", units > 0);
}
const watcher = new IntersectionObserver(([entry]) => { orderOnScreen = entry.isIntersecting; bar(); }, { rootMargin: "0px 0px -140px" });

/** Redraws the counter after a change and puts the keyboard back where it was. */
function refresh(redraw = true) {
  const spot = document.activeElement?.closest?.("[data-add],[data-less]");
  const inside = spot && $("#order")?.contains(spot) ? "#order" : "#shelves";
  const key = spot && (spot.dataset.add ? `[data-add="${spot.dataset.add}"]` : `[data-less="${spot.dataset.less}"]`);
  if (redraw) {
    $("#shelves").innerHTML = shelves();
    $("#order").innerHTML = order();
  }
  sums();
  if (key) ($(`${inside} ${key}`) ?? $("#order-title")).focus({ preventScroll: true });
}

function change(id, by) {
  const item = shop.menu.find((i) => i.id === id);
  const count = (cart.get(id) ?? 0) + by;
  if (count > item.stock) return say(`Only ${item.stock} ${item.name} left.`), $("#problem") && ($("#problem").textContent = `Only ${item.stock} ${item.name} left.`);
  paidOrder = null;
  if (count > 0) cart.set(id, count); else cart.delete(id);
  refresh();
  say(count > 0 ? `${count} ${item.name} in the order` : `${item.name} removed`);
}

function pay() {
  const paid = parseMoney(draft.cash);
  const problem = (message, field) => { $("#problem").textContent = message; if (field) $(`[name=${field}]`).focus(); };
  if (paid === null) return problem("Type how much cash you were given.", "cash");
  try {
    paidOrder = checkout(shop, lines(), { ...draft, paid, servedBy: PEOPLE[shop.who].name });
  } catch (error) {
    return problem(error.message, "cash");
  }
  cart = new Map();
  draft = { customer: "", discount: "NONE", cash: "" };
  chosenOrder = paidOrder.code;
  keep();
  refresh();
  $("#order-title").focus();
  $("#order").scrollIntoView({ block: "nearest" });
}

/* ---------- orders ---------- */
function ordersScreen() {
  if (!shop.orders.length) {
    main.innerHTML = `<h2>No orders yet</h2><p style="margin:10px 0 20px">Orders appear here as soon as they are paid.</p><a class="second" style="display:inline-block;text-decoration:none" href="#counter">Go to the counter</a>`;
    return;
  }
  const open = shop.orders.find((o) => o.code === chosenOrder) ?? shop.orders[0];
  main.innerHTML = `<div class="split"><section><h2>Orders</h2><div class="scroll"><table><thead><tr><th>Order</th><th>Name</th><th class="num">Items</th><th class="num">Total</th><th class="hide-s">Paid</th><th class="hide-s">Served by</th></tr></thead><tbody>
    ${shop.orders.map((o) => `<tr class="${o === open ? "on" : ""}"><td><button type="button" data-open="${o.code}" ${o === open ? 'aria-current="true"' : ""}>${o.code}</button></td><td>${text(o.customer)}</td><td class="num">${o.lines.reduce((n, l) => n + l.quantity, 0)}</td><td class="num">${money(o.bill.total)}</td><td class="hide-s">${when(o.at)}</td><td class="hide-s">${text(o.servedBy)}</td></tr>`).join("")}</tbody></table></div></section>
    <section class="paper" aria-label="Receipt">${paper(open)}<div class="row"><button type="button" class="second" data-save="${open.code}">Save receipt</button><button type="button" class="second" data-print>Print</button></div></section></div>`;
}

/* ---------- today ---------- */
function todayScreen() {
  const day = today(shop.orders);
  if (!day.orders) {
    main.innerHTML = `<p class="takings">Nothing sold yet today</p><p style="margin:16px 0 22px">Ring up an order and this page fills in.</p><a class="second" style="display:inline-block;text-decoration:none" href="#counter">Go to the counter</a>`;
    return;
  }
  const most = day.best[0].units;
  main.innerHTML = `<h2 class="takings">${money(day.takings)} taken from ${day.orders} ${day.orders === 1 ? "order" : "orders"} today</h2>
    <ul class="bars">${day.best.map((s) => {
    const item = shop.menu.find((i) => i.name === s.name) ?? { name: s.name, category: "BAKERY" };
    return `<li>${drawing(item)}<div><p>${text(s.name)} <small>${s.units} sold, ${money(s.takings)}</small></p><div class="bar" style="width:${(100 * s.units) / most}%"></div></div></li>`;
  }).join("")}</ul>`;
}

/* ---------- menu ---------- */
const blank = () => ({ id: "", category: "HOT_COFFEE", name: "", price: 0, stock: 20, onSale: true, note: "", recipe: [{ ingredient: "espresso", parts: 2 }, { ingredient: "milk", parts: 4 }] });
function menuScreen() {
  editing ??= structuredClone(shop.menu.find((i) => i.id === "CF-104") ?? shop.menu[0] ?? blank());
  const isNew = !shop.menu.some((i) => i.id === editing.id);
  main.innerHTML = `<div class="split"><section><div class="row" style="margin:0;justify-content:space-between;align-items:center"><h2>Menu</h2><button type="button" class="second" data-new>Add an item</button></div>
    <div class="scroll"><table><thead><tr><th><span class="hide-s">Drawing</span></th><th>Item</th><th class="num">Price</th><th class="num">Stock</th><th class="hide-s">On sale</th></tr></thead><tbody>${shop.menu.map((i) => `<tr class="${i.id === editing.id ? "on" : ""}"><td><span class="thumb">${drawing(i)}</span></td><td><button type="button" data-edit="${text(i.id)}">${text(i.name)}</button></td><td class="num">${money(i.price)}</td><td class="num">${i.stock}</td><td class="hide-s">${i.onSale ? "Yes" : "No"}</td></tr>`).join("")}</tbody></table></div></section>
    <form class="paper" id="editor" novalidate><h2>${isNew ? "New item" : text(editing.name)}</h2><span class="preview" id="preview"></span>
      <div class="two"><label class="field">Code<input name="id" value="${text(editing.id)}" maxlength="12" ${isNew ? "" : "readonly"} placeholder="CF-105"></label>
      <label class="field">Shelf<select name="category">${SHELVES.map(([k, t]) => `<option value="${k}" ${k === editing.category ? "selected" : ""}>${t}</option>`).join("")}</select></label></div>
      <label class="field">Name<input name="name" value="${text(editing.name)}" maxlength="40"></label>
      <div class="two"><label class="field">Price<input name="price" value="${(editing.price / 100).toFixed(2)}" inputmode="decimal"></label><label class="field">Stock<input name="stock" value="${editing.stock}" inputmode="numeric"></label></div>
      <label class="field">Note<input name="note" value="${text(editing.note)}" maxlength="60"></label>
      <div id="recipe"></div>
      <label class="check"><input type="checkbox" name="onSale" ${editing.onSale ? "checked" : ""}>On sale</label>
      <p class="problem" id="problem" role="alert"></p>
      <button class="main-button">Save item</button>${isNew ? "" : `<div class="row"><button type="button" class="plain" data-delete>Take it off the menu</button></div>`}</form></div>`;
  recipe();
}
function recipe() {
  $("#preview").innerHTML = drawing(editing);
  $("#recipe").innerHTML = editing.category === "BAKERY" ? "" : `<div class="field">In the cup, from the top down</div><div class="recipe">${editing.recipe.map((l, n) => ({ l, n })).reverse().map(({ l, n }) => `<div class="field" style="margin:0"><select data-ingredient="${n}" aria-label="Layer ${n + 1}">${INGREDIENTS.map((i) => `<option ${i === l.ingredient ? "selected" : ""}>${i}</option>`).join("")}</select><input data-parts="${n}" value="${l.parts}" inputmode="decimal" aria-label="Parts of ${l.ingredient}"><button type="button" data-drop="${n}" aria-label="Remove ${l.ingredient}">×</button></div>`).join("")}</div><div class="row"><button type="button" class="second" data-layer>Add a layer on top</button></div>`;
}
function saveItem() {
  const form = $("#editor");
  const problem = (message, name) => { $("#problem").textContent = message; form.elements[name].focus(); };
  const id = form.elements.id.value.trim().toUpperCase();
  const price = parseMoney(form.elements.price.value);
  const stock = Number(form.elements.stock.value);
  const isNew = !form.elements.id.readOnly;
  if (!/^[A-Z0-9-]{2,12}$/.test(id)) return problem("Give it a code such as CF-105.", "id");
  if (isNew && shop.menu.some((i) => i.id === id)) return problem(`${id} is already on the menu.`, "id");
  if (!form.elements.name.value.trim()) return problem("Give it a name.", "name");
  if (price === null) return problem("The price should look like 4.50.", "price");
  if (!Number.isInteger(stock) || stock < 0) return problem("Stock is a whole number, 0 or more.", "stock");
  Object.assign(editing, { id, price, stock, name: form.elements.name.value.trim(), note: form.elements.note.value.trim(), onSale: form.elements.onSale.checked });
  if (editing.category === "BAKERY") editing.recipe = [];
  const index = shop.menu.findIndex((i) => i.id === id);
  if (index < 0) shop.menu.push(structuredClone(editing)); else shop.menu[index] = structuredClone(editing);
  const shelf = (i) => SHELVES.findIndex(([key]) => key === i.category);
  shop.menu.sort((a, b) => shelf(a) - shelf(b) || a.id.localeCompare(b.id));
  keep();
  menuScreen();
  say(`${editing.name} saved`);
  $("#editor .main-button").textContent = "Saved";
}

/* ---------- wiring ---------- */
const SCREENS = { counter, orders: ordersScreen, today: todayScreen, menu: menuScreen };
function show(focus = false) {
  const allowed = PEOPLE[shop.who].screens;
  const screen = allowed.includes(location.hash.slice(1)) ? location.hash.slice(1) : "counter";
  $("#nav").innerHTML = allowed.map((s) => `<a href="#${s}" ${s === screen ? 'aria-current="page"' : ""}>${TITLES[s]}</a>`).join("");
  document.body.classList.toggle("at-counter", screen === "counter");
  if (screen !== "counter") paidOrder = null;
  SCREENS[screen]();
  if (focus) { main.focus({ preventScroll: true }); scrollTo(0, 0); }
}

document.addEventListener("click", (event) => {
  const hit = event.target.closest("button");
  if (!hit) return;
  const d = hit.dataset;
  if (d.add) change(d.add, 1);
  else if (d.less) change(d.less, -1);
  else if ("pay" in d) pay();
  else if ("next" in d) { paidOrder = null; refresh(); scrollTo(0, 0); $("#shelves .item").focus({ preventScroll: true }); }
  else if ("go" in d) { $("#order").scrollIntoView(); $("#order-title").focus({ preventScroll: true }); }
  else if (d.cash) { draft.cash = d.cash; $("[name=cash]").value = d.cash; sums(); }
  else if (d.open) { chosenOrder = d.open; ordersScreen(); $(`[data-open="${d.open}"]`).focus({ preventScroll: true }); }
  else if (d.save) {
    const link = document.createElement("a");
    link.href = URL.createObjectURL(new Blob([receipt(shop.orders.find((o) => o.code === d.save))], { type: "text/plain" }));
    link.download = `${d.save}.txt`;
    link.click();
    URL.revokeObjectURL(link.href);
  } else if ("print" in d) print();
  else if (d.edit) { editing = structuredClone(shop.menu.find((i) => i.id === d.edit)); menuScreen(); $("#editor").scrollIntoView({ block: "nearest" }); $("#editor [name=name]").focus({ preventScroll: true }); }
  else if ("new" in d) { editing = blank(); menuScreen(); $("#editor").scrollIntoView({ block: "nearest" }); $("#editor [name=id]").focus({ preventScroll: true }); }
  else if (d.drop) { editing.recipe.splice(Number(d.drop), 1); recipe(); $("[data-layer]").focus(); }
  else if ("layer" in d) { editing.recipe.push({ ingredient: "foam", parts: 1 }); recipe(); $(`[data-ingredient="${editing.recipe.length - 1}"]`).focus(); }
  else if ("delete" in d) { const { id, name } = editing; shop.menu = shop.menu.filter((i) => i.id !== id); cart.delete(id); editing = null; keep(); menuScreen(); say(`${name} is off the menu`); }
  else if (hit.id === "reset") { shop = { ...fresh(), who: shop.who }; cart = new Map(); paidOrder = editing = null; keep(); show(); say("The demo starts again"); }
});
document.addEventListener("input", ({ target }) => {
  if (target.name === "customer" || target.name === "cash") { draft[target.name] = target.value; sums(); $("#problem").textContent = ""; }
  else if (target.name === "discount") { draft.discount = target.value; sums(); }
  else if (target.dataset.parts) { const n = Number(target.value); if (n > 0) { editing.recipe[target.dataset.parts].parts = n; $("#preview").innerHTML = drawing(editing); } }
  else if (target.dataset.ingredient) { editing.recipe[target.dataset.ingredient].ingredient = target.value; $("#preview").innerHTML = drawing(editing); }
  else if (target.closest("#editor") && target.name === "category") { editing.category = target.value; recipe(); }
  else if (target.closest("#editor") && target.name === "name") { editing.name = target.value; $("#preview").innerHTML = drawing(editing); }
});
document.addEventListener("submit", (event) => { event.preventDefault(); saveItem(); });
document.addEventListener("keydown", (event) => { if (event.key === "Enter" && event.target.name === "cash") pay(); });
$("#who").value = shop.who;
$("#who").addEventListener("change", (event) => { shop.who = event.target.value; keep(); show(); });
addEventListener("hashchange", () => show(true));
// The download link shows up once a release with the packaged apps exists.
fetch("https://api.github.com/repos/Naafiu28/AOOP_Coffee_Shop_Management_System/releases/latest").then((r) => r.json())
  .then((release) => { $("#download").hidden = !release.assets?.some((file) => file.name.startsWith("Brew-and-Bean")); }).catch(() => {});
show();
