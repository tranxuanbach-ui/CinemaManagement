package com.example.main.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Lớp DTO dùng để nhận dữ liệu khi khách hàng đăng ký tài khoản mới trong hệ thống quản lý rạp chiếu phim (Request DTO).
 *
 * <p>Giải thích các annotation trên class:
 * <ul>
 *   <li>{@code @Data}: Tự động tạo các hàm getter/setter, toString, equals, hashCode.</li>
 *   <li>{@code @Builder}: Hỗ trợ khởi tạo đối tượng linh hoạt theo mẫu Builder.</li>
 *   <li>{@code @NoArgsConstructor}: Tự động tạo hàm khởi tạo không tham số để đọc dữ liệu JSON từ client.</li>
 *   <li>{@code @AllArgsConstructor}: Tự động tạo hàm khởi tạo với đầy đủ tham số.</li>
 *   <li>{@code @JsonIgnoreProperties(ignoreUnknown = true)}: Tự động bỏ qua các trường lạ trong JSON gửi lên nếu lớp này không định nghĩa.</li>
 * </ul>
 *
 * <p>Vị trí kiến trúc: Thuộc tầng DTO (Data Transfer Object), tiếp nhận và kiểm tra dữ liệu đầu vào tại tầng Controller
 * trước khi đưa xuống tầng Service tạo tài khoản và lưu qua tầng Repository/Entity.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class RegisterRequest {

    /**
     * Lưu tên đăng nhập mà người dùng muốn đăng ký.
     * Trường DTO thuần túy, không có quan hệ database trực tiếp.
     *
     * <p>Giải thích annotation:
     * <ul>
     *   <li>{@code @NotBlank}: Không được bỏ trống hoặc chỉ nhập khoảng trắng.</li>
     *   <li>{@code @Size(min = 3, max = 50)}: Giới hạn độ dài chuỗi phải nằm trong khoảng từ 3 đến 50 ký tự.</li>
     * </ul>
     */
    @NotBlank(message = "Tên đăng nhập không được để trống")
    @Size(min = 3, max = 50, message = "Tên đăng nhập phải có từ 3 đến 50 ký tự")
    private String username;

    /**
     * Lưu địa chỉ email dùng để đăng ký tài khoản (có thể dùng cho xác thực hoặc thông báo đặt vé).
     * Trường DTO thuần túy, không có quan hệ database trực tiếp.
     *
     * <p>Giải thích annotation:
     * <ul>
     *   <li>{@code @NotBlank}: Không được bỏ trống email.</li>
     *   <li>{@code @Email}: Kiểm tra chuỗi nhập vào phải đúng cấu trúc email hợp lệ (ví dụ: ten@domain.com).</li>
     * </ul>
     */
    @NotBlank(message = "Email không được để trống")
    @Email(message = "Email không đúng định dạng")
    private String email;

    /**
     * Lưu mật khẩu do người dùng tự chọn khi đăng ký (sẽ được tầng Service mã hóa trước khi lưu vào database).
     * Trường DTO thuần túy, không có quan hệ database trực tiếp.
     *
     * <p>Giải thích annotation:
     * <ul>
     *   <li>{@code @NotBlank}: Mật khẩu không được để trống.</li>
     *   <li>{@code @Size(min = 6)}: Yêu cầu độ dài mật khẩu tối thiểu phải từ 6 ký tự trở lên để đảm bảo an toàn cơ bản.</li>
     * </ul>
     */
    @NotBlank(message = "Mật khẩu không được để trống")
    @Size(min = 6, message = "Mật khẩu phải có ít nhất 6 ký tự")
    private String password;

}
