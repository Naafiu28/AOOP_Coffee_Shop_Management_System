Brew & Bean 2 is a new version of the whole till.

**Download**
- Windows: unzip `Brew-and-Bean-windows.zip` and open `Brew and Bean.exe`.
- macOS (Apple silicon): unzip `Brew-and-Bean-macos.zip`. The app is not signed, so the first time, right-click it and choose Open.
- Linux: unpack `Brew-and-Bean-linux.tar.gz` and run `bin/Brew and Bean`.

Java is included. Sign in as `admin` with `admin123`, or as `barista` with `barista123`.

**What was fixed**
- Orders are really kept in MySQL now. Version 1 never used the database, so every order was lost when the app closed.
- Changing a price no longer changes old receipts.
- An account with an empty security answer could have its password reset by anyone. That is no longer possible.
- Baristas can no longer change the menu.
- Totals are exact to the cent. Version 1 was off by a cent on some discounts.
- If an order cannot be saved, the stock is put back.
- A sold-out item comes back when it is restocked.
- The app works on a computer set to Bangla.

**What is new**
- A new counter screen where every cup is drawn from its recipe.
- A recipe editor, a page with today's takings, and apps for Windows, macOS and Linux.
