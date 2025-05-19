public class Stock{

    private float stockPrice;
    private final String stockID;
    private TwoThreeTree<Long> changes; // Tree 2-3 to record all the changes of each stock

    public Stock(String stockID, long timeStamp, float stockPrice) {
        this.stockID = stockID;
        this.stockPrice = 0;
        this.changes = new TwoThreeTree<Long>();

        newChange(timeStamp,stockPrice);
    }
    public float getPrice() {
        return stockPrice;
    }

    public String getStockID() {
        return stockID;
    }

    public void newChange(long timeStamp,Float priceDifference){  // O(log(M stockId))
        this.stockPrice = this.stockPrice + priceDifference; // Updating the price
        Change c = new Change(timeStamp, priceDifference); // Build new change
        Leaf<Long, Change> leaf  = new Leaf<>(timeStamp,c); // Build new leaf in the change tree
        this.changes.insert(leaf); // O(log(M stockId))
    }

    public void removeChange(long timestamp){ // O(log(M stockId))
        Leaf<Long, Change> leafToDelete  = this.changes.search(timestamp);// O(log(M stockId))

        //The first change must not be deleted, also if there is no such change
        if((this.changes.minimum().compareKey(timestamp) == 0)||(leafToDelete == null)){// O(log(M stockId))
            throw new IllegalArgumentException();
        }

        Change c = leafToDelete.getData();

        this.stockPrice = this.stockPrice - c.getPriceDifference(); // Updating the price
        this.changes.delete(leafToDelete); // O(log(M stockId))
    }
}
