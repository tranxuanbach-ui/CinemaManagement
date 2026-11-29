package com.example.main.dto;

import com.example.main.enums.ChatbotStep;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Lớp DTO (Data Transfer Object - đối tượng truyền dữ liệu) dùng để đóng gói toàn bộ câu trả lời
 * của Chatbot AI gửi về cho giao diện người dùng (Client/Frontend).
 *
 * <p>Vị trí trong kiến trúc: Lớp DTO đầu ra tại tầng Controller/Service
 * (trong kiến trúc Entity → Repository → Service → Controller), chứa nội dung phản hồi,
 * trạng thái hội thoại mới nhất, danh sách rạp phù hợp và các phim gợi ý kèm suất chiếu.
 *
 * <p>Giải thích các annotation trên class:
 * <ul>
 *   <li>{@code @Data}: Thư viện Lombok tự động tạo getter, setter, toString, equals, hashCode.</li>
 *   <li>{@code @Builder}: Cho phép dựng đối tượng theo từng bước gán giá trị gọn gàng.</li>
 *   <li>{@code @NoArgsConstructor}: Tạo hàm khởi tạo không tham số.</li>
 *   <li>{@code @AllArgsConstructor}: Tạo hàm khởi tạo đầy đủ tất cả các trường.</li>
 * </ul>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatbotResponse {

    /** Nội dung tin nhắn phản hồi bằng văn bản mà Chatbot trả lời cho người dùng. */
    private String reply;

    /**
     * Mã định danh của phiên hội thoại hiện tại.
     * - {@code @JsonProperty("conversation_id")}: Khi xuất ra JSON sẽ có tên trường là "conversation_id".
     */
    @JsonProperty("conversation_id")
    private String conversationId;

    /**
     * Bước tiếp theo mà Chatbot đang chờ người dùng trả lời (ví dụ: hỏi địa điểm, hỏi thể loại, hỏi giờ xem...).
     * - {@code @JsonProperty("pending_step")}: Tên trường khi chuyển sang JSON là "pending_step".
     */
    @JsonProperty("pending_step")
    private ChatbotStep pendingStep;

    /**
     * Trạng thái hội thoại đã được cập nhật sau lượt chat này, gửi về cho Client
     * để Client gửi lại ở lượt chat kế tiếp.
     */
    private ChatbotStateDto state;

    /**
     * Danh sách các rạp chiếu phim khớp với khu vực/yêu cầu của người dùng.
     * - {@code @JsonProperty("matched_cinemas")}: Tên trường trong JSON là "matched_cinemas".
     */
    @JsonProperty("matched_cinemas")
    private List<ChatbotCinemaDto> matchedCinemas;

    /** Danh sách các bộ phim được Chatbot gợi ý kèm thông tin lịch chiếu phù hợp. */
    private List<ChatbotMovieRecommendationDto> recommendations;

    /**
     * Danh sách các nút trả lời nhanh (gợi ý câu trả lời mẫu) hiển thị trên giao diện chat
     * để người dùng bấm chọn nhanh thay vì phải gõ chữ.
     * - {@code @JsonProperty("quick_replies")}: Tên trường trong JSON là "quick_replies".
     */
    @JsonProperty("quick_replies")
    private List<String> quickReplies;

    /**
     * Cờ đánh dấu (true/false) cho biết hệ thống có phải dùng phương án dự phòng:
     * gợi ý phim có điểm đánh giá cao khi không tìm được phim đúng hoàn toàn theo tiêu chí ban đầu hay không.
     * - {@code @JsonProperty("used_high_rating_fallback")}: Tên trường trong JSON là "used_high_rating_fallback".
     */
    @JsonProperty("used_high_rating_fallback")
    private boolean usedHighRatingFallback;

    /**
     * Cờ đánh dấu (true/false) cho biết hệ thống có đang áp dụng lịch gợi ý tối ưu cho người bận rộn
     * (ví dụ ưu tiên khung giờ đẹp hoặc cuối tuần) hay không.
     * - {@code @JsonProperty("used_ideal_busy_schedule")}: Tên trường trong JSON là "used_ideal_busy_schedule".
     */
    @JsonProperty("used_ideal_busy_schedule")
    private boolean usedIdealBusySchedule;

    /**
     * Tên nhà cung cấp/mô hình AI đã xử lý câu trả lời (ví dụ: Gemini, hoặc chế độ xử lý theo luật).
     * - {@code @JsonProperty("ai_provider")}: Tên trường trong JSON là "ai_provider".
     */
    @JsonProperty("ai_provider")
    private String aiProvider;
}
