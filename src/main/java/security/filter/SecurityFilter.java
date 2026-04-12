package security.filter;

import com.sun.net.httpserver.Filter;
import com.sun.net.httpserver.HttpExchange;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

public class SecurityFilter extends Filter {
    private static final Logger logger = LoggerFactory.getLogger(SecurityFilter.class);

    @Override
    public void doFilter(HttpExchange exchange, com.sun.net.httpserver.Filter.Chain chain) throws IOException {
        String path = exchange.getRequestURI().getPath();
        String method = exchange.getRequestMethod();
        
        logger.debug("Security filter processing: {} {}", method, path);
        
        // Add security headers
        exchange.getResponseHeaders().set("X-Content-Type-Options", "nosniff");
        exchange.getResponseHeaders().set("X-Frame-Options", "DENY");
        exchange.getResponseHeaders().set("X-XSS-Protection", "1; mode=block");
        
        // Check for suspicious patterns in the request
        String query = exchange.getRequestURI().getQuery();
        if (query != null) {
            if (containsSuspiciousPatterns(query)) {
                logger.warn("Suspicious query pattern detected: {}", query);
                exchange.sendResponseHeaders(400, 0);
                exchange.close();
                return;
            }
        }
        
        chain.doFilter(exchange);
    }
    
    private boolean containsSuspiciousPatterns(String input) {
        String lowerInput = input.toLowerCase();
        return lowerInput.contains("<script") ||
               lowerInput.contains("javascript:") ||
               lowerInput.contains("onerror=") ||
               lowerInput.contains("onload=") ||
               lowerInput.contains("../") ||
               lowerInput.contains("alert(");
    }
    
    @Override
    public String description() {
        return "Security Filter";
    }
}
