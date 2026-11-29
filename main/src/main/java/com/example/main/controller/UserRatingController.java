package com.example.main.controller;

import com.example.main.dto.ApiResponse;
import com.example.main.dto.RatingRequest;
import com.example.main.dto.RatingResponse;
import com.example.main.service.UserRatingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Bộ điều khiển (Controller) quản lý các API đánh giá (chấm điểm) phim của người dùng
 * (tạo/cập nhật đánh giá, xóa đánh giá, xem các đánh giá của bản thân hoặc của một bộ phim)
 * trong hệ thống quản lý rạp chiếu phim.
 *
 * <p>Kiến trúc hệ thống: Entity (Dữ liệu) → Repository (Truy xuất DB) → Service (Xử lý nghiệp vụ) → Controller (Tiếp nhận HTTP request).
 * Lớp này thuộc tầng <b>Controller</b>, tiếp nhận yêu cầu từ client, gọi tầng Service xử lý và trả về JSON.</p>
 *
 * <p>Giải thích các annotation trên class:</p>
 * <ul>
 *   <li>{@code @RestController}: Đánh dấu lớp này là bộ điều khiển xử lý HTTP request và trả về dữ liệu dạng JSON.</li>
 *   <li>{@code @RequestMapping("/user/ratings")}: Định nghĩa đường dẫn gốc cho toàn bộ API trong lớp này là {@code /user/ratings}.</li>
 *   <li>{@code @RequiredArgsConstructor}: Annotation của Lombok, tự động tạo constructor cho các trường {@code final} để Spring tiêm (inject) Service vào.</li>
 * </ul>
 */
@RestController
@RequestMapping("/user/ratings")
@RequiredArgsConstructor
public class UserRatingController {

    /**
     * Service xử lý nghiệp vụ đánh giá phim của người dùng (chấm điểm, sửa điểm, xóa điểm, thống kê đánh giá).
     */
    private final UserRatingService userRatingService;

    /**
     * API tạo mới hoặc cập nhật đánh giá cho một bộ phim (Endpoint: POST /user/ratings).
     * Nếu người dùng đã đánh giá phim đó trước đây thì cập nhật lại điểm mới, ngược lại sẽ tạo mới.
     *
     * <p>Giải thích annotation:</p>
     * <ul>
     *   <li>{@code @PostMapping}: Ánh xạ yêu cầu HTTP POST tới đường dẫn {@code /user/ratings}.</li>
     *   <li>{@code @Valid}: Kiểm tra dữ liệu đầu vào phải hợp lệ (ví dụ: điểm số nằm trong khoảng cho phép, không thiếu mã phim).</li>
     *   <li>{@code @RequestBody}: Đọc dữ liệu JSON từ phần thân request và chuyển thành đối tượng {@link RatingRequest}.</li>
     * </ul>
     *
     * @param request Đối tượng chứa mã phim và số điểm đánh giá do người dùng gửi lên.
     * @return {@link ResponseEntity} chứa mã HTTP 201 (Created) và thông tin đánh giá vừa lưu ({@link RatingResponse}).
     */
    @PostMapping
    public ResponseEntity<ApiResponse<RatingResponse>> rateMovie(@Valid @RequestBody RatingRequest request) {
        // Bước 1: Gọi service lưu mới hoặc cập nhật điểm đánh giá của người dùng hiện tại cho bộ phim
        RatingResponse response = userRatingService.createOrUpdateRating(request);
        // Bước 2: Trả về mã HTTP 201 (Created) cùng thông tin đánh giá
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Đánh giá phim thành công", response));
    }

