package com.example.main.service;

import com.example.main.dto.UserAdminRequest;
import com.example.main.dto.UserResponse;
import com.example.main.entity.User;
import com.example.main.enums.Role;
import com.example.main.repository.UserRepository;
import com.example.main.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Lớp dịch vụ xử lý các nghiệp vụ quản lý người dùng (dành cho trang quản trị)
 * như xem danh sách, xem chi tiết, tạo mới, cập nhật, khóa/mở khóa và xóa tài khoản
 * trong hệ thống quản lý rạp chiếu phim.
 *
 * <p>Vị trí trong kiến trúc (Entity → Repository → Service → Controller):
 * Lớp này thuộc tầng <b>Service</b> (tầng xử lý logic nghiệp vụ và kiểm tra phân quyền),
 * nằm giữa Controller và Repository.
 *
 * <p>Giải thích các annotation trên class:
 * <ul>
 *   <li>{@code @Service}: Đánh dấu đây là lớp chứa logic xử lý nghiệp vụ để Spring tự động quản lý.</li>
 *   <li>{@code @RequiredArgsConstructor}: Của thư viện Lombok, tự động tạo constructor cho các trường {@code final} để Spring tự động đưa các thành phần phụ thuộc vào lớp này.</li>
 * </ul>
 */
@Service
@RequiredArgsConstructor
public class UserService {

    // Công cụ thao tác với bảng người dùng (User) trong cơ sở dữ liệu.
    private final UserRepository userRepository;
    // Công cụ mã hóa mật khẩu trước khi lưu vào cơ sở dữ liệu.
    private final PasswordEncoder passwordEncoder;
    // Lớp tiện ích bảo mật dùng để lấy thông tin người dùng đang thực hiện thao tác hiện tại.
    private final SecurityUtils securityUtils;

    /**
     * Lấy danh sách toàn bộ tài khoản người dùng hiện có trong hệ thống.
     *
     * <p>Annotation {@code @Transactional(readOnly = true)}: Đánh dấu phương thức chỉ đọc dữ liệu từ cơ sở dữ liệu,
     * giúp tối ưu tốc độ truy vấn.
     *
     * @return Danh sách các đối tượng {@link UserResponse} chứa thông tin an toàn của từng người dùng.
     */
    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {
        // Truy vấn tất cả người dùng trong DB rồi chuyển đổi từng bản ghi sang dạng UserResponse.
        return userRepository.findAll().stream()
                .map(UserResponse::fromUser)
                .toList();
    }

    /**
     * Tìm và lấy thông tin chi tiết của một người dùng theo mã ID.
     *
     * <p>Annotation {@code @Transactional(readOnly = true)}: Chỉ đọc dữ liệu từ cơ sở dữ liệu, không thay đổi dữ liệu.
     *
     * @param id Mã định danh (ID) của người dùng cần tìm.
     * @return {@link UserResponse} chứa thông tin của người dùng tìm được.
     */
    @Transactional(readOnly = true)
    public UserResponse getUserById(Long id) {
        // Tìm người dùng theo ID; nếu không tồn tại thì ném ngoại lệ thông báo lỗi.
        User u = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy người dùng với ID: " + id));
        return UserResponse.fromUser(u);
    }

