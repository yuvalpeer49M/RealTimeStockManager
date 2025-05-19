public class Change{

    private long timeStamp;
    private float priceDifference;

    //Constructor
    public Change(long timeStamp, float priceDifference) {
        this.timeStamp = timeStamp;
        this.priceDifference = priceDifference;
    }

    public float getPriceDifference() {
        return priceDifference;
    }
}
