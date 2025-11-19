package com.example.pos;

public class OrderItem {
    private int productId;
    private String name;
    private int quantity;
    private double price;

    public OrderItem(int productId, String name, int quantity, double price) {
        this.productId = productId; this.name = name; this.quantity = quantity; this.price = price;
    }

    public int getProductId() { return productId; }
    public String getName() { return name; }
    public int getQuantity() { return quantity; }
    public double getPrice() { return price; }
    public double getLineTotal() { return price * quantity; }
}
