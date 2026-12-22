import java.util.*;

/**
 * Tests for the stock manager and its 2-3 tree. Plain Java, no libraries needed.
 *
 * Run everything:          java StockManagerTest
 * Choose the random part:  java StockManagerTest [first seed] [rounds per mix]
 * Only the random part:    java StockManagerTest [first seed] [rounds per mix] random
 */
public class StockManagerTest {

    private static final int STEPS_PER_ROUND = 400;
    private static int passed = 0;
    private static int failed = 0;
    private static long randomSteps = 0;

    public static void main(String[] args) {
        long firstSeed = args.length > 0 ? Long.parseLong(args[0]) : 0;
        int rounds = args.length > 1 ? Integer.parseInt(args[1]) : 100;
        boolean randomOnly = args.length > 2 && args[2].equals("random");

        if (!randomOnly) {
            // Each operation
            test("add and get price", StockManagerTest::addAndGetPrice);
            test("remove stock", StockManagerTest::removeStock);
            test("update price up and down", StockManagerTest::updatePrice);
            test("remove a past update", StockManagerTest::removePastUpdate);
            test("updates out of time order", StockManagerTest::updatesOutOfOrder);

            // Edge cases
            test("empty system", StockManagerTest::emptySystem);
            test("single stock", StockManagerTest::singleStock);
            test("remove all, then add again", StockManagerTest::removeAllThenAddAgain);
            test("a re-added stock has no old history", StockManagerTest::readdedStockHasNoHistory);
            test("equal prices are ordered by ID", StockManagerTest::equalPrices);
            test("range bounds are inclusive", StockManagerTest::inclusiveBounds);

            // Invalid input: must be rejected and must change nothing
            test("invalid add", StockManagerTest::invalidAdd);
            test("invalid remove and get", StockManagerTest::invalidRemoveAndGet);
            test("invalid update", StockManagerTest::invalidUpdate);
            test("invalid removal of an update", StockManagerTest::invalidRemoveTimestamp);
            test("invalid range", StockManagerTest::invalidRange);

            // Bugs that were fixed
            test("regression: list is right after the tree shrinks", StockManagerTest::regressionStaleLinks);
            test("regression: failed removal keeps the stock", StockManagerTest::regressionLostStock);

            // Every order of a small number of stocks
            test("exhaustive: all add orders, remove each one (n <= 7)", StockManagerTest::exhaustiveRemoveOne);
            test("exhaustive: all add and remove orders (n <= 6)", StockManagerTest::exhaustiveRemoveAll);

            // Large input
            test("load: tree with 100,000 keys", StockManagerTest::loadTree);
            test("load: manager with 100,000 stocks", StockManagerTest::loadManager);
        }

        // Random operations, compared with a simple model. Arguments:
        // number of IDs, highest price, then weights: add, update, remove update, remove stock, invalid
        test("random: balanced", () -> randomMix(firstSeed, rounds, 60, 100, 30, 35, 15, 10, 10));
        test("random: many removals", () -> randomMix(firstSeed, rounds, 40, 100, 40, 10, 5, 40, 5));
        test("random: many equal prices", () -> randomMix(firstSeed, rounds, 60, 4, 35, 30, 10, 20, 5));
        test("random: few stocks, many updates", () -> randomMix(firstSeed, rounds, 4, 100, 5, 55, 35, 1, 4));
        test("random: many invalid requests", () -> randomMix(firstSeed, rounds, 30, 50, 20, 20, 10, 10, 40));
        test("random: tree structure", () -> randomTree(firstSeed, rounds));

        System.out.printf("%n%d passed, %d failed, %,d random steps%n", passed, failed, randomSteps);
        if (failed > 0) System.exit(1);
    }

    // ---------------------------------------------------------------- each operation

