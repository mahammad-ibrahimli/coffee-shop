package repository;

import config.DatabaseConfig;
import exceptions.DataAccessException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FavoriteRepository {
    private static final Logger logger = LoggerFactory.getLogger(FavoriteRepository.class);

    public List<Integer> findAll() throws DataAccessException {
        String sql = "SELECT product_id FROM favorites ORDER BY created_at";
        List<Integer> favorites = new ArrayList<>();
        
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                favorites.add(rs.getInt("product_id"));
            }
            
            logger.info("Loaded {} favorites from database", favorites.size());
            return favorites;
        } catch (SQLException e) {
            logger.error("Failed to load favorites from database", e);
            throw new DataAccessException("Failed to load favorites from database", e);
        }
    }

    public void saveAll(List<Integer> favorites) throws DataAccessException {
        String deleteSql = "DELETE FROM favorites";
        String insertSql = "INSERT INTO favorites (product_id) VALUES (?) ON CONFLICT (product_id) DO NOTHING";
        
        try (Connection conn = DatabaseConfig.getConnection();
             Statement deleteStmt = conn.createStatement();
             PreparedStatement insertPstmt = conn.prepareStatement(insertSql)) {
            
            conn.setAutoCommit(false);
            
            // Clear existing favorites
            deleteStmt.executeUpdate(deleteSql);
            
            // Insert new favorites
            for (Integer productId : favorites) {
                insertPstmt.setInt(1, productId);
                insertPstmt.addBatch();
            }
            
            insertPstmt.executeBatch();
            conn.commit();
            
            logger.info("Saved {} favorites to database", favorites.size());
        } catch (SQLException e) {
            logger.error("Failed to save favorites to database", e);
            throw new DataAccessException("Failed to save favorites to database", e);
        }
    }

    public void toggleFavorite(int productId) throws DataAccessException {
        String checkSql = "SELECT id FROM favorites WHERE product_id = ?";
        String insertSql = "INSERT INTO favorites (product_id) VALUES (?) ON CONFLICT (product_id) DO NOTHING";
        String deleteSql = "DELETE FROM favorites WHERE product_id = ?";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement checkPstmt = conn.prepareStatement(checkSql);
             PreparedStatement insertPstmt = conn.prepareStatement(insertSql);
             PreparedStatement deletePstmt = conn.prepareStatement(deleteSql)) {
            
            conn.setAutoCommit(false);
            
            // Check if product is already favorited
            checkPstmt.setInt(1, productId);
            ResultSet rs = checkPstmt.executeQuery();
            
            if (rs.next()) {
                // Remove from favorites
                deletePstmt.setInt(1, productId);
                deletePstmt.executeUpdate();
                logger.info("Removed product {} from favorites", productId);
            } else {
                // Add to favorites
                insertPstmt.setInt(1, productId);
                insertPstmt.executeUpdate();
                logger.info("Added product {} to favorites", productId);
            }
            
            conn.commit();
        } catch (SQLException e) {
            logger.error("Failed to toggle favorite in database", e);
            throw new DataAccessException("Failed to toggle favorite in database", e);
        }
    }

    public boolean isFavorited(int productId) throws DataAccessException {
        String sql = "SELECT id FROM favorites WHERE product_id = ?";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, productId);
            ResultSet rs = pstmt.executeQuery();
            
            return rs.next();
        } catch (SQLException e) {
            logger.error("Failed to check if product is favorited", e);
            throw new DataAccessException("Failed to check if product is favorited", e);
        }
    }
}
