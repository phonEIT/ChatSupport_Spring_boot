package com.example.demo.service;

import com.example.demo.model.ClothingProduct;
import com.example.demo.repository.ClothingProductRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Transactional;

@Component
public class DataInitializer implements CommandLineRunner {

	private static final Logger logger = LoggerFactory.getLogger(DataInitializer.class);

	private final ClothingProductRepository productRepository;

	// Sử dụng Constructor Injection
	public DataInitializer(ClothingProductRepository productRepository) {
		this.productRepository = productRepository;
	}

	// Phương thức này sẽ được Spring Boot chạy sau khi ứng dụng và các Bean đã sẵn
	// sàng
	@Override
	@Transactional // Đảm bảo giao dịch được áp dụng
	public void run(String... args) throws Exception {
		if (productRepository.count() == 0) {
			logger.info("-> Khởi tạo dữ liệu sản phẩm mẫu (dùng CommandLineRunner)...");
			createSampleProducts();
			logger.info("-> Khởi tạo dữ liệu sản phẩm mẫu hoàn tất.");
		} else {
			logger.info("-> Dữ liệu sản phẩm đã tồn tại, bỏ qua bước khởi tạo.");
		}
//    	  createSampleProducts();
	}

	private void createSampleProducts() {
		// Thứ tự: name, category, material, price, availableSizes, description

		productRepository.save(new ClothingProduct("Áo Thun Cổ Tròn RAUN", "Áo Thun", "Cotton", 150000, "S, M, L, XL",
				"Áo thun 100% cotton, thấm hút mồ hôi tốt. Kiểu dáng trẻ trung, phù hợp cho cả nam và nữ."));

		productRepository.save(new ClothingProduct("Quần Jeans Slim Fit GUANJEANS", "Quần Jean", "Denim co giãn",
				350000, "28, 30, 32, 34",
				"Quần jean co giãn, ôm vừa phải, form dáng slim fit hiện đại. Chất liệu denim cao cấp, bền màu, không phai khi giặt."));

		productRepository.save(new ClothingProduct("Váy Khaki Cổ Bẻ BOMBER", "Váy/Đầm", "Kaki", 490000, "XS, S, M, L",
				"Váy kaki dáng A, cổ bẻ, có túi hộp. Phong cách thời thượng, thoải mái, phù hợp đi chơi, đi làm."));

		productRepository.save(
				new ClothingProduct("Áo Khoác Bomber CHAYWAY", "Áo Khoác", "Polyester, Lót dù", 650000, "S, M, L, XL",
						"Áo khoác bomber nhẹ, lớp lót dù. Thiết kế năng động, dễ dàng kết hợp với nhiều trang phục."));
	}
}