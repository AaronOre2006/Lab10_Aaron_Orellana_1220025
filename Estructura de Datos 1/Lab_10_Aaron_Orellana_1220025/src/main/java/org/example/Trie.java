package org.example;

import java.util.*;

public class Trie {
    private Node root;
    private int insertCounter;

    public Trie() {
        root = new Node();
        insertCounter = 0;
    }

    public void insert(String word) {
        Node current = root;
        for (char c : word.toLowerCase().toCharArray()) {
            current.children.putIfAbsent(c, new Node());
            current = current.children.get(c);
        }
        current.frequency++;
        if (current.frequency == 1)
            current.insertOrder = ++insertCounter;
        current.isLast = true;
    }

    public boolean search(String word) {
        Node current = root;
        for (char c : word.toLowerCase().toCharArray()) {
            if (!current.children.containsKey(c)) return false;
            current = current.children.get(c);
        }
        return current.isLast;
    }

    public boolean startsWith(String prefix) {
        Node current = root;
        for (char c : prefix.toLowerCase().toCharArray()) {
            if (!current.children.containsKey(c)) return false;
            current = current.children.get(c);
        }
        return true;
    }

    public void preorder() {
        preorder(root, "");
    }

    private void preorder(Node node, String prefix) {
        if (node == null) return;
        if (node.isLast) System.out.println(prefix);
        for (char c : sortedKeys(node))
            preorder(node.children.get(c), prefix + c);
    }

    public void postorder() {
        postorder(root, "");
    }

    private void postorder(Node node, String prefix) {
        if (node == null) return;
        for (char c : sortedKeys(node))
            postorder(node.children.get(c), prefix + c);
        if (node.isLast) System.out.println(prefix);
    }

    public void bfs() {
        Queue<Node> nodeQueue = new LinkedList<>();
        Queue<String> prefixQueue = new LinkedList<>();
        nodeQueue.offer(root);
        prefixQueue.offer("");

        while (!nodeQueue.isEmpty()) {
            Node current = nodeQueue.poll();
            String prefix = prefixQueue.poll();

            if (current.isLast) System.out.println(prefix);

            for (char c : sortedKeys(current)) {
                nodeQueue.offer(current.children.get(c));
                prefixQueue.offer(prefix + c);
            }
        }
    }


    public List<String> autocomplete(String prefix) {
        List<String> result = new ArrayList<>();
        Node current = root;

        for (char c : prefix.toLowerCase().toCharArray()) {
            if (!current.children.containsKey(c)) return result;
            current = current.children.get(c);
        }

        collectWords(current, prefix.toLowerCase(), result);
        return result;
    }

    private void collectWords(Node node, String prefix, List<String> result) {
        if (node.isLast) result.add(prefix);
        for (char c : sortedKeys(node))
            collectWords(node.children.get(c), prefix + c, result);
    }


    public List<String> autocomplete(String prefix, int k) {
        List<String> result = new ArrayList<>();
        Node current = root;

        for (char c : prefix.toLowerCase().toCharArray()) {
            if (!current.children.containsKey(c)) return result;
            current = current.children.get(c);
        }

        List<WordEntry> entries = new ArrayList<>();
        collectEntries(current, prefix.toLowerCase(), entries);

        entries.sort((a, b) -> {
            if (b.frequency != a.frequency) return b.frequency - a.frequency;
            return a.insertOrder - b.insertOrder;
        });

        for (int i = 0; i < Math.min(k, entries.size()); i++)
            result.add(entries.get(i).word);

        return result;
    }

    private void collectEntries(Node node, String prefix, List<WordEntry> entries) {
        if (node.isLast)
            entries.add(new WordEntry(prefix, node.frequency, node.insertOrder));
        for (char c : sortedKeys(node))
            collectEntries(node.children.get(c), prefix + c, entries);
    }


    private List<Character> sortedKeys(Node node) {
        List<Character> keys = new ArrayList<>(node.children.keySet());
        Collections.sort(keys);
        return keys;
    }

    private static class WordEntry {
        String word;
        int frequency;
        int insertOrder;

        WordEntry(String word, int frequency, int insertOrder) {
            this.word = word;
            this.frequency = frequency;
            this.insertOrder = insertOrder;
        }
    }

    private static class Node {
        public Map<Character, Node> children;
        public boolean isLast;
        public int frequency;
        public int insertOrder;

        public Node() {
            children = new HashMap<>();
            isLast = false;
            frequency = 0;
            insertOrder = 0;
        }
    }
}