package com.example.main.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Lớp DTO dùng để hứng dữ liệu khi người dùng gửi yêu cầu đăng nhập lên hệ thống quản lý rạp chiếu phim (Request DTO).
 *
 * <p>Giải thích các annotation trên class:
 * <ul>
 *   <li>{@code @Data}: Tự động sinh các hàm getter/setter, toString, equals, hashCode mà không cần tự viết.</li>
 *   <li>{@code @Builder}: Hỗ trợ tạo đối tượng theo kiểu chuỗi phương thức (Builder pattern).</li>
 *   <li>{@code @NoArgsConstructor}: Tự động tạo hàm khởi tạo không tham số (bắt buộc để Spring đọc JSON từ client thành đối tượng Java).</li>
 *   <li>{@code @AllArgsConstructor}: Tự động tạo hàm khởi tạo đầy đủ tham số cho mọi trường.</li>
 *   <li>{@code @JsonIgnoreProperties(ignoreUnknown = true)}: Nếu JSON gửi lên có thêm các trường dư thừa không khai báo trong lớp này thì hệ thống tự bỏ qua, không báo lỗi.</li>
 * </ul>
 *
 * <p>Vị trí kiến trúc: Thuộc tầng DTO (Data Transfer Object), nằm ở đầu vào của tầng Controller để nhận dữ liệu JSON từ Client
 * và kiểm tra tính hợp lệ trước khi chuyển xuống tầng Service xử lý (tách biệt với Entity database và Repository).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class LoginRequest {

    /**
     * Lưu tên đăng nhập hoặc địa chỉ email mà người dùng nhập vào form đăng nhập.
     * Trường DTO thuần túy, không liên kết trực tiếp với cột hay quan hệ database.
     *
     * <p>{@code @NotBlank}: Kiểm tra bắt buộc phải có giá trị (không được null, không rỗng và không chỉ chứa toàn khoảng trắng);
     * nếu vi phạm sẽ trả về thông báo lỗi trong thuộc tính {@code message}.
     */
    @NotBlank(message = "Tên đăng nhập hoặc email không được để trống")
    private String username;

    /**
     * Lưu mật khẩu dạng văn bản thô (chưa mã hóa) do người dùng gửi lên để đối chiếu khi đăng nhập.
     * Trường DTO thuần túy, không liên kết trực tiếp với bảng hay quan hệ database.
     *
     * <p>{@code @NotBlank}: Bắt buộc người dùng phải nhập mật khẩu, không được để trống hoặc chỉ toàn dấu cách.
     */
    @NotBlank(message = "Mật khẩu không được để trống")
    private String password;
}
