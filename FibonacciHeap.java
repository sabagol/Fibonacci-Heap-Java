import java.net.StandardSocketOptions;

/**
 * FibonacciHeap
 *
 * An implementation of Fibonacci heap over positive integers.
 *
 */
public class FibonacciHeap
{
    public HeapNode min;
    public int size;
    public int TotalLinks;
    public int TotalCuts;
    /**
     *
     * Constructor to initialize an empty heap.
     *
     */
    public FibonacciHeap()
    {
        min = null;
        size = 0;
        TotalLinks = 0;
        TotalCuts = 0;
    }

    /**
     *
     * pre: key > 0
     *
     * Insert (key,info) into the heap and return the newly generated HeapNode.
     *
     */
    public HeapNode insert(int key, String info)
    {
        HeapNode node = new HeapNode(key, info);
        this.size += 1;
        if (this.min == null){
            this.min = node;
            return this.min;
        }
        // we add the new node as prev for the min node
        HeapNode curr = this.min.prev;
        this.min.prev = node;
        curr.next = node;
        node.prev = curr;
        node.next = this.min;
        if (this.min.key > key){
            this.min = node;
        }
        return node;
    }

    /**
     *
     * Return the minimal HeapNode, null if empty.
     *
     */
    public HeapNode findMin()
    {
        return this.min;
    }

    /**
     *
     * Delete the minimal item
     *
     */
    public void deleteMin()
    {
        if (this.size == 0){
            return;
        }
        // the case where there is only one node in the heap
        if (this.size == 1){
            this.min = null;
            this.size = 0;
            return;
        }
        HeapNode prevNode = this.min.prev;
        HeapNode nextNode = this.min.next;

        // the case where there is only one tree root in the heap (min node is the tree root)
        if (this.min.next == this.min){
            nextNode = this.min.child;
        }
        // Num of trees > 1 and min node has children
        else if (this.min.child != null){
            HeapNode currChild = this.min.child;
            prevNode.next = currChild;
            currChild.prev = prevNode;
            HeapNode tmp = currChild;
            while (tmp.next != currChild){
                tmp = tmp.next;
            }
            tmp.next = nextNode;
            nextNode.prev = tmp;
        }
        // Num of trees > 1 and min node does not have children
        else{
            prevNode.next = nextNode;
            nextNode.prev = prevNode;
        }

        // find the new min
        HeapNode currMin = nextNode;
        HeapNode tmp = currMin;
        this.min = currMin;
        while (tmp.next != currMin){
            tmp.parent = null; // all the roots parents should be null
            // if node has the same key as min, then we update min to the node
            if (tmp.key <= this.min.key) {
                this.min = tmp;
            }
            tmp = tmp.next;
        }
        tmp.parent = null;

        if (tmp.key <= this.min.key) {
            this.min = tmp;
        }
        this.size -= 1;

        // min node removed from the heap successfully, now we have to do successive linking
        successiveLinking();

    }
    // method that performs successive linking
    public void successiveLinking(){
        // each cell in the array will contain node that its rank matches its place in the array
        HeapNode[] ranksArray = new HeapNode[this.size];
        HeapNode current = this.min;
        while (current.next != this.min){
            current = successiveLinkingRec(ranksArray, current);
            if (current.parent != null)
                current = current.parent.next;
            else
                current = current.next;
        }
        successiveLinkingRec(ranksArray, this.min.prev);
    }

    /* The method gets an array and a node so the method will recursively check if the cell is empty
     * according to its rank else will link it with the existing node in the cell and place the new node
     * after the linking in the relevant place if it is available
     */
    public HeapNode successiveLinkingRec(HeapNode[] ranksArray, HeapNode node){
        if (ranksArray[node.rank] == null || ranksArray[node.rank] == node){
            ranksArray[node.rank] = node;
            return node;
        }

        HeapNode smallerNode = linkTrees(node, ranksArray[node.rank]);
        HeapNode curr = ranksArray[smallerNode.rank];
        while (curr != null){
            smallerNode = linkTrees(smallerNode, curr);
            ranksArray[smallerNode.rank - 2] = null;
            ranksArray[smallerNode.rank - 1] = smallerNode;
            curr = ranksArray[smallerNode.rank];
            if (this.min.parent != null)
                this.min = this.min.parent;
        }
        ranksArray[smallerNode.rank - 1] = null;
        ranksArray[smallerNode.rank] = smallerNode;
        return successiveLinkingRec(ranksArray, smallerNode.next);


    }
    // connects two nodes and returns the smaller one
    public HeapNode linkTrees(HeapNode node1, HeapNode node2){
        HeapNode greaterNode = null;
        HeapNode smallerNode = null;
        if (node1.key < node2.key){
            greaterNode = node2;
            smallerNode = node1;
        }
        else {
            greaterNode = node1;
            smallerNode = node2;
        } // we know which node is the smaller one, it should be the greater ones parent

        HeapNode prevRoot = greaterNode.prev;
        HeapNode nextRoot = greaterNode.next;
        if (smallerNode.child == null){
            smallerNode.child = greaterNode;
            greaterNode.parent = smallerNode;
            greaterNode.prev = greaterNode;
            greaterNode.next = greaterNode;
        }
        else {
            HeapNode currChild = smallerNode.child;
            HeapNode currChildPrev = currChild.prev;
            currChild.prev = greaterNode;
            greaterNode.next = currChild;
            greaterNode.prev = currChildPrev;
            currChildPrev.next = greaterNode;
            greaterNode.parent = smallerNode;
            smallerNode.child = greaterNode;
        }

        prevRoot.next = nextRoot;
        nextRoot.prev = prevRoot;
        smallerNode.rank += 1;
        this.TotalLinks += 1;
        return smallerNode;



    }
    /**
     *
     * pre: 0 < diff < x.key
     * Decrease the key of x by diff and fix the heap.
     *
     */
    public void decreaseKey(HeapNode x, int diff)
    {
        if (x == null){
            return;
        }
        x.key -= diff;
        if (x.parent == null) {
            if (x.key < this.min.key)
                this.min = x;
            return;
        }
        if (x.key > x.parent.key)
            return;
        cascadingCut(x, x.parent);
    }