    private static void addAndGetPrice() {
        StockManager m = managerWith("B", 20, "A", 10, "C", 30);
        price(m, "A", 10);
        price(m, "B", 20);
        price(m, "C", 30);
        range(m, 0, 100, "A", "B", "C");
    }

    private static void removeStock() {
        StockManager m = managerWith("A", 10, "B", 20, "C", 30);
        m.removeStock("B");
        range(m, 0, 100, "A", "C");
        rejects("price of a removed stock", () -> m.getStockPrice("B"));
    }

    private static void updatePrice() {
        StockManager m = managerWith("A", 10, "B", 20);
        m.updateStock("A", 100, 15f);
        price(m, "A", 25);
        range(m, 0, 100, "B", "A");
        m.updateStock("A", 101, -20f);
        price(m, "A", 5);
        range(m, 0, 100, "A", "B");
    }

    private static void removePastUpdate() {
        StockManager m = managerWith("A", 10, "B", 20);
        m.updateStock("A", 100, 15f);
        m.updateStock("A", 101, 3f);
        m.removeStockTimestamp("A", 100);
        price(m, "A", 13);
        range(m, 0, 100, "A", "B");
        rejects("removing the same update twice", () -> m.removeStockTimestamp("A", 100));
        price(m, "A", 13);
    }

    private static void updatesOutOfOrder() {
        StockManager m = new StockManager();
        m.initStocks();
        m.addStock("A", 1, 10f);
        long[] times = {50, 10, 40, 20, 30};
        for (long t : times) m.updateStock("A", t, (float) t);
        price(m, "A", 160);
        for (long t : new long[]{30, 50, 10, 20, 40}) m.removeStockTimestamp("A", t);
        price(m, "A", 10);
        range(m, 10, 10, "A");
    }

    // ---------------------------------------------------------------- edge cases

    private static void emptySystem() {
        StockManager m = managerWith();
        range(m, 0, 100);
        range(m, -5, -5);
    }

    private static void singleStock() {
        StockManager m = managerWith("A", 10);
        range(m, 0, 9);
        range(m, 10, 10, "A");
        range(m, 11, 100);
        m.removeStock("A");
        range(m, 0, 100);
    }

    private static void removeAllThenAddAgain() {
        StockManager m = managerWith();
        for (int round = 0; round < 5; round++) {
            for (int i = 0; i < 20; i++) m.addStock(id(i), i + 1, (float) (i + 1));
            check(m.getAmountStocksInPriceRange(0f, 100f) == 20, "expected 20 stocks in round " + round);
            for (int i = 0; i < 20; i++) m.removeStock(id(round % 2 == 0 ? i : 19 - i));
            range(m, 0, 100);
        }
    }

    private static void readdedStockHasNoHistory() {
        StockManager m = managerWith("A", 10);
        m.updateStock("A", 100, 5f);
        m.removeStock("A");
        m.addStock("A", 200, 7f);
        price(m, "A", 7);
        rejects("removing an update from before the re-add", () -> m.removeStockTimestamp("A", 100));
        range(m, 7, 7, "A");
    }

    private static void equalPrices() {
        StockManager m = managerWith("D", 10, "B", 10, "E", 10, "A", 10, "C", 10, "Z", 9, "0", 11);
        range(m, 10, 10, "A", "B", "C", "D", "E");
        range(m, 9, 11, "Z", "A", "B", "C", "D", "E", "0");
        m.removeStock("C");
        range(m, 10, 10, "A", "B", "D", "E");
    }

    private static void inclusiveBounds() {
        StockManager m = managerWith("A", 10, "B", 20, "C", 30, "D", 40);
        range(m, 20, 30, "B", "C");
        range(m, 10, 40, "A", "B", "C", "D");
        range(m, 11, 19);
        range(m, 40, 40, "D");
        range(m, 41, 99);
        range(m, 0, 9);
    }

    // ---------------------------------------------------------------- invalid input

