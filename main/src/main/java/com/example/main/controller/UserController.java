package com.example.main.controller;

import com.example.main.dto.ApiResponse;
import com.example.main.dto.UserAdminRequest;
import com.example.main.dto.UserResponse;
import com.example.main.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Bộ điều khiển (Controller) quản lý tài khoản người dùng dành cho quản trị viên/nhân viên
 * (xem danh sách người dùng, xem chi tiết, thêm mới, chỉnh sửa, khóa/mở khóa tài khoản, xóa tài khoản)
 * trong hệ thống quản lý rạp chiếu phim.
 *
 * <p>Kiến trúc hệ thống: Entity (Dữ liệu) → Repository (Truy xuất DB) → Service (Xử lý nghiệp vụ) → Controller (Tiếp nhận HTTP request).
 * Lớp này thuộc tầng <b>Controller</b>, tiếp nhận yêu cầu quản lý người dùng từ client, gọi tầng Service xử lý và trả về JSON.</p>
 *
 * <p>Giải thích các annotation trên class:</p>
 * <ul>
 *   <li>{@code @RestController}: Đánh dấu lớp này là bộ điều khiển xử lý HTTP request và trả về dữ liệu dạng JSON.</li>
 *   <li>{@code @RequestMapping("/users")}: Quy định đường dẫn gốc cho tất cả các API trong lớp này là {@code /users}.</li>
 *   <li>{@code @RequiredArgsConstructor}: Annotation của Lombok, tự động tạo constructor cho các trường {@code final} để Spring tiêm (inject) Service vào.</li>
 * </ul>
 */
