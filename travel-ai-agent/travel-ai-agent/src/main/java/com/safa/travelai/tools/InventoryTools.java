package com.safa.travelai.tools;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
public class InventoryTools {

    private final Map<String, Integer> stock = Map.of(
            "Bluetooth Headphones", 5,
            "Wireless Mouse", 42,
            "USB-C Cable", 0,
            "Laptop Stand", 12,
            "External Hard Drive", 7,
            "Smartphone Case", 0,
            "Portable Charger", 15,
            "Gaming Keyboard", 3,
            "Webcam", 8,
            "Noise-Cancelling Earbuds", 0
    );

    @Tool(description = "Check the stock availability of a product by its name")
    public String checkStock(String productName) {
        System.out.println("calling checkStock tool");
        System.out.println("Checking stock for product: " + productName);

        Integer quantity = stock.get(productName);

        if (quantity == null) {
            return "Product not found";
        } else if (quantity > 0) {
            return "In Stock: " + quantity + " units available";
        } else {
            return "Out of Stock";
        }
    }

    @Tool(description = "Get the total number of products in stock")
    public Integer getTotalProductsInStock(){
        // return total number of products in stock
        System.out.println("calling getTotalProductsInStock tool");
        return stock.size();
    }

    // Tools to get all products
    @Tool(description = "Get a list of all products in stock")
    public List<String> getAllProductsInStock() {
        System.out.println("calling getAllProductsInStock tool");
        return new ArrayList<>(stock.keySet());
    }

}
