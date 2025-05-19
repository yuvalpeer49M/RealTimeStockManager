public class Leaf<K extends Comparable<K>, D> extends Node<K> {
    private D data;
    private Leaf<K,D> next;
    private Leaf<K,D> previous;


    public Leaf(K key, D data) {
        super(key, null, null, null, null , false,false,1);
        this.data = data;
        this.next = null;
        this.previous = null;
    }

    public D getData() {
        return data;
    }

    public void setData(D data) {
        this.data = data;
    }

    public void setNext(Leaf<K,D> next) {
        this.next = next;
    }

    public void setPrevious(Leaf<K,D> previous) {
        this.previous = previous;
    }

    public Leaf<K,D> getNext(){
        return this.next;
    }

    public Leaf<K,D> getPrevious(){
        return this.previous;
    }

}
