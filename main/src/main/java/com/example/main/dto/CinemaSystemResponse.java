package com.example.main.dto;

import com.example.main.entity.CinemaSystem;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Lớp DTO (Data Transfer Object - Đối tượng truyền dữ liệu) dùng để đóng gói thông tin của một hệ thống rạp chiếu phim
 * (ví dụ: "CGV", "Lotte Cinema", "Galaxy") khi máy chủ (Server) trả kết quả JSON về cho phía giao diện (Client).
 *
 * <p>Kiến trúc tầng: Thuộc tầng DTO (Response DTO), nhận dữ liệu đã chuyển đổi từ bảng CinemaSystem (tầng Entity)
 * qua tầng Service và xuất ra JSON ở tầng Controller.</p>
 *
 * <p>Giải thích các annotation trên class:
 * <ul>
 *   <li>{@code @Data}: Annotation của thư viện Lombok, tự động sinh các hàm getter, setter, toString, equals và hashCode.</li>
 *   <li>{@code @Builder}: Annotation của Lombok, cho phép khởi tạo đối tượng theo mẫu Builder rất gọn và dễ đọc.</li>
 *   <li>{@code @NoArgsConstructor}: Annotation của Lombok, tự động tạo hàm khởi tạo không tham số.</li>
 *   <li>{@code @AllArgsConstructor}: Annotation của Lombok, tự động tạo hàm khởi tạo chứa đầy đủ tất cả các trường.</li>
 * </ul></p>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CinemaSystemResponse {

    /**
     * Mã định danh duy nhất (khóa chính) của hệ thống rạp trong cơ sở dữ liệu.
     */
    private Long id;

    /**
     * Tên của hệ thống rạp chiếu phim (ví dụ: "CGV", "BHD Star").
     */
    private String name;

    /**
     * Phương thức tiện ích (hàm tĩnh) dùng để chuyển đổi từ đối tượng Entity {@link CinemaSystem} (dữ liệu trong database)
     * sang đối tượng {@link CinemaSystemResponse} để trả về qua API.
     *
     * @param entity Đối tượng CinemaSystem lấy từ cơ sở dữ liệu.
     * @return Đối tượng CinemaSystemResponse chứa id và tên hệ thống rạp, hoặc {@code null} nếu entity đầu vào bị null.
     */
    public static CinemaSystemResponse fromEntity(CinemaSystem entity) {
        // Bước 1: Kiểm tra nếu đối tượng Entity đầu vào là null thì trả về null ngay để tránh lỗi truy cập dữ liệu rỗng
        if (entity == null) return null;

        // Bước 2: Dùng Builder để sao chép mã ID và tên từ Entity sang đối tượng Response DTO
        return CinemaSystemResponse.builder()
                .id(entity.getId())
                .name(entity.getName())
                .build();
    }
}