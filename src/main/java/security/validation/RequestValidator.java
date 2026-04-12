package security.validation;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class RequestValidator {
    private static final Logger logger = LoggerFactory.getLogger(RequestValidator.class);

    public static void validateProductId(String productIdStr) throws ValidationException {
        if (productIdStr == null || productIdStr.trim().isEmpty()) {
            logger.warn("Product ID is null or empty");
            throw new ValidationException("Product ID cannot be empty");
        }

        try {
            int productId = Integer.parseInt(productIdStr);
            if (productId <= 0) {
                logger.warn("Invalid product ID: {}", productId);
                throw new ValidationException("Product ID must be positive");
            }
        } catch (NumberFormatException e) {
            logger.warn("Invalid product ID format: {}", productIdStr);
            throw new ValidationException("Product ID must be a valid number");
        }
    }

    public static void sanitizeInput(String input) throws ValidationException {
        if (input == null) {
            return;
        }

        // Check for potential XSS attacks
        String lowerInput = input.toLowerCase();
        if (lowerInput.contains("<script>") || lowerInput.contains("javascript:") || 
            lowerInput.contains("onerror=") || lowerInput.contains("onload=")) {
            logger.warn("Potentially malicious input detected");
            throw new ValidationException("Invalid input detected");
        }

        // Check for SQL injection patterns
        if (lowerInput.contains("'") || lowerInput.contains("\"") || 
            lowerInput.contains("--") || lowerInput.contains("/*") || 
            lowerInput.contains("*/") || lowerInput.contains("or 1=1")) {
            logger.warn("Potential SQL injection pattern detected");
            throw new ValidationException("Invalid input detected");
        }
    }

    public static String sanitizeString(String input) {
        if (input == null) {
            return "";
        }
        // Remove potentially dangerous characters
        return input.replaceAll("<", "&lt;")
                   .replaceAll(">", "&gt;")
                   .replaceAll("\"", "&quot;")
                   .replaceAll("'", "&#39;")
                   .trim();
    }
}
