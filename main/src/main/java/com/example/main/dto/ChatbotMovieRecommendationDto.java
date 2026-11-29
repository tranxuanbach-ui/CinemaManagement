package com.example.main.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

/**
 * Lớp DTO (Data Transfer Object - đối tượng truyền dữ liệu) đại diện cho một bộ phim được Chatbot AI
 * gợi ý cho người dùng, đi kèm thông tin phim và lịch chiếu chi tiết theo từng rạp.
 *
 * <p>Vị trí trong kiến trúc: Lớp DTO đầu ra dùng trong {@link ChatbotResponse} tại tầng Controller/Service
 * (trong kiến trúc Entity → Repository → Service → Controller) để trả dữ liệu gợi ý phim về cho giao diện.
 *
 * <p>Giải thích các annotation trên class:
 * <ul>
 *   <li>{@code @Data}: Thư viện Lombok tự động sinh getter, setter, toString, equals và hashCode.</li>
 *   <li>{@code @Builder}: Hỗ trợ tạo đối tượng theo dạng Builder dễ đọc.</li>
 *   <li>{@code @NoArgsConstructor}: Tạo hàm khởi tạo không tham số.</li>
 *   <li>{@code @AllArgsConstructor}: Tạo hàm khởi tạo đầy đủ tất cả các trường.</li>
 * </ul>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatbotMovieRecommendationDto {

    /**
     * Mã định danh (ID) của bộ phim được gợi ý.
     * - {@code @JsonProperty("movie_id")}: Tên trường trong JSON là "movie_id".
     */
    @JsonProperty("movie_id")
    private Long movieId;

    /** Tên (tiêu đề) của bộ phim được gợi ý. */
    private String title;

    /** Điểm đánh giá của bộ phim để người dùng tham khảo độ hay của phim. */
    private Double rating;

    /**
     * Đường dẫn URL ảnh áp phích (poster) của bộ phim.
     * - {@code @JsonProperty("poster_url")}: Tên trường trong JSON là "poster_url".
     */
    @JsonProperty("poster_url")
    private String posterUrl;

    /**
     * Thời lượng chiếu của bộ phim tính theo phút.
     * - {@code @JsonProperty("runtime_minutes")}: Tên trường trong JSON là "runtime_minutes".
     */
    @JsonProperty("runtime_minutes")
    private Integer runtimeMinutes;

    /** Danh sách tên các thể loại của bộ phim (ví dụ: ["Hành động", "Phiêu lưu"]). */
    private List<String> genres;

    /**
     * Danh sách các rạp có chiếu bộ phim này kèm khung giờ chiếu cụ thể theo từng ngày.
     * - {@code @JsonProperty("cinema_showtimes")}: Tên trường trong JSON là "cinema_showtimes".
     */
    @JsonProperty("cinema_showtimes")
    private List<CinemaShowtimeGroupDto> cinemaShowtimes;

    /**
     * Lớp DTO con nhóm các lịch chiếu của bộ phim theo từng rạp chiếu phim cụ thể.
     *
     * <p>Giải thích các annotation trên class:
     * <ul>
     *   <li>{@code @Data}: Tự động tạo getter, setter, toString, equals, hashCode.</li>
     *   <li>{@code @Builder}: Hỗ trợ khởi tạo bằng Builder Pattern.</li>
     *   <li>{@code @NoArgsConstructor}: Tạo hàm khởi tạo không tham số.</li>
     *   <li>{@code @AllArgsConstructor}: Tạo hàm khởi tạo đầy đủ tham số.</li>
     * </ul>
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CinemaShowtimeGroupDto {
        /**
         * Mã định danh (ID) của rạp chiếu phim.
         * - {@code @JsonProperty("cinema_id")}: Tên trường trong JSON là "cinema_id".
         */
        @JsonProperty("cinema_id")
        private Long cinemaId;

        /**
         * Tên chi nhánh rạp chiếu phim.
         * - {@code @JsonProperty("cinema_name")}: Tên trường trong JSON là "cinema_name".
         */
        @JsonProperty("cinema_name")
        private String cinemaName;

        /**
         * Tên hệ thống/chuỗi rạp chiếu phim (ví dụ: "CGV", "BHD").
         * - {@code @JsonProperty("system_name")}: Tên trường trong JSON là "system_name".
         */
        @JsonProperty("system_name")
        private String systemName;

        /** Danh sách lịch chiếu theo từng ngày tại rạp này. */
        private List<ShowtimeSlotDto> schedules;
    }

    /**
     * Lớp DTO con lưu thông tin các khung giờ chiếu trong một ngày cụ thể tại rạp.
     *
     * <p>Giải thích các annotation trên class:
     * <ul>
     *   <li>{@code @Data}: Tự động tạo getter, setter, toString, equals, hashCode.</li>
     *   <li>{@code @Builder}: Hỗ trợ khởi tạo bằng Builder Pattern.</li>
     *   <li>{@code @NoArgsConstructor}: Tạo hàm khởi tạo không tham số.</li>
     *   <li>{@code @AllArgsConstructor}: Tạo hàm khởi tạo đầy đủ tham số.</li>
     * </ul>
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ShowtimeSlotDto {
        /**
         * Ngày chiếu phim.
         * - {@code @JsonFormat(pattern = "yyyy-MM-dd")}: Định dạng ngày xuất ra JSON theo chuẩn năm-tháng-ngày (ví dụ "2026-11-29").
         */
        @JsonFormat(pattern = "yyyy-MM-dd")
        private LocalDate date;

        /**
         * Nhãn hiển thị ngày thân thiện cho người dùng (ví dụ: "Hôm nay", "Thứ Bảy (29/11)").
         * - {@code @JsonProperty("date_label")}: Tên trường trong JSON là "date_label".
         */
        @JsonProperty("date_label")
        private String dateLabel;

        /**
         * Nhãn gợi ý mức độ phù hợp/độ đông hoặc lịch bận rộn cho ngày chiếu này (nếu có).
         * - {@code @JsonProperty("busy_badge")}: Tên trường trong JSON là "busy_badge".
         */
        @JsonProperty("busy_badge")
        private String busyBadge;

        /** Danh sách các khung giờ bắt đầu chiếu trong ngày (ví dụ: ["18:30", "20:15", "22:00"]). */
        private List<String> times;
    }
}
