package com.tracecart.learning;

/** A tiny generic container used to demonstrate type safety and diamond syntax. */
public class GenericBox<T> {
    private T value;

    public void set(T value) { this.value = value; }
    public T get() { return value; }

    // ? extends T allows a list of T or any subtype of T to be read safely.
    public static <T> void printAll(java.util.List<? extends T> values) {
        for (T item : values) System.out.println("Generic list item: " + item);
    }

    public static <T> void printValue(T value) {
        System.out.println("Generic value: " + value);
    }
}
