package com.example.main.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Lớp DTO (Data Transfer Object - đối tượng truyền dữ liệu) dùng để nhận dữ liệu đầu vào
 * khi người dùng thao tác thêm hoặc xóa một bộ phim trong danh sách yêu thích (Wish List).
 *
 * <p>Vị trí trong kiến trúc: Đây là lớp DTO tiếp nhận dữ liệu JSON từ người dùng gửi lên
 * tại tầng Controller/Service (trong luồng Entity → Repository → Service → Controller).
 *
 * <p>Giải thích các annotation trên class:
 * <ul>
 *   <li>{@code @Data}: Thư viện Lombok tự động tạo các hàm lấy/gán giá trị (getter/setter), equals, hashCode và toString.</li>
 *   <li>{@code @Builder}: Cho phép tạo đối tượng theo từng bước nối tiếp (Builder Pattern).</li>
 *   <li>{@code @NoArgsConstructor}: Tự động tạo hàm khởi tạo không tham số để đọc dữ liệu JSON.</li>
 *   <li>{@code @AllArgsConstructor}: Tự động tạo hàm khởi tạo đầy đủ tất cả các trường.</li>
 *   <li>{@code @JsonIgnoreProperties(ignoreUnknown = true)}: Tự động bỏ qua các trường dữ liệu dư thừa không khai báo
 *       nếu phía người dùng gửi kèm lên, giúp tránh phát sinh lỗi không đáng có.</li>
 * </ul>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class WishListRequest {

    /**
     * Mã định danh (ID) của bộ phim mà người dùng muốn thêm vào hoặc xóa khỏi danh sách yêu thích.
     * - {@code @NotNull}: Bắt buộc phải truyền ID phim, không được để trống.
     * - {@code @JsonProperty("movieId")}: Tên trường chuẩn khi chuyển đổi JSON là "movieId".
     * - {@code @JsonAlias({"movie_id", "movieId", "movieID"})}: Hỗ trợ đọc dữ liệu linh hoạt
     *   dù người dùng gửi tên trường là "movie_id", "movieId" hay "movieID".
     */
    @NotNull(message = "ID phim (movieId) không được để trống")
    @JsonProperty("movieId")
    @JsonAlias({"movie_id", "movieId", "movieID"})
    private Long movieId;
}
