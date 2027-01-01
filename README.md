# Brew & Bean

A till for a small coffee shop. Staff tap drinks and pastries, take the cash and print the receipt. Managers change the menu and see what sold today. It is a JavaFX desktop app that keeps its orders in MySQL, built for an Advanced Object-Oriented Programming course.

![The counter screen: cups on three shelves with prices, and the open order on a strip of till paper](assets/counter.webp)

**[Try it in your browser](https://naafiu28.github.io/AOOP_Coffee_Shop_Management_System/)**

[![CI](https://github.com/Naafiu28/AOOP_Coffee_Shop_Management_System/actions/workflows/ci.yml/badge.svg)](https://github.com/Naafiu28/AOOP_Coffee_Shop_Management_System/actions/workflows/ci.yml)

## What it does

- **Counter.** Every cup is drawn from its own recipe, so you can see what goes into a macchiato before you make one. Discounts, 5% tax and change are worked out while you type, and amounts can be typed in English or Bangla digits.
- **Orders.** Each paid order keeps the names and prices of that moment. Changing the menu later does not change an old receipt. Receipts can be saved as text files.
- **Today.** Takings, number of orders, and what sold most.
- **Menu.** Prices, stock and recipes, for managers only. A sold-out item comes back by itself once it is restocked.
- **Accounts.** Baristas sell. Managers also edit the menu and see the takings. Passwords are stored as salted PBKDF2 hashes.

| | |
| :---: | :---: |
| ![A paid order with its receipt](assets/receipt.webp) | ![Takings and best sellers of the day](assets/today.webp) |
| ![Editing a recipe, with the cup redrawn live](assets/menu.webp) | ![The sign-in screen with a labelled caramel macchiato](assets/sign-in.webp) |

## Run it

You need JDK 17 or newer and Maven. From version 2 on, each [release](https://github.com/Naafiu28/AOOP_Coffee_Shop_Management_System/releases) also has ready-made apps for Windows, macOS and Linux with Java inside.

```bash
git clone https://github.com/Naafiu28/AOOP_Coffee_Shop_Management_System.git
cd AOOP_Coffee_Shop_Management_System
mvn javafx:run
```

Sign in as `admin` with `admin123` (manager) or as `barista` with `barista123`. Without a database the app opens in practice mode and forgets its orders when you close it.

### Keep the orders in MySQL

1. Load the tables into MySQL 8: `mysql -u root -p < sql/cafe_schema.sql`
2. Copy `cafe.properties.example` to `cafe.properties` and fill in your MySQL user and password. For a downloaded app, put the file in a folder called `Brew and Bean` in your home folder.
3. Start the app. It fills an empty database with the menu and the two demo accounts. Change their passwords before a real shop uses it.

## How it is built

| Idea | Where to look |
| :--- | :--- |
| Abstraction, inheritance, sealed classes | `MenuItem` is the parent of `Drink` and `BakeryItem`; `HotCoffee` and `ColdDrink` extend `Drink` |
| Polymorphism | Each subclass answers `getCategory()`, `getPreparation()` and `getRecipe()` its own way |
| Immutable value objects | `Money` counts whole cents. `Order`, `OrderItem` and `Bill` are records that cannot change after the sale |
| Strategy pattern | `Discount` has a percentage version, and any other rule can be passed in |
| Repository pattern | `Store` has two versions, `MemoryStore` and `MySqlStore`, and one shared test suite checks both |
| Transactions | `CafeService.checkout` takes the stock and writes the order together, or does neither |
| Concurrency | `Worker` runs database and password work on one background thread, so the window never freezes |

```text
src/main/java/com/naafiu/cafeshop/
  model/      menu items, orders, money, users
  pricing/    discounts and the bill
  service/    selling, signing in, receipts
  store/      MySQL and in-memory storage
  security/   password hashing
  ui/         the JavaFX screens
src/main/resources/menu.csv       the starting menu, used by the app and the web demo
src/main/resources/drawings.txt   the cup and pastry drawings, used by both too
sql/cafe_schema.sql               tables, checks and two sales views
docs/                             the web demo (no build step, plain JavaScript)
```

## Tests

`mvn test` runs the unit tests. On every push, GitHub Actions also loads the schema into a real MySQL 8 server and runs the storage tests there, including twenty tills trying to sell the last five slices of cheesecake. It then opens the real window and works through a sale by itself. `node --test tests/*.test.mjs` checks that the web demo gives the same prices and prints the same receipt as the Java app.

After editing `menu.csv` or `drawings.txt`, run `node scripts/build-demo.mjs` to update the web demo.

To publish a release, set a new version in `pom.xml` and merge it to `main`. GitHub packages the apps and releases them.

## Credits

The idea of a JavaFX cafe till comes from [MarcoMan's tutorial](https://github.com/marcoman2/CafeShopManagementSystem). The code, the design and the drawings here are this project's own. Typefaces: [Gabarito](https://github.com/naipefoundry/gabarito) and [Red Hat Mono](https://github.com/RedHatOfficial/RedHatFont), both under the SIL Open Font License.

[MIT License](LICENSE)
