package com.example.main.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Lớp DTO dùng để hứng dữ liệu khi người dùng tự cập nhật thông tin hồ sơ cá nhân (Request DTO) trong hệ thống quản lý rạp chiếu phim.
 * Chỉ chứa các thông tin cho phép người dùng tự sửa (như email, ảnh đại diện), tránh cho phép sửa nhầm quyền hạn (role) hay trạng thái khóa.
 *
 * <p>Giải thích các annotation trên class:
 * <ul>
 *   <li>{@code @Data}: Tự động tạo các hàm getter/setter, toString, equals và hashCode.</li>
 *   <li>{@code @Builder}: Hỗ trợ tạo đối tượng theo dạng nối chuỗi (Builder pattern).</li>
 *   <li>{@code @NoArgsConstructor}: Tạo hàm khởi tạo không tham số để đọc dữ liệu JSON gửi lên.</li>
 *   <li>{@code @AllArgsConstructor}: Tạo hàm khởi tạo nhận vào tất cả các trường.</li>
 * </ul>
 *
 * <p>Vị trí kiến trúc: Thuộc tầng DTO (Data Transfer Object), nhận dữ liệu từ Client tại tầng Controller
 * trước khi giao cho tầng Service cập nhật vào Entity {@code User} thông qua Repository.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateProfileRequest {
    /**
     * Lưu địa chỉ email mới mà người dùng muốn cập nhật cho hồ sơ của mình.
     * Trường DTO thuần túy, không ánh xạ cột hay quan hệ database trực tiếp.
     *
     * <p>Giải thích annotation:
     * <ul>
     *   <li>{@code @NotBlank}: Bắt buộc email không được để trống hoặc chỉ chứa khoảng trắng.</li>
     *   <li>{@code @Email}: Kiểm tra chuỗi nhập vào phải đúng định dạng địa chỉ email hợp lệ.</li>
     * </ul>
     */
    @NotBlank(message = "Email không được để trống")
    @Email(message = "Email không đúng định dạng")
    private String email;

    /**
     * Lưu đường dẫn ảnh đại diện mới của người dùng (trường này không bắt buộc, có thể null nếu người dùng không đổi ảnh).
     * Trường DTO thuần túy, không ánh xạ cột hay quan hệ database trực tiếp.
     */
    private String avatarUrl;
}
