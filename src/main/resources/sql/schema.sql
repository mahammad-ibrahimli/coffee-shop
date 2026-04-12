-- Create products table
CREATE TABLE IF NOT EXISTS products (
    id SERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    price DECIMAL(10, 2) NOT NULL,
    image_url VARCHAR(500)
);

-- Create favorites table
CREATE TABLE IF NOT EXISTS favorites (
    id SERIAL PRIMARY KEY,
    product_id INTEGER NOT NULL REFERENCES products(id) ON DELETE CASCADE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(product_id)
);

-- Insert default products
INSERT INTO products (name, description, price, image_url) VALUES
    ('Espresso', 'Rich and bold, a concentrated shot of pure coffee perfection', 3.50, 'https://images.unsplash.com/photo-1510707577719-ae7c14805e3a?w=400&h=300&fit=crop'),
    ('Americano', 'Smooth espresso diluted with hot water for a milder taste', 4.00, 'https://images.unsplash.com/photo-1514432324607-a09d9b4aefdd?w=400&h=300&fit=crop'),
    ('Cappuccino', 'Perfect balance of espresso, steamed milk, and velvety foam', 4.50, 'https://images.unsplash.com/photo-1572442388796-11668a67e53d?w=400&h=300&fit=crop'),
    ('Latte', 'Creamy espresso with steamed milk and a light foam layer', 5.00, 'https://images.unsplash.com/photo-1461023058943-07fcbe16d735?w=400&h=300&fit=crop'),
    ('Mocha', 'Indulgent blend of espresso, chocolate, and steamed milk', 5.50, 'https://images.unsplash.com/photo-1578314675249-a6910f80cc4e?w=400&h=300&fit=crop'),
    ('Caramel Macchiato', 'Sweet vanilla syrup, steamed milk, espresso, and caramel drizzle', 6.00, 'https://images.unsplash.com/photo-1485808191679-5f86510681a2?w=400&h=300&fit=crop'),
    ('Iced Coffee', 'Refreshing cold brew coffee served over ice', 4.50, 'https://images.unsplash.com/photo-1517701550927-30cf4ba1dba5?w=400&h=300&fit=crop'),
    ('Flat White', 'Silky microfoam poured over a double ristretto', 5.00, 'https://images.unsplash.com/photo-1534778101976-62847782c213?w=400&h=300&fit=crop')
ON CONFLICT DO NOTHING;
