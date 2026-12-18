# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project

ERP (Express Retail Platform): a menu-driven Java text application for the "Programação com Objectos" course at Técnico. `enunciado.pdf` is the specification and the authority on behaviour, output formats and which exception each command throws (`pdftotext -layout enunciado.pdf -` extracts it). The grading criteria are in `Entrega final.txt`, `avalição manual.txt` and `avalição automatica.txt`. There are no external dependencies and no build tool.

## Commands

Run from the repository root in Git Bash. Compile to `out/` (git-ignored), not in place: the `.class` files under `pt/` are tracked, so compiling in place modifies them.

```bash
# Build
rm -rf out && mkdir out && javac -encoding UTF-8 -d out $(find pt erp -name '*.java')

# Run interactively (-Dimport is optional)
java -cp out -Dimport=path/to/file.import erp.app.App

# Run a single test; no diff output means it passed
t=tests/tests-EI/tests/A-01-03-M-ok
java -cp out $([ -e $t.import ] && echo -Dimport=$t.import) -Din=$t.in -Dout=out/test.outhyp erp.app.App
diff -wB $t.out out/test.outhyp

# Run a whole suite, printing the failures (use tests/testsSub-EF/tests for the other one)
for i in tests/tests-EI/tests/*.in; do t=${i%.in}; rm -f out/test.outhyp
  java -cp out $([ -e $t.import ] && echo -Dimport=$t.import) -Din=$i -Dout=out/test.outhyp erp.app.App >/dev/null 2>&1
  diff -wB $t.out out/test.outhyp >/dev/null 2>&1 || echo "FAIL $t"
done
```

- `tests/tests-EI` covers the intermediate delivery (A-01 to A-14); `tests/testsSub-EF` covers the final one (A-15 to A-25).
- `tests/tests-minimos` is our own suite: 13 tests (M-01 to M-13), one per essential rule, with expected values worked out by hand from the spec. Never regenerate an `.out` from the program's output. M-06 assumes `, ` separates product ids in an order summary, which the spec does not confirm.
- Run a suite in order, from a single directory: some tests open `.dat` files saved by earlier ones (all of A-02, and A-16-11/12). Such a test can fail when run alone.
- `runtests.sh` is the course's script. It expects the tests directly in `tests/*.in` and the classes compiled in place, so it does not work with the current layout.
- Only output written through the uilib `Display` is compared; `System.out` is ignored by the tests.

## Architecture

Three layers:

- `pt.tecnico.uilib`: the course's UI framework (menus, `Command`, `Form`, `Display`).
- `erp.app`: presentation. There is one subpackage per menu, each with a `Menu`, its `Do*` commands, and `Label`/`Prompt`/`Message` text.
- `erp.core`: domain. It must not reference `erp.app` or do any user interaction.

Course-provided files must not be changed, since the graders replace them: everything in `pt/`, `App`, every `Menu`, `Label`, `Prompt` and `Message`, and `erp.app.exception`. Commands whose `execute()` contains `//FIXME implement command` are skeleton stubs still to be written.

**Command flow.** A command reads its fields, calls the `ErpManager` facade, catches checked exceptions from `erp.core.exception`, and rethrows the matching one from `erp.app.exception`. `ProductNotSuppliedException` exists in both packages, so qualify it. On error a command must leave the state unchanged. Fields added with `addXField` in a command's constructor are read with `stringField(...)` and similar; with an explicit `Form`, read from that form object instead, because the command's own form does not have those fields.

**Facade and state.** `ErpManager` is the only entry point for `erp.app`. It owns the current `Erp` and the associated file name, and delegates to the package-private `Erp`, which holds the registries, id counters and date. Opening a file replaces the whole `Erp`. Basket menu commands are the exception in shape: they extend `BasketCommand`, whose receiver is the `Basket`, with the facade in `_manager`. `Basket`'s mutators are package-private, so changes still go through the facade.

**Persistence.** The state is saved by serializing `Erp`, so everything reachable from it must be `Serializable`. Every mutation must call `Erp.systemChanged()`; otherwise `save()` silently does nothing and opening a file does not offer to save. The `.import` text format is separate: `Parser` reads it at startup only, and registers entities through `ErpManager`.

**Extension points.** The spec requires new variants to need minimal changes, and the manual grade depends on it. Options shown in forms always come from the domain through the facade, never hard-coded in commands.
- Product types: `Product` subclasses, with a polymorphic recommended price, plus the `ProductType` enum.
- Search: `SearchCriteria` subclasses, listed in `Erp`.
- Extra services: one `ServiceDecorator` subclass per service (`Wrapping`, `GiftCard`) over a `Shipping` (a `TransportModality` is the base). `Erp` registers one unattached model of each by name, and `wrap(shipping)` creates the real decorator. `Basket.newShipping()` wraps them last-added first, because descriptions list services in reverse order of addition.
- Transport modalities: data, not code, loaded from `RATE` lines.
- Order splitting: `SplitStrategy` subclasses (`SingleOrderSplit`, `DeadlineSplit`), registered by name in `Erp`. `split` turns the purchase lines into groups, and `Purchase` makes one `Order` per group.
- Notifications: Observer + Strategy. `Erp.advanceDate` tells every `Order` about each new day; the order notifies its `OrderObserver`s (the `Client`, attached by `Purchase`), and the client forwards to its `NotificationMechanism`. `Inbox` is the default mechanism, and is emptied when shown.

**Stock and prices.** A `SuppliedProduct` links a `Company` and a `Product`, holding units and price factor, and is reachable from both. A national product's recommended price depends on its total units across all companies, so stock changes alter prices. A basket shows current prices and reserves no stock; a `Purchase` fixes the unit prices in its `PurchaseLine`s.

## Rules that are easy to get wrong

- The sale price (`SuppliedProduct.price()`) is the only rounded value in the system. Everything else is only formatted to two decimals.
- Use `String.format(Locale.US, ...)` for decimals. Price factors and customs taxes are printed as a plain `double` (`%s`), not with fixed decimals.
- Advancing N days must behave as advancing one day N times, so that notifications come out on the right day and in the right order.
- Public methods in `erp.core` must not return internal collections, or live views of them, to `erp.app`.
- Graders penalise non-private attributes, unauthorised `static`, `instanceof`/type-based branching, empty or generic `catch` blocks, and leftover files or commented-out code.
- The user wants simple code, meaning no lambdas or method references and no nested or anonymous classes; extra top-level classes for a proper design pattern are fine. Do not add comments, except Javadoc in `Erp.java` (it is graded) and the section separators used in `erp.core` classes (`//Constructor---`, `//Getters---`, `//---`). Keep the comments that already exist in other files. Commands that are not always available override `isValid()` (and `DoCheckout` also `isLast()`) instead of passing a predicate.
- Code style: tabs for indentation, and private attributes prefixed with `_`.
