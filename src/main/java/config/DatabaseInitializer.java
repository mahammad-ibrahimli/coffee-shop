package config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.Statement;

public class DatabaseInitializer {
    private static final Logger logger = LoggerFactory.getLogger(DatabaseInitializer.class);

    public static void initialize() {
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement()) {
            
            // Read SQL schema file
            String schema = readSchemaFile();
            
            // Execute SQL
            for (String sql : schema.split(";")) {
                String trimmedSql = sql.trim();
                if (!trimmedSql.isEmpty()) {
                    stmt.execute(trimmedSql);
                }
            }
            
            logger.info("Database initialized successfully");
        } catch (Exception e) {
            logger.error("Failed to initialize database", e);
        }
    }

    private static String readSchemaFile() throws IOException {
        InputStream inputStream = DatabaseInitializer.class.getClassLoader()
                .getResourceAsStream("sql/schema.sql");
        
        if (inputStream == null) {
            throw new IOException("Schema file not found: sql/schema.sql");
        }
        
        StringBuilder schema = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                schema.append(line).append("\n");
            }
        }
        
        return schema.toString();
    }
}
