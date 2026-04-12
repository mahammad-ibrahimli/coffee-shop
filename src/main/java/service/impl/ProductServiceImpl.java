package service.impl;

import exceptions.DataAccessException;
import exceptions.ProductNotFoundException;
import model.Product;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import repository.ProductRepository;
import service.ProductService;

import java.util.ArrayList;
import java.util.List;

public class ProductServiceImpl implements ProductService {
    private static final Logger logger = LoggerFactory.getLogger(ProductServiceImpl.class);
    private ProductRepository productRepository;

    public ProductServiceImpl() {
        this.productRepository = new ProductRepository();
    }

    @Override
    public List<Product> getAllProducts() throws DataAccessException {
        List<Product> products = productRepository.findAll();
        if (products.isEmpty()) {
            logger.info("No products found, initializing with default products");
            products = getDefaultProducts();
            productRepository.saveAll(products);
        }
        return products;
    }

    @Override
    public Product getProductById(int id) throws DataAccessException, ProductNotFoundException {
        logger.debug("Looking for product with ID: {}", id);
        return getAllProducts().stream()
                .filter(p -> p.getId() == id)
                .findFirst()
                .orElseThrow(() -> {
                    logger.warn("Product not found with ID: {}", id);
                    return new ProductNotFoundException(id);
                });
    }

    private List<Product> getDefaultProducts() {
        List<Product> products = new ArrayList<>();
        products.add(new Product(1, "Espresso", "Rich and bold, a concentrated shot of pure coffee perfection", 3.50, "https://images.unsplash.com/photo-1510707577719-ae7c14805e3a?w=400&h=300&fit=crop"));
        products.add(new Product(2, "Americano", "Smooth espresso diluted with hot water for a milder taste", 4.00, "https://images.unsplash.com/photo-1514432324607-a09d9b4aefdd?w=400&h=300&fit=crop"));
        products.add(new Product(3, "Cappuccino", "Perfect balance of espresso, steamed milk, and velvety foam", 4.50, "https://images.unsplash.com/photo-1572442388796-11668a67e53d?w=400&h=300&fit=crop"));
        products.add(new Product(4, "Latte", "Creamy espresso with steamed milk and a light foam layer", 5.00, "https://images.unsplash.com/photo-1461023058943-07fcbe16d735?w=400&h=300&fit=crop"));
        products.add(new Product(5, "Mocha", "Indulgent blend of espresso, chocolate, and steamed milk", 5.50, "https://images.unsplash.com/photo-1578314675249-a6910f80cc4e?w=400&h=300&fit=crop"));
        products.add(new Product(6, "Caramel Macchiato", "Sweet vanilla syrup, steamed milk, espresso, and caramel drizzle", 6.00, "https://images.unsplash.com/photo-1485808191679-5f86510681a2?w=400&h=300&fit=crop"));
        products.add(new Product(7, "Iced Coffee", "Refreshing cold brew coffee served over ice", 4.50, "https://images.unsplash.com/photo-1517701550927-30cf4ba1dba5?w=400&h=300&fit=crop"));
        products.add(new Product(8, "Flat White", "Silky microfoam poured over a double ristretto", 5.00, "https://images.unsplash.com/photo-1534778101976-62847782c213?w=400&h=300&fit=crop"));
        return products;
    }
}
