package com.example.main.dto;

import com.example.main.entity.Cinema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Lớp DTO (Data Transfer Object - Đối tượng truyền dữ liệu) dùng để đóng gói thông tin của một rạp chiếu phim
 * khi máy chủ (Server) trả kết quả JSON về cho phía giao diện (Client).
 *
 * <p>Kiến trúc tầng: Thuộc tầng DTO (Response DTO), giúp làm phẳng dữ liệu từ tầng Entity (bảng Cinema và bảng CinemaSystem liên kết)
 * thành một cấu trúc đơn giản, dễ đọc trước khi tầng Controller gửi về cho người dùng.</p>
 *
 * <p>Giải thích các annotation trên class:
 * <ul>
 *   <li>{@code @Data}: Annotation của thư viện Lombok, tự động tạo sẵn các hàm getter, setter, toString, equals, hashCode.</li>
 *   <li>{@code @Builder}: Annotation của Lombok, cho phép khởi tạo đối tượng nhanh chóng theo dạng {@code CinemaResponse.builder()...build()}.</li>
 *   <li>{@code @NoArgsConstructor}: Annotation của Lombok, tự động tạo hàm khởi tạo không tham số.</li>
 *   <li>{@code @AllArgsConstructor}: Annotation của Lombok, tự động tạo hàm khởi tạo đầy đủ tất cả các trường.</li>
 * </ul></p>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CinemaResponse {

    /**
     * Mã định danh duy nhất (khóa chính) của rạp chiếu phim trong cơ sở dữ liệu.
     */
    private Long id;

    /**
     * Tên của rạp chiếu phim (ví dụ: "Lotte Cinema Landmark 72").
     */
    private String name;

    /**
     * Mã định danh (ID) của hệ thống rạp chủ quản (khóa ngoại trỏ sang bảng CinemaSystem, quan hệ 1-N: 1 hệ thống có nhiều rạp).
     */
    private Long systemId;

    /**
     * Tên của hệ thống rạp chủ quản (ví dụ: "CGV", "Lotte Cinema"), lấy từ bảng CinemaSystem liên kết để Client hiển thị luôn mà không cần gọi thêm API.
     */
    private String systemName;

    /**
     * Phương thức tiện ích (hàm tĩnh) dùng để chuyển đổi dữ liệu từ đối tượng Entity {@link Cinema} (lấy từ database)
     * sang đối tượng {@link CinemaResponse} để trả về cho API.
     *
     * @param entity Đối tượng Cinema lấy từ cơ sở dữ liệu.
     * @return Đối tượng CinemaResponse đã được điền đầy đủ dữ liệu, hoặc trả về {@code null} nếu đầu vào bị null.
     */
    public static CinemaResponse fromEntity(Cinema entity) {
        // Bước 1: Kiểm tra an toàn, nếu đối tượng Entity truyền vào là null thì trả về null ngay để tránh lỗi NullPointerException
        if (entity == null) return null;

        // Bước 2: Dùng Builder để sao chép thông tin từ Entity sang DTO
        // Với thông tin hệ thống rạp (systemId, systemName), kiểm tra entity.getSystem() khác null trước khi lấy tránh lỗi
        return CinemaResponse.builder()
                .id(entity.getId())
                .name(entity.getName())
                .systemId(entity.getSystem() != null ? entity.getSystem().getId() : null)
                .systemName(entity.getSystem() != null ? entity.getSystem().getName() : null)
                .build();
    }
}