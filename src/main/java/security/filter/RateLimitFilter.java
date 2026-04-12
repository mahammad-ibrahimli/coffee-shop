package security.filter;

import com.sun.net.httpserver.Filter;
import com.sun.net.httpserver.HttpExchange;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class RateLimitFilter extends Filter {
    private static final Logger logger = LoggerFactory.getLogger(RateLimitFilter.class);
    private static final int MAX_REQUESTS_PER_MINUTE = 60;
    private static final long RATE_LIMIT_WINDOW_MS = 60 * 1000; // 1 minute
    
    private Map<String, AtomicInteger> requestCounts = new ConcurrentHashMap<>();
    private Map<String, Long> windowStartTimes = new ConcurrentHashMap<>();

    @Override
    public void doFilter(HttpExchange exchange, com.sun.net.httpserver.Filter.Chain chain) throws IOException {
        String clientIp = exchange.getRemoteAddress().getAddress().getHostAddress();
        String path = exchange.getRequestURI().getPath();
        
        // Skip rate limiting for static files
        if (path.startsWith("/static")) {
            chain.doFilter(exchange);
            return;
        }
        
        long currentTime = System.currentTimeMillis();
        Long windowStartTime = windowStartTimes.get(clientIp);
        
        // Reset window if needed
        if (windowStartTime == null || (currentTime - windowStartTime) > RATE_LIMIT_WINDOW_MS) {
            windowStartTimes.put(clientIp, currentTime);
            requestCounts.put(clientIp, new AtomicInteger(0));
        }
        
        AtomicInteger count = requestCounts.get(clientIp);
        int currentCount = count.incrementAndGet();
        
        logger.debug("Rate limit check for IP {}: {} requests", clientIp, currentCount);
        
        if (currentCount > MAX_REQUESTS_PER_MINUTE) {
            logger.warn("Rate limit exceeded for IP {}: {} requests", clientIp, currentCount);
            exchange.sendResponseHeaders(429, 0);
            exchange.close();
            return;
        }
        
        chain.doFilter(exchange);
    }
    
    @Override
    public String description() {
        return "Rate Limit Filter";
    }
}
