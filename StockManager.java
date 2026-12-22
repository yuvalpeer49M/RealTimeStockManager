public class StockManager {

    private TwoThreeTree<String> treeByName;
    private TwoThreeTree<DoubleKey<Float, String>> treeByPrice;

    public StockManager() {
        this.treeByName = new TwoThreeTree<>();
        this.treeByPrice = new TwoThreeTree<>();
    }

    /**
     * Q1
     * 'Initializes' our stock system
     * Runtime: O(1)
     */
    public void initStocks() {
        //return new StockManager();//O(1)
        return;
    }

    /**
     * Q2
     * Adds a stock to our stock system
     * Parameters:
     * String stockID - the stock ID
     * long timestamp - the timestamp of the addition of the timestamp
     * Float price - the intial price of the stock in time of timestamp
     * Runtime: O(1)
     */
    public void addStock(String stockID, long timestamp, Float price) {
        if ((treeByName.search(stockID) != null) || (price <= 0)) {
            throw new IllegalArgumentException();
        }

        Stock stock = new Stock(stockID, timestamp, price);
        Leaf<String, Stock> byName = new Leaf<>(stockID, stock);

        DoubleKey<Float, String> byPriceKey = new DoubleKey<>(price, stockID); //creating new doubleKey
        Leaf<DoubleKey<Float, String>, Stock> byPrice = new Leaf<>(byPriceKey, stock); //creating leaf with doubleKey as key

        this.treeByName.insert(byName);
        this.treeByPrice.insert(byPrice);
    }


    /**
     * Q3
     * Removes a stock from our stock system
     * Parameters:
     * String stockID - the stock ID of the stock we want to delete
     * Runtime: O(Log(n))
     */
    public void removeStock(String stockId) {
        Leaf<String, Stock> sName = findStockLeaf(stockId);
        this.treeByName.delete(sName); //deleting from name tree

        Float stockPrice = sName.getData().getPrice(); //getting the stocks price to search for it in the price tree

        //Finding the node we want to delete in the price tree
        Leaf<DoubleKey<Float, String>, Stock> sPrice = findStockLeaf(stockPrice, stockId);
        this.treeByPrice.delete(sPrice); //deleting from price tree
    }


    /**
     * Q4
     * Gets a stockID, timestamp and the new price difference from last price and updates the stock accordingly
     * exmaple: stock A price was 3 in most recent timestamp, after updateStock("A", new timestamp, 2) the price will be 5
     * Parameters:
     * String stockID - the stock ID
     * long timestamp - the timestamp of the new update
     * Float price - the price difference from the last updated price
     * Runtime: O(Log(n) + Log(Mstockid))
     */
    public void updateStock(String stockID, long timestamp, Float priceDifference) {// O( log(N) +  log(MstockId) )
        if (priceDifference == 0) throw new IllegalArgumentException();

        Leaf<String, Stock> stockLeafByName = findStockLeaf(stockID); //getting the leaf of the stock in name tree -  O(log(n))
        Stock stockToChange = stockLeafByName.getData();// convert to Stock
        Leaf<DoubleKey<Float, String>, Stock> stockLeafByPrice = findStockLeaf(stockToChange.getPrice(), stockID); //getting the leaf of the stock in price tree - O(log(n))

        this.treeByPrice.delete(stockLeafByPrice);//O(log(n)) , in order to insert in a proper place later

        stockToChange.newChange(timestamp, priceDifference); // change the price of the stock and insert "new change" - O(log(MstockId))
        stockLeafByPrice.setKey(new DoubleKey<>(stockToChange.getPrice(), stockID));

        this.treeByPrice.insert(stockLeafByPrice);// insert in a proper place -  O(log(n))
    }

    /**
     * Q5
     * Gets a stockID and returns its updated price
     * Parameters:
     * String stockID - the stock ID
     * Runtime: O(Log(n))
     */
    public Float getStockPrice(String stockID) { // O(log(N))
        Leaf<String, Stock> stockLeafByName = findStockLeaf(stockID); //getting the leaf of the stock in name tree -  O(log(n))
        return stockLeafByName.getData().getPrice();
    }

    /**
     * Q6
     * Gets a stockID and timestamp and deletes the update that happened in the timestamp and updates price accordingly
     * exmaple: (from last exmaple) stock A price was 5 in most recent timestamp, after removeStockTimestamp("A", last time stamp) the price will be 2
     * Parameters:
     * String stockID - the stock ID
     * long timestamp - the timestamp of the update we want to delete
     * Runtime: O(Log(n) +Log(Mstockid) )
     */
    public void removeStockTimestamp(String stockID, long timestamp) {
        Leaf<String, Stock> stockLeafByName = findStockLeaf(stockID); //getting the leaf of the stock in name tree -  O(log(n))

        Stock stockToChange = stockLeafByName.getData();  // convert to Stock
        Leaf<DoubleKey<Float, String>, Stock> stockLeafByPrice = findStockLeaf(stockToChange.getPrice(), stockID); //getting the leaf of the stock in price tree - O(log(n))

        stockToChange.removeChange(timestamp); // throws if the update cannot be removed, so it must run before the price tree is changed

        this.treeByPrice.delete(stockLeafByPrice);//O(log(n)) , in order to insert in a proper place later

        stockLeafByPrice.setKey(new DoubleKey<>(stockToChange.getPrice(), stockID));
        this.treeByPrice.insert(stockLeafByPrice);// insert in a proper place -  O(log(n))
    }

    /**
     * Q7
     * Gets two prices and returns the number of stocks that are between those prices (including equal to those prices)
     * Parameters:
     * price1 - the first price (minimum)
     * price2 - the second price(maximum)
     * Runtime: O(Log(n))
     */
    public int getAmountStocksInPriceRange(Float price1, Float price2) {
        if (price2 < price1) throw new IllegalArgumentException();
        return this.treeByPrice.amountInRange(new DoubleKey<>(price1,true,false) , new DoubleKey<>(price2, false, true));
    }

    /**
     * Q8
     * Gets two prices and returns array of strings of the names of the stocks that are between those prices by order of their prices smallest to biggest
     * Parameters:
     * price1 - the first price (minimum)
     * price2 - the second price(maximum)
     * Runtime: O(Log(n) + K)
     */
    public String[] getStocksInPriceRange(Float price1, Float price2) {
        if (price2 < price1) throw new IllegalArgumentException();
        return treeByPrice.getKeysInRange(new DoubleKey<>(price1,true,false) , new DoubleKey<>(price2, false, true));
    }

    /**
     * Helper function
     * Gets a stockID of a stock and returns its leaf in the name tree (null if does not exist)
     * Parameters:
     * String stockID - the stock ID of the stock we want to search for
     * Runtime: O(Log(n))
     */
    private Leaf<String, Stock> findStockLeaf(String stockID) { // THROWS EXCEPTION - O(log(N)
        Leaf<String, Stock> sName = this.treeByName.search(stockID); // O(lon(n))
        if (sName == null) {
            throw new IllegalArgumentException();//Stock is not exists
        }
        return sName;
    }

    /**
     * Helper function
     * Gets a stockID and price of a stock and returns its leaf in the price tree (null if does not exist)
     * Parameters:
     * String stockID - the stock ID of the stock we want to search for
     * Float price - the price of the function we want to look for
     * Runtime: O(Log(n))
     */
    private Leaf<DoubleKey<Float, String>, Stock> findStockLeaf(Float price, String stockID) { // THROWS EXCEPTION - O(log(N)
        DoubleKey<Float, String> byPriceKey = new DoubleKey<>(price, stockID); //creating a <Float,String> double key to search for in price tree
        Leaf<DoubleKey<Float, String>, Stock> sPrice = this.treeByPrice.search(byPriceKey); // O(lon(n))
        if (sPrice == null) {
            throw new IllegalArgumentException();//Stock is not exists
        }
        return sPrice;
    }
}
