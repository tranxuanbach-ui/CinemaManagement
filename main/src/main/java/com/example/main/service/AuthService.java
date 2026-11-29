package com.example.main.service;

import com.example.main.dto.LoginRequest;
import com.example.main.dto.RegisterRequest;
import com.example.main.dto.UserResponse;
import com.example.main.entity.User;
import com.example.main.enums.Role;
import com.example.main.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Lớp dịch vụ xử lý các nghiệp vụ liên quan đến xác thực tài khoản
 * như đăng ký, đăng nhập, đăng xuất và lấy thông tin người dùng hiện tại
 * trong hệ thống quản lý rạp chiếu phim.
 *
 * <p>Vị trí trong kiến trúc (Entity → Repository → Service → Controller):
 * Lớp này thuộc tầng <b>Service</b> (tầng xử lý logic nghiệp vụ), nằm giữa
 * Controller (nơi tiếp nhận yêu cầu từ người dùng) và Repository (nơi thao tác với cơ sở dữ liệu).
 *
 * <p>Giải thích các annotation trên class:
 * <ul>
 *   <li>{@code @Service}: Đánh dấu đây là lớp chứa logic xử lý nghiệp vụ để Spring tự động quản lý và cung cấp cho các lớp khác sử dụng.</li>
 *   <li>{@code @RequiredArgsConstructor}: Của thư viện Lombok, tự động tạo hàm khởi tạo (constructor) cho tất cả các trường có từ khóa {@code final}, giúp Spring tự động đưa các công cụ cần thiết vào lớp này mà không cần tự viết constructor.</li>
 * </ul>
 */
@Service
@RequiredArgsConstructor
public class AuthService {

    // Công cụ truy xuất và lưu trữ dữ liệu bảng người dùng (User) trong cơ sở dữ liệu (được Spring tự động tiêm vào).
    private final UserRepository userRepository;
    // Công cụ mã hóa mật khẩu một chiều (giúp bảo mật, không lưu mật khẩu thô trong cơ sở dữ liệu).
    private final PasswordEncoder passwordEncoder;
    // Bộ quản lý xác thực của Spring Security, dùng để kiểm tra tên đăng nhập và mật khẩu có hợp lệ hay không.
    private final AuthenticationManager authenticationManager;
    // Nơi lưu trữ phiên đăng nhập (SecurityContext) vào phiên làm việc (HTTP Session) để nhớ trạng thái đã đăng nhập giữa các lần gọi API.
    private final SecurityContextRepository securityContextRepository;

    /**
     * Đăng ký một tài khoản người dùng mới vào hệ thống.
     *
     * <p>Annotation {@code @Transactional}: Đảm bảo mọi thao tác lưu dữ liệu vào cơ sở dữ liệu
     * trong phương thức này được thực hiện trọn vẹn; nếu có lỗi xảy ra giữa chừng thì toàn bộ thay đổi sẽ bị hủy bỏ (rollback).
     *
     * @param request Đối tượng chứa thông tin đăng ký từ người dùng gửi lên (tên đăng nhập, email, mật khẩu).
     * @return {@link UserResponse} chứa thông tin an toàn của tài khoản vừa tạo (không bao gồm mật khẩu).
     */
    @Transactional
    public UserResponse register(RegisterRequest request) {
        // Bước 1: Chuẩn hóa dữ liệu đầu vào (cắt khoảng trắng thừa và chuyển email về chữ thường để tránh trùng lặp do viết hoa/thường).
        String trimmedUsername = request.getUsername().trim();
        String trimmedEmail = request.getEmail().trim().toLowerCase();

        // Bước 2: Kiểm tra tên đăng nhập đã tồn tại trong cơ sở dữ liệu chưa, nếu trùng thì báo lỗi.
        if (userRepository.existsByUsername(trimmedUsername)) {
            throw new IllegalArgumentException("Tên đăng nhập '" + trimmedUsername + "' đã tồn tại");
        }

        // Bước 3: Kiểm tra email đã được tài khoản khác sử dụng chưa, nếu trùng thì báo lỗi.
        if (userRepository.existsByEmail(trimmedEmail)) {
            throw new IllegalArgumentException("Email '" + trimmedEmail + "' đã được sử dụng");
        }

        // Bước 4: Tạo đối tượng User mới với mật khẩu đã được mã hóa, ảnh đại diện mặc định, quyền USER và trạng thái đang kích hoạt.
        User newUser = User.builder()
                .username(trimmedUsername)
                .email(trimmedEmail)
                .password(passwordEncoder.encode(request.getPassword()))
                .avatar_url("/media/logo.png")
                .role(Role.USER)
                .enabled(true)
                .build();

        // Bước 5: Lưu tài khoản mới xuống cơ sở dữ liệu và chuyển sang dạng dữ liệu trả về (DTO) để gửi lại cho người gọi.
        User savedUser = userRepository.save(newUser);
        return UserResponse.fromUser(savedUser);
    }

