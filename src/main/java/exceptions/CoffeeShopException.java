package exceptions;

public class CoffeeShopException extends Exception {
    public CoffeeShopException(String message) {
        super(message);
    }

    public CoffeeShopException(String message, Throwable cause) {
        super(message, cause);
    }
}
