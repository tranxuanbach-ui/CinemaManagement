package com.example.main.controller;

import com.example.main.dto.ApiResponse;
import com.example.main.dto.MovieSystemLinkRequest;
import com.example.main.dto.MovieSystemLinkResponse;
import com.example.main.service.MovieSystemLinkService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Bộ điều khiển (Controller) quản lý các API liên kết giữa Phim và Hệ thống rạp chiếu
 * (ví dụ: đường dẫn đặt vé của bộ phim đó trên trang web của CGV, Lotte...) trong hệ thống quản lý rạp chiếu phim.
 *
 * <p>Kiến trúc hệ thống: Entity (Dữ liệu) → Repository (Truy xuất DB) → Service (Xử lý nghiệp vụ) → Controller (Tiếp nhận HTTP request).
 * Lớp này thuộc tầng <b>Controller</b>, tiếp nhận yêu cầu từ client, chuyển cho Service xử lý và trả về JSON.</p>
 *
 * <p>Giải thích các annotation trên class:</p>
 * <ul>
 *   <li>{@code @RestController}: Đánh dấu lớp này là bộ điều khiển xử lý HTTP request và trả về dữ liệu dạng JSON.</li>
 *   <li>{@code @RequestMapping("/movie-system-links")}: Quy định đường dẫn gốc cho toàn bộ API trong lớp này là {@code /movie-system-links}.</li>
 *   <li>{@code @RequiredArgsConstructor}: Annotation của Lombok, tự động tạo constructor chứa các trường {@code final} để Spring tiêm (inject) Service vào.</li>
 * </ul>
 */
@RestController
@RequestMapping("/movie-system-links")
@RequiredArgsConstructor
public class MovieSystemLinkController {

    /**
     * Service xử lý nghiệp vụ liên quan đến liên kết giữa phim và hệ thống rạp (xem, tìm theo phim/hệ thống rạp, tạo, sửa, xóa).
     */
    private final MovieSystemLinkService linkService;

