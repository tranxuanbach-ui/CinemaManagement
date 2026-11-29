package com.example.main.controller;

import com.example.main.dto.ApiResponse;
import com.example.main.dto.MovieResponse;
import com.example.main.service.RecommendationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Bộ điều khiển (Controller) cung cấp các API gợi ý phim thông minh cho người dùng
 * (gợi ý cá nhân hóa dựa trên lịch sử/sở thích và gợi ý phim nổi bật cho người dùng mới - Cold Start)
 * trong hệ thống quản lý rạp chiếu phim.
 *
 * <p>Kiến trúc hệ thống: Entity (Dữ liệu) → Repository (Truy xuất DB) → Service (Xử lý nghiệp vụ) → Controller (Tiếp nhận HTTP request).
 * Lớp này thuộc tầng <b>Controller</b>, tiếp nhận yêu cầu từ client, gọi Service tính toán gợi ý và trả về JSON.</p>
 *
 * <p>Giải thích các annotation trên class:</p>
 * <ul>
 *   <li>{@code @RestController}: Đánh dấu lớp này là bộ điều khiển xử lý HTTP request và tự động trả về dữ liệu dạng JSON.</li>
 *   <li>{@code @RequestMapping({"/recommendations", "/movies/recommendations", "/api/recommendations", "/api/movies/recommendations"})}:
 *       Khai báo nhiều đường dẫn gốc khác nhau cùng trỏ vào bộ điều khiển này để hỗ trợ tương thích với nhiều cách gọi URL từ phía frontend/client.</li>
 *   <li>{@code @RequiredArgsConstructor}: Annotation của Lombok, tự động tạo constructor cho các trường {@code final} để Spring tiêm (inject) Service vào.</li>
 * </ul>
 */
@RestController
@RequestMapping({"/recommendations", "/movies/recommendations", "/api/recommendations", "/api/movies/recommendations"})
@RequiredArgsConstructor
public class RecommendationController {

    /**
     * Service xử lý thuật toán và logic gợi ý phim cho người dùng.
     */
    private final RecommendationService recommendationService;

    /**
     * API lấy danh sách phim được gợi ý dành riêng cho người dùng (Endpoint: GET /recommendations).
     *
     * <p>Giải thích annotation:</p>
     * <ul>
     *   <li>{@code @GetMapping}: Ánh xạ yêu cầu HTTP GET tới các đường dẫn gốc đã khai báo trên class.</li>
     *   <li>{@code @RequestParam(required = false, defaultValue = "10")}: Lấy tham số {@code limit} từ URL
     *       (ví dụ: {@code /recommendations?limit=5}); không bắt buộc phải truyền, nếu bỏ trống sẽ mặc định lấy tối đa 10 phim.</li>
     * </ul>
     *
     * @param limit Số lượng phim gợi ý tối đa muốn nhận về (mặc định là 10).
     * @return {@link ResponseEntity} chứa mã HTTP 200 (OK) và danh sách các phim được gợi ý ({@link MovieResponse}).
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<MovieResponse>>> getRecommendations(
            @RequestParam(required = false, defaultValue = "10") Integer limit) {
        // Bước 1: Gọi service tính toán và lấy danh sách phim gợi ý với số lượng tối đa theo limit
        List<MovieResponse> recommendations = recommendationService.getRecommendations(limit);
        // Bước 2: Đóng gói danh sách vào ApiResponse và trả về mã HTTP 200 (OK)
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách gợi ý phim thành công", recommendations));
    }

    /**
     * API lấy danh sách gợi ý phim theo phương pháp "Cold Start" (dành cho người dùng mới chưa có lịch sử đánh giá/xem phim),
     * thường dựa trên các bộ phim có điểm đánh giá cao nhất (Endpoint: GET /recommendations/cold-start).
     *
     * <p>Giải thích annotation:</p>
     * <ul>
     *   <li>{@code @GetMapping("/cold-start")}: Ánh xạ yêu cầu HTTP GET tới đường dẫn con {@code /cold-start}.</li>
     *   <li>{@code @RequestParam(required = false, defaultValue = "10")}: Lấy tham số {@code limit} từ URL để giới hạn số lượng phim trả về; mặc định là 10 nếu không truyền.</li>
     * </ul>
     *
     * @param limit Số lượng phim gợi ý tối đa muốn nhận về (mặc định là 10).
     * @return {@link ResponseEntity} chứa mã HTTP 200 (OK) và danh sách các phim điểm cao nhất ({@link MovieResponse}).
     */
    @GetMapping("/cold-start")
    public ResponseEntity<ApiResponse<List<MovieResponse>>> getColdStartRecommendations(
            @RequestParam(required = false, defaultValue = "10") Integer limit) {
        // Bước 1: Gọi service lấy danh sách các phim nổi bật / điểm cao nhất cho trường hợp Cold Start
        List<MovieResponse> recommendations = recommendationService.getColdStartRecommendations(limit);
        // Bước 2: Trả về phản hồi JSON kèm mã HTTP 200 (OK)
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách phim điểm cao nhất (Cold Start) thành công", recommendations));
    }
}
