package com.tracecart.service;

import java.sql.SQLException;
import java.util.List;
import java.util.Set;
import com.tracecart.dao.ProductDao;
import com.tracecart.model.Product;
import com.tracecart.util.Validator;

public class ProductService {
    private final ProductDao dao = new ProductDao();
    public List<Product> list() throws SQLException { return dao.all(); }
    public List<Product> adminList() throws SQLException { return dao.adminAll(); }
    public void add(String name, String category, double price) throws SQLException {
        Validator.notBlank(name); Validator.notBlank(category); Validator.price(price);
        dao.add(name, category, price);
    }
    public int addWithBatch(String name, int quantity, double price, String batchCode) throws SQLException {
        Validator.notBlank(name); Validator.positive(quantity); Validator.price(price);
        return dao.addWithBatch(name, quantity, price, batchCode);
    }
    public void block(int id, String reason) throws SQLException { Validator.positive(id); Validator.notBlank(reason); dao.block(id, reason); }
    public void unblock(int id) throws SQLException { Validator.positive(id); dao.unblock(id); }
    public List<String> blocked() throws SQLException { return dao.blocked(); }
    public Set<Integer> blockedProductIds() throws SQLException { return dao.blockedProductIds(); }
}
