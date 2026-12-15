package com.tracecart.util;
import java.util.List;import com.tracecart.model.*;
public class TablePrinter {
 public static void heading(String h){System.out.println("\n========== "+h+" ==========");}
 public static <T> void show(List<T> rows){
  if(rows.isEmpty()){System.out.println("No records found.");return;}
  Object first=rows.get(0);String h="Record";
  if(first instanceof Product)h="Product ID | Product Name | Category | Price (Rs.)";
  else if(first instanceof Batch)h="Batch ID | Product ID | Product Name | Batch Code | Stock | Status";
  else if(first instanceof Order)h="Order ID | Customer ID | Total (Rs.)";
  else if(first instanceof OrderItem)h="Item ID | Order ID | Batch ID | Quantity | Unit Price (Rs.)";
  else if(first instanceof ReturnRequest)h="Claim ID | Item ID | Claim Type | Status | Reason";
  else if(first instanceof Recall)h="Recall ID | Batch ID | Reason | Status";
  else if(first instanceof AffectedOrder)h="Order ID | Customer Name | Customer Email | Purchased Qty";
  System.out.println(h);System.out.println("-".repeat(Math.min(110,h.length()+12)));
  for(T row:rows)System.out.println(row);
 }
}
