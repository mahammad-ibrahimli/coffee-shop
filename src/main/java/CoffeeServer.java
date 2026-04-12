import com.sun.net.httpserver.HttpServer;

import config.ThymeleafConfig;

import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;
import exceptions.DataAccessException;
import exceptions.ValidationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import service.ProductService;
import service.FavoriteService;
import service.impl.ProductServiceImpl;
import service.impl.FavoriteServiceImpl;
import security.validation.RequestValidator;
import config.DatabaseInitializer;

import java.io.*;
import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.Map;

public class CoffeeServer {
    private static final Logger logger = LoggerFactory.getLogger(CoffeeServer.class);
    private static final int PORT = 8080;
    private TemplateEngine templateEngine;
    private ProductService productService;
    private FavoriteService favoriteService;

    public CoffeeServer() {
        templateEngine = ThymeleafConfig.getTemplateEngine();
        productService = new ProductServiceImpl();
        favoriteService = new FavoriteServiceImpl();
        
        // Initialize database schema
        DatabaseInitializer.initialize();
    }

    public void start() throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);
        
        server.createContext("/", new HomeHandler());
        server.createContext("/products", new ProductsHandler());
        server.createContext("/favorites", new FavoritesHandler());
        server.createContext("/toggle-favorite", new ToggleFavoriteHandler());
        server.createContext("/static", new StaticFileHandler());
        
        // Note: Security filters need to be integrated differently in HttpServer
        // For now, we'll integrate RequestValidator in the handlers directly
        
        server.setExecutor(null);
        server.start();
        
        System.out.println("Server started on http://localhost:" + PORT);
    }

    class HomeHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            try {
                logger.info("Handling home page request");
                Map<String, Object> model = new HashMap<>();
                model.put("products", productService.getAllProducts());
                model.put("favorites", favoriteService.getAllFavorites());
                
                Context context = new Context();
                context.setVariables(model);
                String html = templateEngine.process("index", context);
                
                exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
                exchange.sendResponseHeaders(200, html.getBytes().length);
                OutputStream os = exchange.getResponseBody();
                os.write(html.getBytes());
                os.close();
                logger.info("Home page request completed successfully");
            } catch (DataAccessException e) {
                logger.error("Data access error in HomeHandler", e);
                sendErrorResponse(exchange, 500, "Data Access Error", e.getMessage());
            } catch (Exception e) {
                logger.error("Unexpected error in HomeHandler", e);
                sendErrorResponse(exchange, 500, "Error", e.getMessage());
            }
        }
    }

    class ProductsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            try {
                logger.info("Handling products page request");
                Map<String, Object> model = new HashMap<>();
                model.put("products", productService.getAllProducts());
                model.put("favorites", favoriteService.getAllFavorites());
                
                Context context = new Context();
                context.setVariables(model);
                String html = templateEngine.process("products", context);
                
                exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
                exchange.sendResponseHeaders(200, html.getBytes().length);
                OutputStream os = exchange.getResponseBody();
                os.write(html.getBytes());
                os.close();
                logger.info("Products page request completed successfully");
            } catch (DataAccessException e) {
                logger.error("Data access error in ProductsHandler", e);
                sendErrorResponse(exchange, 500, "Data Access Error", e.getMessage());
            } catch (Exception e) {
                logger.error("Unexpected error in ProductsHandler", e);
                sendErrorResponse(exchange, 500, "Error", e.getMessage());
            }
        }
    }

    class FavoritesHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            try {
                logger.info("Handling favorites page request");
                Map<String, Object> model = new HashMap<>();
                model.put("products", productService.getAllProducts());
                model.put("favorites", favoriteService.getAllFavorites());
                model.put("showFavoritesOnly", true);
                
                Context context = new Context();
                context.setVariables(model);
                String html = templateEngine.process("products", context);
                
                exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
                exchange.sendResponseHeaders(200, html.getBytes().length);
                OutputStream os = exchange.getResponseBody();
                os.write(html.getBytes());
                os.close();
                logger.info("Favorites page request completed successfully");
            } catch (DataAccessException e) {
                logger.error("Data access error in FavoritesHandler", e);
                sendErrorResponse(exchange, 500, "Data Access Error", e.getMessage());
            } catch (Exception e) {
                logger.error("Unexpected error in FavoritesHandler", e);
                sendErrorResponse(exchange, 500, "Error", e.getMessage());
            }
        }
    }

    class ToggleFavoriteHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            try {
                if ("GET".equals(exchange.getRequestMethod())) {
                    String query = exchange.getRequestURI().getQuery();
                    String productId = null;
                    
                    if (query != null) {
                        for (String param : query.split("&")) {
                            String[] pair = param.split("=");
                            if (pair.length == 2 && "id".equals(pair[0])) {
                                productId = pair[1];
                                break;
                            }
                        }
                    }
                    
                    if (productId != null) {
                        // Validate product ID using RequestValidator
                        try {
                            RequestValidator.validateProductId(productId);
                        } catch (security.validation.ValidationException e) {
                            logger.warn("Validation error in ToggleFavoriteHandler: {}", e.getMessage());
                            sendErrorResponse(exchange, 400, "Validation Error", e.getMessage());
                            return;
                        }
                        
                        logger.info("Toggling favorite for product ID: {}", productId);
                        favoriteService.toggleFavorite(Integer.parseInt(productId));
                    }
                    
                    exchange.getResponseHeaders().set("Location", "/products");
                    exchange.sendResponseHeaders(302, 0);
                    exchange.close();
                }
            } catch (ValidationException e) {
                logger.warn("Validation error in ToggleFavoriteHandler", e);
                sendErrorResponse(exchange, 400, "Validation Error", e.getMessage());
            } catch (DataAccessException e) {
                logger.error("Data access error in ToggleFavoriteHandler", e);
                sendErrorResponse(exchange, 500, "Data Access Error", e.getMessage());
            } catch (Exception e) {
                logger.error("Unexpected error in ToggleFavoriteHandler", e);
                sendErrorResponse(exchange, 500, "Error", e.getMessage());
            }
        }
    }

    class StaticFileHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            try {
                String path = exchange.getRequestURI().getPath();
                String filePath = "src/main/resources" + path;
                
                File file = new File(filePath);
                if (file.exists()) {
                    logger.debug("Serving static file: {}", path);
                    byte[] bytes = Files.readAllBytes(file.toPath());
                    String contentType = getContentType(filePath);
                    
                    exchange.getResponseHeaders().set("Content-Type", contentType);
                    exchange.sendResponseHeaders(200, bytes.length);
                    OutputStream os = exchange.getResponseBody();
                    os.write(bytes);
                    os.close();
                } else {
                    logger.warn("Static file not found: {}", path);
                    sendErrorResponse(exchange, 404, "File Not Found", "The requested file was not found");
                }
            } catch (IOException e) {
                logger.error("Error reading static file", e);
                sendErrorResponse(exchange, 500, "File Read Error", "Error reading file: " + e.getMessage());
            }
        }
        
        private String getContentType(String filePath) {
            if (filePath.endsWith(".css")) return "text/css";
            if (filePath.endsWith(".js")) return "application/javascript";
            if (filePath.endsWith(".png")) return "image/png";
            if (filePath.endsWith(".jpg") || filePath.endsWith(".jpeg")) return "image/jpeg";
            return "text/plain";
        }
    }

    private void sendErrorResponse(HttpExchange exchange, int statusCode, String title, String message) throws IOException {
        try {
            Map<String, Object> model = new HashMap<>();
            model.put("errorTitle", title);
            model.put("errorMessage", message);
            model.put("errorCode", String.valueOf(statusCode));
            
            Context context = new Context();
            context.setVariables(model);
            String html = templateEngine.process("error", context);
            
            exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
            exchange.sendResponseHeaders(statusCode, html.getBytes().length);
            OutputStream os = exchange.getResponseBody();
            os.write(html.getBytes());
            os.close();
        } catch (Exception e) {
            logger.error("Failed to render error page", e);
            String fallbackResponse = title + ": " + message;
            exchange.sendResponseHeaders(statusCode, fallbackResponse.length());
            OutputStream os = exchange.getResponseBody();
            os.write(fallbackResponse.getBytes());
            os.close();
        }
    }

    public static void main(String[] args) throws IOException {
        CoffeeServer server = new CoffeeServer();
        server.start();
    }
}
