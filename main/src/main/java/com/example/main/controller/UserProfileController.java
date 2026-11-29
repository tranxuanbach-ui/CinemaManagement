package com.example.main.controller;

import com.example.main.dto.ApiResponse;
import com.example.main.dto.ChangePasswordRequest;
import com.example.main.dto.UpdateProfileRequest;
import com.example.main.dto.UserResponse;
import com.example.main.entity.User;
import com.example.main.repository.UserRepository;
import com.example.main.security.SecurityUtils;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

/**
 * Bộ điều khiển (Controller) quản lý hồ sơ cá nhân của chính người dùng đang đăng nhập
 * (xem thông tin cá nhân, cập nhật email/ảnh đại diện, đổi mật khẩu) trong hệ thống quản lý rạp chiếu phim.
 *
 * <p>Kiến trúc hệ thống: Entity (Dữ liệu) → Repository (Truy xuất DB) → Service (Xử lý nghiệp vụ) → Controller (Tiếp nhận HTTP request).
 * Lớp này thuộc tầng <b>Controller</b>, tiếp nhận yêu cầu từ client, thực hiện cập nhật thông tin cá nhân và trả về JSON.</p>
 *
 * <p>Giải thích các annotation trên class:</p>
 * <ul>
 *   <li>{@code @RestController}: Đánh dấu lớp này là bộ điều khiển xử lý HTTP request và trả về dữ liệu dạng JSON.</li>
 *   <li>{@code @RequestMapping("/user/profile")}: Quy định đường dẫn gốc cho mọi API trong lớp này là {@code /user/profile}.</li>
 *   <li>{@code @RequiredArgsConstructor}: Annotation của Lombok, tự động tạo constructor cho các trường {@code final} để Spring tiêm (inject) các thành phần cần thiết vào.</li>
 *   <li>{@code @PreAuthorize("isAuthenticated()")}: Áp dụng cho toàn bộ API trong lớp — chỉ cho phép người dùng đã đăng nhập (đã xác thực) truy cập.</li>
 * </ul>
 */
@RestController
@RequestMapping("/user/profile")
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
public class UserProfileController {

    /**
     * Tiện ích bảo mật dùng để lấy thông tin đối tượng người dùng đang đăng nhập hiện tại.
     */
    private final SecurityUtils securityUtils;

    /**
     * Lớp truy xuất dữ liệu (Repository) làm việc trực tiếp với bảng người dùng trong database (kiểm tra trùng email, lưu thay đổi).
     */
    private final UserRepository userRepository;

    /**
     * Bộ mã hóa và kiểm tra mật khẩu (dùng để so sánh mật khẩu cũ và mã hóa mật khẩu mới trước khi lưu vào database).
     */
    private final PasswordEncoder passwordEncoder;

    /**
     * API lấy thông tin hồ sơ cá nhân của người dùng đang đăng nhập (Endpoint: GET /user/profile).
     *
     * <p>Giải thích annotation:</p>
     * <ul>
     *   <li>{@code @GetMapping}: Ánh xạ yêu cầu HTTP GET tới đường dẫn {@code /user/profile}.</li>
     * </ul>
     *
     * @return {@link ResponseEntity} chứa mã HTTP 200 (OK) và thông tin cá nhân của người dùng ({@link UserResponse}).
     */
    @GetMapping
    public ResponseEntity<ApiResponse<UserResponse>> getProfile() {
        // Bước 1: Lấy đối tượng User đang đăng nhập hiện tại từ SecurityUtils
        User currentUser = securityUtils.getCurrentUser();
        // Bước 2: Chuyển đổi entity User sang DTO UserResponse (ẩn các thông tin nhạy cảm như mật khẩu) và trả về
        return ResponseEntity.ok(ApiResponse.success("Lấy thông tin cá nhân thành công", UserResponse.fromUser(currentUser)));
    }