@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    /**
     * Service xử lý các nghiệp vụ quản lý người dùng (tìm kiếm, tạo, sửa, khóa/mở khóa, xóa tài khoản).
     */
    private final UserService userService;

    /**
     * API lấy danh sách tất cả người dùng trong hệ thống (Endpoint: GET /users).
     * Chỉ tài khoản có vai trò ADMIN hoặc STAFF mới được phép xem.
     *
     * <p>Giải thích annotation:</p>
     * <ul>
     *   <li>{@code @GetMapping}: Ánh xạ yêu cầu HTTP GET tới đường dẫn {@code /users}.</li>
     *   <li>{@code @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")}: Kiểm tra quyền trước khi chạy hàm; chỉ ADMIN hoặc STAFF được phép truy cập.</li>
     * </ul>
     *
     * @return {@link ResponseEntity} chứa mã HTTP 200 (OK) và danh sách thông tin người dùng ({@link UserResponse}).
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<ApiResponse<List<UserResponse>>> getAllUsers() {
        // Bước 1: Gọi service lấy toàn bộ danh sách người dùng từ database
        List<UserResponse> list = userService.getAllUsers();
        // Bước 2: Trả về phản hồi JSON kèm mã HTTP 200 (OK)
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách người dùng thành công", list));
    }

    /**
     * API lấy thông tin chi tiết của một người dùng theo mã ID (Endpoint: GET /users/{id}).
     * Chỉ tài khoản ADMIN hoặc STAFF mới có quyền xem.
     *
     * <p>Giải thích annotation:</p>
     * <ul>
     *   <li>{@code @GetMapping("/{id}")}: Ánh xạ yêu cầu HTTP GET tới đường dẫn {@code /users/{id}}.</li>
     *   <li>{@code @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")}: Chỉ cho phép ADMIN hoặc STAFF truy cập.</li>
     *   <li>{@code @PathVariable}: Lấy giá trị {@code id} của người dùng từ đường dẫn URL.</li>
     * </ul>
     *
     * @param id Mã định danh (ID) của người dùng cần xem thông tin.
     * @return {@link ResponseEntity} chứa mã HTTP 200 (OK) và thông tin chi tiết người dùng ({@link UserResponse}).
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<ApiResponse<UserResponse>> getUserById(@PathVariable Long id) {
        // Bước 1: Gọi service tìm thông tin người dùng theo ID
        UserResponse response = userService.getUserById(id);
        // Bước 2: Trả về kết quả JSON với mã HTTP 200 (OK)
        return ResponseEntity.ok(ApiResponse.success("Lấy thông tin người dùng thành công", response));
    }

    /**
     * API tạo mới một tài khoản người dùng từ trang quản trị (Endpoint: POST /users).
     * Chỉ tài khoản ADMIN hoặc STAFF mới có quyền thực hiện.
     *
     * <p>Giải thích annotation:</p>
     * <ul>
     *   <li>{@code @PostMapping}: Ánh xạ yêu cầu HTTP POST tới đường dẫn {@code /users}.</li>
     *   <li>{@code @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")}: Chỉ cho phép ADMIN hoặc STAFF tạo tài khoản mới.</li>
     *   <li>{@code @Valid}: Kiểm tra tính hợp lệ của dữ liệu gửi lên trước khi xử lý.</li>
     *   <li>{@code @RequestBody}: Đọc dữ liệu JSON trong phần thân request và chuyển thành đối tượng {@link UserAdminRequest}.</li>
     * </ul>
     *
     * @param request Đối tượng chứa thông tin tài khoản mới cần tạo (tên đăng nhập, email, mật khẩu, vai trò...).
     * @return {@link ResponseEntity} chứa mã HTTP 201 (Created) và thông tin người dùng vừa tạo ({@link UserResponse}).
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<ApiResponse<UserResponse>> createUser(
            @Valid @RequestBody UserAdminRequest request) {
        // Bước 1: Gọi service kiểm tra dữ liệu và tạo tài khoản người dùng mới
        UserResponse created = userService.createUser(request);
        // Bước 2: Trả về mã HTTP 201 (Created) kèm dữ liệu tài khoản vừa tạo
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Thêm người dùng thành công", created));
    }

    /**
     * API cập nhật thông tin tài khoản người dùng theo mã ID (Endpoint: PUT /users/{id}).
     * Chỉ tài khoản ADMIN hoặc STAFF mới có quyền thực hiện.
     *
     * <p>Giải thích annotation:</p>
     * <ul>
     *   <li>{@code @PutMapping("/{id}")}: Ánh xạ yêu cầu HTTP PUT tới đường dẫn {@code /users/{id}}.</li>
     *   <li>{@code @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")}: Chỉ cho phép ADMIN hoặc STAFF cập nhật thông tin người dùng.</li>
     *   <li>{@code @PathVariable}: Lấy mã {@code id} của người dùng từ URL.</li>
     *   <li>{@code @RequestBody}: Chuyển dữ liệu JSON trong thân request thành đối tượng {@link UserAdminRequest}.</li>
     * </ul>
     *
     * @param id Mã định danh (ID) của người dùng cần cập nhật.
     * @param request Đối tượng chứa thông tin mới để cập nhật cho người dùng.
     * @return {@link ResponseEntity} chứa mã HTTP 200 (OK) và thông tin người dùng sau khi cập nhật ({@link UserResponse}).
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<ApiResponse<UserResponse>> updateUser(
            @PathVariable Long id,
            @RequestBody UserAdminRequest request) {
        // Bước 1: Gọi service cập nhật thông tin người dùng theo ID
        UserResponse updated = userService.updateUser(id, request);
        // Bước 2: Trả về mã HTTP 200 (OK) cùng dữ liệu đã cập nhật
        return ResponseEntity.ok(ApiResponse.success("Cập nhật thông tin người dùng thành công", updated));
    }

    /**
     * API bật/tắt trạng thái hoạt động (khóa hoặc mở khóa) của một tài khoản người dùng
     * (Endpoint: PUT /users/{id}/toggle-status).
     * Chỉ tài khoản ADMIN hoặc STAFF mới có quyền thực hiện.
     *
     * <p>Giải thích annotation:</p>
     * <ul>
     *   <li>{@code @PutMapping("/{id}/toggle-status")}: Ánh xạ yêu cầu HTTP PUT tới đường dẫn {@code /users/{id}/toggle-status}.</li>
     *   <li>{@code @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")}: Chỉ cho phép ADMIN hoặc STAFF thay đổi trạng thái tài khoản.</li>
     *   <li>{@code @PathVariable}: Lấy mã {@code id} của người dùng cần đổi trạng thái từ URL.</li>
     * </ul>
     *
     * @param id Mã định danh (ID) của tài khoản cần khóa hoặc kích hoạt.
     * @param authentication Đối tượng do Spring Security tự động cung cấp, chứa thông tin người đang thực hiện thao tác (để tránh tự khóa chính mình).
     * @return {@link ResponseEntity} chứa mã HTTP 200 (OK), thông báo trạng thái mới và thông tin tài khoản sau khi cập nhật ({@link UserResponse}).
     */
    @PutMapping("/{id}/toggle-status")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<ApiResponse<UserResponse>> toggleUserStatus(
            @PathVariable Long id,
            Authentication authentication) {
        // Bước 1: Lấy tên đăng nhập của người đang thực hiện thao tác (trả về chuỗi rỗng nếu chưa có thông tin xác thực)
        String currentUsername = authentication != null ? authentication.getName() : "";
        // Bước 2: Gọi service đảo trạng thái hoạt động (enabled) của tài khoản có mã id
        UserResponse updated = userService.toggleUserStatus(id, currentUsername);
        // Bước 3: Chọn câu thông báo tương ứng với trạng thái mới (đã kích hoạt hay đã khóa)
        String msg = Boolean.TRUE.equals(updated.getEnabled())
                ? "Đã kích hoạt tài khoản"
                : "Đã khóa tài khoản thành công";
        // Bước 4: Trả về kết quả JSON với mã HTTP 200 (OK)
        return ResponseEntity.ok(ApiResponse.success(msg, updated));
    }

    /**
     * API xóa vĩnh viễn một tài khoản người dùng theo mã ID (Endpoint: DELETE /users/{id}).
     * Chỉ duy nhất tài khoản có vai trò ADMIN mới được phép thực hiện thao tác này.
     *
     * <p>Giải thích annotation:</p>
     * <ul>
     *   <li>{@code @DeleteMapping("/{id}")}: Ánh xạ yêu cầu HTTP DELETE tới đường dẫn {@code /users/{id}}.</li>
     *   <li>{@code @PreAuthorize("hasRole('ADMIN')")}: Kiểm tra quyền nghiêm ngặt — chỉ người có vai trò ADMIN mới được xóa tài khoản.</li>
     *   <li>{@code @PathVariable}: Lấy mã {@code id} của tài khoản cần xóa từ URL.</li>
     * </ul>
     *
     * @param id Mã định danh (ID) của tài khoản cần xóa.
     * @param authentication Đối tượng chứa thông tin người quản trị đang thực hiện thao tác (dùng để ngăn tự xóa chính mình).
     * @return {@link ResponseEntity} chứa mã HTTP 200 (OK) và thông báo xóa thành công.
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteUser(
            @PathVariable Long id,
            Authentication authentication) {
        // Bước 1: Lấy tên đăng nhập của quản trị viên đang thực hiện lệnh xóa
        String currentUsername = authentication != null ? authentication.getName() : "";
        // Bước 2: Gọi service kiểm tra điều kiện an toàn và xóa người dùng khỏi database
        userService.deleteUser(id, currentUsername);
        // Bước 3: Trả về phản hồi JSON thông báo xóa thành công
        return ResponseEntity.ok(ApiResponse.success("Xóa người dùng thành công"));
    }
}
