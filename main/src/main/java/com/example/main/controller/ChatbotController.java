package com.example.main.controller;

import com.example.main.dto.ChatbotRequest;
import com.example.main.dto.ChatbotResponse;
import com.example.main.dto.ChatbotStateDto;
import com.example.main.service.ChatbotService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Bộ điều khiển (Controller) xử lý các API giao tiếp với trợ lý ảo Chatbot AI
 * (nhận câu hỏi của người dùng, duy trì ngữ cảnh hội thoại theo phiên làm việc và làm mới cuộc trò chuyện)
 * trong hệ thống quản lý rạp chiếu phim.
 *
 * <p>Kiến trúc hệ thống: Entity (Dữ liệu) → Repository (Truy xuất DB) → Service (Xử lý nghiệp vụ) → Controller (Tiếp nhận HTTP request).
 * Lớp này thuộc tầng <b>Controller</b>, tiếp nhận tin nhắn từ client, gọi ChatbotService xử lý và trả về câu trả lời JSON.</p>
 *
 * <p>Giải thích các annotation trên class:</p>
 * <ul>
 *   <li>{@code @RestController}: Đánh dấu lớp này là bộ điều khiển xử lý HTTP request và trả về dữ liệu dạng JSON.</li>
 *   <li>{@code @RequestMapping("/chatbot")}: Quy định đường dẫn gốc cho tất cả các API trong lớp này là {@code /chatbot}.</li>
 *   <li>{@code @RequiredArgsConstructor}: Annotation của Lombok, tự động tạo constructor cho các trường {@code final} để Spring tiêm (inject) Service vào.</li>
 * </ul>
 */
@RestController
@RequestMapping("/chatbot")
@RequiredArgsConstructor
public class ChatbotController {

    /**
     * Tên khóa (key) cố định dùng để lưu và lấy trạng thái cuộc trò chuyện của Chatbot bên trong HttpSession của người dùng.
     */
    private static final String SESSION_STATE_ATTR = "CHATBOT_CONVERSATION_STATE";

    /**
     * Service xử lý logic trò chuyện của Chatbot AI (hiểu ý định người dùng, tìm phim/suất chiếu và sinh câu trả lời).
     */
    private final ChatbotService chatbotService;

    /**
     * API gửi tin nhắn trò chuyện với Chatbot AI (Endpoint: POST /chatbot hoặc POST /chatbot/).
     * Trạng thái ngữ cảnh hội thoại được lưu lại trong {@link HttpSession} để Chatbot nhớ được nội dung các câu hỏi trước đó.
     *
     * <p>Giải thích annotation:</p>
     * <ul>
     *   <li>{@code @PostMapping({"", "/"})}: Ánh xạ yêu cầu HTTP POST tới cả đường dẫn {@code /chatbot} và {@code /chatbot/} (có hoặc không có dấu gạch chéo cuối).</li>
     *   <li>{@code @RequestBody(required = false)}: Lấy dữ liệu JSON từ phần thân request chuyển thành {@link ChatbotRequest};
     *       thuộc tính {@code required = false} cho phép request gửi lên có thể không có body (tránh báo lỗi khi body rỗng).</li>
     * </ul>
     *
     * @param request Đối tượng chứa tin nhắn/yêu cầu của người dùng gửi tới Chatbot (có thể null nếu client không gửi body).
     * @param session Đối tượng phiên làm việc (HttpSession) của người dùng dùng để lưu trữ trạng thái hội thoại giữa các lượt hỏi đáp.
     * @return {@link ResponseEntity} chứa mã HTTP 200 (OK) và câu trả lời cùng trạng thái mới từ Chatbot ({@link ChatbotResponse}).
     */
    @PostMapping({"", "/"})
    public ResponseEntity<ChatbotResponse> chat(
            @RequestBody(required = false) ChatbotRequest request,
            HttpSession session
    ) {
        // Bước 1: Đảm bảo request không bị null (nếu client không gửi body thì tạo đối tượng ChatbotRequest rỗng)
        ChatbotRequest safeRequest = request != null ? request : new ChatbotRequest();
        // Bước 2: Lấy trạng thái hội thoại trước đó của người dùng từ HttpSession
        ChatbotStateDto sessionState = (ChatbotStateDto) session.getAttribute(SESSION_STATE_ATTR);

        // Bước 3: Gọi ChatbotService để xử lý câu hỏi dựa trên ngữ cảnh cũ và nhận về câu trả lời + trạng thái mới
        ChatbotResponse response = chatbotService.chat(safeRequest, sessionState);
        // Bước 4: Cập nhật lại trạng thái hội thoại mới nhất vào HttpSession để dùng cho lượt hỏi tiếp theo
        session.setAttribute(SESSION_STATE_ATTR, response.getState());

        // Bước 5: Trả về phản hồi của Chatbot cho client với mã HTTP 200 (OK)
        return ResponseEntity.ok(response);
    }

    /**
     * API làm mới (xóa lịch sử/trạng thái) phiên trò chuyện hiện tại với Chatbot AI (Endpoint: POST /chatbot/reset).
     *
     * <p>Giải thích annotation:</p>
     * <ul>
     *   <li>{@code @PostMapping("/reset")}: Ánh xạ yêu cầu HTTP POST tới đường dẫn {@code /chatbot/reset}.</li>
     * </ul>
     *
     * @param session Đối tượng phiên làm việc (HttpSession) đang lưu trạng thái cuộc trò chuyện cần xóa.
     * @return {@link ResponseEntity} chứa mã HTTP 200 (OK) và thông báo đã làm mới phiên tư vấn AI dưới dạng cặp key-value JSON.
     */
    @PostMapping("/reset")
    public ResponseEntity<Map<String, String>> reset(HttpSession session) {
        // Bước 1: Xóa trạng thái hội thoại Chatbot đã lưu trong HttpSession
        session.removeAttribute(SESSION_STATE_ATTR);
        // Bước 2: Trả về thông báo JSON xác nhận đã làm mới phiên trò chuyện
        return ResponseEntity.ok(Map.of("message", "Đã làm mới phiên tư vấn AI."));
    }
}
