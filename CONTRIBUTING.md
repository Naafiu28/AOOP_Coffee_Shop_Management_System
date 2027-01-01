# Contributing

1. Make a branch from `main`.
2. Change one thing at a time, with a test that fails before the change and passes after it.
3. Run `mvn test` and `node --test tests/*.test.mjs`.
4. If you edited `menu.csv` or `drawings.txt`, run `node scripts/build-demo.mjs` and commit `docs/data.js` too.
5. Open a pull request. CI also tests against MySQL and opens the real window.

Keep money in `Money`, keep SQL inside `MySqlStore`, and keep colours and sizes in `styles.css`.
