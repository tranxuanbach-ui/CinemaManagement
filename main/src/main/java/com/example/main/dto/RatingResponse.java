package com.example.main.dto;

import com.example.main.entity.UserRating;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Lớp DTO (Data Transfer Object - đối tượng truyền dữ liệu) dùng để đóng gói thông tin
 * đánh giá phim trả về cho người dùng (Client/Frontend) dưới dạng dữ liệu JSON.
 *
 * <p>Vị trí trong kiến trúc: Lớp DTO làm cầu nối trả dữ liệu ra ngoài từ tầng Service/Controller
 * (trong kiến trúc Entity → Repository → Service → Controller), giúp tách biệt dữ liệu hiển thị
 * với cấu trúc bảng thật trong database.
 *
 * <p>Giải thích các annotation trên class:
 * <ul>
 *   <li>{@code @Data}: Thư viện Lombok tự động sinh các hàm lấy/gán dữ liệu (getter/setter), toString, equals, hashCode.</li>
 *   <li>{@code @Builder}: Cho phép tạo nhanh đối tượng theo từng bước gán giá trị gọn gàng.</li>
 *   <li>{@code @NoArgsConstructor}: Tự động tạo hàm khởi tạo không tham số.</li>
 *   <li>{@code @AllArgsConstructor}: Tự động tạo hàm khởi tạo với đầy đủ tất cả các trường.</li>
 * </ul>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RatingResponse {
    /** Mã định danh (ID) duy nhất của bản ghi đánh giá trong hệ thống. */
    private Long id;

    /** Mã định danh (ID) của người dùng đã thực hiện đánh giá. */
    private Long userId;

    /** Tên đăng nhập của người dùng đã đánh giá phim. */
    private String username;

    /** Mã định danh (ID) của bộ phim được đánh giá. */
    private Long movieId;

    /** Tên (tiêu đề) của bộ phim được đánh giá. */
    private String movieTitle;

    /** Đường dẫn URL ảnh áp phích (poster) của bộ phim để hiển thị lên giao diện. */
    private String moviePosterUrl;

    /** Số điểm đánh giá mà người dùng đã chấm cho phim. */
    private Double rating;

    /** Ngày và giờ đánh giá được tạo lần đầu. */
    private LocalDateTime createdAt;

    /** Ngày và giờ đánh giá được chỉnh sửa/cập nhật lần gần nhất. */
    private LocalDateTime updatedAt;

    /**
     * Chuyển đổi dữ liệu từ đối tượng bảng database ({@link UserRating}) sang đối tượng DTO ({@link RatingResponse})
     * để trả về cho giao diện người dùng.
     *
     * @param entity Đối tượng {@code UserRating} lấy từ database.
     * @return Đối tượng {@code RatingResponse} chứa đầy đủ thông tin cần hiển thị, hoặc {@code null} nếu đầu vào rỗng.
     */
    public static RatingResponse fromEntity(UserRating entity) {
        // Bước 1: Kiểm tra nếu đối tượng đầu vào bị rỗng (null) thì trả về null ngay để tránh lỗi chương trình
        if (entity == null) return null;

        // Bước 2: Dùng Builder để sao chép từng thông tin từ entity sang DTO,
        // đồng thời kiểm tra an toàn xem thông tin user và movie có tồn tại không trước khi lấy dữ liệu con bên trong
        return RatingResponse.builder()
                .id(entity.getId())
                .userId(entity.getUser() != null ? entity.getUser().getId() : null)
                .username(entity.getUser() != null ? entity.getUser().getUsername() : null)
                .movieId(entity.getMovie() != null ? entity.getMovie().getId() : null)
                .movieTitle(entity.getMovie() != null ? entity.getMovie().getTitle() : null)
                .moviePosterUrl(entity.getMovie() != null ? entity.getMovie().getPosterUrl() : null)
                .rating(entity.getRating())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }
}
