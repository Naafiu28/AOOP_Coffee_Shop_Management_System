// Holds the web demo to the same sums, menu and receipt as the Java app.
import assert from "node:assert/strict";
import { readFileSync } from "node:fs";
import { test } from "node:test";
import { build } from "../scripts/build-demo.mjs";
import * as cafe from "../docs/cafe.js";
import { MENU } from "../docs/data.js";

const read = (path) => readFileSync(new URL(`../${path}`, import.meta.url), "utf8");

test("docs/data.js matches the Java menu and drawings", () => {
  assert.equal(read("docs/data.js"), build(), "run: node scripts/build-demo.mjs");
});

test("every shared pricing case gives the same sums", () => {
  const rows = read("src/test/resources/pricing-cases.csv").trim().split(/\r?\n/).slice(1);
  assert.equal(rows.length, 7);
  for (const row of rows) {
    const [lines, discount, paid, ...expected] = row.split(",");
    const items = lines.split(";").map((l) => {
      const [id, quantity] = l.split("x");
      return { ...MENU.find((i) => i.id === id), quantity: Number(quantity) };
    });
    const b = cafe.bill(items, discount, cafe.parseMoney(paid));
    assert.deepEqual([b.subtotal, b.off, b.tax, b.total, b.change].map(cafe.money), expected.map((e) => `$${e}`), row);
  }
});

test("the receipt is the one Java prints", () => {
  const lines = [{ name: "Caffe Latte", price: 450, quantity: 2 }, { name: "Butter Croissant", price: 350, quantity: 1 }];
  const order = { code: "K7M2P", customer: "Tania", servedBy: "Rafi Hasan", lines, bill: cafe.bill(lines, "STUDENT", 2000), at: new Date(2026, 11, 16, 9, 5).toISOString() };
  assert.equal(cafe.receipt(order), read("src/test/resources/receipt.txt"));
});

test("a refused order changes nothing", () => {
  const shop = { menu: structuredClone(MENU), orders: [] };
  const line = (id, quantity) => ({ ...shop.menu.find((i) => i.id === id), quantity });
  const pay = { discount: "NONE", paid: 50000, customer: "", servedBy: "Rafi" };
  assert.throws(() => cafe.checkout(shop, [line("CF-101", 2), line("BK-303", 19)], pay), /not enough Blueberry Cheesecake/);
  assert.throws(() => cafe.checkout(shop, [line("CF-101", 1)], { ...pay, paid: 310 }), /still owes \$0\.05/);
  assert.throws(() => cafe.checkout(shop, [], pay), /Add something/);
  assert.deepEqual(shop, { menu: MENU, orders: [] });
  const order = cafe.checkout(shop, [line("CF-101", 2)], pay);
  assert.equal(shop.menu[0].stock, 48);
  assert.deepEqual(cafe.today(shop.orders), { orders: 1, units: 2, takings: order.bill.total, best: [{ name: "Classic Espresso", units: 2, takings: 600 }] });
});

test("amounts can be typed in Bangla or English", () => {
  assert.deepEqual(["3.5", "৩.৫০", " $1,250 ", ".5", "", "three", "1.234", "-4"].map(cafe.parseMoney), [350, 350, 125000, 50, null, null, null, null]);
});
