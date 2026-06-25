import java.util.*;

/**
 * B+ Tree for range queries on fuel consumption and trip distances.
 * Supports insert, search, and range query operations.
 * Module: M2 - CO2 (Multiway Trees & Range Query Structures)
 */
public class BPlusTree {

    private static final int ORDER = 4;

    private static class Node {
        boolean isLeaf;
        List<Integer> keys;
        List<Node> children;
        List<Double> values;
        Node next;

        Node(boolean isLeaf) {
            this.isLeaf = isLeaf;
            this.keys = new ArrayList<>();
            if (isLeaf) this.values = new ArrayList<>();
            else        this.children = new ArrayList<>();
        }
    }

    private Node root;
    private String dataLabel;

    public BPlusTree(String dataLabel) {
        this.root = new Node(true);
        this.dataLabel = dataLabel;
    }

    public void insert(int key, double value) {
        Node r = root;
        if (r.keys.size() == ORDER - 1) {
            Node newRoot = new Node(false);
            newRoot.children = new ArrayList<>();
            newRoot.children.add(r);
            splitChild(newRoot, 0, r);
            root = newRoot;
        }
        insertNonFull(root, key, value);
    }

    private void insertNonFull(Node node, int key, double value) {
        if (node.isLeaf) {
            int i = 0;
            while (i < node.keys.size() && key > node.keys.get(i)) i++;
            node.keys.add(i, key);
            node.values.add(i, value);
        } else {
            int i = node.keys.size() - 1;
            while (i >= 0 && key < node.keys.get(i)) i--;
            i++;
            Node child = node.children.get(i);
            if (child.keys.size() == ORDER - 1) {
                splitChild(node, i, child);
                if (key >= node.keys.get(i)) i++;
            }
            insertNonFull(node.children.get(i), key, value);
        }
    }

    private void splitChild(Node parent, int i, Node fullChild) {
        int mid = (ORDER - 1) / 2;
        Node newNode = new Node(fullChild.isLeaf);
        if (fullChild.isLeaf) {
            newNode.keys.addAll(fullChild.keys.subList(mid, fullChild.keys.size()));
            newNode.values.addAll(fullChild.values.subList(mid, fullChild.values.size()));
            fullChild.keys.subList(mid, fullChild.keys.size()).clear();
            fullChild.values.subList(mid, fullChild.values.size()).clear();
            newNode.next = fullChild.next;
            fullChild.next = newNode;
            parent.keys.add(i, newNode.keys.get(0));
        } else {
            newNode.children = new ArrayList<>();
            newNode.keys.addAll(fullChild.keys.subList(mid + 1, fullChild.keys.size()));
            newNode.children.addAll(fullChild.children.subList(mid + 1, fullChild.children.size()));
            int promotedKey = fullChild.keys.get(mid);
            fullChild.keys.subList(mid, fullChild.keys.size()).clear();
            fullChild.children.subList(mid + 1, fullChild.children.size()).clear();
            parent.keys.add(i, promotedKey);
        }
        parent.children.add(i + 1, newNode);
    }

    public Double search(int key) {
        Node leaf = findLeaf(root, key);
        for (int i = 0; i < leaf.keys.size(); i++) {
            if (leaf.keys.get(i) == key) return leaf.values.get(i);
        }
        return null;
    }

    private Node findLeaf(Node node, int key) {
        if (node.isLeaf) return node;
        int i = 0;
        while (i < node.keys.size() && key >= node.keys.get(i)) i++;
        return findLeaf(node.children.get(i), key);
    }

    public List<int[]> rangeQuery(int low, int high) {
        List<int[]> result = new ArrayList<>();
        Node leaf = findLeaf(root, low);
        while (leaf != null) {
            for (int i = 0; i < leaf.keys.size(); i++) {
                int k = leaf.keys.get(i);
                if (k > high) return result;
                if (k >= low) result.add(new int[]{k, (int)(leaf.values.get(i) * 100)});
            }
            leaf = leaf.next;
        }
        return result;
    }

    public void displayRangeReport(int low, int high) {
        System.out.println("\n================================");
        System.out.println("  B+ TREE RANGE QUERY REPORT");
        System.out.println("================================");
        System.out.println("Data Type : " + dataLabel);
        System.out.printf("Range     : [%d , %d]\n", low, high);
        System.out.println("--------------------------------");
        List<int[]> results = rangeQuery(low, high);
        if (results.isEmpty()) {
            System.out.println("No records found in range.");
        } else {
            double total = 0;
            for (int[] r : results) {
                double val = r[1] / 100.0;
                total += val;
                System.out.printf("Trip ID %-4d -> %s : %.2f\n", r[0], dataLabel, val);
            }
            System.out.println("--------------------------------");
            System.out.printf("Records Found : %d\n", results.size());
            System.out.printf("Total %-14s : %.2f\n", dataLabel, total);
        }
        System.out.println("================================");
    }

    public void displayAllLeaves() {
        System.out.println("\n================================");
        System.out.println("  B+ TREE - ALL RECORDS");
        System.out.println("================================");
        System.out.println("Data Type : " + dataLabel);
        System.out.println("--------------------------------");
        Node leaf = findFirstLeaf(root);
        int count = 0;
        double total = 0;
        while (leaf != null) {
            for (int i = 0; i < leaf.keys.size(); i++) {
                double val = leaf.values.get(i);
                total += val;
                count++;
                System.out.printf("Trip ID %-4d -> %s : %.2f\n",
                        leaf.keys.get(i), dataLabel, val);
            }
            leaf = leaf.next;
        }
        System.out.println("--------------------------------");
        System.out.printf("Total Records : %d\n", count);
        System.out.printf("Total %-14s : %.2f\n", dataLabel, total);
        System.out.println("================================");
    }

    private Node findFirstLeaf(Node node) {
        if (node.isLeaf) return node;
        return findFirstLeaf(node.children.get(0));
    }
}
