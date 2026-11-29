package com.example.main.controller;

import com.example.main.dto.ApiResponse;
import com.example.main.dto.LoginRequest;
import com.example.main.dto.RegisterRequest;
import com.example.main.dto.UserResponse;
import com.example.main.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Bộ điều khiển (Controller) xử lý các yêu cầu HTTP liên quan đến xác thực tài khoản người dùng
 * như đăng ký, đăng nhập, đăng xuất và lấy thông tin người dùng hiện tại trong hệ thống quản lý rạp chiếu phim.
 *
 * <p>Kiến trúc hệ thống: Entity (Dữ liệu) → Repository (Truy xuất DB) → Service (Xử lý nghiệp vụ) → Controller (Tiếp nhận HTTP request).
 * Lớp này thuộc tầng <b>Controller</b> — tầng ngoài cùng trực tiếp nhận yêu cầu từ client (trình duyệt, frontend, Postman)
 * và trả về dữ liệu dạng JSON.</p>
 *
 * <p>Giải thích các annotation trên class:</p>
 * <ul>
 *   <li>{@code @RestController}: Đánh dấu đây là bộ điều khiển xử lý HTTP request và tự động chuyển đổi giá trị trả về thành JSON để gửi về cho client.</li>
 *   <li>{@code @RequestMapping("/auth")}: Khai báo đường dẫn gốc cho tất cả API trong lớp này đều bắt đầu bằng {@code /auth} (ví dụ: {@code /auth/login}, {@code /auth/register}).</li>
 *   <li>{@code @RequiredArgsConstructor}: Annotation của thư viện Lombok, tự động tạo hàm khởi tạo (constructor) chứa các trường có từ khóa {@code final} để Spring tự động tiêm (inject) phụ thuộc vào lớp.</li>
 * </ul>
 */
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    /**
     * Đối tượng Service chuyên xử lý logic nghiệp vụ xác thực (đăng ký, đăng nhập, đăng xuất, kiểm tra phiên đăng nhập).
     * Được khai báo {@code final} để Spring tự động truyền vào thông qua constructor do {@code @RequiredArgsConstructor} tạo ra.
     */
    private final AuthService authService;

    /**
     * API đăng ký tài khoản người dùng mới (Endpoint: POST /auth/register).
     *
     * <p>Giải thích annotation:</p>
     * <ul>
     *   <li>{@code @PostMapping("/register")}: Ánh xạ các yêu cầu HTTP POST gửi tới đường dẫn {@code /auth/register} vào phương thức này.</li>
     *   <li>{@code @Valid}: Yêu cầu hệ thống kiểm tra tính hợp lệ của dữ liệu đầu vào (theo các quy tắc như không được để trống, đúng định dạng email...) trước khi xử lý.</li>
     *   <li>{@code @RequestBody}: Lấy dữ liệu JSON từ phần thân (body) của HTTP request và chuyển thành đối tượng {@link RegisterRequest}.</li>
     * </ul>
     *
     * @param request Đối tượng chứa thông tin đăng ký do client gửi lên (tên đăng nhập, mật khẩu, email, v.v.).
     * @return {@link ResponseEntity} chứa mã trạng thái HTTP 201 (Created) cùng thông báo thành công và thông tin người dùng vừa tạo ({@link UserResponse}).
     */
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<UserResponse>> register(@Valid @RequestBody RegisterRequest request) {
        // Bước 1: Gọi tầng Service để kiểm tra dữ liệu trùng lặp, mã hóa mật khẩu và lưu tài khoản mới vào database
        UserResponse userResponse = authService.register(request);
        // Bước 2: Trả về phản hồi JSON với mã HTTP 201 (Đã tạo mới thành công) kèm thông tin tài khoản vừa đăng ký
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Đăng ký tài khoản thành công", userResponse));
    }

    /**
     * API đăng nhập vào hệ thống (Endpoint: POST /auth/login).
     *
     * <p>Giải thích annotation:</p>
     * <ul>
     *   <li>{@code @PostMapping("/login")}: Ánh xạ các yêu cầu HTTP POST gửi tới đường dẫn {@code /auth/login} vào phương thức này.</li>
     *   <li>{@code @Valid}: Tự động kiểm tra tính hợp lệ của thông tin đăng nhập (ví dụ: không được bỏ trống tài khoản/mật khẩu).</li>
     *   <li>{@code @RequestBody}: Chuyển đổi dữ liệu JSON trong phần thân request thành đối tượng {@link LoginRequest}.</li>
     * </ul>
     *
     * @param request Đối tượng chứa thông tin đăng nhập (tên đăng nhập/email và mật khẩu).
     * @param httpRequest Đối tượng đại diện cho HTTP request đến từ client (dùng để lưu phiên làm việc / session hoặc đọc thông tin request).
     * @param httpResponse Đối tượng đại diện cho HTTP response trả về client (dùng để gắn cookie/token xác thực nếu có).
     * @return {@link ResponseEntity} chứa mã HTTP 200 (OK) và thông tin người dùng đã đăng nhập ({@link UserResponse}).
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<UserResponse>> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest httpRequest,
            HttpServletResponse httpResponse) {
        // Bước 1: Gọi tầng Service để xác thực tài khoản/mật khẩu và thiết lập phiên đăng nhập (session/cookie)
        UserResponse userResponse = authService.login(request, httpRequest, httpResponse);
        // Bước 2: Trả về phản hồi JSON kèm mã HTTP 200 (OK) và thông tin tài khoản
        return ResponseEntity.ok(ApiResponse.success("Đăng nhập thành công", userResponse));
    }

    /**
     * API đăng xuất khỏi hệ thống (Endpoint: POST /auth/logout).
     *
     * <p>Giải thích annotation:</p>
     * <ul>
     *   <li>{@code @PostMapping("/logout")}: Ánh xạ các yêu cầu HTTP POST gửi tới đường dẫn {@code /auth/logout} vào phương thức này.</li>
     * </ul>
     *
     * @param httpRequest Đối tượng HTTP request hiện tại (dùng để hủy phiên đăng nhập / session).
     * @param httpResponse Đối tượng HTTP response trả về client (dùng để xóa cookie xác thực nếu có).
     * @return {@link ResponseEntity} chứa mã HTTP 200 (OK) và thông báo đăng xuất thành công (không kèm dữ liệu trả về).
     */
    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(
            HttpServletRequest httpRequest,
            HttpServletResponse httpResponse) {
        // Bước 1: Gọi tầng Service để xóa thông tin xác thực và hủy phiên đăng nhập hiện tại
        authService.logout(httpRequest, httpResponse);
        // Bước 2: Trả về kết quả JSON báo đăng xuất thành công
        return ResponseEntity.ok(ApiResponse.success("Đăng xuất thành công"));
    }

    /**
     * API lấy thông tin của người dùng đang đăng nhập hiện tại (Endpoint: GET /auth/me).
     *
     * <p>Giải thích annotation:</p>
     * <ul>
     *   <li>{@code @GetMapping("/me")}: Ánh xạ các yêu cầu HTTP GET gửi tới đường dẫn {@code /auth/me} vào phương thức này.</li>
     * </ul>
     *
     * @return {@link ResponseEntity} chứa mã HTTP 200 (OK) và thông tin người dùng nếu đã đăng nhập,
     *         hoặc mã HTTP 401 (Unauthorized - Chưa xác thực) nếu người dùng chưa đăng nhập.
     */
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserResponse>> getCurrentUser() {
        // Bước 1: Lấy thông tin người dùng hiện tại từ phiên làm việc thông qua tầng Service
        UserResponse userResponse = authService.getCurrentUser();
        // Bước 2: Kiểm tra nếu chưa có người dùng đăng nhập thì trả về lỗi 401 (Chưa xác thực)
        if (userResponse == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("Người dùng chưa đăng nhập"));
        }
        // Bước 3: Nếu đã đăng nhập, trả về mã 200 (OK) cùng thông tin chi tiết của người dùng
        return ResponseEntity.ok(ApiResponse.success("Lấy thông tin người dùng thành công", userResponse));
    }
}
