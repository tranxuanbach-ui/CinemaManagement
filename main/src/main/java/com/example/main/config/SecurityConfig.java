package com.example.main.config;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;

/**
 * Lớp cấu hình bảo mật trung tâm cho toàn bộ hệ thống quản lý rạp chiếu phim.
 * <p>
 * Vai trò trong hệ thống: Kiểm soát việc mã hóa mật khẩu, xác thực đăng nhập, quản lý phiên làm việc (Session),
 * phân quyền truy cập theo từng đường dẫn URL (ai được xem phim, ai phải đăng nhập, ai cần quyền ADMIN/STAFF)
 * và chuẩn hóa thông báo lỗi bảo mật trả về dạng JSON.
 * <p>
 * Giải thích các annotation trên class:
 * <ul>
 *     <li>{@code @Configuration}: Đánh dấu đây là lớp chứa các cấu hình hệ thống; Spring Boot sẽ đọc lớp này khi khởi động.</li>
 *     <li>{@code @EnableWebSecurity}: Kích hoạt cơ chế bảo mật Web của Spring Security cho tất cả các yêu cầu HTTP gửi đến ứng dụng.</li>
 *     <li>{@code @EnableMethodSecurity}: Cho phép gắn kiểm tra phân quyền trực tiếp trên từng phương thức (ví dụ {@code @PreAuthorize}) ở Controller hoặc Service.</li>
 * </ul>
 * <p>
 * Vị trí trong kiến trúc: Thuộc tầng Cấu hình (Config), đóng vai trò như "cổng bảo vệ" đứng trước tầng Controller
 * (Request → SecurityConfig → Controller → Service → Repository → Entity).
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    /**
     * Tạo bộ mã hóa mật khẩu sử dụng thuật toán BCrypt.
     * <p>
     * Giải thích annotation: {@code @Bean} đánh dấu phương thức này tạo ra một đối tượng dùng chung được Spring quản lý,
     * giúp các lớp khác (như AuthService) có thể tự động lấy ra để mã hóa mật khẩu khi đăng ký và kiểm tra mật khẩu khi đăng nhập.
     *
     * @return Đối tượng {@link PasswordEncoder} sử dụng thuật toán băm một chiều BCrypt an toàn.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Tạo nơi lưu trữ thông tin đăng nhập (SecurityContext) của người dùng dựa trên HTTP Session.
     * <p>
     * Giải thích annotation: {@code @Bean} đăng ký thành phần lưu trữ phiên vào hệ thống quản lý của Spring,
     * giúp duy trì trạng thái "đã đăng nhập" của người dùng giữa các lần gửi request thông qua cookie phiên (Session).
     *
     * @return Đối tượng {@link SecurityContextRepository} lưu trạng thái bảo mật trong HTTP Session.
     */
    @Bean
    public SecurityContextRepository securityContextRepository() {
        return new HttpSessionSecurityContextRepository();
    }

    /**
     * Cung cấp bộ quản lý xác thực trung tâm (AuthenticationManager) của Spring Security.
     * <p>
     * Giải thích annotation: {@code @Bean} cho phép các Controller/Service xác thực (như xử lý đăng nhập)
     * gọi được bộ quản lý này để kiểm tra tên đăng nhập và mật khẩu có hợp lệ hay không.
     *
     * @param authConfig Đối tượng cấu hình xác thực mặc định do Spring cung cấp.
     * @return Đối tượng {@link AuthenticationManager} dùng để thực hiện xác thực tài khoản.
     * @throws Exception Nếu có lỗi trong quá trình lấy AuthenticationManager từ cấu hình của Spring.
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }

    /**
     * Thiết lập chuỗi bộ lọc bảo mật (SecurityFilterChain) quy định chi tiết mọi luật kiểm tra cho từng HTTP request.
     * <p>
     * Giải thích annotation: {@code @Bean} đăng ký bộ lọc bảo mật chính thức để Spring Security áp dụng cho mọi request đi vào server.
     *
     * @param http Đối tượng cấu hình bảo mật HTTP do Spring Security cung cấp.
     * @return Đối tượng {@link SecurityFilterChain} sau khi đã thiết lập đầy đủ các luật bảo mật.
     * @throws Exception Nếu có lỗi xảy ra trong quá trình xây dựng cấu hình bảo mật.
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // Bước 1: Tắt kiểm tra CSRF (Cross-Site Request Forgery) để các API dạng REST (POST, PUT, DELETE)
            // có thể được gọi thuận tiện từ giao diện web/frontend mà không cần đính kèm CSRF token.
            .csrf(csrf -> csrf.disable())

            // Bước 2: Chỉ định cách lưu trữ thông tin người dùng đã đăng nhập thông qua HTTP Session
            // (sử dụng Bean securityContextRepository đã khai báo ở trên).
            .securityContext(context -> context.securityContextRepository(securityContextRepository()))

            // Bước 3: Thiết lập các quy tắc phân quyền truy cập cho từng nhóm đường dẫn (URL) theo thứ tự ưu tiên từ trên xuống dưới.
            .authorizeHttpRequests(auth -> auth
                // Quy tắc 1 (Tài nguyên giao diện & file tĩnh - Công khai hoàn toàn):
                // Cho phép tất cả mọi người (không cần đăng nhập) truy cập trang chủ, các file HTML, CSS, JS, hình ảnh/media,
                // biểu tượng favicon và đường dẫn giao diện trang /admin để trình duyệt tải được giao diện hiển thị.
                .requestMatchers(
                    "/", "/index.html", "/*.html",
                    "/css/**", "/js/**", "/media/**", "/favicon.ico",
                    "/admin", "/admin/**"
                ).permitAll()

                // Quy tắc 2 (Đăng nhập/Đăng ký & Chatbot - Công khai hoàn toàn):
                // Cho phép mọi người dùng (kể cả chưa đăng nhập) gọi các API xác thực (đăng ký, đăng nhập, đăng xuất...)
                // và tương tác với tính năng Chatbot gợi ý phim.
                .requestMatchers("/api/auth/**", "/auth/**", "/api/chatbot", "/api/chatbot/**", "/chatbot", "/chatbot/**").permitAll()

                // Quy tắc 3 (API xem dữ liệu công khai - Chỉ cho phép phương thức GET):
                // Cho phép mọi người xem danh sách/chi tiết phim, thể loại, rạp chiếu, hệ thống rạp, liên kết phim-hệ thống,
                // lịch chiếu (suất chiếu), gợi ý phim và toàn bộ đánh giá công khai.
                // Lưu ý: Các thao tác làm thay đổi dữ liệu (POST, PUT, DELETE) trên những đường dẫn này vẫn không được phép nếu chưa đủ quyền.
                .requestMatchers(org.springframework.http.HttpMethod.GET,
                    "/api/movies/**", "/movies/**",
                    "/api/genres/**", "/genres/**",
                    "/api/cinemas/**", "/cinemas/**",
                    "/api/cinema-systems/**", "/cinema-systems/**",
                    "/api/movie-system-links/**", "/movie-system-links/**",
                    "/api/showtimes/**", "/showtimes/**",
                    "/api/recommendations", "/api/recommendations/**", "/recommendations", "/recommendations/**",
                    "/api/user/ratings/all/**", "/user/ratings/all/**"
                ).permitAll()

                // Quy tắc 4 (Chức năng cá nhân của người dùng - Yêu cầu đã đăng nhập):
                // Bắt buộc người dùng phải đăng nhập (bất kỳ vai trò nào) mới được gửi/sửa/xóa đánh giá phim,
                // quản lý danh sách phim yêu thích (wishlist) và truy cập các API cá nhân dưới /api/user/** hoặc /user/**.
                .requestMatchers(
                    "/api/user/ratings/**", "/user/ratings/**",
                    "/api/user/wishlist/**", "/user/wishlist/**",
                    "/api/user/**", "/user/**"
                ).authenticated()

                // Quy tắc 5 (Chức năng quản trị & nhân viên - Yêu cầu vai trò ADMIN hoặc STAFF):
                // Chỉ tài khoản có vai trò ADMIN hoặc STAFF mới được phép truy cập các API quản trị (/api/admin/**),
                // API dành cho nhân viên (/api/staff/**) và API quản lý danh sách tài khoản người dùng (/api/users/**).
                .requestMatchers(
                    "/api/admin/**", "/api/staff/**", "/admin/**", "/staff/**",
                    "/api/users/**", "/users/**"
                ).hasAnyRole("ADMIN", "STAFF")

                // Quy tắc 6 (Quy tắc mặc định cho các đường dẫn còn lại):
                // Mọi đường dẫn khác không nằm trong các quy tắc công khai ở trên đều bắt buộc người dùng phải đăng nhập mới được truy cập.
                .anyRequest().authenticated()
            )

            // Bước 4: Cấu hình xử lý khi có lỗi bảo mật, trả về dữ liệu JSON tiếng Việt rõ ràng thay vì trang lỗi HTML mặc định.
            .exceptionHandling(ex -> ex
                // Trường hợp 401 (Unauthorized): Người dùng chưa đăng nhập hoặc phiên đăng nhập đã hết hạn mà cố truy cập API cần đăng nhập.
                .authenticationEntryPoint((request, response, authException) -> {
                    response.setContentType("application/json;charset=UTF-8");
                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    response.getWriter().write("{\"success\":false,\"message\":\"Bạn chưa đăng nhập hoặc phiên làm việc đã hết hạn\"}");
                })
                // Trường hợp 403 (Forbidden): Người dùng đã đăng nhập nhưng vai trò không đủ quyền (ví dụ tài khoản USER gọi API của ADMIN/STAFF).
                .accessDeniedHandler((request, response, accessDeniedException) -> {
                    response.setContentType("application/json;charset=UTF-8");
                    response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                    response.getWriter().write("{\"success\":false,\"message\":\"Bạn không đủ quyền thực hiện thao tác này\"}");
                })
            )

            // Bước 5: Cấu hình chính sách quản lý Session:
            // IF_REQUIRED nghĩa là Spring chỉ tạo HTTP Session trên server khi thực sự cần thiết (ví dụ khi người dùng đăng nhập thành công).
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
            );

        // Bước 6: Hoàn tất cấu hình và trả về đối tượng SecurityFilterChain cho Spring Security sử dụng.
        return http.build();
    }
}