    /**
     * API cập nhật số điểm đánh giá dựa theo mã ID của lượt đánh giá (Endpoint: PUT /user/ratings/{id}).
     *
     * <p>Giải thích annotation:</p>
     * <ul>
     *   <li>{@code @PutMapping("/{id}")}: Ánh xạ yêu cầu HTTP PUT tới đường dẫn {@code /user/ratings/{id}}.</li>
     *   <li>{@code @PathVariable}: Lấy giá trị {@code id} của lượt đánh giá từ URL.</li>
     *   <li>{@code @RequestParam}: Lấy số điểm mới {@code rating} từ tham số truy vấn trên URL (ví dụ: {@code /user/ratings/10?rating=4.5}).</li>
     * </ul>
     *
     * @param id Mã định danh (ID) của lượt đánh giá cần sửa.
     * @param rating Số điểm đánh giá mới.
     * @return {@link ResponseEntity} chứa mã HTTP 200 (OK) và thông tin đánh giá sau khi cập nhật ({@link RatingResponse}).
     */
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<RatingResponse>> updateRating(
            @PathVariable Long id,
            @RequestParam Double rating) {
        // Bước 1: Gọi service cập nhật số điểm mới cho lượt đánh giá có mã id tương ứng
        RatingResponse response = userRatingService.updateRating(id, rating);
        // Bước 2: Trả về phản hồi JSON với mã HTTP 200 (OK)
        return ResponseEntity.ok(ApiResponse.success("Cập nhật đánh giá thành công", response));
    }

    /**
     * API xóa một lượt đánh giá theo mã ID của đánh giá (Endpoint: DELETE /user/ratings/{id}).
     *
     * <p>Giải thích annotation:</p>
     * <ul>
     *   <li>{@code @DeleteMapping("/{id}")}: Ánh xạ yêu cầu HTTP DELETE tới đường dẫn {@code /user/ratings/{id}}.</li>
     *   <li>{@code @PathVariable}: Lấy giá trị {@code id} của lượt đánh giá cần xóa từ URL.</li>
     * </ul>
     *
     * @param id Mã định danh (ID) của lượt đánh giá cần xóa.
     * @return {@link ResponseEntity} chứa mã HTTP 200 (OK) và thông báo xóa thành công.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteRating(@PathVariable Long id) {
        // Bước 1: Gọi service kiểm tra quyền sở hữu và xóa đánh giá theo ID
        userRatingService.deleteRating(id);
        // Bước 2: Trả về phản hồi JSON thông báo đã xóa đánh giá
        return ResponseEntity.ok(ApiResponse.success("Xóa đánh giá thành công"));
    }

    /**
     * API xóa đánh giá của người dùng hiện tại đối với một bộ phim cụ thể theo mã phim
     * (Endpoint: DELETE /user/ratings/movie/{movieId}).
     *
     * <p>Giải thích annotation:</p>
     * <ul>
     *   <li>{@code @DeleteMapping("/movie/{movieId}")}: Ánh xạ yêu cầu HTTP DELETE tới đường dẫn {@code /user/ratings/movie/{movieId}}.</li>
     *   <li>{@code @PathVariable}: Lấy mã phim {@code movieId} từ URL.</li>
     * </ul>
     *
     * @param movieId Mã định danh (ID) của bộ phim mà người dùng muốn xóa đánh giá.
     * @return {@link ResponseEntity} chứa mã HTTP 200 (OK) và thông báo xóa đánh giá phim thành công.
     */
    @DeleteMapping("/movie/{movieId}")
    public ResponseEntity<ApiResponse<Void>> deleteRatingByMovie(@PathVariable Long movieId) {
        // Bước 1: Gọi service xóa đánh giá của người dùng hiện tại gắn với bộ phim movieId
        userRatingService.deleteRatingByMovieId(movieId);
        // Bước 2: Trả về phản hồi JSON thông báo xóa thành công
        return ResponseEntity.ok(ApiResponse.success("Xóa đánh giá phim thành công"));
    }

    /**
     * API lấy danh sách tất cả các đánh giá mà người dùng đang đăng nhập đã thực hiện
     * (Endpoint: GET /user/ratings/my).
     *
     * <p>Giải thích annotation:</p>
     * <ul>
     *   <li>{@code @GetMapping("/my")}: Ánh xạ yêu cầu HTTP GET tới đường dẫn {@code /user/ratings/my}.</li>
     * </ul>
     *
     * @return {@link ResponseEntity} chứa mã HTTP 200 (OK) và danh sách đánh giá của người dùng hiện tại ({@link RatingResponse}).
     */
    @GetMapping("/my")
    public ResponseEntity<ApiResponse<List<RatingResponse>>> getMyRatings() {
        // Bước 1: Gọi service lấy toàn bộ đánh giá của người dùng đang đăng nhập
        List<RatingResponse> responses = userRatingService.getMyRatings();
        // Bước 2: Trả về danh sách đánh giá với mã HTTP 200 (OK)
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách đánh giá của bạn thành công", responses));
    }

