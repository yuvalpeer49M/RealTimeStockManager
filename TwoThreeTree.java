public class TwoThreeTree<K extends Comparable<K>> {
    private Node<K> root;
    private Node<K> minSentinal;
    private Node<K> maxSentinal;

    public TwoThreeTree() {
        Node<K> left = new Node<K>(null, null, null, null, null, true, false); // #check sentinel value null
        Node<K> middle = new Node<K>(null, null, null, null, null, false, true); // #check sentinel value null

        this.minSentinal = left;
        this.maxSentinal = middle;
        this.root = new Node<K>(middle.getKey(), left, middle, null, null);

        left.setParent(this.root);
        middle.setParent(this.root);
    }

    public Node<K> getRoot() {
        return root;
    }

    /**
     * Updates the key of the parent node to be the largest among its three children (usually the rightmost)
     * and also updates the size value, which counts the number of leaves beneath it.
     *
     * @param parentToUpdate The parent node whose key and size need to be updated.
     */
    public void update_key(Node<K> parentToUpdate) { //O(1)
        parentToUpdate.setMaxSentinel(false);

        if (parentToUpdate.getRight() != null && (parentToUpdate.getRight().isMaxSentinel())) {
            parentToUpdate.setMaxSentinel(true);
            parentToUpdate.setKey(null);
            parentToUpdate.setSize(parentToUpdate.getLeft().getSize() + parentToUpdate.getMiddle().getSize() + parentToUpdate.getRight().getSize());
            return;
        }
        else if ((parentToUpdate.getMiddle() != null) && (parentToUpdate.getMiddle().isMaxSentinel())) {
            parentToUpdate.setMaxSentinel(true);
            parentToUpdate.setKey(null);
            parentToUpdate.setSize(parentToUpdate.getLeft().getSize() + parentToUpdate.getMiddle().getSize());
            return;
        }

        parentToUpdate.setKey(parentToUpdate.getLeft().getKey());
        parentToUpdate.setSize(parentToUpdate.getLeft().getSize());

        if (parentToUpdate.getMiddle() != null) {
            parentToUpdate.setKey(parentToUpdate.getMiddle().getKey());
            parentToUpdate.setSize(parentToUpdate.getMiddle().getSize() + parentToUpdate.getSize());

        }

        if (parentToUpdate.getRight() != null) {
            parentToUpdate.setKey(parentToUpdate.getRight().getKey());
            parentToUpdate.setSize(parentToUpdate.getRight().getSize() + parentToUpdate.getSize());
        }

    }

    /**
     * Sets the left, middle, and right children of the given node `x` and updates the parent references accordingly.
     * It also updates the key and size of the node `x` after setting its children.
     *
     * @param parent The parent node whose children are being set.
     * @param l The left child node.
     * @param m The middle child node (can be null).
     * @param r The right child node (can be null).
     */
    public void set_children(Node<K> parent, Node<K> l, Node<K> m, Node<K> r){// O(1)
        parent.setLeft(l);
        parent.setMiddle(m);
        parent.setRight(r);

        l.setParent(parent);

        if (m != null) {
            m.setParent(parent);
        }
        if (r != null) {
            r.setParent(parent);
        }
        update_key(parent);
    }

    /**
     * A helper function for the insert function, ensuring that after inserting a new element,
     * the number of elements under the same parent is at most 3 and arranged according to the defined order relationship
     * for the tree.
     *
     * @param parentNode The parent node under which the new element is being inserted.
     * @param newChild The new node to be inserted.
     * @return The new parent node if a split occurs, or null if no split is needed.
     */
    public Node<K> insert_and_split(Node<K> parentNode, Node<K> newChild){ //O(1)
        Node<K> left = parentNode.getLeft();
        Node<K> middle = parentNode.getMiddle();
        Node<K> right = parentNode.getRight();

        if (right == null) {
            if (newChild.compareKey(left) < 0) {
                set_children(parentNode, newChild, left, middle);
            } else if (newChild.compareKey(middle) < 0) {
                set_children(parentNode, left, newChild, middle);
            } else {
                set_children(parentNode, left, middle, newChild);
            }
            return null;
        }

        Node<K> newParent = new Node<K>(left.getKey(), null, null, null, null); //LIVDOK

        if (newChild.compareKey(left) < 0) {
            set_children(parentNode, newChild, left, null);
            set_children(newParent, middle, right, null);
        } else if (newChild.compareKey(middle) < 0) {
            set_children(parentNode, left, newChild, null);
            set_children(newParent, middle, right, null);
        } else if (newChild.compareKey(right) < 0) {
            set_children(parentNode, left, middle, null);
            set_children(newParent, newChild, right, null);
        } else {
            set_children(parentNode, left, middle, null);
            set_children(newParent, right, newChild, null);
        }

        return newParent;
    }


    /**
     * The insert function inserts a new node `z` into the tree, handles node splitting if needed,
     * updates parent nodes, and manages the tree structure, ensuring the correct order.
     * It also creates a new root if a split occurs and updates the next/previous relationships of the new node.
     *
     * @param leafToInsert The node to be inserted into the tree.
     */
    public <D> void insert(Node<K> leafToInsert) { //O(log(n))
        Node<K> y = this.root;
        while (!y.isLeaf()) {
            if (leafToInsert.compareKey(y.getLeft()) <= 0) {
                y = y.getLeft();
            } else if (leafToInsert.compareKey(y.getMiddle()) <= 0) {
                y = y.getMiddle();
            } else if (leafToInsert.compareKey(y.getRight()) <= 0) {
                y = y.getRight();
            }
        }
        //After insert let's handle the children

        Node<K> x = y.getParent();
        Node<K> newParent = insert_and_split(x, leafToInsert);
        while (x != this.root) {
            x = x.getParent();
            if (newParent != null) {
                newParent = insert_and_split(x, newParent);
            } else {
                update_key(x);
            }
        }

        if (newParent != null) {
            Node<K> newRoot = new Node<K>(x.getKey(), null, null, null, null);
            set_children(newRoot, x, newParent, null);
            this.root = newRoot;
        }

        set_next_previous(leafToInsert);// //O(log(n)) Because predecessor and successor
    }

    /**
     * Updates the "previous" and "next" pointers for a leaf node `z`.
     * It finds the previous and next leaf nodes and sets the appropriate links between them.
     * The function only operates if `z` is a leaf node.
     * If there is no previous or next leaf, the links are set to null. for example - sentinels
     *
     * @param z The leaf node whose previous and next pointers need to be updated.
     */
    private <D> void set_next_previous(Node<K> z){  //O(log(n))
        if(z == null || !z.isLeaf()){
            return;
        }

        Leaf<K,D> leafToChange = (Leaf<K,D>) z;

        Leaf<K,D> previous = (Leaf<K, D>) predecessor(z);//O(log(n))
        leafToChange.setPrevious(previous);
        if(previous != null) {
            previous.setNext(leafToChange);
        }

        Leaf<K,D> next = (Leaf<K, D>) successor(z);//O(log(n))
        leafToChange.setNext(next);
        if(next != null){
            next.setPrevious(leafToChange);
        }
    }

    /**
     * Searches for a leaf node with the given key in the tree.
     * If the key is found in the root node, the corresponding leaf is returned.
     * Otherwise, the search continues in the appropriate child based on the key comparison.
     *
     * @param key The key to search for in the tree.
     * @return The leaf node containing the key, or null if the key is not found.
     */
    public <D> Leaf<K,D> search(K key){ // O(log(n))
        if (this.root.isLeaf()) {
            if (this.root.getKey().compareTo(key) == 0) {
                return ((Leaf<K, D>) this.root);
            } else {
                return null;
            }
        }

        //use the next function
        if (this.root.getLeft().compareKey(key) >= 0) {
            return search(this.root.getLeft(),key);
        } else if (root.getMiddle().compareKey(key) >= 0) {
            return search(this.root.getMiddle(),key);
        } else {
            return search(this.root.getRight(),key);
        }
    }

    /**
     * Very similar to the previous - use each other.

     * @param x The starting node of the subtree for the search.
     * @param key The key to search for in the tree.
     * @return The leaf node containing the key, or null if the key is not found or the node is a sentinel.
     */
    public <D> Leaf<K,D> search(Node<K> x,K key) {
        if (x.isLeaf()) {
            if(x.isMinSentinel() || x.isMaxSentinel()){
                return null;
            }
            else if(x.getKey().compareTo(key) == 0 ) {
                return ((Leaf<K, D>) x);
            } else {
                return null;
            }
        }

        if (x.getLeft().compareKey(key) >= 0) {
            return search(x.getLeft(),key);
        } else if (x.getMiddle().compareKey(key) >= 0) {
            return search(x.getMiddle(),key);
        } else {
            return search(x.getRight(), key);
        }
    }


    /**
     * Returns the minimum node in the tree. If the tree is empty, prints a message and returns null.
     *
     * @return The minimum node or null if the tree is empty.
     */
    public Node<K> minimum () { //O(log(n))
            Node<K> x = this.root;
            while (!x.isLeaf()) {
                x = x.getLeft();
            }

            x = x.getParent().getMiddle();
            if ((x != this.minSentinal) && (x != this.maxSentinal)) {
                return x;
            } else {
                System.out.println("T IS EMPTY");
            }

            return null; //IF T IS EMPTY
        }


    /**
     * Returns the successor of node x in the tree. It traverses up to find the correct subtree
     * and then down to find the leftmost leaf node in the *right* subtree.
     * If no successor exists or the node is a sentinel, returns null.
     *
     * @param x The node whose successor is to be found.
     * @return The successor node or null if none exists.
     */
    public Node<K> successor(Node<K> x) { //O(log(n))
        Node<K> z = x.getParent();
        Node<K> y;

        // Traverse up the tree to find the correct subtree
        while ((x == z.getRight()) || ((z.getRight() == null) && (x == z.getMiddle()))) {
            x = z;
            z = z.getParent();
        }

        if (x == z.getLeft()) {
            y = z.getMiddle();
        } else {
            y = z.getRight();
        }

        if (y == null) {
            return null;
        }

        // Traverse down to find the leftmost node in the right subtree
        while (!y.isLeaf()) {
            y = y.getLeft();
        }

        if (y.isMaxSentinel() || y.isMinSentinel()) {
            return null;
        }

        return y;
    }



    /**
     * Returns the predecessor of node x in the tree. Similar to finding the successor,
     * it traverses up the tree to find the correct subtree and then down to find
     * the rightmost leaf node in the *left* subtree.
     * If no predecessor exists or the node is a sentinel, returns null.
     *
     * @param x The node whose predecessor is to be found.
     * @return The predecessor node or null if none exists.
     */
    public Node<K> predecessor(Node<K> x) { //O(log(n))
        Node<K> z = x.getParent();
        Node<K> y;

        // Traverse up the tree to find the correct subtree
        while ((x == z.getLeft()) || ((z.getLeft() == null) && (x == z.getMiddle()))) {
            x = z;
            z = z.getParent();
        }

        if (x == z.getRight()) {
            y = z.getMiddle();
        } else {
            y = z.getLeft();
        }

        if (y == null) {
            return null;
        }

        // Traverse down to find the rightmost node in the left subtree
        while (!y.isLeaf()) {
            y = y.getRight() != null ? y.getRight() : y.getMiddle();
        }

        if(y.isMaxSentinel() || y.isMinSentinel()){
            return null;
        }

        return y;
    }


    /**
     * Deletes a leaf node from the tree. It reorganizes the parent's children
     * and updates the keys, performing necessary borrow or merge operations if
     * the parent node has fewer than two children after deletion. The function
     * also handles updating the next/previous pointers for the deleted node's
     * neighboring leaves.
     *
     * @param leafToDelete The leaf node to be deleted.
     */
    public <D> void delete (Node<K> leafToDelete){ //O(log(n))
            Node<K> parentOfDelete = leafToDelete.getParent();

            //reorganized
            if (leafToDelete == parentOfDelete.getLeft()) {
                set_children(parentOfDelete, parentOfDelete.getMiddle(), parentOfDelete.getRight(), null);
            } else if (leafToDelete == parentOfDelete.getMiddle()) {
                set_children(parentOfDelete, parentOfDelete.getLeft(), parentOfDelete.getRight(), null);
            } else {
                set_children(parentOfDelete, parentOfDelete.getLeft(), parentOfDelete.getMiddle(), null);
            }
            //After delete let's handle the children

            while (parentOfDelete != null) {
                if (parentOfDelete.getMiddle() != null) {
                    update_key(parentOfDelete);
                    parentOfDelete = parentOfDelete.getParent();
                } else { // in case he has less than two children after deleting X
                    if (parentOfDelete != this.root) {
                        parentOfDelete = borrow_or_merge(parentOfDelete);
                    } else {
                        this.root = parentOfDelete.getLeft();
                        parentOfDelete.getLeft().setParent(null);
                        break; // the neighbours' links below must still be updated
                    }
                }
            }

            // New arrange of the next and previous of his neighbors
            if((!leafToDelete.isMaxSentinel()) && (!leafToDelete.isMinSentinel()) && leafToDelete.isLeaf()){
                set_next_previous(((Leaf<K,D>) leafToDelete).getPrevious());
                set_next_previous(((Leaf<K,D>) leafToDelete).getNext());
            }
        }

    /**
     * Attempts to balance the tree by borrowing a child node from a sibling or merging two children into one
     * after a deletion. It handles the three cases where the deleted node is the left, middle, or right child
     * of its parent. The function updates the parent-child relationships and ensures the tree structure remains valid.
     *
     * @param parentOfDelete The parent of the deleted node.
     * @return The updated parent node after performing borrow or merge operations.
     */
    private Node<K> borrow_or_merge(Node < K > parentOfDelete){ //O(1)
            Node<K> parent_2 = parentOfDelete.getParent();
            Node<K> x = null;

            if (parentOfDelete == parent_2.getLeft()){
                x = parent_2.getMiddle();
                if (x.getRight() != null) {
                    set_children(parentOfDelete, parentOfDelete.getLeft(), x.getLeft(), null);//loan the left son of X
                    set_children(x, x.getMiddle(), x.getRight(), null);
                } else { // union y and x
                    set_children(x, parentOfDelete.getLeft(), x.getLeft(), x.getMiddle());
                    set_children(parent_2, x, parent_2.getRight(), null);

                }
                return parent_2;
            }

            if (parentOfDelete == parent_2.getMiddle()) {
                x = parent_2.getLeft();
                if (x.getRight() != null) {
                    set_children(parentOfDelete, x.getRight(), parentOfDelete.getLeft(), null);//loan from x
                    set_children(x, x.getLeft(), x.getMiddle(), null);
                } else {
                    set_children(x, x.getLeft(), x.getMiddle(), parentOfDelete.getLeft());//union of x and y
                    set_children(parent_2, x, parent_2.getRight(), null);
                }
                return parent_2;
            }
            // in this case y = z.getRight()
            if (parentOfDelete == parent_2.getRight()) {
                    x = parent_2.getMiddle();

                    if (x.getRight() != null) {
                        set_children(parentOfDelete, x.getRight(), parentOfDelete.getLeft(), null);// loan the right son from
                        set_children(x, x.getLeft(), x.getMiddle(), null);
                    } else {
                        set_children(x, x.getLeft(), x.getMiddle(), parentOfDelete.getLeft());
                        set_children(parent_2, parent_2.getLeft(), x, null);
                    }
                    return parent_2;
                }
            return parent_2;
    }

    /**
     * Counts the number of elements in the tree whose keys are within the specified range [minKey, maxKey].
     * It calculates the number of elements greater than or equal to minKey,
     * then subtracts the number of elements greater than maxKey to get the count of elements within the range.
     *
     * @param minKey The lower bound key of the range.
     * @param maxKey The upper bound key of the range.
     * @return The number of elements whose keys are within the specified range.
     */
    public <D> int amountInRange(K minKey, K maxKey) { //O(log(n))
        int biggerThanMin = biggerThanNotIncluding(this.root,minKey); //O(log(n)) minKey to reach the most left
        int biggerThanMax = biggerThanIncluding(this.root,maxKey); //O(log(n))  maxKey to reach the most right
        return biggerThanMax - biggerThanMin;
    }

    /**
     * Counts the number of nodes in the tree that are greater than or equal to a given value,
     * starting from the provided node. It uses a strong inequality (strictly less than or greater than)
     * to compare each node’s value with the specified value and counts how many nodes are larger or equal.
     * This allows us to effectively traverse the tree while considering strict comparisons.
     *
     * @param x The starting node for the search.
     * @param value The value to compare against.
     * @return The number of nodes greater than or equal to the given value.
     */
    public int biggerThanIncluding(Node<K> x, K value){ //O(log(n))
        if (x == null){
            return 0;
        }
        if(x.isLeaf()){
            if(x.isMaxSentinel()){
                return 0;
            }
            if(x.getKey().compareTo(value) == 0){
                return 1;
            }
            return 0;
        }

        int leftCmp = 0;
        int middleCmp = 0;

        if(x.getLeft().isMinSentinel())
        {
            leftCmp = -1;
        }else{
            leftCmp = x.getLeft().getKey().compareTo(value);
        }

        if(x.getMiddle().isMaxSentinel())
        {
            middleCmp = 1;
        }
        else{
            middleCmp = x.getMiddle().getKey().compareTo(value);
        }

        if((leftCmp < 0) && (middleCmp < 0)){
            return x.getLeft().getSize() + x.getMiddle().getSize() + biggerThanIncluding(x.getRight(), value);
        }
        else if(leftCmp < 0){
            return x.getLeft().getSize() + biggerThanIncluding(x.getMiddle(), value);
        }
        else{
            return biggerThanIncluding(x.getLeft(), value);
        }
    }



    /**
     * Counts the number of nodes in the tree that are strictly greater than a given value,
     * starting from the provided node. This function compares each node's value with the
     * specified value using a strict inequality and counts how many nodes are greater
     * (excluding the node with the given value itself).
     *
     * The function performs a recursive traversal of the tree, and uses the size of the subtrees
     * to optimize counting while respecting the strict comparison logic.
     *
     * @param x The starting node for the search.
     * @param value The value to compare against.
     * @return The number of nodes strictly greater than the given value.
     */
    public <D> int biggerThanNotIncluding(Node<K> x, K value){ //O(log(n))
        if (x == null){
            return 0;
        }
        if(x.isLeaf()){
            if(x.isMaxSentinel()){
                return 0;
            }

            if(x.getKey().compareTo(value) == 0){
                return 1;
            }
            return 0;
        }

        int leftCmp = 0;
        int middleCmp = 0;

        if(x.getLeft().isMinSentinel())
        {
            leftCmp = -1;
        }else{
            leftCmp = x.getLeft().getKey().compareTo(value);
        }

        if(x.getMiddle().isMaxSentinel())
        {
            middleCmp = 1;
        }
        else{
            middleCmp = x.getMiddle().getKey().compareTo(value);
        }


        if((leftCmp <= 0) && (middleCmp <= 0)){
            return x.getLeft().getSize() + x.getMiddle().getSize() + biggerThanNotIncluding(x.getRight(), value);
        }
        else if(leftCmp <= 0){
            return x.getLeft().getSize() + biggerThanNotIncluding(x.getMiddle(), value);
        }
        else{
            return biggerThanNotIncluding(x.getLeft(), value);
        }
    }

    /**
     * Retrieves the keys in the tree within a specified range (inclusive).
     * The function finds the smallest leaf greater than the minimum key,
     * then collects keys up to the maximum key.
     *
     * @param minKey The minimum key of the range (inclusive).
     * @param maxKey The maximum key of the range (inclusive).
     * @return An array of keys within the specified range.
     */
    public <D> String[] getKeysInRange(K minKey, K maxKey) { // In total - O(log(n) + k)
        Leaf<K,D> smallestLeaf = findLeafByRank(this.root,biggerThanNotIncluding(this.root,minKey) + 1);//O(log(n)));
        int k = amountInRange(minKey, maxKey);//O(log(n))
        String[] array = new String[k];
        for(int i = 0; (i<k) && (smallestLeaf != null) ; i++){ //O(K)
                array[i] = smallestLeaf.getKey().toString();
                smallestLeaf = smallestLeaf.getNext();
        }

        return array;
    }


    /**
     * Finds the leaf node at a specific rank in the tree.
     * The rank is the position of the leaf in an in-order traversal.
     *
     * @param x     The current node (typically the root of the tree).
     * @param rank  The rank of the leaf to find (1-based index).
     * @return      The leaf node at the specified rank, or null if the rank is out of bounds.
     */
    public <D> Leaf<K, D> findLeafByRank(Node<K> x, int rank) { //O(log(n))
        if(x.getSize() < rank){
            return null;
        }
        if(x.isLeaf()){
            return (Leaf<K, D>) x;
        }

        int sizeLeft = x.getLeft().getSize();
        int sizeLeftMiddle = x.getMiddle().getSize() + sizeLeft;

        if(rank <= sizeLeft){
            return findLeafByRank(x.getLeft(), rank);
        }
        else if(rank <= sizeLeftMiddle){
            return findLeafByRank(x.getMiddle(), rank - sizeLeft);
        }
        else{
            return findLeafByRank(x.getRight(), rank - sizeLeftMiddle);
        }

    }

}











