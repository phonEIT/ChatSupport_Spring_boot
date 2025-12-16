package com.example.demo.model;

import jakarta.persistence.*;

@Entity
@Table(name = "clothing_product")
public class ClothingProduct {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String category;
    private String material;
    private double price;
    private String availableSizes;
    
    @Column(columnDefinition = "TEXT")
    private String description;

    // Constructor mặc định (cần thiết cho JPA)
    public ClothingProduct() {
    }

    // Constructor đầy đủ
    public ClothingProduct(String name, String category, String material, double price, String availableSizes, String description) {
        this.name = name;
        this.category = category;
        this.material = material;
        this.price = price;
        this.availableSizes = availableSizes;
        this.description = description;
    }

    // --- Getters và Setters ---

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getMaterial() {
        return material;
    }

    public void setMaterial(String material) {
        this.material = material;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public String getAvailableSizes() {
        return availableSizes;
    }

    public void setAvailableSizes(String availableSizes) {
        this.availableSizes = availableSizes;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}