    // cut x from its parent y
    public void cut(HeapNode x, HeapNode y){
        x.parent = null;
        x.mark = false;
        y.rank -= 1;
        if (x.next == x)
            y.child = null;
        else {
            y.child = x.next;
            x.prev.next = x.next;
            x.next.prev = x.prev;
        }
        FibonacciHeap tmp = new FibonacciHeap();
        tmp.min = x;
        tmp.min.next = tmp.min;
        tmp.min.prev = tmp.min;
        this.meld(tmp);
        this.TotalCuts += 1;
    }
    // cascading cut
    public void cascadingCut(HeapNode x, HeapNode y){
        cut(x,y);
        if (y.parent != null){
            if (!y.mark)
                y.mark = true;
            else
                cascadingCut(y, y.parent);
        }
    }

    /**
     *
     * Delete the x from the heap.
     *
     */
    public void delete(HeapNode x)
    {
        if (x == this.min){
            this.deleteMin();
            return;
        }
        if (x == null){
            return;
        }
        this.size -= 1;
        HeapNode currMin = this.min;
        decreaseKey(x, x.key - this.min.key + 1);

        // delete the new min without consolidating

        HeapNode prevNode = this.min.prev;
        HeapNode nextNode = this.min.next;

        if (this.min.child != null){
            HeapNode currChild = this.min.child;
            prevNode.next = currChild;
            currChild.prev = prevNode;
            HeapNode tmp = currChild;
            while (tmp.next != currChild){
                tmp = tmp.next;
            }
            tmp.next = nextNode;
            nextNode.prev = tmp;
        }
        else{
            prevNode.next = nextNode;
            nextNode.prev = prevNode;
        }
        // update the correct min
        this.min = currMin;
    }


    /**
     *
     * Return the total number of links.
     *
     */
    public int totalLinks()
    {
        return this.TotalLinks;
    }


    /**
     *
     * Return the total number of cuts.
     *
     */
    public int totalCuts()
    {
        return this.TotalCuts;
    }


    /**
     *
     * Meld the heap with heap2
     *
     */
    public void meld(FibonacciHeap heap2) {
        if (heap2 == null){
            return;
        }
        HeapNode head1 = this.min;
        HeapNode head2 = heap2.min;
        HeapNode head1Next = head1.next;
        HeapNode head2Prev = head2.prev;
        head1.next = head2;
        head2.prev = head1;
        head2Prev.next = head1Next;
        head1Next.prev = head2Prev;

        if (this.min.next.key < this.min.key) {
            this.min = this.min.next;
        }

        this.size += heap2.size;
        heap2.min = null;
        heap2.size = 0;
    }

    /**
     *
     * Return the number of elements in the heap
     *
     */
    public int size()
    {
        return this.size;
    }


    /**
     *
     * Return the number of trees in the heap.
     *
     */
    public int numTrees()
    {
        if (this.min == null){
            return 0;
        }
        int count = 0;
        HeapNode tmp = this.min;
        while( tmp.next!=this.min ) {
            count += 1;
            tmp = tmp.next;
        }
        return count + 1;
    }

    /**
     * Class implementing a node in a Fibonacci Heap.
     *
     */
    public static class HeapNode{
        public int key;
        public String info;
        public HeapNode child;
        public HeapNode next;
        public HeapNode prev;
        public HeapNode parent;
        public int rank;
        public boolean mark;

        public HeapNode(int key, String info){
            this.key = key;
            this.info = info;
            this.prev = this;
            this.next = this;
            this.rank = 0;
        }
    }





}
