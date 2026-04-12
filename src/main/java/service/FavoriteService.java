package service;

import exceptions.DataAccessException;
import exceptions.ValidationException;

import java.util.List;

public interface FavoriteService {
    List<Integer> getAllFavorites() throws DataAccessException;
    void toggleFavorite(int productId) throws DataAccessException, ValidationException;
    boolean isFavorited(int productId) throws DataAccessException;
}
