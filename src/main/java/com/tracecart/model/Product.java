package com.tracecart.model;

public class Product implements Comparable<Product> {
    private int id; private String name, category; private double price;
    public Product(int id,String name,String category,double price){this.id=id;this.name=name;this.category=category;this.price=price;}
    public int getId(){return id;} public String getName(){return name;} public String getCategory(){return category;} public double getPrice(){return price;}
    // Natural ordering: products are compared by their ID.
    public int compareTo(Product other){return Integer.compare(this.id, other.id);}
    public String toString(){return id+" | "+name+" | "+category+" | Rs."+price;}
}
