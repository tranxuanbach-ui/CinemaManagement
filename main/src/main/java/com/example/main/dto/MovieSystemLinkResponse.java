package com.example.main.dto;

import com.example.main.entity.MovieSystemLink;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Lớp DTO (Data Transfer Object - Đối tượng truyền dữ liệu) dùng để đóng gói thông tin đường dẫn liên kết
 * giữa một bộ phim và một hệ thống rạp chiếu phim khi máy chủ (Server) trả dữ liệu JSON về cho Client.
 *
 * <p>Kiến trúc tầng: Thuộc tầng DTO (Response DTO), giúp chuyển đổi dữ liệu từ bảng trung gian MovieSystemLink (tầng Entity)
 * kèm theo tên phim và tên hệ thống rạp thành cấu trúc phẳng, thuận tiện cho tầng Controller trả về API.</p>
 *
 * <p>Giải thích các annotation trên class:
 * <ul>
 *   <li>{@code @Data}: Annotation của thư viện Lombok, tự động tạo sẵn các hàm getter, setter, toString, equals, hashCode.</li>
 *   <li>{@code @Builder}: Annotation của Lombok, cho phép khởi tạo đối tượng nhanh qua mẫu Builder.</li>
 *   <li>{@code @NoArgsConstructor}: Annotation của Lombok, tự động tạo hàm khởi tạo không tham số.</li>
 *   <li>{@code @AllArgsConstructor}: Annotation của Lombok, tự động tạo hàm khởi tạo chứa tất cả các trường.</li>
 * </ul></p>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MovieSystemLinkResponse {

    /**
     * Mã định danh duy nhất (khóa chính) của bản ghi liên kết trong bảng MovieSystemLink.
     */
    private Long id;

    /**
     * Mã định danh (ID) của bộ phim (khóa ngoại trỏ tới bảng Movie).
     */
    private Long movieId;

    /**
     * Tên của bộ phim tương ứng, lấy từ bảng Movie để Client hiển thị trực tiếp.
     */
    private String movieTitle;

    /**
     * Mã định danh (ID) của hệ thống rạp chiếu phim (khóa ngoại trỏ tới bảng CinemaSystem).
     */
    private Long systemId;

    /**
     * Tên của hệ thống rạp chiếu phim (ví dụ: "CGV", "Galaxy"), lấy từ bảng CinemaSystem.
     */
    private String systemName;

    /**
     * Đường dẫn URL tới trang chi tiết hoặc đặt vé của bộ phim trên website của hệ thống rạp đó.
     */
    private String detailLink;

    /**
     * Phương thức tiện ích (hàm tĩnh) dùng để chuyển đổi dữ liệu từ đối tượng Entity {@link MovieSystemLink} (lấy từ database)
     * sang đối tượng {@link MovieSystemLinkResponse} để trả về cho người dùng qua API.
     *
     * @param entity Đối tượng MovieSystemLink lấy từ cơ sở dữ liệu.
     * @return Đối tượng MovieSystemLinkResponse chứa đầy đủ thông tin liên kết, hoặc {@code null} nếu entity đầu vào bị null.
     */
    public static MovieSystemLinkResponse fromEntity(MovieSystemLink entity) {
        // Bước 1: Kiểm tra nếu đối tượng Entity truyền vào là null thì trả về null ngay để tránh lỗi
        if (entity == null) return null;

        // Bước 2: Dùng Builder để sao chép các trường cơ bản và lấy thêm thông tin từ bảng Movie và CinemaSystem liên kết (nếu khác null)
        return MovieSystemLinkResponse.builder()
                .id(entity.getId())
                .movieId(entity.getMovie() != null ? entity.getMovie().getId() : null)
                .movieTitle(entity.getMovie() != null ? entity.getMovie().getTitle() : null)
                .systemId(entity.getSystem() != null ? entity.getSystem().getId() : null)
                .systemName(entity.getSystem() != null ? entity.getSystem().getName() : null)
                .detailLink(entity.getDetailLink())
                .build();
    }
}