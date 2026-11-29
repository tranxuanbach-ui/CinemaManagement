package com.example.main.dto;

import com.example.main.entity.UserWishList;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Lớp DTO (Data Transfer Object - đối tượng truyền dữ liệu) dùng để đóng gói thông tin
 * một mục phim trong danh sách yêu thích trả về cho người dùng (Client/Frontend).
 *
 * <p>Vị trí trong kiến trúc: Lớp DTO dùng ở tầng giao tiếp đầu ra của Controller/Service
 * (trong mô hình Entity → Repository → Service → Controller), giúp chỉ trả về đúng các
 * thông tin cần thiết cho giao diện thay vì lộ toàn bộ cấu trúc bảng database.
 *
 * <p>Giải thích các annotation trên class:
 * <ul>
 *   <li>{@code @Data}: Thư viện Lombok tự động sinh getter, setter, toString, equals và hashCode.</li>
 *   <li>{@code @Builder}: Hỗ trợ tạo đối tượng theo mẫu Builder nối tiếp gọn gàng.</li>
 *   <li>{@code @NoArgsConstructor}: Tự động tạo hàm khởi tạo không tham số.</li>
 *   <li>{@code @AllArgsConstructor}: Tự động tạo hàm khởi tạo nhận đủ tất cả các trường.</li>
 * </ul>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WishListResponse {
    /** Mã định danh (ID) của mục yêu thích trong bảng danh sách yêu thích. */
    private Long id;

    /** Mã định danh (ID) của người dùng sở hữu danh sách yêu thích này. */
    private Long userId;

    /** Tên đăng nhập của người dùng. */
    private String username;

    /** Mã định danh (ID) của bộ phim được lưu vào danh sách yêu thích. */
    private Long movieId;

    /** Tên (tiêu đề) của bộ phim được yêu thích. */
    private String movieTitle;

    /** Đường dẫn URL ảnh áp phích (poster) của bộ phim. */
    private String moviePosterUrl;

    /** Ngày khởi chiếu dự kiến hoặc chính thức của bộ phim. */
    private LocalDate releaseDate;

    /** Thời điểm (ngày giờ) người dùng đã thêm bộ phim này vào danh sách yêu thích. */
    private LocalDateTime createdAt;

    /**
     * Chuyển đổi dữ liệu từ đối tượng bảng database ({@link UserWishList}) sang đối tượng DTO ({@link WishListResponse})
     * để gửi về cho giao diện hiển thị.
     *
     * @param entity Đối tượng {@code UserWishList} lấy từ database.
     * @return Đối tượng {@code WishListResponse} chứa thông tin phim yêu thích, hoặc {@code null} nếu dữ liệu đầu vào rỗng.
     */
    public static WishListResponse fromEntity(UserWishList entity) {
        // Bước 1: Nếu đối tượng đầu vào là null thì trả về null ngay để tránh lỗi truy cập dữ liệu rỗng
        if (entity == null) return null;

        // Bước 2: Gán các giá trị từ entity sang DTO,
        // kiểm tra null an toàn cho đối tượng user và movie trước khi lấy ID, tên, poster và ngày phát hành
        return WishListResponse.builder()
                .id(entity.getId())
                .userId(entity.getUser() != null ? entity.getUser().getId() : null)
                .username(entity.getUser() != null ? entity.getUser().getUsername() : null)
                .movieId(entity.getMovie() != null ? entity.getMovie().getId() : null)
                .movieTitle(entity.getMovie() != null ? entity.getMovie().getTitle() : null)
                .moviePosterUrl(entity.getMovie() != null ? entity.getMovie().getPosterUrl() : null)
                .releaseDate(entity.getMovie() != null ? entity.getMovie().getReleaseDate() : null)
                .createdAt(entity.getCreatedAt())
                .build();
    }
}