    /**
     * API cập nhật thông tin cá nhân (email và ảnh đại diện) của người dùng đang đăng nhập (Endpoint: PUT /user/profile).
     *
     * <p>Giải thích annotation:</p>
     * <ul>
     *   <li>{@code @PutMapping}: Ánh xạ yêu cầu HTTP PUT tới đường dẫn {@code /user/profile}.</li>
     *   <li>{@code @Transactional}: Đảm bảo toàn bộ thao tác đọc/ghi database trong phương thức chạy trong một giao dịch thống nhất;
     *       nếu có lỗi xảy ra giữa chừng thì hệ thống tự động hoàn tác (rollback) để tránh sai lệch dữ liệu.</li>
     *   <li>{@code @Valid}: Kiểm tra tính hợp lệ của dữ liệu đầu vào (ví dụ: email đúng định dạng, không bỏ trống).</li>
     *   <li>{@code @RequestBody}: Đọc dữ liệu JSON trong phần thân request và chuyển thành đối tượng {@link UpdateProfileRequest}.</li>
     * </ul>
     *
     * @param request Đối tượng chứa email mới và đường dẫn ảnh đại diện mới do người dùng gửi lên.
     * @return {@link ResponseEntity} chứa mã HTTP 200 (OK) và thông tin cá nhân sau khi đã cập nhật ({@link UserResponse}).
     */
    @PutMapping
    @Transactional
    public ResponseEntity<ApiResponse<UserResponse>> updateProfile(@Valid @RequestBody UpdateProfileRequest request) {
        // Bước 1: Lấy thông tin người dùng đang đăng nhập hiện tại
        User currentUser = securityUtils.getCurrentUser();
        // Bước 2: Chuẩn hóa email mới (cắt khoảng trắng thừa ở hai đầu và chuyển về chữ thường)
        String trimmedEmail = request.getEmail().trim().toLowerCase();

        // Bước 3: Kiểm tra xem email mới đã thuộc về tài khoản khác trong database hay chưa
        if (userRepository.existsByEmailAndIdNot(trimmedEmail, currentUser.getId())) {
            throw new IllegalArgumentException("Email '" + trimmedEmail + "' đã được sử dụng bởi tài khoản khác");
        }

        // Bước 4: Cập nhật email mới và đường dẫn ảnh đại diện (nếu người dùng không nhập ảnh thì dùng ảnh logo mặc định)
        currentUser.setEmail(trimmedEmail);
        if (request.getAvatarUrl() != null && !request.getAvatarUrl().isBlank()) {
            currentUser.setAvatar_url(request.getAvatarUrl().trim());
        } else {
            currentUser.setAvatar_url("/media/logo.png");
        }

        // Bước 5: Lưu thông tin người dùng đã chỉnh sửa xuống database và trả về phản hồi thành công
        User saved = userRepository.save(currentUser);
        return ResponseEntity.ok(ApiResponse.success("Cập nhật thông tin thành công", UserResponse.fromUser(saved)));
    }

    /**
     * API đổi mật khẩu cho người dùng đang đăng nhập (Endpoint: PUT /user/profile/change-password).
     *
     * <p>Giải thích annotation:</p>
     * <ul>
     *   <li>{@code @PutMapping("/change-password")}: Ánh xạ yêu cầu HTTP PUT tới đường dẫn {@code /user/profile/change-password}.</li>
     *   <li>{@code @Transactional}: Đảm bảo việc cập nhật mật khẩu vào database diễn ra an toàn trong một giao dịch (tự hoàn tác nếu gặp lỗi).</li>
     *   <li>{@code @Valid}: Kiểm tra các trường mật khẩu cũ, mật khẩu mới, xác nhận mật khẩu không được để trống hoặc sai quy định độ dài.</li>
     *   <li>{@code @RequestBody}: Chuyển dữ liệu JSON trong thân request thành đối tượng {@link ChangePasswordRequest}.</li>
     * </ul>
     *
     * @param request Đối tượng chứa mật khẩu hiện tại, mật khẩu mới và mật khẩu xác nhận lại.
     * @return {@link ResponseEntity} chứa mã HTTP 200 (OK) và thông báo đổi mật khẩu thành công.
     */
    @PutMapping("/change-password")
    @Transactional
    public ResponseEntity<ApiResponse<Void>> changePassword(@Valid @RequestBody ChangePasswordRequest request) {
        // Bước 1: Lấy thông tin tài khoản người dùng đang đăng nhập
        User currentUser = securityUtils.getCurrentUser();

        // Bước 2: Đối chiếu mật khẩu cũ người dùng nhập vào với mật khẩu đã mã hóa đang lưu trong database
        if (!passwordEncoder.matches(request.getOldPassword(), currentUser.getPassword())) {
            throw new IllegalArgumentException("Mật khẩu hiện tại không chính xác");
        }

        // Bước 3: Kiểm tra mật khẩu mới và mật khẩu xác nhận có giống hệt nhau không
        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new IllegalArgumentException("Mật khẩu mới và xác nhận mật khẩu không khớp");
        }

        // Bước 4: Đảm bảo mật khẩu mới không được trùng với mật khẩu hiện tại
        if (passwordEncoder.matches(request.getNewPassword(), currentUser.getPassword())) {
            throw new IllegalArgumentException("Mật khẩu mới không được trùng với mật khẩu hiện tại");
        }

        // Bước 5: Mã hóa mật khẩu mới, lưu xuống database và trả về thông báo thành công
        currentUser.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(currentUser);

        return ResponseEntity.ok(ApiResponse.success("Đổi mật khẩu thành công"));
    }
}