    /**
     * Tạo mới một tài khoản người dùng từ giao diện quản trị (có kiểm tra quyền hạn của người tạo).
     *
     * <p>Annotation {@code @Transactional}: Đảm bảo quá trình tạo người dùng được thực hiện trọn vẹn,
     * nếu gặp lỗi sẽ tự động hoàn tác để không lưu dữ liệu dở dang.
     *
     * @param request Dữ liệu thông tin tài khoản mới cần tạo (username, email, mật khẩu, vai trò, trạng thái, ảnh đại diện).
     * @return {@link UserResponse} của tài khoản vừa được tạo thành công.
     */
    @Transactional
    public UserResponse createUser(UserAdminRequest request) {
        // Bước 1: Lấy thông tin người đang đăng nhập và kiểm tra phân quyền: chỉ ADMIN mới được phép tạo tài khoản có vai trò STAFF hoặc ADMIN.
        User currentUser = securityUtils.getCurrentUser();
        if (currentUser.getRole() != Role.ADMIN) {
            if (request.getRole() != null && request.getRole() != Role.USER) {
                throw new AccessDeniedException("Bạn không đủ quyền: Chỉ Quản trị viên (ADMIN) mới có quyền cấp vai trò STAFF hoặc ADMIN");
            }
        }

        // Bước 2: Kiểm tra tính hợp lệ cơ bản của các trường bắt buộc (username, email, password không được rỗng).
        if (request.getUsername() == null || request.getUsername().isBlank()) {
            throw new IllegalArgumentException("Username không được để trống");
        }
        if (request.getEmail() == null || request.getEmail().isBlank()) {
            throw new IllegalArgumentException("Email không được để trống");
        }
        if (request.getPassword() == null || request.getPassword().isBlank()) {
            throw new IllegalArgumentException("Mật khẩu không được để trống");
        }

        // Bước 3: Chuẩn hóa dữ liệu (bỏ khoảng trắng thừa, chuyển email sang chữ thường) và kiểm tra trùng lặp username/email trong database.
        String trimmedUsername = request.getUsername().trim();
        String trimmedEmail = request.getEmail().trim().toLowerCase();

        if (userRepository.existsByUsername(trimmedUsername)) {
            throw new IllegalArgumentException("Username '" + trimmedUsername + "' đã tồn tại");
        }
        if (userRepository.existsByEmail(trimmedEmail)) {
            throw new IllegalArgumentException("Email '" + trimmedEmail + "' đã được sử dụng");
        }

        // Bước 4: Xác định vai trò được gán (nếu không phải ADMIN thì mặc định luôn là USER) và ảnh đại diện mặc định nếu bỏ trống.
        Role assignedRole = (currentUser.getRole() == Role.ADMIN && request.getRole() != null)
                ? request.getRole()
                : Role.USER;

        String avatar = (request.getAvatarUrl() != null && !request.getAvatarUrl().isBlank())
                ? request.getAvatarUrl().trim()
                : "/media/logo.png";

        // Bước 5: Khởi tạo đối tượng User với mật khẩu đã mã hóa, lưu vào database và trả về kết quả DTO.
        User newUser = User.builder()
                .username(trimmedUsername)
                .email(trimmedEmail)
                .password(passwordEncoder.encode(request.getPassword()))
                .role(assignedRole)
                .enabled(request.getEnabled() != null ? request.getEnabled() : true)
                .avatar_url(avatar)
                .build();

        User saved = userRepository.save(newUser);
        return UserResponse.fromUser(saved);
    }

    /**
     * Cập nhật thông tin của một tài khoản người dùng đã tồn tại (có kiểm tra quyền chỉnh sửa).
     *
     * <p>Annotation {@code @Transactional}: Đảm bảo mọi thay đổi được lưu đồng bộ vào cơ sở dữ liệu hoặc hủy bỏ hoàn toàn nếu có lỗi.
     *
     * @param id      Mã ID của tài khoản cần chỉnh sửa.
     * @param request Dữ liệu mới cần cập nhật (email, mật khẩu mới, vai trò, trạng thái, ảnh đại diện).
     * @return {@link UserResponse} chứa thông tin mới nhất sau khi cập nhật.
     */
    @Transactional
    public UserResponse updateUser(Long id, UserAdminRequest request) {
        // Bước 1: Lấy thông tin người đang thực hiện thao tác và tìm tài khoản đích theo ID trong database.
        User currentUser = securityUtils.getCurrentUser();
        User u = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy người dùng với ID: " + id));

        // Bước 2: Kiểm tra phân quyền chỉnh sửa nếu người thao tác không phải là ADMIN.
        if (currentUser.getRole() != Role.ADMIN) {
            // Không cho phép tự ý đổi vai trò (Role).
            if (request.getRole() != null && request.getRole() != u.getRole()) {
                throw new AccessDeniedException("Bạn không đủ quyền: Chỉ Quản trị viên (ADMIN) mới có quyền cấp hoặc thay đổi vai trò (Role)");
            }
            // Cộng tác viên không được sửa tài khoản của ADMIN.
            if (u.getRole() == Role.ADMIN) {
                throw new AccessDeniedException("Bạn không đủ quyền: Cộng tác viên không thể chỉnh sửa tài khoản Quản trị viên (ADMIN)");
            }
            // Cộng tác viên chỉ được sửa thông tin của chính mình chứ không được sửa cộng tác viên khác.
            if (u.getRole() == Role.STAFF && !u.getId().equals(currentUser.getId())) {
                throw new AccessDeniedException("Bạn không đủ quyền: Cộng tác viên không thể chỉnh sửa tài khoản của Cộng tác viên khác");
            }
        }

        // Bước 3: Nếu có cập nhật email thì chuẩn hóa và kiểm tra xem email mới có bị trùng với tài khoản khác không.
        if (request.getEmail() != null && !request.getEmail().isBlank()) {
            String trimmedEmail = request.getEmail().trim().toLowerCase();
            userRepository.findByEmail(trimmedEmail).ifPresent(existing -> {
                if (!existing.getId().equals(id)) {
                    throw new IllegalArgumentException("Email '" + trimmedEmail + "' đã được sử dụng bởi tài khoản khác");
                }
            });
            u.setEmail(trimmedEmail);
        }

        // Bước 4: Nếu có nhập mật khẩu mới thì mã hóa rồi mới cập nhật.
        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            u.setPassword(passwordEncoder.encode(request.getPassword()));
        }