    private static void invalidAdd() {
        StockManager m = managerWith("A", 10, "B", 20);
        rejectsUnchanged(m, "duplicate ID", () -> m.addStock("A", 100, 50f), "A", "B");
        rejectsUnchanged(m, "price 0", () -> m.addStock("C", 100, 0f), "A", "B");
        rejectsUnchanged(m, "negative price", () -> m.addStock("C", 100, -1f), "A", "B");
        m.addStock("C", 100, 5f); // the rejected ID is still free
        range(m, 0, 100, "C", "A", "B");
    }

    private static void invalidRemoveAndGet() {
        StockManager m = managerWith("A", 10, "B", 20);
        rejectsUnchanged(m, "remove a missing stock", () -> m.removeStock("X"), "A", "B");
        rejectsUnchanged(m, "price of a missing stock", () -> m.getStockPrice("X"), "A", "B");
    }

    private static void invalidUpdate() {
        StockManager m = managerWith("A", 10, "B", 20);
        rejectsUnchanged(m, "difference 0", () -> m.updateStock("A", 100, 0f), "A", "B");
        rejectsUnchanged(m, "update a missing stock", () -> m.updateStock("X", 100, 5f), "A", "B");
        rejectsUnchanged(m, "the rejected update was not stored", () -> m.removeStockTimestamp("A", 100), "A", "B");
    }

    private static void invalidRemoveTimestamp() {
        StockManager m = managerWith("A", 10, "B", 20); // timestamps 1 and 2
        rejectsUnchanged(m, "missing stock", () -> m.removeStockTimestamp("X", 1), "A", "B");
        rejectsUnchanged(m, "missing timestamp", () -> m.removeStockTimestamp("A", 999), "A", "B");
        rejectsUnchanged(m, "first price", () -> m.removeStockTimestamp("A", 1), "A", "B");
    }

    private static void invalidRange() {
        StockManager m = managerWith("A", 10, "B", 20);
        rejectsUnchanged(m, "count with a reversed range", () -> m.getAmountStocksInPriceRange(20f, 10f), "A", "B");
        rejectsUnchanged(m, "list with a reversed range", () -> m.getStocksInPriceRange(20f, 10f), "A", "B");
    }

    // ---------------------------------------------------------------- regressions

    /** delete() used to return early when the root shrank, so the leaf links kept the removed stock. */
    private static void regressionStaleLinks() {
        StockManager m = managerWith("A", 10, "B", 20, "C", 30, "D", 40, "E", 50, "F", 60);
        m.removeStock("B");
        range(m, 0, 100, "A", "C", "D", "E", "F");
    }

    /** A rejected removeStockTimestamp() used to drop the stock from the price tree. */
    private static void regressionLostStock() {
        StockManager m = managerWith("A", 10);
        rejects("missing timestamp", () -> m.removeStockTimestamp("A", 999));
        range(m, 0, 100, "A");
        m.updateStock("A", 100, 1f);
        price(m, "A", 11);
    }

    // ---------------------------------------------------------------- exhaustive

    private static void exhaustiveRemoveOne() {
        for (int n = 1; n <= 7; n++) {
            for (int[] order : permutations(n)) {
                for (int removed = 0; removed < n; removed++) {
                    StockManager m = new StockManager();
                    for (int i : order) m.addStock(id(i), i + 1, (float) (i + 1));
                    m.removeStock(id(removed));
                    List<String> expected = new ArrayList<>();
                    for (int i = 0; i < n; i++) if (i != removed) expected.add(id(i));
                    compareRange(m, 0, 100, expected, "added " + Arrays.toString(order) + ", removed " + removed);
                }
            }
        }
    }

