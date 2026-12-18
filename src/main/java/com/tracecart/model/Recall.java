package com.tracecart.model;
public class Recall {
 private int id,batchId;private String reason,status;
 public Recall(int id,int batchId,String reason,String status){this.id=id;this.batchId=batchId;this.reason=reason;this.status=status;}
 public String toString(){return id+" | "+batchId+" | "+reason+" | "+status;}
}
