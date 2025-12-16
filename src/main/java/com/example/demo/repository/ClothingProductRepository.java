package com.example.demo.repository;

import com.example.demo.model.ClothingProduct;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClothingProductRepository extends JpaRepository<ClothingProduct, Long> {
    // Không cần phương thức tùy chỉnh, findAll() là đủ
}