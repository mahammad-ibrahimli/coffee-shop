package exceptions;

public class ProductNotFoundException extends CoffeeShopException {
    public ProductNotFoundException(int productId) {
        super("Product not found with ID: " + productId);
    }

    public ProductNotFoundException(String message) {
        super(message);
    }
}