        // Bước 5: Chỉ ADMIN mới được thay đổi vai trò (Role) của tài khoản.
        if (request.getRole() != null) {
            if (currentUser.getRole() == Role.ADMIN) {
                u.setRole(request.getRole());
            }
        }

        // Bước 6: Cập nhật trạng thái kích hoạt (enabled) và đường dẫn ảnh đại diện nếu được truyền vào.
        if (request.getEnabled() != null) {
            u.setEnabled(request.getEnabled());
        }

        if (request.getAvatarUrl() != null) {
            u.setAvatar_url(request.getAvatarUrl());
        }

        // Bước 7: Lưu bản ghi đã chỉnh sửa xuống database và trả về dữ liệu phản hồi.
        User updated = userRepository.save(u);
        return UserResponse.fromUser(updated);
    }

    /**
     * Đảo ngược trạng thái hoạt động (khóa hoặc mở khóa) của một tài khoản người dùng.
     *
     * <p>Annotation {@code @Transactional}: Đảm bảo việc cập nhật trạng thái vào cơ sở dữ liệu diễn ra an toàn và nhất quán.
     *
     * @param id              Mã ID của tài khoản cần khóa/mở khóa.
     * @param currentUsername Tên đăng nhập của người đang thực hiện thao tác.
     * @return {@link UserResponse} với trạng thái {@code enabled} đã được thay đổi.
     */
    @Transactional
    public UserResponse toggleUserStatus(Long id, String currentUsername) {
        // Bước 1: Lấy thông tin người đang đăng nhập và tài khoản mục tiêu cần đổi trạng thái.
        User currentUser = securityUtils.getCurrentUser();
        User u = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy người dùng với ID: " + id));

        // Bước 2: Ngăn không cho người dùng tự khóa tài khoản của chính bản thân mình.
        if (u.getUsername().equalsIgnoreCase(currentUser.getUsername())) {
            throw new IllegalArgumentException("Không thể tự khóa tài khoản của chính mình");
        }

        // Bước 3: Nếu người thao tác không phải ADMIN (ví dụ STAFF), chỉ cho phép khóa/mở khóa tài khoản có vai trò USER.
        if (currentUser.getRole() != Role.ADMIN) {
            if (u.getRole() != Role.USER) {
                throw new AccessDeniedException("Bạn không đủ quyền: Cộng tác viên chỉ có quyền khóa tài khoản Người dùng (USER), không thể khóa Cộng tác viên khác hoặc Quản trị viên");
            }
        }

        // Bước 4: Đảo ngược giá trị enabled (đang bật thành tắt, đang tắt thành bật), lưu xuống DB và trả về kết quả.
        u.setEnabled(!Boolean.TRUE.equals(u.getEnabled()));
        User updated = userRepository.save(u);
        return UserResponse.fromUser(updated);
    }

    /**
     * Xóa vĩnh viễn một tài khoản người dùng khỏi cơ sở dữ liệu (chỉ Quản trị viên ADMIN mới có quyền thực hiện).
     *
     * <p>Annotation {@code @Transactional}: Đảm bảo thao tác xóa được thực hiện trọn vẹn hoặc hoàn tác nếu có lỗi.
     *
     * @param id              Mã ID của tài khoản cần xóa.
     * @param currentUsername Tên đăng nhập của người đang thực hiện lệnh xóa.
     */
    @Transactional
    public void deleteUser(Long id, String currentUsername) {
        // Bước 1: Kiểm tra người thực hiện có phải là ADMIN hay không; nếu không phải thì từ chối quyền.
        User currentUser = securityUtils.getCurrentUser();
        if (currentUser.getRole() != Role.ADMIN) {
            throw new AccessDeniedException("Bạn không đủ quyền: Cộng tác viên không có quyền xóa tài khoản. Bạn chỉ có quyền khóa tài khoản Người dùng!");
        }

        // Bước 2: Tìm tài khoản cần xóa theo ID trong cơ sở dữ liệu.
        User u = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy người dùng với ID: " + id));

        // Bước 3: Ngăn không cho quản trị viên tự xóa chính tài khoản đang đăng nhập.
        if (u.getUsername().equalsIgnoreCase(currentUser.getUsername())) {
            throw new IllegalArgumentException("Không thể tự xóa tài khoản đang đăng nhập");
        }

        // Bước 4: Thực hiện xóa bản ghi tài khoản khỏi cơ sở dữ liệu.
        userRepository.delete(u);
    }
}
