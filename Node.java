public class Node<K extends Comparable<K>> {
    private K key;
    private Node<K> left;
    private Node<K> middle;
    private Node<K> right;
    private Node<K> parent;
    private int size; // In order to store the number of leaves beneath it.
    private boolean minSentinel;
    private boolean maxSentinel;

    public Node(K key, Node<K> left, Node<K> middle, Node<K> right, Node<K> parent) {
        this(key, left, middle, right, parent, false, false);
    }

    public Node(K key, Node<K> left, Node<K> middle, Node<K> right, Node<K> parent, boolean minSentinel, boolean maxSentinel) {
        this.key = key;
        this.left = left;
        this.middle = middle;
        this.right = right;
        this.parent = parent;
        this.minSentinel = minSentinel;
        this.maxSentinel = maxSentinel;
        this.size = 0;
    }

    public Node(K key, Node<K> left, Node<K> middle, Node<K> right, Node<K> parent, boolean minSentinel, boolean maxSentinel,int size) {
        this(key, left, middle, right, parent, minSentinel, maxSentinel);
        this.size = size;
    }

    public K getKey() {
        return key;
    }
    public void setKey(K key) {
        this.key = key;
    }

    public void setParent(Node<K> parent) {
        this.parent = parent;
    }

    public Node<K> getParent() {
        return parent;
    }

    public Node<K> getLeft() {
        return left;
    }
    public Node<K> getRight() {
        return right;
    }
    public Node<K> getMiddle() {
        return middle;
    }

    public void setLeft(Node<K> left) {
        this.left = left;
    }
    public void setRight(Node<K> right) {
        this.right = right;
    }
    public void setMiddle(Node<K> middle) {
        this.middle = middle;
    }

    public boolean isLeaf() {
        return this.left == null && this.middle == null && this.right == null;
    }

    public int getSize(){
        return this.size;
    }

    public void setSize(int size){
        this.size = size;
    }

    //Getting node as input
    public int compareKey(Node<K> other) {
        if(other.isMaxSentinel()){
            return -1;
        }
        else if(other.isMinSentinel()) {
            return 1;
        }
        if(this.isMaxSentinel()){
            return 1;
        }
        else if(this.isMinSentinel()) {
            return -1;
        }

        return this.key.compareTo(other.key);
    }


    public int compareKey(K other) {
        if(this.isMaxSentinel()){
            return 1;
        }
        else if(this.isMinSentinel()) {
            return -1;
        }

        return this.key.compareTo(other);
    }

    public boolean isMinSentinel() {
        return this.minSentinel;
    }

    public boolean isMaxSentinel() {
            return this.maxSentinel;
    }

    public void setMinSentinel(boolean bool){
        this.minSentinel = bool;
    }

    public void setMaxSentinel(boolean bool){
        this.maxSentinel = bool;
    }

}