    /**
     * Xử lý đăng nhập cho người dùng bằng tên đăng nhập (hoặc email) và mật khẩu,
     * đồng thời lưu lại trạng thái đăng nhập vào phiên làm việc (session).
     *
     * @param request      Thông tin đăng nhập gồm tên đăng nhập và mật khẩu.
     * @param httpRequest  Đối tượng đại diện cho yêu cầu HTTP từ trình duyệt/client gửi lên (dùng để gắn phiên làm việc).
     * @param httpResponse Đối tượng đại diện cho phản hồi HTTP trả về cho trình duyệt/client (dùng để lưu cookie/session).
     * @return {@link UserResponse} chứa thông tin tài khoản vừa đăng nhập thành công.
     */
    public UserResponse login(LoginRequest request, HttpServletRequest httpRequest, HttpServletResponse httpResponse) {
        // Bước 1: Giao cho Spring Security kiểm tra thông tin đăng nhập (username/password). Nếu sai sẽ tự ném ngoại lệ báo lỗi.
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername().trim(), request.getPassword())
        );

        // Bước 2: Tạo ngữ cảnh bảo mật mới, gán thông tin người vừa xác thực thành công và lưu vào phiên làm việc (Session).
        SecurityContext securityContext = SecurityContextHolder.createEmptyContext();
        securityContext.setAuthentication(authentication);
        SecurityContextHolder.setContext(securityContext);
        securityContextRepository.saveContext(securityContext, httpRequest, httpResponse);

        // Bước 3: Lấy tên định danh từ kết quả xác thực để tìm lại bản ghi User đầy đủ trong cơ sở dữ liệu (hỗ trợ tìm theo username hoặc email).
        String principalUsername = authentication.getName();
        User currentUser = userRepository.findByUsername(principalUsername)
                .or(() -> userRepository.findByEmail(principalUsername))
                .orElseThrow(() -> new IllegalStateException("Không tìm thấy thông tin tài khoản"));

        // Bước 4: Chuyển đối tượng User thành dữ liệu phản hồi an toàn và trả về.
        return UserResponse.fromUser(currentUser);
    }

    /**
     * Đăng xuất người dùng hiện tại khỏi hệ thống, xóa thông tin xác thực và hủy phiên làm việc (session).
     *
     * @param httpRequest  Yêu cầu HTTP hiện tại chứa thông tin phiên làm việc cần xóa.
     * @param httpResponse Phản hồi HTTP để xóa các dấu vết phiên đăng nhập phía trình duyệt/client.
     */
    public void logout(HttpServletRequest httpRequest, HttpServletResponse httpResponse) {
        // Bước 1: Lấy thông tin người dùng đang đăng nhập hiện tại (nếu có) và thực hiện đăng xuất qua bộ xử lý của Spring Security.
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null) {
            new SecurityContextLogoutHandler().logout(httpRequest, httpResponse, auth);
        }
        // Bước 2: Xóa sạch ngữ cảnh bảo mật trong bộ nhớ luồng xử lý hiện tại.
        SecurityContextHolder.clearContext();
        // Bước 3: Lấy phiên làm việc hiện có (không tạo mới nếu chưa có) và vô hiệu hóa hoàn toàn session đó.
        HttpSession session = httpRequest.getSession(false);
        if (session != null) {
            session.invalidate();
        }
    }

    /**
     * Lấy thông tin tài khoản của người dùng đang đăng nhập ở thời điểm hiện tại.
     *
     * <p>Annotation {@code @Transactional(readOnly = true)}: Đánh dấu phương thức chỉ đọc dữ liệu từ cơ sở dữ liệu
     * (không thêm, sửa, xóa), giúp tối ưu hiệu năng truy vấn.
     *
     * @return {@link UserResponse} của người dùng hiện tại, hoặc {@code null} nếu người dùng chưa đăng nhập (khách vãng lai).
     */
    @Transactional(readOnly = true)
    public UserResponse getCurrentUser() {
        // Bước 1: Kiểm tra trạng thái xác thực hiện tại; nếu chưa đăng nhập hoặc là người dùng ẩn danh thì trả về null.
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) {
            return null;
        }

        // Bước 2: Lấy tên đăng nhập từ phiên hiện tại và truy vấn thông tin chi tiết của người dùng trong cơ sở dữ liệu.
        String username = auth.getName();
        User currentUser = userRepository.findByUsername(username)
                .or(() -> userRepository.findByEmail(username))
                .orElse(null);

        // Bước 3: Nếu tìm thấy thì chuyển sang dạng UserResponse để trả về, ngược lại trả về null.
        return currentUser != null ? UserResponse.fromUser(currentUser) : null;
    }
}
