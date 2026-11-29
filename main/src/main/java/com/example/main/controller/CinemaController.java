package com.example.main.controller;

import com.example.main.dto.ApiResponse;
import com.example.main.dto.CinemaRequest;
import com.example.main.dto.CinemaResponse;
import com.example.main.service.CinemaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Bộ điều khiển (Controller) quản lý các API liên quan đến thông tin các cụm rạp chiếu phim cụ thể
 * (ví dụ: CGV Vincom Bà Triệu, Lotte Cinema Landmark...) trong hệ thống quản lý rạp chiếu phim.
 *
 * <p>Kiến trúc hệ thống: Entity (Dữ liệu) → Repository (Truy xuất DB) → Service (Xử lý nghiệp vụ) → Controller (Tiếp nhận HTTP request).
 * Lớp này thuộc tầng <b>Controller</b>, chuyên tiếp nhận HTTP request từ client và trả về kết quả JSON.</p>
 *
 * <p>Giải thích các annotation trên class:</p>
 * <ul>
 *   <li>{@code @RestController}: Đánh dấu lớp này là bộ điều khiển xử lý HTTP request và trả về dữ liệu dạng JSON.</li>
 *   <li>{@code @RequestMapping("/cinemas")}: Đặt tiền tố đường dẫn là {@code /cinemas} cho tất cả các API bên trong lớp này.</li>
 *   <li>{@code @RequiredArgsConstructor}: Annotation của Lombok, tự động tạo constructor cho các trường {@code final} để Spring tiêm (inject) Service vào.</li>
 * </ul>
 */
@RestController
@RequestMapping("/cinemas")
@RequiredArgsConstructor
public class CinemaController {

    /**
     * Service xử lý nghiệp vụ liên quan đến rạp chiếu phim (lấy danh sách, lọc theo hệ thống rạp, xem chi tiết, thêm, sửa, xóa).
     */
    private final CinemaService cinemaService;

