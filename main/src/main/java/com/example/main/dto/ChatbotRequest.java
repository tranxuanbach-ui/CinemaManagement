package com.example.main.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Lớp DTO (Data Transfer Object - đối tượng truyền dữ liệu) dùng để tiếp nhận yêu cầu
 * từ người dùng gửi tới tính năng Chatbot AI tư vấn phim và suất chiếu.
 *
 * <p>Vị trí trong kiến trúc: Đây là lớp DTO đầu vào giúp truyền tin nhắn, ngữ cảnh cuộc trò chuyện
 * và vị trí người dùng từ giao diện (Client) vào tầng Controller/Service
 * (trong mô hình Entity → Repository → Service → Controller).
 *
 * <p>Giải thích các annotation trên class:
 * <ul>
 *   <li>{@code @Data}: Thư viện Lombok tự động tạo các hàm lấy/gán giá trị (getter/setter), toString, equals, hashCode.</li>
 *   <li>{@code @Builder}: Hỗ trợ tạo đối tượng theo mẫu Builder dễ đọc.</li>
 *   <li>{@code @NoArgsConstructor}: Tạo hàm khởi tạo không tham số để Spring đọc được dữ liệu JSON gửi lên.</li>
 *   <li>{@code @AllArgsConstructor}: Tạo hàm khởi tạo với đầy đủ tất cả các trường.</li>
 * </ul>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatbotRequest {

    /** Nội dung tin nhắn câu hỏi mà người dùng vừa nhập gửi cho Chatbot. */
    private String message;

    /**
     * Mã định danh của phiên hội thoại để phân biệt các cuộc trò chuyện khác nhau.
     * - {@code @JsonProperty("conversation_id")}: Tên chuẩn trong JSON là "conversation_id".
     * - {@code @JsonAlias({"conversationId", "sessionId", "session_id"})}: Chấp nhận nhiều cách đặt tên khác nhau
     *   từ phía người dùng gửi lên như "conversationId", "sessionId" hoặc "session_id".
     */
    @JsonProperty("conversation_id")
    @JsonAlias({"conversationId", "sessionId", "session_id"})
    private String conversationId;

    /**
     * Trạng thái hiện tại của cuộc trò chuyện (lưu các thông tin đã hỏi được ở các lượt trước
     * như khu vực, thể loại phim, khung giờ...).
     */
    private ChatbotStateDto state;

    /**
     * Danh sách lịch sử các tin nhắn qua lại trước đó trong cuộc trò chuyện
     * để Chatbot hiểu ngữ cảnh liên tục.
     */
    private List<ChatbotHistoryItemDto> history;

    /**
     * Tên địa điểm/khu vực của người dùng dưới dạng chữ (ví dụ: "Quận 1", "Hà Nội").
     * - {@code @JsonProperty("user_location")}: Tên trường chuẩn trong JSON là "user_location".
     * - {@code @JsonAlias({"userLocation", "location"})}: Hỗ trợ đọc thêm tên "userLocation" hoặc "location".
     */
    @JsonProperty("user_location")
    @JsonAlias({"userLocation", "location"})
    private String userLocation;

    /** Tọa độ vĩ độ (latitude) của người dùng (nếu trình duyệt chia sẻ GPS để tìm rạp gần nhất). */
    private Double latitude;

    /** Tọa độ kinh độ (longitude) của người dùng (nếu trình duyệt chia sẻ GPS để tìm rạp gần nhất). */
    private Double longitude;

    /**
     * Lớp DTO con đại diện cho một tin nhắn đơn lẻ trong lịch sử hội thoại với Chatbot.
     *
     * <p>Giải thích các annotation trên class:
     * <ul>
     *   <li>{@code @Data}: Tự động tạo getter, setter, toString, equals, hashCode.</li>
     *   <li>{@code @Builder}: Hỗ trợ khởi tạo đối tượng theo dạng Builder.</li>
     *   <li>{@code @NoArgsConstructor}: Tự động tạo hàm khởi tạo không tham số.</li>
     *   <li>{@code @AllArgsConstructor}: Tự động tạo hàm khởi tạo đầy đủ tham số.</li>
     * </ul>
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ChatbotHistoryItemDto {
        /** Vai trò của người gửi tin nhắn (ví dụ: "user" là người dùng, "assistant"/"bot" là Chatbot). */
        private String role;

        /**
         * Nội dung văn bản của tin nhắn trong lịch sử.
         * - {@code @JsonProperty("content")}: Tên trường chuẩn trong JSON là "content".
         * - {@code @JsonAlias({"text", "message"})}: Chấp nhận cả tên thay thế là "text" hoặc "message".
         */
        @JsonProperty("content")
        @JsonAlias({"text", "message"})
        private String content;
    }
}
