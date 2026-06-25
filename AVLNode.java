public class AVLNode {

    Trip trip;

    AVLNode left;
    AVLNode right;

    int height;

    public AVLNode(Trip trip) {

        this.trip = trip;

        left = null;
        right = null;

        height = 1;
    }
}