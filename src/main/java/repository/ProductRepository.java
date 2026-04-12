package repository;

import config.DatabaseConfig;
import exceptions.DataAccessException;
import model.Product;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductRepository {
    private static final Logger logger = LoggerFactory.getLogger(ProductRepository.class);

    public List<Product> findAll() throws DataAccessException {
        String sql = "SELECT id, name, description, price, image_url FROM products ORDER BY id";
        List<Product> products = new ArrayList<>();
        
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Product product = new Product();
                product.setId(rs.getInt("id"));
                product.setName(rs.getString("name"));
                product.setDescription(rs.getString("description"));
                product.setPrice(rs.getDouble("price"));
                product.setImage(rs.getString("image_url"));
                products.add(product);
            }
            
            logger.info("Loaded {} products from database", products.size());
            return products;
        } catch (SQLException e) {
            logger.error("Failed to load products from database", e);
            throw new DataAccessException("Failed to load products from database", e);
        }
    }

    public void saveAll(List<Product> products) throws DataAccessException {
        String sql = "INSERT INTO products (name, description, price, image_url) VALUES (?, ?, ?, ?) " +
                     "ON CONFLICT (id) DO UPDATE SET name = EXCLUDED.name, description = EXCLUDED.description, " +
                     "price = EXCLUDED.price, image_url = EXCLUDED.image_url";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            for (Product product : products) {
                pstmt.setString(1, product.getName());
                pstmt.setString(2, product.getDescription());
                pstmt.setDouble(3, product.getPrice());
                pstmt.setString(4, product.getImage());
                pstmt.addBatch();
            }
            
            pstmt.executeBatch();
            logger.info("Saved {} products to database", products.size());
        } catch (SQLException e) {
            logger.error("Failed to save products to database", e);
            throw new DataAccessException("Failed to save products to database", e);
        }
    }

    public Product findById(int id) throws DataAccessException {
        String sql = "SELECT id, name, description, price, image_url FROM products WHERE id = ?";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                Product product = new Product();
                product.setId(rs.getInt("id"));
                product.setName(rs.getString("name"));
                product.setDescription(rs.getString("description"));
                product.setPrice(rs.getDouble("price"));
                product.setImage(rs.getString("image_url"));
                return product;
            }
            
            return null;
        } catch (SQLException e) {
            logger.error("Failed to find product by ID in database", e);
            throw new DataAccessException("Failed to find product by ID in database", e);
        }
    }
}
