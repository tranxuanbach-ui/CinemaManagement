package com.example.main.dto;

import com.example.main.enums.ChatbotStep;
import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Lớp DTO (Data Transfer Object - đối tượng truyền dữ liệu) dùng để lưu trữ "trí nhớ" (trạng thái hội thoại)
 * của Chatbot AI qua nhiều lượt nhắn tin liên tiếp với người dùng.
 *
 * <p>Vì HTTP không tự nhớ thông tin giữa các lần gọi API, lớp này giữ lại những gì người dùng đã cung cấp
 * (địa điểm, rạp đã khớp, thể loại phim, ngày và khung giờ muốn xem, bước hỏi hiện tại...)
 * để truyền qua lại giữa Client và Server.
 *
 * <p>Vị trí trong kiến trúc: Lớp DTO trao đổi dữ liệu giữa Client và tầng Controller/Service
 * (trong mô hình Entity → Repository → Service → Controller).
 *
 * <p>Giải thích các annotation trên class:
 * <ul>
 *   <li>{@code @Data}: Thư viện Lombok tự động sinh getter, setter, toString, equals và hashCode.</li>
 *   <li>{@code @Builder}: Cho phép khởi tạo đối tượng theo dạng Builder nối tiếp dễ đọc.</li>
 *   <li>{@code @NoArgsConstructor}: Tạo hàm khởi tạo không tham số.</li>
 *   <li>{@code @AllArgsConstructor}: Tạo hàm khởi tạo nhận đủ tất cả các trường.</li>
 * </ul>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatbotStateDto {

    /** Khu vực hoặc địa điểm người dùng muốn tìm rạp (ví dụ: "Quận 1", "Thủ Đức"). */
    private String location;

    /**
     * Danh sách ID các rạp chiếu phim đã tìm thấy phù hợp với khu vực người dùng chọn.
     * - {@code @JsonProperty("matched_cinema_ids")}: Tên chuẩn trong JSON là "matched_cinema_ids".
     * - {@code @JsonAlias("matchedCinemaIds")}: Cũng nhận tên viết liền dạng camelCase "matchedCinemaIds".
     * - {@code @Builder.Default}: Khi dùng Builder mà không truyền giá trị, mặc định khởi tạo danh sách rỗng thay vì null.
     */
    @JsonProperty("matched_cinema_ids")
    @JsonAlias("matchedCinemaIds")
    @Builder.Default
    private List<Long> matchedCinemaIds = new ArrayList<>();

    /**
     * Danh sách tên các rạp chiếu phim tương ứng đã tìm thấy phù hợp.
     * - {@code @JsonProperty("matched_cinema_names")}: Tên chuẩn trong JSON là "matched_cinema_names".
     * - {@code @JsonAlias("matchedCinemaNames")}: Cũng nhận tên thay thế "matchedCinemaNames".
     * - {@code @Builder.Default}: Mặc định khởi tạo danh sách rỗng khi tạo bằng Builder.
     */
    @JsonProperty("matched_cinema_names")
    @JsonAlias("matchedCinemaNames")
    @Builder.Default
    private List<String> matchedCinemaNames = new ArrayList<>();

    /** Thể loại phim mà người dùng muốn xem (ví dụ: "Hành động", "Kinh dị", "Hoạt hình"). */
    private String genre;

    /**
     * Cờ đánh dấu người dùng có chọn bỏ qua bước hỏi thể loại phim hay không.
     * - {@code @JsonProperty("genre_skipped")}: Tên chuẩn trong JSON là "genre_skipped".
     * - {@code @JsonAlias("genreSkipped")}: Cũng nhận tên "genreSkipped".
     */
    @JsonProperty("genre_skipped")
    @JsonAlias("genreSkipped")
    private boolean genreSkipped;

    /**
     * Mã định danh khung giờ xem phim người dùng chọn (ví dụ: "morning", "evening").
     * - {@code @JsonProperty("time_slot")}: Tên chuẩn trong JSON là "time_slot".
     * - {@code @JsonAlias("timeSlot")}: Cũng nhận tên "timeSlot".
     */
    @JsonProperty("time_slot")
    @JsonAlias("timeSlot")
    private String timeSlot;

    /**
     * Nhãn mô tả khung giờ bằng chữ dễ đọc cho người dùng (ví dụ: "Buổi tối (18:00 - 22:00)").
     * - {@code @JsonProperty("time_label")}: Tên chuẩn trong JSON là "time_label".
     * - {@code @JsonAlias("timeLabel")}: Cũng nhận tên "timeLabel".
     */
    @JsonProperty("time_label")
    @JsonAlias("timeLabel")
    private String timeLabel;

    /**
     * Giờ bắt đầu của khoảng thời gian người dùng muốn đi xem phim.
     * - {@code @JsonProperty("start_time")}: Tên chuẩn trong JSON là "start_time".
     * - {@code @JsonAlias("startTime")}: Cũng nhận tên "startTime".
     * - {@code @JsonFormat(pattern = "HH:mm")}: Quy định định dạng giờ:phút (ví dụ "18:30") khi đọc/ghi JSON.
     */
    @JsonProperty("start_time")
    @JsonAlias("startTime")
    @JsonFormat(pattern = "HH:mm")
    private LocalTime startTime;

    /**
     * Giờ kết thúc của khoảng thời gian người dùng muốn đi xem phim.
     * - {@code @JsonProperty("end_time")}: Tên chuẩn trong JSON là "end_time".
     * - {@code @JsonAlias("endTime")}: Cũng nhận tên "endTime".
     * - {@code @JsonFormat(pattern = "HH:mm")}: Quy định định dạng giờ:phút (ví dụ "22:00") khi đọc/ghi JSON.
     */
    @JsonProperty("end_time")
    @JsonAlias("endTime")
    @JsonFormat(pattern = "HH:mm")
    private LocalTime endTime;

    /**
     * Ngày cụ thể mà người dùng dự định đi xem phim.
     * - {@code @JsonProperty("target_date")}: Tên chuẩn trong JSON là "target_date".
     * - {@code @JsonAlias("targetDate")}: Cũng nhận tên "targetDate".
     * - {@code @JsonFormat(pattern = "yyyy-MM-dd")}: Quy định định dạng năm-tháng-ngày (ví dụ "2026-11-29").
     */
    @JsonProperty("target_date")
    @JsonAlias("targetDate")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate targetDate;

    /**
     * Cờ đánh dấu người dùng chỉ muốn lọc các suất chiếu vào cuối tuần (Thứ 7, Chủ nhật).
     * - {@code @JsonProperty("weekend_only")}: Tên chuẩn trong JSON là "weekend_only".
     * - {@code @JsonAlias("weekendOnly")}: Cũng nhận tên "weekendOnly".
     */
    @JsonProperty("weekend_only")
    @JsonAlias("weekendOnly")
    private boolean weekendOnly;

    /**
     * Cờ đánh dấu người dùng có chọn bỏ qua bước chọn khung giờ hay không.
     * - {@code @JsonProperty("time_skipped")}: Tên chuẩn trong JSON là "time_skipped".
     * - {@code @JsonAlias("timeSkipped")}: Cũng nhận tên "timeSkipped".
     */
    @JsonProperty("time_skipped")
    @JsonAlias("timeSkipped")
    private boolean timeSkipped;

    /**
     * Bước hiện tại trong quy trình tư vấn mà Chatbot đang chờ người dùng phản hồi.
     * - {@code @JsonProperty("pending_step")}: Tên chuẩn trong JSON là "pending_step".
     * - {@code @JsonAlias("pendingStep")}: Cũng nhận tên "pendingStep".
     * - {@code @Builder.Default}: Mặc định ban đầu là bước hỏi địa điểm ({@code ChatbotStep.LOCATION}).
     */
    @JsonProperty("pending_step")
    @JsonAlias("pendingStep")
    @Builder.Default
    private ChatbotStep pendingStep = ChatbotStep.LOCATION;

    /**
     * Tạo một bản sao độc lập (deep copy cho các danh sách) của trạng thái hội thoại hiện tại.
     * Giúp thay đổi dữ liệu ở lượt xử lý mới mà không làm ảnh hưởng ngoài ý muốn đến đối tượng trạng thái gốc.
     *
     * @return Một đối tượng {@code ChatbotStateDto} mới có cùng toàn bộ dữ liệu với đối tượng hiện tại.
     */
    public ChatbotStateDto copy() {
        // Bước 1: Dùng Builder sao chép toàn bộ các trường giá trị đơn lẻ (location, genre, thời gian, các cờ boolean)
        // Bước 2: Với hai danh sách matchedCinemaIds và matchedCinemaNames, tạo ArrayList mới nếu khác null
        //         (hoặc tạo danh sách rỗng nếu bị null) để tránh dùng chung vùng nhớ với bản gốc
        // Bước 3: Với pendingStep, nếu bị null thì gán mặc định về bước LOCATION rồi trả về bản sao hoàn chỉnh
        return ChatbotStateDto.builder()
                .location(this.location)
                .matchedCinemaIds(this.matchedCinemaIds != null ? new ArrayList<>(this.matchedCinemaIds) : new ArrayList<>())
                .matchedCinemaNames(this.matchedCinemaNames != null ? new ArrayList<>(this.matchedCinemaNames) : new ArrayList<>())
                .genre(this.genre)
                .genreSkipped(this.genreSkipped)
                .timeSlot(this.timeSlot)
                .timeLabel(this.timeLabel)
                .startTime(this.startTime)
                .endTime(this.endTime)
                .targetDate(this.targetDate)
                .weekendOnly(this.weekendOnly)
                .timeSkipped(this.timeSkipped)
                .pendingStep(this.pendingStep != null ? this.pendingStep : ChatbotStep.LOCATION)
                .build();
    }
}
