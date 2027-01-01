// The rules of the shop, without any page code. Amounts are whole cents, rounded half up like the Java app.
export const DISCOUNTS = {
  NONE: { label: "No discount", percent: 0 },
  STUDENT: { label: "Student, 10% off", percent: 10 },
  MEMBER: { label: "Member, 15% off", percent: 15 },
};
const TAX_PERCENT = 5;
const percentOf = (cents, percent) => Math.floor((cents * percent + 50) / 100);

export const money = (cents) => `${cents < 0 ? "-" : ""}$${(Math.abs(cents) / 100).toFixed(2)}`;

/** Reads "3.5", "$3.50" and "৩.৫০". Returns null for anything that is not an amount. */
export function parseMoney(text) {
  const latin = String(text).replace(/[০-৯]/g, (d) => "০১২৩৪৫৬৭৮৯".indexOf(d)).replace(/[$,\s]/g, "");
  return /^\d{1,7}(\.\d{1,2})?$|^\.\d{1,2}$/.test(latin) ? Math.round(Number(latin) * 100) : null;
}

export function bill(lines, discount, paid) {
  const subtotal = lines.reduce((sum, line) => sum + line.price * line.quantity, 0);
  const off = percentOf(subtotal, DISCOUNTS[discount].percent);
  const tax = percentOf(subtotal - off, TAX_PERCENT);
  const total = subtotal - off + tax;
  return { subtotal, discountLabel: DISCOUNTS[discount].label, off, tax, total, paid, change: paid - total };
}

const LETTERS = "23456789ABCDEFGHJKMNPQRSTUVWXYZ";
export const newCode = () => Array.from(crypto.getRandomValues(new Uint32Array(5)), (n) => LETTERS[n % LETTERS.length]).join("");

/** Takes the stock and returns the order, or throws and changes nothing. */
export function checkout(shop, lines, { discount, paid, customer, servedBy, now = new Date() }) {
  if (!lines.length) throw new Error("Add something to the order first.");
  const sums = bill(lines, discount, paid);
  if (sums.change < 0) throw new Error(`The customer still owes ${money(-sums.change)}.`);
  for (const line of lines) {
    const item = shop.menu.find((i) => i.id === line.id);
    if (!item || !item.onSale || item.stock < line.quantity) throw new Error(`There is not enough ${line.name} left.`);
  }
  for (const line of lines) shop.menu.find((i) => i.id === line.id).stock -= line.quantity;
  const order = { code: newCode(), customer: customer.trim() || "Walk-in", servedBy, lines: lines.map(({ id, name, price, quantity }) => ({ id, name, price, quantity })), bill: sums, at: now.toISOString() };
  shop.orders.unshift(order);
  return order;
}

const WIDTH = 36;
const centre = (text) => " ".repeat(Math.max(0, Math.floor((WIDTH - text.length) / 2))) + text;
function row(left, cents) {
  const right = money(cents);
  const room = WIDTH - right.length - 1;
  const name = left.length > room ? `${left.slice(0, room - 1)}.` : left;
  return name + " ".repeat(WIDTH - name.length - right.length) + right;
}
const two = (n) => String(n).padStart(2, "0");
const MONTHS = ["Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"];
export const when = (iso) => {
  const d = new Date(iso);
  return `${d.getDate()} ${MONTHS[d.getMonth()]} ${d.getFullYear()}, ${two(d.getHours())}:${two(d.getMinutes())}`;
};

/** The same 36 columns as Receipt.java. */
export function receipt(order) {
  const b = order.bill;
  return [
    centre("BREW & BEAN"), centre(`Order ${order.code}`), centre(when(order.at)), "",
    ...order.lines.map((l) => row(`${l.quantity} x ${l.name}`, l.price * l.quantity)), "-".repeat(WIDTH),
    row("Subtotal", b.subtotal), ...(b.off ? [row(b.discountLabel, -b.off)] : []), row("Tax 5%", b.tax), row("TOTAL", b.total), "",
    row("Cash", b.paid), row("Change", b.change), "", `For ${order.customer}`, `Served by ${order.servedBy}`, "",
  ].join("\n");
}

export function today(orders, now = new Date()) {
  const list = orders.filter((o) => new Date(o.at).toDateString() === now.toDateString());
  const best = new Map();
  for (const line of list.flatMap((o) => o.lines)) {
    const entry = best.get(line.name) ?? { name: line.name, units: 0, takings: 0 };
    entry.units += line.quantity;
    entry.takings += line.price * line.quantity;
    best.set(line.name, entry);
  }
  return {
    orders: list.length,
    units: [...best.values()].reduce((n, s) => n + s.units, 0),
    takings: list.reduce((n, o) => n + o.bill.total, 0),
    best: [...best.values()].sort((a, b) => b.units - a.units || a.name.localeCompare(b.name)),
  };
}

export const INGREDIENTS = ["espresso", "milk", "foam", "water", "vanilla", "caramel", "chocolate", "matcha", "coldbrew", "tonic"];

/** Same choice as Drawing.java: drinks by category, bakery by name. */
export function drawingFor(item) {
  if (item.category === "HOT_COFFEE") return "mug";
  if (item.category === "COLD_DRINK") return "glass";
  const name = item.name.toLowerCase();
  if (name.includes("croissant")) return "croissant";
  if (name.includes("muffin") || name.includes("cupcake")) return "muffin";
  return name.includes("cake") ? "cake" : "bun";
}