    /**
     * API lấy đánh giá của chính người dùng đang đăng nhập đối với một bộ phim cụ thể
     * (Endpoint: GET /user/ratings/movie/{movieId}).
     *
     * <p>Giải thích annotation:</p>
     * <ul>
     *   <li>{@code @GetMapping("/movie/{movieId}")}: Ánh xạ yêu cầu HTTP GET tới đường dẫn {@code /user/ratings/movie/{movieId}}.</li>
     *   <li>{@code @PathVariable}: Lấy mã phim {@code movieId} từ URL.</li>
     * </ul>
     *
     * @param movieId Mã định danh (ID) của bộ phim cần kiểm tra đánh giá.
     * @return {@link ResponseEntity} chứa mã HTTP 200 (OK) và thông tin đánh giá của người dùng cho phim đó ({@link RatingResponse}).
     */
    @GetMapping("/movie/{movieId}")
    public ResponseEntity<ApiResponse<RatingResponse>> getMyRatingForMovie(@PathVariable Long movieId) {
        // Bước 1: Gọi service lấy đánh giá của người dùng hiện tại cho phim movieId
        RatingResponse response = userRatingService.getMyRatingForMovie(movieId);
        // Bước 2: Trả về kết quả JSON với mã HTTP 200 (OK)
        return ResponseEntity.ok(ApiResponse.success("Lấy thông tin đánh giá phim thành công", response));
    }

    /**
     * API lấy thông tin chi tiết của một lượt đánh giá theo mã ID (Endpoint: GET /user/ratings/{id}).
     *
     * <p>Giải thích annotation:</p>
     * <ul>
     *   <li>{@code @GetMapping("/{id}")}: Ánh xạ yêu cầu HTTP GET tới đường dẫn {@code /user/ratings/{id}}.</li>
     *   <li>{@code @PathVariable}: Lấy giá trị {@code id} của lượt đánh giá từ URL.</li>
     * </ul>
     *
     * @param id Mã định danh (ID) của lượt đánh giá cần xem.
     * @return {@link ResponseEntity} chứa mã HTTP 200 (OK) và thông tin chi tiết lượt đánh giá ({@link RatingResponse}).
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<RatingResponse>> getRatingById(@PathVariable Long id) {
        // Bước 1: Gọi service tìm thông tin đánh giá theo ID
        RatingResponse response = userRatingService.getRatingById(id);
        // Bước 2: Trả về phản hồi JSON thành công với mã HTTP 200 (OK)
        return ResponseEntity.ok(ApiResponse.success("Lấy chi tiết đánh giá thành công", response));
    }

    /**
     * API lấy toàn bộ danh sách đánh giá của tất cả người dùng dành cho một bộ phim
     * (Endpoint: GET /user/ratings/all/movie/{movieId}).
     *
     * <p>Giải thích annotation:</p>
     * <ul>
     *   <li>{@code @GetMapping("/all/movie/{movieId}")}: Ánh xạ yêu cầu HTTP GET tới đường dẫn {@code /user/ratings/all/movie/{movieId}}.</li>
     *   <li>{@code @PathVariable}: Lấy mã phim {@code movieId} từ URL.</li>
     * </ul>
     *
     * @param movieId Mã định danh (ID) của bộ phim cần xem tất cả đánh giá.
     * @return {@link ResponseEntity} chứa mã HTTP 200 (OK) và danh sách đánh giá của bộ phim đó ({@link RatingResponse}).
     */
    @GetMapping("/all/movie/{movieId}")
    public ResponseEntity<ApiResponse<List<RatingResponse>>> getAllRatingsByMovie(@PathVariable Long movieId) {
        // Bước 1: Gọi service lấy toàn bộ đánh giá liên quan đến phim movieId
        List<RatingResponse> responses = userRatingService.getRatingsByMovieId(movieId);
        // Bước 2: Trả về danh sách đánh giá cho client với mã HTTP 200 (OK)
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách đánh giá của phim thành công", responses));
    }
}
