package com.example.demo.service;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.google.genai.Client;
import com.google.genai.types.GenerateContentResponse;

import com.example.demo.repository.ChatMessageRepository;
import com.example.demo.repository.ClothingProductRepository;
import com.example.demo.model.ChatMessage;
import com.example.demo.model.ClothingProduct;

@Service
public class GeminiService {
    
    // Đã loại bỏ MAX_RETRIES và INITIAL_BACKOFF_MS để giữ ổn định
    
	private final Client client;
	private final ChatMessageRepository chatRepository;
	private final ClothingProductRepository productRepository;

	public GeminiService(@Value("${gemini.api.key}") String apiKey, ChatMessageRepository chatRepository,
			ClothingProductRepository productRepository) {
		this.client = Client.builder().apiKey(apiKey).build();
		this.chatRepository = chatRepository;
		this.productRepository = productRepository;
	}

	/**
	 * Phương thức xây dựng ngữ cảnh RAG từ thông tin sản phẩm
	 */
	@Transactional(readOnly = true) 
	private String getProductContext() {
		List<ClothingProduct> products = productRepository.findAll();
		StringBuilder productContextBuilder = new StringBuilder();
		productContextBuilder.append("Thông tin các sản phẩm quần áo có sẵn: \n");
		for (ClothingProduct p : products) {
			productContextBuilder.append("- Tên: ").append(p.getName()).append(", Giá: ").append(p.getPrice())
					.append(", Kích cỡ: ").append(p.getAvailableSizes()).append(". Mô tả: ").append(p.getDescription())
					.append("\n");
		}
		return productContextBuilder.toString();
	}

	/**
	 * Xử lý yêu cầu, thực hiện RAG, gọi Gemini và lưu lịch sử chat.
	 */
	@Transactional
	public String getGeminiResponse(String sessionId, String userQuestion) {

		// 1. Xây dựng ngữ cảnh RAG và Lịch sử
		String productContext = getProductContext();
		List<ChatMessage> history = chatRepository.findBySessionIdOrderByTimestampAsc(sessionId);

		StringBuilder historyContextBuilder = new StringBuilder();
		historyContextBuilder.append("--- LỊCH SỬ CHAT TRƯỚC: ---\n");
		for (ChatMessage msg : history) {
			historyContextBuilder.append(msg.getSender().toUpperCase()).append(": ").append(msg.getContent())
					.append("\n");
		}

		// 2. Xây dựng Prompt Cuối cùng
		String finalPrompt = "Bạn là chuyên gia tư vấn quần áo. Nhiệm vụ của bạn là tư vấn dựa trên thông tin sản phẩm và lịch sử chat đã cho. "
				+ historyContextBuilder.toString() + "\n--- THÔNG TIN SẢN PHẨM: ---\n" + productContext
				+ "\n--- CÂU HỎI NGƯỜI DÙNG HIỆN TẠI: ---\n" + userQuestion;

		try {
			// 3. LƯU TIN NHẮN NGƯỜI DÙNG VÀO CSDL
			ChatMessage userMsg = new ChatMessage(sessionId, "user", userQuestion);
			chatRepository.save(userMsg);

			// 4. GỌI GEMINI API (Không có Retry Logic phức tạp)
			GenerateContentResponse response = client.models.generateContent("gemini-2.5-flash", finalPrompt, null);
			String geminiText = response.text();

			// 5. LƯU PHẢN HỒI CỦA GEMINI VÀO CSDL
			ChatMessage geminiMsg = new ChatMessage(sessionId, "gemini", geminiText);
			chatRepository.save(geminiMsg);

			return geminiText;

		} catch (Exception e) {
            // Chỉ bắt lỗi chung
			System.err.println("Lỗi gọi Gemini API. Giao dịch sẽ bị rollback.");
			e.printStackTrace();
			return "Error calling Gemini API: " + (e.getMessage() != null ? e.getMessage() : "Unknown API error.");
		}
	}

	// Phương thức chỉ đọc
	@Transactional(readOnly = true) 
	public List<ChatMessage> getChatHistory(String sessionId) {
		return chatRepository.findBySessionIdOrderByTimestampAsc(sessionId);
	}

	/**
	 * Lấy danh sách tất cả các Session ID duy nhất (Sử dụng Set để loại bỏ trùng lặp)
	 */
	@Transactional(readOnly = true) 
	public Set<String> getAllSessionIds() {
		// Dùng Set (không sắp xếp) để giữ cho Repository đơn giản
		return chatRepository.findAll().stream()
                .map(msg -> msg.getSessionId())
                .collect(Collectors.toSet());
	}

	/**
	 * Xóa tất cả tin nhắn liên quan đến một sessionId
	 */
	@Transactional
	public void deleteChatSession(String sessionId) {
		chatRepository.deleteBySessionId(sessionId);
	}
}