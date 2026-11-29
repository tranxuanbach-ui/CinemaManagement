package com.example.main.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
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
 * khi phía Client gửi yêu cầu tạo hoặc cập nhật đường dẫn liên kết (link chi tiết/đặt vé) của một bộ phim tại một hệ thống rạp cụ thể.
 *
 * <p>Kiến trúc tầng: Thuộc tầng DTO (Request DTO), tiếp nhận và kiểm tra hợp lệ dữ liệu ở tầng Controller
 * trước khi gửi xuống tầng Service thao tác với bảng liên kết MovieSystemLink (tầng Entity).</p>
 *
 * <p>Giải thích các annotation trên class:
 * <ul>
 *   <li>{@code @Data}: Annotation của thư viện Lombok, tự động tạo các hàm getter, setter, toString, equals và hashCode.</li>
 *   <li>{@code @Builder}: Annotation của Lombok, hỗ trợ khởi tạo đối tượng theo mẫu Builder.</li>
 *   <li>{@code @NoArgsConstructor}: Annotation của Lombok, tự động tạo hàm khởi tạo không tham số.</li>
 *   <li>{@code @AllArgsConstructor}: Annotation của Lombok, tự động tạo hàm khởi tạo gồm đầy đủ các trường.</li>
 *   <li>{@code @JsonIgnoreProperties(ignoreUnknown = true)}: Tự động bỏ qua các trường lạ trong JSON gửi lên nếu không tồn tại trong lớp này.</li>
 * </ul></p>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class MovieSystemLinkRequest {

    /**
     * Mã định danh (ID) của bộ phim cần gắn đường dẫn.
     * Đây là giá trị khóa ngoại liên kết đến bảng Movie (thành phần trong quan hệ N-N giữa Movie và CinemaSystem thông qua bảng trung gian MovieSystemLink).
     *
     * <ul>
     *   <li>{@code @NotNull}: Bắt buộc phải có giá trị, không được phép để null.</li>
     *   <li>{@code @JsonProperty("movieId")}: Tên chuẩn của trường khi chuyển đổi JSON là "movieId".</li>
     *   <li>{@code @JsonAlias({"movie_id", "movieId", "movieID"})}: Cho phép linh hoạt nhận thêm các tên viết khác như "movie_id" hoặc "movieID" trong JSON gửi lên.</li>
     * </ul>
     */
    @NotNull(message = "ID phim (movieId) không được để trống")
    @JsonProperty("movieId")
    @JsonAlias({"movie_id", "movieId", "movieID"})
    private Long movieId;

    /**
     * Mã định danh (ID) của hệ thống rạp (ví dụ: CGV, Lotte) nơi bộ phim có đường dẫn chi tiết.
     * Đây là giá trị khóa ngoại liên kết đến bảng CinemaSystem.
     *
     * <ul>
     *   <li>{@code @NotNull}: Bắt buộc phải có giá trị, không được phép để null.</li>
     *   <li>{@code @JsonProperty("systemId")}: Tên chuẩn của trường trong JSON là "systemId".</li>
     *   <li>{@code @JsonAlias({"system_id", "systemId", "systemID"})}: Cho phép nhận thêm các tên thay thế như "system_id" hoặc "systemID" từ JSON đầu vào.</li>
     * </ul>
     */
    @NotNull(message = "ID hệ thống rạp (systemId) không được để trống")
    @JsonProperty("systemId")
    @JsonAlias({"system_id", "systemId", "systemID"})
    private Long systemId;

    /**
     * Đường dẫn URL trỏ tới trang chi tiết hoặc trang đặt vé của bộ phim trên website của hệ thống rạp tương ứng.
     *
     * <ul>
     *   <li>{@code @NotBlank}: Không được null, không được rỗng và không được chỉ chứa dấu cách.</li>
     *   <li>{@code @Size(max = 1000)}: Giới hạn độ dài đường dẫn tối đa 1000 ký tự.</li>
     *   <li>{@code @JsonProperty("detailLink")}: Tên chuẩn của trường trong JSON là "detailLink".</li>
     *   <li>{@code @JsonAlias({"detail_link", "detailLink"})}: Cho phép nhận thêm tên viết kiểu gạch dưới "detail_link" từ JSON đầu vào.</li>
     * </ul>
     */
    @NotBlank(message = "Đường dẫn chi tiết (detailLink) không được để trống")
    @Size(max = 1000, message = "Đường dẫn không được vượt quá 1000 ký tự")
    @JsonProperty("detailLink")
    @JsonAlias({"detail_link", "detailLink"})
    private String detailLink;
}