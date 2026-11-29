package com.example.main.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Lớp DTO dùng để nhận dữ liệu khi người dùng gửi yêu cầu đổi mật khẩu (Request DTO) trong hệ thống quản lý rạp chiếu phim.
 *
 * <p>Giải thích các annotation trên class:
 * <ul>
 *   <li>{@code @Data}: Tự động tạo các hàm getter/setter, toString, equals và hashCode.</li>
 *   <li>{@code @Builder}: Cho phép tạo đối tượng theo mẫu Builder.</li>
 *   <li>{@code @NoArgsConstructor}: Tự động tạo hàm khởi tạo không tham số để Spring chuyển JSON từ client thành đối tượng Java.</li>
 *   <li>{@code @AllArgsConstructor}: Tự động tạo hàm khởi tạo đầy đủ tham số.</li>
 * </ul>
 *
 * <p>Vị trí kiến trúc: Thuộc tầng DTO (Data Transfer Object), nhận dữ liệu đầu vào tại Controller
 * và kiểm tra tính hợp lệ cơ bản trước khi chuyển cho tầng Service kiểm tra mật khẩu cũ và cập nhật vào database.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChangePasswordRequest {
    /**
     * Lưu mật khẩu hiện tại (mật khẩu cũ) của người dùng để xác minh chính chủ trước khi cho phép đổi.
     * Trường DTO thuần túy, không ánh xạ cột hay quan hệ database.
     *
     * <p>{@code @NotBlank}: Bắt buộc người dùng phải nhập mật khẩu hiện tại, không được để trống hay chỉ nhập dấu cách.
     */
    @NotBlank(message = "Vui lòng nhập mật khẩu hiện tại")
    private String oldPassword;

    /**
     * Lưu mật khẩu mới mà người dùng muốn thay đổi sang.
     * Trường DTO thuần túy, không ánh xạ cột hay quan hệ database.
     *
     * <p>Giải thích annotation:
     * <ul>
     *   <li>{@code @NotBlank}: Không được bỏ trống mật khẩu mới.</li>
     *   <li>{@code @Size(min = 6)}: Yêu cầu mật khẩu mới phải có độ dài tối thiểu 6 ký tự.</li>
     * </ul>
     */
    @NotBlank(message = "Vui lòng nhập mật khẩu mới")
    @Size(min = 6, message = "Mật khẩu mới phải có tối thiểu 6 ký tự")
    private String newPassword;

    /**
     * Lưu mật khẩu nhập lại để người dùng xác nhận không gõ nhầm mật khẩu mới.
     * Trường DTO thuần túy, không ánh xạ cột hay quan hệ database.
     *
     * <p>{@code @NotBlank}: Bắt buộc phải nhập trường xác nhận mật khẩu mới, không được để trống.
     */
    @NotBlank(message = "Vui lòng xác nhận mật khẩu mới")
    private String confirmPassword;
}
