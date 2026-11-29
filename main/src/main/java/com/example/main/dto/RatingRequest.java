package com.example.main.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Lớp DTO (Data Transfer Object - đối tượng truyền dữ liệu) dùng để hứng dữ liệu
 * từ người dùng (trình duyệt/ứng dụng) gửi lên khi muốn đánh giá điểm cho một bộ phim.
 *
 * <p>Vị trí trong kiến trúc: Đây là lớp DTO đóng vai trò gói dữ liệu đầu vào ở tầng
 * giao tiếp giữa Client và tầng Controller/Service (trong luồng Entity → Repository → Service → Controller).
 *
 * <p>Giải thích các annotation trên class:
 * <ul>
 *   <li>{@code @Data}: Annotation của thư viện Lombok, tự động tạo sẵn các hàm lấy/gán giá trị (getter/setter),
 *       hàm so sánh (equals/hashCode) và hàm in thông tin (toString) mà không cần viết tay.</li>
 *   <li>{@code @Builder}: Hỗ trợ khởi tạo đối tượng theo kiểu chuỗi nối tiếp dễ đọc (Builder Pattern).</li>
 *   <li>{@code @NoArgsConstructor}: Tự động tạo hàm khởi tạo không có tham số (cần thiết để chuyển dữ liệu JSON thành đối tượng Java).</li>
 *   <li>{@code @AllArgsConstructor}: Tự động tạo hàm khởi tạo nhận vào đầy đủ tất cả các trường của lớp.</li>
 *   <li>{@code @JsonIgnoreProperties(ignoreUnknown = true)}: Nếu phía người dùng gửi kèm các trường dữ liệu lạ không có trong lớp này,
 *       hệ thống sẽ bỏ qua chúng thay vì báo lỗi.</li>
 * </ul>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class RatingRequest {

    /**
     * Mã định danh (ID) của bộ phim mà người dùng muốn đánh giá.
     * - {@code @NotNull}: Bắt buộc phải có giá trị (không được bỏ trống), nếu thiếu sẽ trả về thông báo lỗi.
     * - {@code @JsonProperty("movieId")}: Quy định tên trường tương ứng trong dữ liệu JSON là "movieId".
     * - {@code @JsonAlias({"movie_id", "movieId", "movieID"})}: Cho phép hệ thống linh hoạt nhận diện
     *   dù phía người dùng đặt tên trường là "movie_id", "movieId" hay "movieID".
     */
    @NotNull(message = "ID phim (movieId) không được để trống")
    @JsonProperty("movieId")
    @JsonAlias({"movie_id", "movieId", "movieID"})
    private Long movieId;

    /**
     * Số điểm đánh giá của người dùng dành cho bộ phim (thang điểm từ 0.0 đến 10.0).
     * - {@code @NotNull}: Bắt buộc phải nhập điểm đánh giá, không được để trống.
     * - {@code @DecimalMin}: Kiểm tra giá trị tối thiểu không được nhỏ hơn 0.0.
     * - {@code @DecimalMax}: Kiểm tra giá trị tối đa không được lớn hơn 10.0.
     */
    @NotNull(message = "Điểm đánh giá không được để trống")
    @DecimalMin(value = "0.0", message = "Điểm đánh giá tối thiểu là 0.0")
    @DecimalMax(value = "10.0", message = "Điểm đánh giá tối đa là 10.0")
    private Double rating;
}
