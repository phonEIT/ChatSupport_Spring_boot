document.addEventListener('DOMContentLoaded', function() {
	// 1. Lấy các phần tử giao diện
	const promptInput = document.getElementById('promptInput');
	const submitBtn = document.getElementById('submitBtn');
	const loadingIndicator = document.getElementById('loadingIndicator');
	const chatMessages = document.getElementById('chatMessages');
	const chatList = document.getElementById('chatList');
	const newChatBtn = document.getElementById('newChatBtn');
    const deleteChatBtn = document.getElementById('deleteChatBtn'); // Lấy nút xóa

	// Biến trạng thái để theo dõi phiên đang hoạt động
	let currentSessionId = null;

	// --- Hàm Hỗ Trợ: Thêm tin nhắn vào khung chat ---
	function addMessage(sender, text) {
		const messageDiv = document.createElement('div');
		messageDiv.classList.add('chat-message', sender);
		const messageBubble = document.createElement('div');
		messageBubble.classList.add('message-bubble');
		
		messageBubble.innerHTML = text.trim().replace(/\n/g, '<br>'); 
		
		messageDiv.appendChild(messageBubble);
		chatMessages.appendChild(messageDiv);
		chatMessages.scrollTop = chatMessages.scrollHeight;
	}
    
    // --- Hàm Hỗ Trợ: Dựng và gắn sự kiện cho LI trong Sidebar ---
    function createSidebarItem(sessionId, title, time) {
        const newLi = document.createElement('li');
        newLi.dataset.chatId = sessionId;
        
        const displayTitle = title && title.trim() !== '' ? title : `Phiên ${sessionId.substring(0, 8)}...`;

        newLi.innerHTML = `<span class="chat-list-item-title">${displayTitle}</span> <span class="chat-list-item-time">${time}</span>`;
        
        newLi.addEventListener('click', () => {
            setActiveSession(sessionId);
        });
        return newLi;
    }


	// --- Hàm Hỗ Trợ: Hiển thị lịch sử chat từ CSDL ---
	async function loadChatHistory(sessionId) {
		if (!sessionId) return;

		chatMessages.innerHTML = ''; 
		addMessage('gemini', 'Đang tải lịch sử...');

		try {
			const response = await fetch(`/api/ai/history/${sessionId}`);
			if (!response.ok) throw new Error(`HTTP status: ${response.status}`);

			const history = await response.json(); 
            
            chatMessages.innerHTML = ''; 
            
			if (history.length === 0) {
				addMessage('gemini', 'Chào bạn! Tôi có thể tư vấn sản phẩm gì cho bạn?');
			} else {
				history.forEach(msg => {
					addMessage(msg.sender, msg.content);
				});
			}
		} catch (error) {
			console.error('Lỗi khi tải lịch sử chat:', error);
			chatMessages.innerHTML = '';
			addMessage('gemini', 'Lỗi: Không thể tải lịch sử chat từ server.');
		}
	}

	// --- Logic Xử lý Side Bar ---

	function setActiveSession(sessionId) {
		chatList.querySelectorAll('li').forEach(li => {
			li.classList.remove('active');
		});
		const newActive = chatList.querySelector(`[data-chat-id="${sessionId}"]`);
		if (newActive) {
			newActive.classList.add('active');
		}

		currentSessionId = sessionId;
		loadChatHistory(sessionId);
	}

	function updateChatTitle(sessionId, firstMessage) {
		const li = chatList.querySelector(`[data-chat-id="${sessionId}"]`);
		if (li) {
			const titleSpan = li.querySelector('.chat-list-item-title');
			if (titleSpan && (titleSpan.textContent.includes('Chat mới') || titleSpan.textContent.includes('...'))) {
				titleSpan.textContent = firstMessage.substring(0, 30) + (firstMessage.length > 30 ? '...' : '');
			}
		}
	}

	// Khởi tạo phiên mới
	function createNewChat() {
		const newId = crypto.randomUUID(); 
		const timeString = 'Vừa tạo';

		const newLi = createSidebarItem(newId, 'Chat mới', timeString);
		
		chatList.prepend(newLi); 
		setActiveSession(newId); 
	}
    
    // --- Logic Xóa Phiên Chat ---
    async function deleteSession() {
        if (!currentSessionId) {
            alert('Vui lòng chọn một phiên chat để xóa.');
            return;
        }
        
        const confirmDelete = confirm(`Bạn có chắc chắn muốn xóa vĩnh viễn phiên chat: ${currentSessionId.substring(0, 8)}...?`);
        if (!confirmDelete) {
            return;
        }
        
        // 1. Gửi yêu cầu DELETE đến Backend
        try {
            const response = await fetch(`/api/ai/session/${currentSessionId}`, { method: 'DELETE' });

            if (!response.ok) {
                const errorDetail = await response.text();
                console.error("Lỗi chi tiết từ Server:", errorDetail);
                throw new Error(`HTTP status: ${response.status}`);
            }

            // 2. Xóa mục đó khỏi Sidebar UI
            const elementToDelete = chatList.querySelector(`[data-chat-id="${currentSessionId}"]`);
            if (elementToDelete) {
                elementToDelete.remove();
            }
            
            // 3. Tải lại danh sách phiên và chuyển sang phiên mới
            loadInitialSessions();
            
        } catch (error) {
            console.error('Lỗi khi xóa phiên:', error);
            alert(`Lỗi: Không thể xóa phiên chat. Chi tiết: ${error.message}`);
        }
    }


    // --- Tải Danh sách Phiên ban đầu (Tải động từ Backend) ---
    async function loadInitialSessions() {
        try {
            const response = await fetch('/api/ai/sessions');
            if (!response.ok) throw new Error(`HTTP status: ${response.status}`);
            
            const sessionIds = await response.json(); 
            
            chatList.innerHTML = ''; 
            
            if (sessionIds && sessionIds.length > 0) {
                let firstId = null;
                
                sessionIds.reverse().forEach(id => { 
                    const title = `Phiên ${id.substring(0, 8)}...`;
                    const newLi = createSidebarItem(id, title, 'Đã lưu');
                    
                    chatList.appendChild(newLi);
                    if (!firstId) firstId = id;
                });
                
                setActiveSession(firstId);
            } else {
                createNewChat(); 
            }
        } catch (error) {
            console.error('Lỗi khi tải danh sách phiên:', error);
            createNewChat();
        }
    }


	// --- Xử lý sự kiện Gửi (Click hoặc Enter) ---

	async function sendRequest() {
		const prompt = promptInput.value.trim();
		if (!prompt || !currentSessionId) {
			return;
		}

		addMessage('user', prompt);
		promptInput.value = '';

		loadingIndicator.style.display = 'inline-block';
		submitBtn.disabled = true;
		promptInput.disabled = true;

		try {
			const response = await fetch('/api/ai/generate', {
				method: 'POST',
				headers: {
					'Content-Type': 'application/json'
				},
				body: JSON.stringify({
					sessionId: currentSessionId,
					prompt: prompt
				})
			});

			if (!response.ok) {
				const errorDetail = await response.text();
				console.error("Lỗi chi tiết từ Server:", errorDetail);
				throw new Error(`HTTP error! status: ${response.status}. Chi tiết: ${errorDetail.substring(0, 50)}...`);
			}

			const resultText = await response.text();

			addMessage('gemini', resultText);

			updateChatTitle(currentSessionId, prompt);

		} catch (error) {
			console.error('Lỗi khi gọi API:', error);
			addMessage('gemini', `Đã xảy ra lỗi: ${error.message || 'Lỗi kết nối API.'}`);
		} finally {
			loadingIndicator.style.display = 'none';
			submitBtn.disabled = false;
			promptInput.disabled = false;
			promptInput.focus();
		}
	}


	// --- Gắn Sự kiện ---

	submitBtn.addEventListener('click', sendRequest);
	promptInput.addEventListener('keydown', (event) => {
		if (event.key === 'Enter' && !event.shiftKey) {
			event.preventDefault();
			sendRequest();
		}
	});
	newChatBtn.addEventListener('click', createNewChat);
    deleteChatBtn.addEventListener('click', deleteSession); 

	// Tự động điều chỉnh chiều cao của textarea
	promptInput.addEventListener('input', () => {
		promptInput.style.height = 'auto';
		promptInput.style.height = promptInput.scrollHeight + 'px';
		if (promptInput.scrollHeight > 100) {
			promptInput.style.overflowY = 'auto';
		} else {
			promptInput.style.overflowY = 'hidden';
		}
	});
    
    // Bắt đầu tải dữ liệu khi trang được tải
	loadInitialSessions();
});