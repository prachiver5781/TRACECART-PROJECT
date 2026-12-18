package com.tracecart.model;
public class Batch {
 private int id,productId,quantity;private String code,productName;private boolean recalled;
 public Batch(int id,int productId,String code,int quantity,boolean recalled){this(id,productId,"Product #"+productId,code,quantity,recalled);}
 public Batch(int id,int productId,String productName,String code,int quantity,boolean recalled){this.id=id;this.productId=productId;this.productName=productName;this.code=code;this.quantity=quantity;this.recalled=recalled;}
 public int getId(){return id;}public int getProductId(){return productId;}public String getProductName(){return productName;}
 public String getCode(){return code == null || code.isBlank() || code.startsWith("AUTO-") ? "N.A." : code;}
 public String getStoredCode(){return code == null || code.isBlank() ? "-" : code;}
 public int getQuantity(){return quantity;}public boolean isRecalled(){return recalled;}
 public String toString(){return id+" | "+productId+" | "+productName+" | "+getCode()+" | "+quantity+" | "+(recalled?"RECALLED":"ACTIVE");}
}
