package com.tracecart.dao;
import java.sql.*;import java.util.*;import com.tracecart.db.Database;import com.tracecart.model.Recall;
public class RecallDao {
 public void recall(int batchId,String reason)throws SQLException{try(Connection c=Database.connect()){c.setAutoCommit(false);try(PreparedStatement p=c.prepareStatement("UPDATE batches SET recalled=1 WHERE id=? AND recalled=0")){p.setInt(1,batchId);if(p.executeUpdate()==0)throw new SQLException("Batch missing or already recalled.");}try(PreparedStatement p=c.prepareStatement("INSERT INTO recalls(batch_id,reason,status) VALUES(?,?,'PENDING')")){p.setInt(1,batchId);p.setString(2,reason);p.executeUpdate();}c.commit();} }
 private List<Recall> query(String status)throws SQLException{List<Recall> list=new ArrayList<>();String sql="SELECT id,batch_id,reason,status FROM recalls "+(status==null?"":"WHERE status=? ")+"ORDER BY id DESC";try(Connection c=Database.connect();PreparedStatement p=c.prepareStatement(sql)){if(status!=null)p.setString(1,status);try(ResultSet r=p.executeQuery()){while(r.next())list.add(new Recall(r.getInt("id"),r.getInt("batch_id"),r.getString("reason"),r.getString("status")));}}return list;}
 public List<Recall> active()throws SQLException{return query("PENDING");}
 public List<Recall> history()throws SQLException{return query("CLOSED");}
 public void close(int id)throws SQLException{try(Connection c=Database.connect();PreparedStatement p=c.prepareStatement("UPDATE recalls SET status='CLOSED' WHERE id=? AND status='PENDING'")){p.setInt(1,id);if(p.executeUpdate()==0)throw new SQLException("Pending recall not found.");}}
}
