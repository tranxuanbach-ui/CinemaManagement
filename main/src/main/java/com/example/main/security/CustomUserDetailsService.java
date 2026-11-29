package com.example.main.security;

import com.example.main.entity.User;
import com.example.main.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Lớp dịch vụ tùy chỉnh phục vụ cho việc xác thực người dùng của Spring Security
 * trong hệ thống quản lý rạp chiếu phim.
 *
 * <p>Khi người dùng đăng nhập (nhập tên đăng nhập hoặc email và mật khẩu),
 * Spring Security sẽ tự động gọi lớp này để tìm tài khoản tương ứng trong database
 * và kiểm tra thông tin đăng nhập (mật khẩu, quyền hạn, trạng thái khóa).
 *
 * <p><b>Giải thích các annotation trên class:</b>
 * <ul>
 *   <li>{@code @Service}: Đánh dấu đây là lớp chứa logic xử lý nghiệp vụ, để Spring tự động tạo và quản lý đối tượng này trong hệ thống.</li>
 *   <li>{@code @RequiredArgsConstructor}: Annotation của thư viện Lombok, tự động tạo hàm khởi tạo (constructor) cho các trường có từ khóa {@code final} (ở đây là {@code userRepository}), giúp Spring tự động tiêm (inject) phụ thuộc vào mà không cần viết constructor thủ công.</li>
 * </ul>
 *
 * <p><b>Vị trí trong kiến trúc:</b> Lớp này thuộc tầng <b>Service (Nghiệp vụ)</b> / tầng <b>Security (Bảo mật)</b>
 * (trong chuỗi Entity → Repository → Service → Controller), làm cầu nối giữa tầng Repository (truy vấn database)
 * và hệ thống bảo mật của Spring Security.
 */
@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    /**
     * Đối tượng truy xuất dữ liệu người dùng từ bảng User trong database.
     * Từ khóa {@code final} giúp đảm bảo biến này chỉ được gán một lần qua constructor do {@code @RequiredArgsConstructor} tạo ra.
     */
    private final UserRepository userRepository;

    /**
     * Tìm kiếm và tải thông tin chi tiết của người dùng từ database dựa trên tên đăng nhập hoặc email.
     *
     * <p><b>Giải thích annotation:</b>
     * <ul>
     *   <li>{@code @Override}: Đánh dấu phương thức này ghi đè (triển khai lại) phương thức chuẩn {@code loadUserByUsername} của giao diện {@code UserDetailsService} do Spring Security cung cấp.</li>
     * </ul>
     *
     * @param username Chuỗi định danh người dùng nhập vào khi đăng nhập (có thể là tên đăng nhập {@code username} hoặc địa chỉ {@code email}).
     * @return Đối tượng {@link UserDetails} chứa thông tin chuẩn hóa (tên đăng nhập, mật khẩu đã mã hóa, vai trò/quyền, trạng thái kích hoạt) để Spring Security đối chiếu mật khẩu và phân quyền.
     * @throws UsernameNotFoundException Ném ra ngoại lệ này nếu không tìm thấy tài khoản nào khớp với tên đăng nhập hoặc email trong database.
     */
    @Override
    public UserDetails loadUserByUsername(String username)
            throws UsernameNotFoundException {

        // Bước 1: Tìm người dùng trong database theo username; nếu không có thì thử tìm tiếp theo email.
        // Nếu cả hai cách đều không thấy thì báo lỗi "Không tìm thấy tài khoản".
        User user = userRepository.findByUsername(username)
                .or(() -> userRepository.findByEmail(username))
                .orElseThrow(() ->
                        new UsernameNotFoundException("Không tìm thấy tài khoản"));

        // Bước 2: Chuyển đổi đối tượng User của hệ thống thành đối tượng UserDetails chuẩn của Spring Security
        // (gồm tên đăng nhập, mật khẩu, vai trò như ADMIN/USER/STAFF, và cờ báo tài khoản có bị vô hiệu hóa hay không)
        return org.springframework.security.core.userdetails.User
                .withUsername(user.getUsername())
                .password(user.getPassword())
                .roles(user.getRole().name())
                .disabled(!Boolean.TRUE.equals(user.getEnabled()))
                .build();
    }
}