    private static void exhaustiveRemoveAll() {
        for (int n = 1; n <= 6; n++) {
            List<int[]> orders = permutations(n);
            for (int[] addOrder : orders) {
                for (int[] removeOrder : orders) {
                    TwoThreeTree<Integer> tree = new TwoThreeTree<>();
                    TreeSet<Integer> expected = new TreeSet<>();
                    for (int k : addOrder) {
                        tree.insert(new Leaf<Integer, String>(k, ""));
                        expected.add(k);
                    }
                    checkTree(tree, expected);
                    for (int k : removeOrder) {
                        tree.delete(tree.search(k));
                        expected.remove(k);
                        try {
                            checkTree(tree, expected);
                        } catch (AssertionError e) {
                            throw new AssertionError("added " + Arrays.toString(addOrder) + ", removing "
                                    + Arrays.toString(removeOrder) + " up to " + k + ": " + e.getMessage());
                        }
                    }
                }
            }
        }
    }

    // ---------------------------------------------------------------- load

    private static void loadTree() {
        int n = 100_000;
        List<Integer> ascending = new ArrayList<>();
        for (int i = 0; i < n; i++) ascending.add(i);
        List<Integer> descending = new ArrayList<>(ascending);
        Collections.reverse(descending);
        List<Integer> shuffled = new ArrayList<>(ascending);
        Collections.shuffle(shuffled, new Random(1));

        for (List<Integer> order : List.of(ascending, descending, shuffled)) {
            TwoThreeTree<Integer> tree = new TwoThreeTree<>();
            for (int k : order) tree.insert(new Leaf<Integer, String>(k, ""));
            TreeSet<Integer> expected = new TreeSet<>(order);
            checkTree(tree, expected);
            for (int k : order.subList(0, n / 2)) {
                tree.delete(tree.search(k));
                expected.remove(k);
            }
            checkTree(tree, expected);
        }
    }

    private static void loadManager() {
        int n = 100_000;
        Random random = new Random(2);
        Model model = new Model();
        StockManager m = new StockManager();
        long start = System.nanoTime();
        for (int i = 0; i < n; i++) {
            int p = 1 + random.nextInt(n);
            m.addStock(id(i), 1, (float) p);
            model.add(id(i), 1, p);
        }
        start = lap("add", n, start);
        for (int i = 0; i < n; i++) {
            int d = 1 + random.nextInt(1000);
            m.updateStock(id(i), 2, (float) d);
            model.update(id(i), 2, d);
        }
        start = lap("update", n, start);
        for (int i = 0; i < n; i++) m.getAmountStocksInPriceRange((float) (i / 2), (float) i);
        lap("count", n, start);
        compareRange(m, 0, 2 * n, model.inRange(0, 2 * n), "after updates");

        start = System.nanoTime();
        for (int i = 0; i < n; i += 2) {
            m.removeStock(id(i));
            model.removeStock(id(i));
        }
        lap("remove", n / 2, start);
        compareRange(m, 0, 2 * n, model.inRange(0, 2 * n), "after removals");
        for (int i = 0; i < 50; i++) {
            int low = random.nextInt(n);
            int high = low + random.nextInt(n);
            compareRange(m, low, high, model.inRange(low, high), "random range");
        }
        for (int i = 1; i < n; i += 2) price(m, id(i), model.price(id(i)));
    }

    /** Prints the time for information only. A slow computer never fails the test. */
    private static long lap(String name, int count, long start) {
        long now = System.nanoTime();
        System.out.printf("        %-6s %,d stocks: %d ms%n", name, count, (now - start) / 1_000_000);
        return System.nanoTime();
    }

    // ---------------------------------------------------------------- random

    /** The simple, slow and obviously correct version: every stock is a map from timestamp to change. */
    private static class Model {
        final Map<String, TreeMap<Long, Integer>> changes = new HashMap<>();
        final Map<String, Integer> prices = new HashMap<>();

        void add(String id, long time, int price) {
            changes.put(id, new TreeMap<>(Map.of(time, price)));
            prices.put(id, price);
        }

        void update(String id, long time, int difference) {
            changes.get(id).put(time, difference);
            prices.merge(id, difference, Integer::sum);
        }

