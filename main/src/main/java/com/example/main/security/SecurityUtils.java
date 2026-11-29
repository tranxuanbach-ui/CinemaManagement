package com.example.main.security;

import com.example.main.entity.User;
import com.example.main.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Lớp tiện ích bảo mật dùng để lấy thông tin tài khoản người dùng đang đăng nhập
 * từ phiên làm việc (session / ngữ cảnh bảo mật) hiện tại trong hệ thống quản lý rạp chiếu phim.
 *
 * <p>Các lớp Service hoặc Controller có thể gọi lớp này khi cần biết "Ai đang thực hiện yêu cầu này?"
 * (ví dụ: lấy người dùng hiện tại để tạo đơn đặt vé, xem lịch sử đặt vé, hoặc kiểm tra quyền).
 *
 * <p><b>Giải thích các annotation trên class:</b>
 * <ul>
 *   <li>{@code @Component}: Đánh dấu đây là một thành phần (bean) chung do Spring quản lý, cho phép các lớp khác dễ dàng sử dụng lại thông qua cơ chế tự động tiêm phụ thuộc.</li>
 *   <li>{@code @RequiredArgsConstructor}: Annotation của thư viện Lombok, tự động tạo hàm khởi tạo cho các trường {@code final} (ở đây là {@code userRepository}) để Spring tự động truyền đối tượng truy vấn database vào.</li>
 * </ul>
 *
 * <p><b>Vị trí trong kiến trúc:</b> Lớp này là lớp tiện ích hỗ trợ thuộc tầng <b>Security (Bảo mật)</b>,
 * thường được gọi từ tầng <b>Service</b> hoặc <b>Controller</b> (trong chuỗi Entity → Repository → Service → Controller)
 * và giao tiếp xuống tầng <b>Repository</b> để lấy đầy đủ thông tin {@link User} từ database.
 */
@Component
@RequiredArgsConstructor
public class SecurityUtils {

    /**
     * Đối tượng truy xuất dữ liệu người dùng từ bảng User trong database,
     * dùng để lấy thông tin chi tiết của người dùng đang đăng nhập dựa trên tên định danh trong session.
     */
    private final UserRepository userRepository;

    /**
     * Lấy thông tin người dùng đang đăng nhập hiện tại (bắt buộc phải đã đăng nhập).
     *
     * <p>Nếu người dùng chưa đăng nhập hoặc là khách vãng lai (ẩn danh), phương thức sẽ ném lỗi từ chối truy cập.
     *
     * @return Đối tượng {@link User} đầy đủ từ database của người dùng đang đăng nhập.
     * @throws AccessDeniedException Ném ra lỗi nếu người dùng chưa đăng nhập hoặc không tìm thấy tài khoản tương ứng trong database.
     */
    public User getCurrentUser() {
        // Bước 1: Lấy thông tin xác thực hiện tại từ bộ nhớ ngữ cảnh bảo mật của Spring Security
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        // Bước 2: Kiểm tra xem người dùng đã đăng nhập hợp lệ chưa (không null, đã xác thực, và không phải tài khoản ẩn danh/khách)
        if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) {
            throw new AccessDeniedException("Bạn cần đăng nhập để thực hiện chức năng này");
        }

        // Bước 3: Lấy tên định danh (username hoặc email) từ phiên đăng nhập rồi truy vấn đối tượng User đầy đủ trong database
        String identifier = auth.getName();
        return userRepository.findByUsername(identifier)
                .or(() -> userRepository.findByEmail(identifier))
                .orElseThrow(() -> new AccessDeniedException("Không tìm thấy thông tin tài khoản người dùng"));
    }

    /**
     * Lấy thông tin người dùng đang đăng nhập hiện tại một cách an toàn (không ném lỗi nếu chưa đăng nhập).
     *
     * <p>Phù hợp cho các chức năng cho phép cả khách chưa đăng nhập lẫn người dùng đã đăng nhập sử dụng
     * (ví dụ: hiển thị trang chủ, xem thông tin cá nhân nếu đã đăng nhập).
     *
     * @return {@link Optional} chứa đối tượng {@link User} nếu đã đăng nhập và tìm thấy trong database;
     *         trả về {@code Optional.empty()} (rỗng) nếu chưa đăng nhập hoặc là người dùng ẩn danh.
     */
    public Optional<User> getCurrentUserSafely() {
        // Bước 1: Lấy thông tin xác thực từ ngữ cảnh bảo mật của Spring Security
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        // Bước 2: Nếu chưa đăng nhập hoặc là tài khoản khách (ẩn danh) thì trả về Optional rỗng thay vì báo lỗi
        if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) {
            return Optional.empty();
        }

        // Bước 3: Lấy tên định danh từ phiên đăng nhập và tìm trong database theo username hoặc email
        String identifier = auth.getName();
        return userRepository.findByUsername(identifier)
                .or(() -> userRepository.findByEmail(identifier));
    }
}
