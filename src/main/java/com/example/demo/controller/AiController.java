package com.example.demo.controller;

import java.util.List;
import java.util.Set; // <-- Sử dụng Set<String>
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.service.GeminiService;
import com.example.demo.model.ChatMessage;

@RestController
@RequestMapping("/api/ai")
public class AiController {

	private final GeminiService geminiService;

	public AiController(GeminiService geminiService) {
		this.geminiService = geminiService;
	}

	// Định nghĩa một cấu trúc JSON đơn giản cho yêu cầu
	record PromptRequest(String sessionId, String prompt) {
	}

	@PostMapping("/generate")
	public String generate(@RequestBody PromptRequest request) {
		String userPrompt = request.prompt();
		String sessionId = request.sessionId();

		return geminiService.getGeminiResponse(sessionId, userPrompt);
	}

	@GetMapping("/history/{sessionId}")
	public List<ChatMessage> getChatHistory(@PathVariable String sessionId) {
		return geminiService.getChatHistory(sessionId);
	}

    // Trả về Set<String> (không sắp xếp)
	@GetMapping("/sessions")
	public Set<String> getAllSessions() {
		return geminiService.getAllSessionIds();
	}

	@DeleteMapping("/session/{sessionId}")
	public ResponseEntity<Void> deleteChat(@PathVariable String sessionId) {
		geminiService.deleteChatSession(sessionId);
		return new ResponseEntity<>(HttpStatus.NO_CONTENT);
	}
}