package com.example.main.dto;

import com.example.main.entity.User;
import com.example.main.enums.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Lớp DTO dùng để trả thông tin tài khoản người dùng về cho client (Response DTO) trong hệ thống quản lý rạp chiếu phim.
 * Lớp này cố tình lược bỏ mật khẩu và các dữ liệu nhạy cảm của Entity {@code User} trước khi gửi qua API.
 *
 * <p>Giải thích các annotation trên class:
 * <ul>
 *   <li>{@code @Data}: Tự động sinh các hàm getter/setter, toString, equals, hashCode.</li>
 *   <li>{@code @Builder}: Cho phép khởi tạo đối tượng dễ đọc bằng cách nối chuỗi các trường.</li>
 *   <li>{@code @NoArgsConstructor}: Tạo hàm khởi tạo không tham số.</li>
 *   <li>{@code @AllArgsConstructor}: Tạo hàm khởi tạo đầy đủ tất cả các tham số.</li>
 * </ul>
 *
 * <p>Vị trí kiến trúc: Thuộc tầng DTO (Data Transfer Object), dùng để chuyển đổi dữ liệu từ Entity {@code User}
 * (sau khi lấy từ Repository và xử lý ở Service) thành dữ liệu an toàn trả ra ở Controller.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse {
    /**
     * Lưu mã định danh duy nhất (ID) của người dùng trong hệ thống.
     * Sao chép từ khóa chính của Entity User, bản thân DTO không quản lý bảng database.
     */
    private Long id;

    /**
     * Lưu tên đăng nhập của người dùng.
     * Trường DTO thuần túy dùng để hiển thị trên giao diện.
     */
    private String username;

    /**
     * Lưu địa chỉ email của người dùng.
     * Trường DTO thuần túy dùng để hiển thị trên giao diện.
     */
    private String email;

    /**
     * Lưu vai trò/quyền hạn của người dùng trong rạp (ví dụ: khách hàng, quản trị viên) thuộc kiểu enum {@code Role}.
     * Trường DTO thuần túy dùng để frontend phân quyền giao diện.
     */
    private Role role;

    /**
     * Lưu đường dẫn ảnh đại diện của người dùng (nếu người dùng chưa có ảnh thì sẽ dùng ảnh logo mặc định).
     * Trường DTO thuần túy, không có quan hệ database.
     */
    private String avatarUrl;

    /**
     * Lưu trạng thái hoạt động của tài khoản (true = đang kích hoạt, false = bị khóa/vô hiệu hóa).
     * Trường DTO thuần túy, không có quan hệ database.
     */
    private Boolean enabled;

    /**
     * Lưu mốc ngày giờ tài khoản được tạo lần đầu.
     * Trường DTO thuần túy sao chép từ Entity User.
     */
    private LocalDateTime createdAt;

    /**
     * Lưu mốc ngày giờ thông tin tài khoản được cập nhật gần nhất.
     * Trường DTO thuần túy sao chép từ Entity User.
     */
    private LocalDateTime updatedAt;

    /**
     * Chuyển đổi một đối tượng Entity {@code User} lấy từ database thành đối tượng {@code UserResponse} an toàn để trả về API.
     *
     * @param u Đối tượng Entity User cần chuyển đổi (có thể null).
     * @return Đối tượng UserResponse đã loại bỏ thông tin nhạy cảm (như mật khẩu), hoặc trả về null nếu đầu vào là null.
     */
    public static UserResponse fromUser(User u) {
        // Bước 1: Kiểm tra an toàn, nếu đối tượng User truyền vào là null thì trả về null ngay để tránh lỗi NullPointerException
        if (u == null) return null;
        // Bước 2: Xử lý đường dẫn ảnh đại diện; nếu user đã có ảnh hợp lệ thì cắt khoảng trắng thừa, ngược lại gán ảnh mặc định "/media/logo.png"
        String avatar = (u.getAvatar_url() != null && !u.getAvatar_url().isBlank())
                ? u.getAvatar_url().trim()
                : "/media/logo.png";
        // Bước 3: Sao chép các thông tin an toàn từ Entity User sang UserResponse (không đưa mật khẩu vào) rồi trả về
        return UserResponse.builder()
                .id(u.getId())
                .username(u.getUsername())
                .email(u.getEmail())
                .role(u.getRole())
                .avatarUrl(avatar)
                .enabled(u.getEnabled())
                .createdAt(u.getCreatedAt())
                .updatedAt(u.getUpdatedAt())
                .build();
    }
}