    /**
     * API lấy danh sách các rạp chiếu phim, hỗ trợ lọc tùy chọn theo mã hệ thống rạp (Endpoint: GET /cinemas).
     *
     * <p>Giải thích annotation:</p>
     * <ul>
     *   <li>{@code @GetMapping}: Ánh xạ yêu cầu HTTP GET tới đường dẫn {@code /cinemas}.</li>
     *   <li>{@code @RequestParam(required = false)}: Lấy tham số truy vấn từ URL (ví dụ: {@code /cinemas?systemId=1}).
     *       Thuộc tính {@code required = false} nghĩa là tham số này không bắt buộc; nếu không truyền, sẽ lấy tất cả rạp.</li>
     * </ul>
     *
     * @param systemId Mã định danh của hệ thống rạp (ví dụ: CGV, Lotte...) để lọc danh sách rạp; có thể null nếu muốn lấy toàn bộ.
     * @return {@link ResponseEntity} chứa mã HTTP 200 (OK) và danh sách các rạp chiếu ({@link CinemaResponse}).
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<CinemaResponse>>> getAllCinemas(
            @RequestParam(required = false) Long systemId) {
        // Bước 1: Gọi service lấy danh sách rạp (có lọc theo systemId nếu được truyền vào)
        List<CinemaResponse> list = cinemaService.getAllCinemas(systemId);
        // Bước 2: Đóng gói danh sách vào ApiResponse kèm thông báo và trả về với mã HTTP 200 (OK)
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách rạp chiếu thành công", list));
    }

    /**
     * API lấy thông tin chi tiết của một rạp chiếu phim theo mã ID (Endpoint: GET /cinemas/{id}).
     *
     * <p>Giải thích annotation:</p>
     * <ul>
     *   <li>{@code @GetMapping("/{id}")}: Ánh xạ yêu cầu HTTP GET tới đường dẫn {@code /cinemas/{id}}.</li>
     *   <li>{@code @PathVariable}: Lấy giá trị {@code id} từ đường dẫn URL truyền vào tham số của hàm.</li>
     * </ul>
     *
     * @param id Mã định danh (ID) của rạp chiếu cần lấy thông tin.
     * @return {@link ResponseEntity} chứa mã HTTP 200 (OK) và thông tin chi tiết rạp chiếu ({@link CinemaResponse}).
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CinemaResponse>> getCinemaById(@PathVariable Long id) {
        // Bước 1: Gọi service để tìm thông tin rạp theo ID
        CinemaResponse response = cinemaService.getCinemaById(id);
        // Bước 2: Trả về phản hồi JSON thành công kèm dữ liệu rạp
        return ResponseEntity.ok(ApiResponse.success("Lấy thông tin rạp chiếu thành công", response));
    }

    /**
     * API thêm mới một rạp chiếu phim vào hệ thống (Endpoint: POST /cinemas).
     * Chỉ người dùng có quyền ADMIN hoặc STAFF mới được phép gọi.
     *
     * <p>Giải thích annotation:</p>
     * <ul>
     *   <li>{@code @PostMapping}: Ánh xạ yêu cầu HTTP POST tới đường dẫn {@code /cinemas}.</li>
     *   <li>{@code @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")}: Kiểm tra người dùng phải có vai trò ADMIN hoặc STAFF trước khi cho phép thêm rạp.</li>
     *   <li>{@code @Valid}: Kiểm tra dữ liệu đầu vào phải thỏa mãn các quy tắc hợp lệ (không bỏ trống tên rạp, địa chỉ, v.v.).</li>
     *   <li>{@code @RequestBody}: Đọc dữ liệu JSON trong phần thân request và chuyển thành đối tượng {@link CinemaRequest}.</li>
     * </ul>
     *
     * @param request Đối tượng chứa thông tin rạp chiếu mới cần tạo.
     * @return {@link ResponseEntity} chứa mã HTTP 201 (Created) và thông tin rạp chiếu vừa được tạo ({@link CinemaResponse}).
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<ApiResponse<CinemaResponse>> createCinema(
            @Valid @RequestBody CinemaRequest request) {
        // Bước 1: Gọi service lưu thông tin rạp mới vào database
        CinemaResponse created = cinemaService.createCinema(request);
        // Bước 2: Trả về mã HTTP 201 (Created) kèm thông báo và dữ liệu rạp vừa tạo
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Thêm rạp chiếu thành công", created));
    }

    /**
     * API cập nhật thông tin một rạp chiếu phim theo ID (Endpoint: PUT /cinemas/{id}).
     * Chỉ ADMIN hoặc STAFF mới có quyền thực hiện.
     *
     * <p>Giải thích annotation:</p>
     * <ul>
     *   <li>{@code @PutMapping("/{id}")}: Ánh xạ yêu cầu HTTP PUT tới đường dẫn {@code /cinemas/{id}}.</li>
     *   <li>{@code @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")}: Chỉ cho phép ADMIN hoặc STAFF cập nhật thông tin rạp.</li>
     *   <li>{@code @PathVariable}: Lấy mã {@code id} của rạp cần sửa từ URL.</li>
     *   <li>{@code @Valid}: Kiểm tra tính hợp lệ của dữ liệu cập nhật trước khi xử lý.</li>
     *   <li>{@code @RequestBody}: Chuyển dữ liệu JSON trong phần thân request thành đối tượng {@link CinemaRequest}.</li>
     * </ul>
     *
     * @param id Mã định danh (ID) của rạp chiếu cần cập nhật.
     * @param request Đối tượng chứa thông tin mới để cập nhật cho rạp.
     * @return {@link ResponseEntity} chứa mã HTTP 200 (OK) và thông tin rạp sau khi cập nhật ({@link CinemaResponse}).
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<ApiResponse<CinemaResponse>> updateCinema(
            @PathVariable Long id,
            @Valid @RequestBody CinemaRequest request) {
        // Bước 1: Gọi service cập nhật thông tin rạp trong database
        CinemaResponse updated = cinemaService.updateCinema(id, request);
        // Bước 2: Trả về mã HTTP 200 (OK) cùng thông tin rạp đã cập nhật
        return ResponseEntity.ok(ApiResponse.success("Cập nhật rạp chiếu thành công", updated));
    }

    /**
     * API xóa một rạp chiếu phim theo mã ID (Endpoint: DELETE /cinemas/{id}).
     * Chỉ ADMIN hoặc STAFF mới có quyền thực hiện.
     *
     * <p>Giải thích annotation:</p>
     * <ul>
     *   <li>{@code @DeleteMapping("/{id}")}: Ánh xạ yêu cầu HTTP DELETE tới đường dẫn {@code /cinemas/{id}}.</li>
     *   <li>{@code @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")}: Chỉ cho phép tài khoản ADMIN hoặc STAFF xóa rạp.</li>
     *   <li>{@code @PathVariable}: Lấy giá trị {@code id} từ URL.</li>
     * </ul>
     *
     * @param id Mã định danh (ID) của rạp chiếu cần xóa.
     * @return {@link ResponseEntity} chứa mã HTTP 200 (OK) và thông báo xóa rạp thành công.
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<ApiResponse<Void>> deleteCinema(@PathVariable Long id) {
        // Bước 1: Gọi service xóa rạp khỏi database theo ID
        cinemaService.deleteCinema(id);
        // Bước 2: Trả về phản hồi JSON thông báo xóa thành công
        return ResponseEntity.ok(ApiResponse.success("Xóa rạp chiếu thành công"));
    }
}
