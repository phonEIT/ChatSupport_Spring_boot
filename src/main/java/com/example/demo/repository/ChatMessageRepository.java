package com.example.demo.repository;

import com.example.demo.model.ChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {
    
    // Tìm kiếm lịch sử chat theo Session ID, sắp xếp theo thời gian cũ nhất -> mới nhất
    List<ChatMessage> findBySessionIdOrderByTimestampAsc(String sessionId);
    
    // Phương thức xóa tất cả tin nhắn của một phiên
    @Modifying
    @Transactional
    void deleteBySessionId(String sessionId);
    
    // *** KHÔNG CÓ CÁC PHƯƠNG THỨC JPQL PHỨC TẠP Ở ĐÂY (findDistinctSessionIdsOrderByLatestMessage) ***
}