    /**
     * API lấy danh sách các liên kết phim - hệ thống rạp, hỗ trợ lọc theo mã phim hoặc mã hệ thống rạp
     * (Endpoint: GET /movie-system-links).
     *
     * <p>Giải thích annotation:</p>
     * <ul>
     *   <li>{@code @GetMapping}: Ánh xạ yêu cầu HTTP GET tới đường dẫn {@code /movie-system-links}.</li>
     *   <li>{@code @RequestParam(required = false)}: Lấy tham số truy vấn từ URL
     *       (ví dụ: {@code /movie-system-links?movieId=1&systemId=2}); không bắt buộc phải truyền.</li>
     * </ul>
     *
     * @param movieId Mã ID của phim cần lọc (tùy chọn, có thể null).
     * @param systemId Mã ID của hệ thống rạp cần lọc (tùy chọn, có thể null).
     * @return {@link ResponseEntity} chứa mã HTTP 200 (OK) và danh sách liên kết ({@link MovieSystemLinkResponse}).
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<MovieSystemLinkResponse>>> getAllLinks(
            @RequestParam(required = false) Long movieId,
            @RequestParam(required = false) Long systemId) {
        // Bước 1: Gọi service lấy danh sách liên kết theo movieId và systemId (nếu được truyền)
        List<MovieSystemLinkResponse> list = linkService.getAllLinks(movieId, systemId);
        // Bước 2: Đóng gói danh sách vào ApiResponse và trả về mã HTTP 200 (OK)
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách liên kết phim thành công", list));
    }

    /**
     * API lấy thông tin chi tiết một liên kết phim - hệ thống rạp theo mã ID (Endpoint: GET /movie-system-links/{id}).
     *
     * <p>Giải thích annotation:</p>
     * <ul>
     *   <li>{@code @GetMapping("/{id}")}: Ánh xạ yêu cầu HTTP GET tới đường dẫn {@code /movie-system-links/{id}}.</li>
     *   <li>{@code @PathVariable}: Lấy giá trị {@code id} từ đường dẫn URL truyền vào tham số hàm.</li>
     * </ul>
     *
     * @param id Mã định danh (ID) của liên kết cần xem chi tiết.
     * @return {@link ResponseEntity} chứa mã HTTP 200 (OK) và thông tin chi tiết liên kết ({@link MovieSystemLinkResponse}).
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<MovieSystemLinkResponse>> getLinkById(@PathVariable Long id) {
        // Bước 1: Gọi service tìm thông tin liên kết theo ID
        MovieSystemLinkResponse response = linkService.getLinkById(id);
        // Bước 2: Trả về kết quả JSON với mã HTTP 200 (OK)
        return ResponseEntity.ok(ApiResponse.success("Lấy thông tin liên kết phim thành công", response));
    }

    /**
     * API tạo mới một liên kết giữa phim và hệ thống rạp (Endpoint: POST /movie-system-links).
     * Chỉ tài khoản ADMIN hoặc STAFF mới có quyền thực hiện.
     *
     * <p>Giải thích annotation:</p>
     * <ul>
     *   <li>{@code @PostMapping}: Ánh xạ yêu cầu HTTP POST tới đường dẫn {@code /movie-system-links}.</li>
     *   <li>{@code @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")}: Kiểm tra quyền truy cập; chỉ ADMIN hoặc STAFF mới được tạo liên kết.</li>
     *   <li>{@code @Valid}: Kiểm tra tính hợp lệ của dữ liệu gửi lên trước khi xử lý.</li>
     *   <li>{@code @RequestBody}: Chuyển dữ liệu JSON trong phần thân request thành đối tượng {@link MovieSystemLinkRequest}.</li>
     * </ul>
     *
     * @param request Đối tượng chứa thông tin liên kết mới (mã phim, mã hệ thống rạp, URL đặt vé...).
     * @return {@link ResponseEntity} chứa mã HTTP 201 (Created) và thông tin liên kết vừa tạo ({@link MovieSystemLinkResponse}).
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<ApiResponse<MovieSystemLinkResponse>> createLink(
            @Valid @RequestBody MovieSystemLinkRequest request) {
        // Bước 1: Gọi service lưu liên kết mới vào database
        MovieSystemLinkResponse created = linkService.createLink(request);
        // Bước 2: Trả về mã HTTP 201 (Created) kèm dữ liệu vừa tạo
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Tạo liên kết phim thành công", created));
    }

    /**
     * API cập nhật thông tin liên kết phim - hệ thống rạp theo mã ID (Endpoint: PUT /movie-system-links/{id}).
     * Chỉ tài khoản ADMIN hoặc STAFF mới có quyền thực hiện.
     *
     * <p>Giải thích annotation:</p>
     * <ul>
     *   <li>{@code @PutMapping("/{id}")}: Ánh xạ yêu cầu HTTP PUT tới đường dẫn {@code /movie-system-links/{id}}.</li>
     *   <li>{@code @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")}: Chỉ cho phép tài khoản ADMIN hoặc STAFF cập nhật liên kết.</li>
     *   <li>{@code @PathVariable}: Lấy {@code id} của liên kết từ URL.</li>
     *   <li>{@code @Valid}: Kiểm tra dữ liệu cập nhật có hợp lệ không.</li>
     *   <li>{@code @RequestBody}: Đọc dữ liệu JSON trong phần thân request thành đối tượng {@link MovieSystemLinkRequest}.</li>
     * </ul>
     *
     * @param id Mã định danh (ID) của liên kết cần cập nhật.
     * @param request Đối tượng chứa thông tin mới để cập nhật.
     * @return {@link ResponseEntity} chứa mã HTTP 200 (OK) và thông tin liên kết sau khi cập nhật ({@link MovieSystemLinkResponse}).
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<ApiResponse<MovieSystemLinkResponse>> updateLink(
            @PathVariable Long id,
            @Valid @RequestBody MovieSystemLinkRequest request) {
        // Bước 1: Gọi service cập nhật thông tin liên kết theo ID
        MovieSystemLinkResponse updated = linkService.updateLink(id, request);
        // Bước 2: Trả về mã HTTP 200 (OK) cùng thông tin đã cập nhật
        return ResponseEntity.ok(ApiResponse.success("Cập nhật liên kết phim thành công", updated));
    }

    /**
     * API xóa một liên kết phim - hệ thống rạp theo mã ID (Endpoint: DELETE /movie-system-links/{id}).
     * Chỉ tài khoản ADMIN hoặc STAFF mới có quyền thực hiện.
     *
     * <p>Giải thích annotation:</p>
     * <ul>
     *   <li>{@code @DeleteMapping("/{id}")}: Ánh xạ yêu cầu HTTP DELETE tới đường dẫn {@code /movie-system-links/{id}}.</li>
     *   <li>{@code @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")}: Chỉ cho phép tài khoản ADMIN hoặc STAFF xóa liên kết.</li>
     *   <li>{@code @PathVariable}: Lấy giá trị {@code id} từ URL.</li>
     * </ul>
     *
     * @param id Mã định danh (ID) của liên kết cần xóa.
     * @return {@link ResponseEntity} chứa mã HTTP 200 (OK) và thông báo xóa thành công.
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<ApiResponse<Void>> deleteLink(@PathVariable Long id) {
        // Bước 1: Gọi service xóa liên kết khỏi database theo ID
        linkService.deleteLink(id);
        // Bước 2: Trả về phản hồi JSON thông báo xóa thành công
        return ResponseEntity.ok(ApiResponse.success("Xóa liên kết phim thành công"));
    }
}