        void removeUpdate(String id, long time) {
            prices.merge(id, -changes.get(id).remove(time), Integer::sum);
        }

        void removeStock(String id) {
            changes.remove(id);
            prices.remove(id);
        }

        int price(String id) {
            return prices.get(id);
        }

        List<String> inRange(int low, int high) {
            List<String> result = new ArrayList<>();
            for (Map.Entry<String, Integer> e : prices.entrySet()) {
                if (e.getValue() >= low && e.getValue() <= high) result.add(e.getKey());
            }
            result.sort(Comparator.comparing((String s) -> prices.get(s)).thenComparing(Comparator.naturalOrder()));
            return result;
        }
    }

    private static void randomMix(long firstSeed, int rounds, int ids, int maxPrice,
                                  int add, int update, int removeUpdate, int removeStock, int invalid) {
        int total = add + update + removeUpdate + removeStock + invalid;
        for (long seed = firstSeed; seed < firstSeed + rounds; seed++) {
            Random random = new Random(seed);
            StockManager m = new StockManager();
            Model model = new Model();
            for (int step = 0; step < STEPS_PER_ROUND; step++) {
                String action = "";
                try {
                    // Unique timestamps, in random order
                    long time = 1000L * (1 + random.nextInt(1000)) + step;
                    List<String> existing = new ArrayList<>(model.prices.keySet());
                    Collections.sort(existing);
                    int pick = random.nextInt(total);

                    if (existing.isEmpty() || pick < add) {
                        String id = id(random.nextInt(ids));
                        int p = 1 + random.nextInt(maxPrice);
                        action = "add " + id + " " + p;
                        if (model.prices.containsKey(id)) {
                            rejects(action, () -> m.addStock(id, time, (float) p));
                        } else {
                            m.addStock(id, time, (float) p);
                            model.add(id, time, p);
                        }
                    } else {
                        String id = existing.get(random.nextInt(existing.size()));
                        TreeMap<Long, Integer> history = model.changes.get(id);
                        if (pick < add + update) {
                            // Keeps the price positive: what a negative price means is not defined
                            int d = 1 + random.nextInt(maxPrice) - model.price(id);
                            if (d == 0) d = 1;
                            action = "update " + id + " by " + d + " at " + time;
                            m.updateStock(id, time, (float) d);
                            model.update(id, time, d);
                        } else if (pick < add + update + removeUpdate) {
                            List<Long> times = new ArrayList<>(history.keySet());
                            long t = times.get(random.nextInt(times.size()));
                            action = "remove update " + id + " at " + t;
                            if (t == history.firstKey()) {
                                rejects(action, () -> m.removeStockTimestamp(id, t));
                            } else {
                                m.removeStockTimestamp(id, t);
                                model.removeUpdate(id, t);
                            }
                        } else if (pick < add + update + removeUpdate + removeStock) {
                            action = "remove " + id;
                            m.removeStock(id);
                            model.removeStock(id);
                        } else {
                            action = "invalid request on " + id;
                            switch (random.nextInt(6)) {
                                case 0 -> rejects(action, () -> m.removeStockTimestamp(id, -1));
                                case 1 -> rejects(action, () -> m.removeStockTimestamp(id, history.firstKey()));
                                case 2 -> rejects(action, () -> m.updateStock(id, time, 0f));
                                case 3 -> rejects(action, () -> m.addStock(id, time, 5f));
                                case 4 -> rejects(action, () -> m.removeStock("missing"));
                                default -> rejects(action, () -> m.getStocksInPriceRange(5f, 4f));
                            }
                        }
                    }

                    for (String id : model.prices.keySet()) price(m, id, model.price(id));
                    compareRange(m, -1_000_000, 1_000_000, model.inRange(-1_000_000, 1_000_000), "all stocks");
                    int low = random.nextInt(maxPrice + 2) - 1;
                    int high = low + random.nextInt(maxPrice + 1);
                    compareRange(m, low, high, model.inRange(low, high), "random range");
                    randomSteps++;
                } catch (RuntimeException | AssertionError e) {
                    throw new AssertionError("seed " + seed + ", step " + step + " (" + action + "): " + e, e);
                }
            }
        }
    }

