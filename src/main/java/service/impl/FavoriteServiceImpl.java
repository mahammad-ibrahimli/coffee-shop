package service.impl;

import exceptions.DataAccessException;
import exceptions.ValidationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import repository.FavoriteRepository;
import service.FavoriteService;

import java.util.List;

public class FavoriteServiceImpl implements FavoriteService {
    private static final Logger logger = LoggerFactory.getLogger(FavoriteServiceImpl.class);
    private FavoriteRepository favoriteRepository;

    public FavoriteServiceImpl() {
        this.favoriteRepository = new FavoriteRepository();
    }

    @Override
    public List<Integer> getAllFavorites() throws DataAccessException {
        return favoriteRepository.findAll();
    }

    @Override
    public void toggleFavorite(int productId) throws DataAccessException, ValidationException {
        if (productId <= 0) {
            logger.warn("Invalid product ID: {}", productId);
            throw new ValidationException("Product ID must be positive");
        }
        
        List<Integer> favorites = getAllFavorites();
        
        if (favorites.contains(productId)) {
            favorites.remove(Integer.valueOf(productId));
            logger.info("Removed product {} from favorites", productId);
        } else {
            favorites.add(productId);
            logger.info("Added product {} to favorites", productId);
        }
        
        favoriteRepository.saveAll(favorites);
    }

    @Override
    public boolean isFavorited(int productId) throws DataAccessException {
        return getAllFavorites().contains(productId);
    }
}
