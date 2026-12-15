package com.tracecart.learning;

import com.tracecart.model.Product;
import java.util.*;

/** Collection choices demonstrated with actual TraceCart products. */
public class CollectionExamples {
    public void show(List<Product> products) {
        System.out.println("\n--- COLLECTIONS FRAMEWORK ---");

        // ArrayList: fast index access; useful for displaying products.
        List<Product> productList = new ArrayList<>(products);

        // LinkedList: useful when adding/removing at both ends.
        LinkedList<String> recentActions = new LinkedList<>();
        recentActions.addFirst("Customer login");
        recentActions.addLast("Products viewed");
        System.out.println("LinkedList actions: " + recentActions);

        // Sets remove duplicates; LinkedHashSet preserves insertion order;
        // TreeSet keeps values sorted.
        Set<String> categories = new HashSet<>();
        Set<String> orderedCategories = new LinkedHashSet<>();
        for (Product p : productList) {
            categories.add(p.getCategory());
            orderedCategories.add(p.getCategory());
        }
        Set<String> sortedCategories = new TreeSet<>(categories);
        System.out.println("HashSet categories: " + categories);
        System.out.println("LinkedHashSet categories: " + orderedCategories);
        System.out.println("TreeSet categories: " + sortedCategories);

        // Maps connect a key to a value.
        Map<Integer, Product> byId = new HashMap<>();
        Map<Integer, Product> insertionOrder = new LinkedHashMap<>();
        Map<Integer, Product> sortedById = new TreeMap<>();
        for (Product p : productList) {
            byId.put(p.getId(), p);
            insertionOrder.put(p.getId(), p);
            sortedById.put(p.getId(), p);
        }
        System.out.println("HashMap product count: " + byId.size());
        System.out.println("LinkedHashMap IDs: " + insertionOrder.keySet());
        System.out.println("TreeMap IDs: " + sortedById.keySet());

        // Iterator and ListIterator traversal.
        Iterator<Product> iterator = productList.iterator();
        while (iterator.hasNext()) System.out.println("Iterator: " + iterator.next());

        ListIterator<Product> listIterator = productList.listIterator();
        while (listIterator.hasNext()) listIterator.next();
        while (listIterator.hasPrevious()) {
            System.out.println("Reverse ListIterator: " + listIterator.previous().getName());
        }

        // Comparator sorts by price; Collections utilities operate on lists.
        productList.sort(Comparator.comparingDouble(Product::getPrice));
        if (!productList.isEmpty()) {
            System.out.println("Lowest price: " + productList.get(0));
            System.out.println("Highest price: " + productList.get(productList.size() - 1));
        }
        Collections.reverse(productList);
        System.out.println("Reversed list size: " + productList.size());

        Queue<String> normalQueue = new ArrayDeque<>();
        normalQueue.offer("Order #1");
        normalQueue.offer("Order #2");
        System.out.println("Queue next: " + normalQueue.poll());

        Deque<String> doubleEnded = new ArrayDeque<>();
        doubleEnded.addFirst("Urgent return");
        doubleEnded.addLast("Normal order");
        System.out.println("Deque first: " + doubleEnded.removeFirst());

        PriorityQueue<Integer> priorities = new PriorityQueue<>();
        priorities.offer(3);
        priorities.offer(1);
        priorities.offer(2);
        System.out.println("PriorityQueue removes smallest first: " + priorities.poll());
    }
}