    private static void randomTree(long firstSeed, int rounds) {
        for (long seed = firstSeed; seed < firstSeed + rounds; seed++) {
            Random random = new Random(seed);
            TwoThreeTree<Integer> tree = new TwoThreeTree<>();
            TreeSet<Integer> expected = new TreeSet<>();
            for (int step = 0; step < STEPS_PER_ROUND; step++) {
                // Grows for a while, then shrinks for a while
                int k = random.nextInt(150);
                boolean growing = (step / 100) % 2 == 0;
                if (!growing && !expected.isEmpty() && random.nextInt(4) > 0) {
                    Integer near = expected.ceiling(k);
                    k = near != null ? near : expected.first();
                }
                try {
                    if (expected.contains(k)) {
                        if (!growing || random.nextInt(4) == 0) {
                            tree.delete(tree.search(k));
                            expected.remove(k);
                        }
                    } else {
                        check(tree.search(k) == null, "found a key that is not in the tree: " + k);
                        tree.insert(new Leaf<Integer, String>(k, ""));
                        expected.add(k);
                    }
                    checkTree(tree, expected);
                    randomSteps++;
                } catch (RuntimeException | AssertionError e) {
                    throw new AssertionError("seed " + seed + ", step " + step + " (key " + k + "): " + e, e);
                }
            }
        }
    }

    // ---------------------------------------------------------------- tree structure

    private static void checkTree(TwoThreeTree<Integer> tree, SortedSet<Integer> expected) {
        check(tree.getRoot().getParent() == null, "the root has a parent");
        List<Node<Integer>> leaves = new ArrayList<>();
        int height = checkNode(tree.getRoot(), leaves);
        int limit = (int) Math.ceil(Math.log(expected.size() + 2) / Math.log(2)) + 1;
        check(height <= limit, "height " + height + " is over " + limit + " for " + expected.size() + " keys");

        // The first and last leaves are the sentinels
        check(leaves.size() == expected.size() + 2, "expected " + expected.size() + " keys, got " + (leaves.size() - 2));
        check(leaves.get(0).isMinSentinel(), "the first leaf is not the minimum sentinel");
        check(leaves.get(leaves.size() - 1).isMaxSentinel(), "the last leaf is not the maximum sentinel");

        int i = 1;
        for (int key : expected) {
            Leaf<Integer, ?> leaf = (Leaf<Integer, ?>) leaves.get(i);
            check(leaf.getKey() == key, "expected key " + key + ", got " + leaf.getKey());
            check(leaf.getPrevious() == (i == 1 ? null : leaves.get(i - 1)), "wrong previous link at key " + key);
            check(leaf.getNext() == (i == expected.size() ? null : leaves.get(i + 1)), "wrong next link at key " + key);
            i++;
        }
    }

    /** Checks a subtree, adds its leaves from left to right and returns its height. */
    private static int checkNode(Node<Integer> node, List<Node<Integer>> leaves) {
        if (node.isLeaf()) {
            boolean sentinel = node.isMinSentinel() || node.isMaxSentinel();
            check(node.getSize() == (sentinel ? 0 : 1), "wrong leaf size");
            leaves.add(node);
            return 0;
        }
        check(node.getLeft() != null && node.getMiddle() != null, "a node has fewer than 2 children");
        int firstLeaf = leaves.size();
        int height = -1;
        int size = 0;
        for (Node<Integer> child : Arrays.asList(node.getLeft(), node.getMiddle(), node.getRight())) {
            if (child == null) continue;
            check(child.getParent() == node, "wrong parent pointer");
            int h = checkNode(child, leaves);
            check(height == -1 || height == h, "leaves at different depths");
            height = h;
            size += child.getSize();
        }
        check(node.getSize() == size, "wrong size: " + node.getSize() + " instead of " + size);

        // The key of a node is its largest leaf. A new, empty tree does not mark its root yet.
        Node<Integer> last = leaves.get(leaves.size() - 1);
        if (leaves.size() - firstLeaf > 2 || !leaves.get(firstLeaf).isMinSentinel() || !last.isMaxSentinel()) {
            check(node.isMaxSentinel() == last.isMaxSentinel(), "wrong maximum mark");
            check(Objects.equals(node.getKey(), last.getKey()), "wrong key: " + node.getKey() + " instead of " + last.getKey());
        }
        return height + 1;
    }

