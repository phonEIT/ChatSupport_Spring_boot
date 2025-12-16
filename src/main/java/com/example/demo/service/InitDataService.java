//package com.example.demo.service;
//
//import com.example.demo.model.ClothingProduct;
//import com.example.demo.repository.ClothingProductRepository;
//import jakarta.annotation.PostConstruct;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Service;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//
//@Service
//public class InitDataService {
//
//    private static final Logger logger = LoggerFactory.getLogger(InitDataService.class);
//    
//    @Autowired
//    private ClothingProductRepository productRepository;
//
//    @PostConstruct
//    public void init() {
//        if (productRepository.count() == 0) {
//            logger.info("-> Khởi tạo dữ liệu sản phẩm mẫu...");
//            createSampleProducts();
//            logger.info("-> Khởi tạo dữ liệu sản phẩm mẫu hoàn tất.");
//        } else {
//            logger.info("-> Dữ liệu sản phẩm đã tồn tại, bỏ qua bước khởi tạo.");
//        }
//    }
//
//    private void createSampleProducts() {
////        // Thứ tự: name, category, description, price, available_sizes, material
////        productRepository.save(new ClothingProduct(
////                "Áo Thun Cổ Tròn RAUN", 
////                "Áo Thun", 
////                "Áo thun 100% cotton, thấm hút mồ hôi tốt. Kiểu dáng trẻ trung, phù hợp cho cả nam và nữ.", 
////                150000, 
////                "S, M, L, XL",
////                "Cotton"
////        ));
////        
////        productRepository.save(new ClothingProduct(
////                "Quần Jeans Slim Fit GUANJEANS", 
////                "Quần Jean", 
////                "Quần jean co giãn, ôm vừa phải, form dáng slim fit hiện đại. Chất liệu denim cao cấp, bền màu, không phai khi giặt.", 
////                350000, 
////                "28, 30, 32, 34",
////                "Denim co giãn"
////        ));
////        
////        productRepository.save(new ClothingProduct(
////                "Váy Khaki Cổ Bẻ BOMBER", 
////                "Váy/Đầm", 
////                "Váy kaki dáng A, cổ bẻ, có túi hộp. Phong cách thời thượng, thoải mái, phù hợp đi chơi, đi làm.", 
////                490000, 
////                "XS, S, M, L",
////                "Kaki"
////        ));
////        
////        productRepository.save(new ClothingProduct(
////                "Áo Khoác Bomber CHAYWAY", 
////                "Áo Khoác", 
////                "Áo khoác bomber nhẹ, lớp lót dù. Thiết kế năng động, dễ dàng kết hợp với nhiều trang phục.", 
////                650000, 
////                "S, M, L, XL",
////                "Polyester, Lót dù"
////        ));
//    }
//}