package com.example.main.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Lớp DTO (Data Transfer Object - Đối tượng truyền dữ liệu) dùng để đóng gói dữ liệu đầu vào
 * khi phía Client gửi yêu cầu tạo mới hoặc cập nhật thông tin một rạp chiếu phim (ví dụ: "CGV Vincom Bà Triệu").
 *
 * <p>Kiến trúc tầng: Thuộc tầng DTO (Request DTO), tiếp nhận và kiểm tra tính hợp lệ của dữ liệu tại tầng Controller
 * trước khi chuyển sang tầng Service để thao tác với bảng Cinema (tầng Entity).</p>
 *
 * <p>Giải thích các annotation trên class:
 * <ul>
 *   <li>{@code @Data}: Annotation của thư viện Lombok, tự động sinh ra các hàm getter, setter, toString, equals và hashCode khi biên dịch để đỡ phải viết tay.</li>
 *   <li>{@code @Builder}: Annotation của Lombok, hỗ trợ tạo đối tượng theo mẫu Builder (nối chuỗi các hàm gán giá trị rất gọn gàng).</li>
 *   <li>{@code @NoArgsConstructor}: Annotation của Lombok, tự động tạo hàm khởi tạo không tham số.</li>
 *   <li>{@code @AllArgsConstructor}: Annotation của Lombok, tự động tạo hàm khởi tạo chứa đầy đủ tất cả các trường.</li>
 *   <li>{@code @JsonIgnoreProperties(ignoreUnknown = true)}: Khi đọc dữ liệu JSON từ Client gửi lên, nếu JSON có chứa thêm các trường thừa không có trong lớp này thì bỏ qua chứ không báo lỗi.</li>
 * </ul></p>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class CinemaRequest {

    /**
     * Mã định danh (ID) của hệ thống rạp mà rạp chiếu này trực thuộc (ví dụ: ID của hệ thống CGV, Lotte, BHD).
     * Đây là giá trị khóa ngoại liên kết đến bảng CinemaSystem (quan hệ 1-N: 1 hệ thống rạp có nhiều rạp con).
     *
     * <ul>
     *   <li>{@code @NotNull}: Kiểm tra bắt buộc phải có giá trị (không được phép null), nếu thiếu sẽ trả về thông báo lỗi tương ứng.</li>
     *   <li>{@code @JsonProperty("systemId")}: Quy định chính xác tên trường trong dữ liệu JSON gửi lên là "systemId".</li>
     * </ul>
     */
    @NotNull(message = "ID hệ thống rạp (systemId) không được để trống")
    @JsonProperty("systemId")
    private Long systemId;

    /**
     * Tên cụ thể của rạp chiếu phim (ví dụ: "CGV Royal City").
     *
     * <ul>
     *   <li>{@code @NotBlank}: Kiểm tra chuỗi không được null, không được rỗng và không được chỉ chứa toàn dấu cách (khoảng trắng).</li>
     *   <li>{@code @Size(max = 255)}: Giới hạn độ dài tên rạp tối đa 255 ký tự, vượt quá sẽ báo lỗi.</li>
     * </ul>
     */
    @NotBlank(message = "Tên rạp không được để trống")
    @Size(max = 255, message = "Tên rạp không được vượt quá 255 ký tự")
    private String name;
}