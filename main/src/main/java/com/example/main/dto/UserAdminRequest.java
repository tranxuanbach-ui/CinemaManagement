package com.example.main.dto;

import com.example.main.enums.Role;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Lớp DTO dùng cho quản trị viên (Admin) khi tạo mới hoặc chỉnh sửa thông tin người dùng trong hệ thống quản lý rạp chiếu phim (Request DTO).
 * Khác với {@code UpdateProfileRequest} của người dùng thường, lớp này cho phép Admin chỉnh cả vai trò (role) và trạng thái kích hoạt (enabled).
 *
 * <p>Giải thích các annotation trên class:
 * <ul>
 *   <li>{@code @Data}: Tự động tạo các hàm getter/setter, toString, equals và hashCode.</li>
 *   <li>{@code @Builder}: Hỗ trợ khởi tạo đối tượng theo kiểu chuỗi phương thức (Builder pattern).</li>
 *   <li>{@code @NoArgsConstructor}: Tạo hàm khởi tạo không tham số để chuyển JSON từ client thành đối tượng Java.</li>
 *   <li>{@code @AllArgsConstructor}: Tạo hàm khởi tạo với đầy đủ tất cả các trường.</li>
 *   <li>{@code @JsonIgnoreProperties(ignoreUnknown = true)}: Nếu JSON gửi lên có trường dư thừa chưa khai báo thì tự động bỏ qua, không báo lỗi.</li>
 * </ul>
 *
 * <p>Vị trí kiến trúc: Thuộc tầng DTO (Data Transfer Object), nằm ở tầng giao tiếp API (Controller)
 * để chuyển dữ liệu quản trị xuống tầng Service và lưu xuống Entity/Repository.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class UserAdminRequest {

    /**
     * Lưu tên đăng nhập của tài khoản do quản trị viên tạo hoặc cập nhật.
     * Trường DTO thuần túy, không có quan hệ database trực tiếp.
     *
     * <p>{@code @Size(min = 3, max = 50)}: Nếu có giá trị truyền vào thì độ dài bắt buộc phải từ 3 đến 50 ký tự.
     */
    @Size(min = 3, max = 50, message = "Username phải từ 3 đến 50 ký tự")
    private String username;

    /**
     * Lưu địa chỉ email của tài khoản.
     * Trường DTO thuần túy, không có quan hệ database trực tiếp.
     *
     * <p>{@code @Email}: Kiểm tra nếu có nhập email thì phải đúng định dạng email hợp lệ.
     */
    @Email(message = "Email không hợp lệ")
    private String email;

    /**
     * Lưu mật khẩu cho tài khoản (dùng khi Admin tạo tài khoản mới hoặc đặt lại mật khẩu cho người dùng).
     * Trường DTO thuần túy, không có quan hệ database trực tiếp.
     *
     * <p>{@code @Size(min = 6)}: Nếu có nhập mật khẩu thì độ dài tối thiểu phải là 6 ký tự.
     */
    @Size(min = 6, message = "Mật khẩu tối thiểu 6 ký tự")
    private String password;

    /**
     * Lưu vai trò/quyền hạn được Admin gán cho tài khoản (ví dụ: USER, ADMIN) theo enum {@code Role}.
     * Trường DTO thuần túy, không có quan hệ database trực tiếp.
     */
    private Role role;

    /**
     * Lưu trạng thái kích hoạt của tài khoản (true = cho phép đăng nhập/hoạt động, false = khóa tài khoản).
     * Trường DTO thuần túy, không có quan hệ database trực tiếp.
     */
    private Boolean enabled;

    /**
     * Lưu đường dẫn ảnh đại diện của tài khoản.
     * Trường DTO thuần túy, không có quan hệ database trực tiếp.
     */
    private String avatarUrl;
}
