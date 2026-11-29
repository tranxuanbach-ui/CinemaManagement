package com.example.main.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Lớp DTO (Data Transfer Object - Đối tượng truyền dữ liệu) dùng để đóng gói dữ liệu đầu vào
 * khi phía Client gửi yêu cầu tạo mới hoặc cập nhật tên một hệ thống/cụm rạp chiếu phim (ví dụ: "CGV", "Beta Cinemas", "Galaxy").
 *
 * <p>Kiến trúc tầng: Thuộc tầng DTO (Request DTO), đứng ở lớp tiếp nhận dữ liệu API tại tầng Controller
 * và kiểm tra tính hợp lệ trước khi đưa xuống tầng Service xử lý với bảng CinemaSystem (tầng Entity).</p>
 *
 * <p>Giải thích các annotation trên class:
 * <ul>
 *   <li>{@code @Data}: Annotation của thư viện Lombok, tự động sinh các hàm getter, setter, toString, equals và hashCode.</li>
 *   <li>{@code @Builder}: Annotation của Lombok, hỗ trợ khởi tạo đối tượng theo mẫu Builder tiện lợi.</li>
 *   <li>{@code @NoArgsConstructor}: Annotation của Lombok, tự động tạo hàm khởi tạo không tham số.</li>
 *   <li>{@code @AllArgsConstructor}: Annotation của Lombok, tự động tạo hàm khởi tạo gồm tất cả các trường.</li>
 *   <li>{@code @JsonIgnoreProperties(ignoreUnknown = true)}: Bỏ qua các trường dữ liệu dư thừa trong JSON mà Client gửi lên nếu không khớp với lớp này, tránh gây lỗi đọc JSON.</li>
 * </ul></p>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class CinemaSystemRequest {

    /**
     * Tên của hệ thống rạp chiếu phim.
     *
     * <ul>
     *   <li>{@code @NotBlank}: Kiểm tra tên không được null, không được rỗng và không được chỉ toàn khoảng trắng.</li>
     *   <li>{@code @Size(max = 100)}: Giới hạn độ dài tên hệ thống rạp tối đa là 100 ký tự.</li>
     * </ul>
     */
    @NotBlank(message = "Tên hệ thống rạp không được để trống")
    @Size(max = 100, message = "Tên hệ thống rạp không được vượt quá 100 ký tự")
    private String name;
}