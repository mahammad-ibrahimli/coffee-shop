package model;

public class Favorite {
    private int productId;

    public Favorite() {}

    public Favorite(int productId) {
        this.productId = productId;
    }

    public int getProductId() { return productId; }
    public void setProductId(int productId) { this.productId = productId; }
}