    // ---------------------------------------------------------------- helpers

    private static void test(String name, Runnable body) {
        long start = System.nanoTime();
        try {
            body.run();
            passed++;
            System.out.printf("PASS    %s (%d ms)%n", name, (System.nanoTime() - start) / 1_000_000);
        } catch (RuntimeException | AssertionError e) {
            failed++;
            System.out.printf("FAIL    %s%n        %s%n", name, e);
        }
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    /** Builds a manager from pairs of ID and price. The timestamps are 1, 2, 3... */
    private static StockManager managerWith(Object... idsAndPrices) {
        StockManager m = new StockManager();
        m.initStocks();
        for (int i = 0; i < idsAndPrices.length; i += 2) {
            m.addStock((String) idsAndPrices[i], i / 2 + 1, (float) (int) idsAndPrices[i + 1]);
        }
        return m;
    }

    private static void price(StockManager m, String id, int expected) {
        float actual = m.getStockPrice(id);
        check(actual == expected, "price of " + id + ": expected " + expected + ", got " + actual);
    }

    private static void range(StockManager m, int low, int high, String... expected) {
        compareRange(m, low, high, Arrays.asList(expected), "range");
    }

    private static void compareRange(StockManager m, int low, int high, List<String> expected, String context) {
        List<String> actual = Arrays.asList(m.getStocksInPriceRange((float) low, (float) high));
        int count = m.getAmountStocksInPriceRange((float) low, (float) high);
        if (count != expected.size()) {
            throw new AssertionError(context + " [" + low + ", " + high + "]: expected count " + expected.size() + ", got " + count);
        }
        if (!actual.equals(expected)) {
            throw new AssertionError(context + " [" + low + ", " + high + "]: expected "
                    + shorten(expected) + ", got " + shorten(actual));
        }
    }

    private static String shorten(List<String> list) {
        return list.size() <= 20 ? list.toString() : list.subList(0, 20) + "... (" + list.size() + ")";
    }

    private static void rejects(String what, Runnable action) {
        try {
            action.run();
        } catch (IllegalArgumentException e) {
            return;
        }
        throw new AssertionError("not rejected: " + what);
    }

    /** For managers that start with A = 10 and B = 20. */
    private static void rejectsUnchanged(StockManager m, String what, Runnable action, String... stocks) {
        rejects(what, action);
        price(m, "A", 10);
        price(m, "B", 20);
        compareRange(m, -1000, 1000, Arrays.asList(stocks), "after rejecting " + what);
    }

    private static String id(int i) {
        return String.format("S%06d", i);
    }

    private static List<int[]> permutations(int n) {
        List<int[]> result = new ArrayList<>();
        permute(new int[n], new boolean[n], 0, result);
        return result;
    }

    private static void permute(int[] current, boolean[] used, int position, List<int[]> result) {
        if (position == current.length) {
            result.add(current.clone());
            return;
        }
        for (int i = 0; i < used.length; i++) {
            if (used[i]) continue;
            used[i] = true;
            current[position] = i;
            permute(current, used, position + 1, result);
            used[i] = false;
        }
    }
}
