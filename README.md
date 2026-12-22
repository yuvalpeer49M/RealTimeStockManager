# Real-Time Stock Manager

A stock management system in Java, built on nested 2-3 trees
and implemented without external libraries.

## Features
- Add and remove stocks
- Timestamped price updates, with removal of past updates
- Current price lookup
- Price range queries: count the stocks in a range, or list them ordered by price

## Design
Two 2-3 trees index the stocks, one by ID and one by price (ties broken by ID).
Each stock also holds its own 2-3 tree of price changes, keyed by timestamp.

| Operation | Time complexity |
|---|---|
| Remove a stock, get its price | O(log N) |
| Add a stock | O(log N) |
| Update a price, remove a past update | O(log N + log M) |
| Count stocks in a price range | O(log N) |
| List stocks in a price range | O(log N + K) |

N = number of stocks, M = number of price changes for the stock, K = number of results.

## Main files
- `StockManager.java`: the system's main class
- `TwoThreeTree.java`: the 2-3 tree implementation
- `Stock.java`: a stock and its price history

## Tests
`StockManagerTest.java` checks every operation, edge cases, all small insert and
remove orders, and random operations compared with a simple model.

```
javac *.java
java StockManagerTest
```
