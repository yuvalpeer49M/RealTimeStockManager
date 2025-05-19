public class DoubleKey<K extends Comparable,T extends Comparable> implements Comparable<DoubleKey<K, T>> {
    private K mainKey; // Use for price
    private T secondaryKey; // Use for stockId
    private boolean min; // To find the stock with the smallest stock ID but with the same price.
    private boolean max; // To find the stock with the biggest stock ID but with the same price.

    //Built in order to do second sort, first by price, second by stockId

    public DoubleKey(K mainKey, boolean min, boolean max) {
        this.mainKey = mainKey;
        this.secondaryKey = null;
        this.min = min;
        this.max = max;
    }
    public DoubleKey(K mainKey, T secondaryKey) {
        this.mainKey = mainKey;
        this.secondaryKey = secondaryKey;
        this.min = false;
        this.max = false;
    }
    public K getMainKey() {
        return mainKey;
    }
    public T getSecondaryKey() {
        return secondaryKey;
    }

    public boolean isMin() {
        return min;
    }
    public boolean isMax() {
        return max;
    }

    @Override
    public int compareTo(DoubleKey<K,T> other){
        int cmp = this.mainKey.compareTo(other.getMainKey());

        //Considering minimum and maximum values, if we have reached them,
        // we will know there is nothing smaller or larger than them, respectively.
        //Not for sentinel but for search
        if(cmp == 0){
            if(this.isMin() || other.isMax())
            {
                return -1;
            }else if(this.isMax() || other.isMin())
            {
                return 1;
            }
            return this.secondaryKey.compareTo(other.getSecondaryKey());
        }

        return cmp;
    }

    @Override
    public String toString() {
        return secondaryKey.toString();
    }
}
