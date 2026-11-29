package com.example.main.controller;

import com.example.main.dto.ApiResponse;
import com.example.main.dto.ShowtimeRequest;
import com.example.main.dto.ShowtimeResponse;
import com.example.main.service.ShowtimeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * Bộ điều khiển (Controller) quản lý các API liên quan đến lịch/suất chiếu phim
 * (thời gian chiếu, phòng chiếu, phim nào chiếu tại rạp nào...) trong hệ thống quản lý rạp chiếu phim.
 *
 * <p>Kiến trúc hệ thống: Entity (Dữ liệu) → Repository (Truy xuất DB) → Service (Xử lý nghiệp vụ) → Controller (Tiếp nhận HTTP request).
 * Lớp này thuộc tầng <b>Controller</b>, chuyên tiếp nhận HTTP request từ client và trả về kết quả JSON.</p>
 *
 * <p>Giải thích các annotation trên class:</p>
 * <ul>
 *   <li>{@code @RestController}: Đánh dấu lớp này là bộ điều khiển xử lý HTTP request và trả về dữ liệu dạng JSON.</li>
 *   <li>{@code @RequestMapping("/showtimes")}: Định nghĩa đường dẫn gốc cho tất cả các API trong lớp này là {@code /showtimes}.</li>
 *   <li>{@code @RequiredArgsConstructor}: Annotation của Lombok, tự động tạo constructor cho các trường {@code final} để Spring tiêm (inject) Service vào.</li>
 * </ul>
 */
@RestController
@RequestMapping("/showtimes")
@RequiredArgsConstructor
public class ShowtimeController {

    /**
     * Service xử lý nghiệp vụ liên quan đến suất chiếu (lọc danh sách, xem chi tiết, tạo mới, cập nhật, xóa).
     */
    private final ShowtimeService showtimeService;

    /**
     * API lấy danh sách các suất chiếu, hỗ trợ lọc tùy chọn theo phim, rạp và ngày chiếu (Endpoint: GET /showtimes).
     *
     * <p>Giải thích annotation:</p>
     * <ul>
     *   <li>{@code @GetMapping}: Ánh xạ yêu cầu HTTP GET tới đường dẫn {@code /showtimes}.</li>
     *   <li>{@code @RequestParam(required = false)}: Lấy các tham số lọc từ chuỗi truy vấn trên URL
     *       (ví dụ: {@code /showtimes?movieId=1&cinemaId=2&showDate=2025-05-20}). Các tham số đều không bắt buộc.</li>
     *   <li>{@code @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)}: Quy định định dạng chuỗi ngày gửi lên phải theo chuẩn ISO ({@code yyyy-MM-dd}) để Spring chuyển thành kiểu {@link LocalDate}.</li>
     * </ul>
     *
     * @param movieId Mã ID của phim cần lọc suất chiếu (tùy chọn, có thể null).
     * @param cinemaId Mã ID của rạp cần lọc suất chiếu (tùy chọn, có thể null).
     * @param showDate Ngày chiếu cần lọc theo định dạng {@code yyyy-MM-dd} (tùy chọn, có thể null).
     * @return {@link ResponseEntity} chứa mã HTTP 200 (OK) và danh sách các suất chiếu phù hợp ({@link ShowtimeResponse}).
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<ShowtimeResponse>>> getAllShowtimes(
            @RequestParam(required = false) Long movieId,
            @RequestParam(required = false) Long cinemaId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate showDate) {
        // Bước 1: Gọi service lấy danh sách suất chiếu theo các tiêu chí lọc (nếu có)
        List<ShowtimeResponse> list = showtimeService.getAllShowtimes(movieId, cinemaId, showDate);
        // Bước 2: Đóng gói danh sách vào ApiResponse và trả về với mã HTTP 200 (OK)
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách suất chiếu thành công", list));
    }

    /**
     * API lấy thông tin chi tiết của một suất chiếu theo mã ID (Endpoint: GET /showtimes/{id}).
     *
     * <p>Giải thích annotation:</p>
     * <ul>
     *   <li>{@code @GetMapping("/{id}")}: Ánh xạ yêu cầu HTTP GET tới đường dẫn {@code /showtimes/{id}}.</li>
     *   <li>{@code @PathVariable}: Lấy giá trị {@code id} từ đường dẫn URL truyền vào tham số hàm.</li>
     * </ul>
     *
     * @param id Mã định danh (ID) của suất chiếu cần xem chi tiết.
     * @return {@link ResponseEntity} chứa mã HTTP 200 (OK) và thông tin chi tiết suất chiếu ({@link ShowtimeResponse}).
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ShowtimeResponse>> getShowtimeById(@PathVariable Long id) {
        // Bước 1: Gọi service tìm thông tin suất chiếu theo ID
        ShowtimeResponse response = showtimeService.getShowtimeById(id);
        // Bước 2: Trả về phản hồi JSON thành công với mã HTTP 200 (OK)
        return ResponseEntity.ok(ApiResponse.success("Lấy thông tin suất chiếu thành công", response));
    }

    /**
     * API tạo mới một suất chiếu phim (Endpoint: POST /showtimes).
     * Chỉ tài khoản có vai trò ADMIN hoặc STAFF mới được phép thực hiện.
     *
     * <p>Giải thích annotation:</p>
     * <ul>
     *   <li>{@code @PostMapping}: Ánh xạ yêu cầu HTTP POST tới đường dẫn {@code /showtimes}.</li>
     *   <li>{@code @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")}: Kiểm tra phân quyền; chỉ ADMIN hoặc STAFF được phép thêm suất chiếu mới.</li>
     *   <li>{@code @Valid}: Kiểm tra tính hợp lệ của dữ liệu suất chiếu gửi lên.</li>
     *   <li>{@code @RequestBody}: Chuyển dữ liệu JSON từ phần thân request thành đối tượng {@link ShowtimeRequest}.</li>
     * </ul>
     *
     * @param request Đối tượng chứa thông tin suất chiếu mới (phim, rạp, ngày giờ chiếu, giá vé, v.v.).
     * @return {@link ResponseEntity} chứa mã HTTP 201 (Created) và thông tin suất chiếu vừa tạo ({@link ShowtimeResponse}).
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<ApiResponse<ShowtimeResponse>> createShowtime(
            @Valid @RequestBody ShowtimeRequest request) {
        // Bước 1: Gọi service kiểm tra dữ liệu và lưu suất chiếu mới vào database
        ShowtimeResponse created = showtimeService.createShowtime(request);
        // Bước 2: Trả về mã HTTP 201 (Created) kèm dữ liệu suất chiếu vừa tạo
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Tạo suất chiếu thành công", created));
    }

    /**
     * API cập nhật thông tin một suất chiếu theo mã ID (Endpoint: PUT /showtimes/{id}).
     * Chỉ tài khoản ADMIN hoặc STAFF mới có quyền thực hiện.
     *
     * <p>Giải thích annotation:</p>
     * <ul>
     *   <li>{@code @PutMapping("/{id}")}: Ánh xạ yêu cầu HTTP PUT tới đường dẫn {@code /showtimes/{id}}.</li>
     *   <li>{@code @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")}: Chỉ cho phép ADMIN hoặc STAFF sửa đổi thông tin suất chiếu.</li>
     *   <li>{@code @PathVariable}: Lấy mã {@code id} của suất chiếu cần sửa từ URL.</li>
     *   <li>{@code @Valid}: Kiểm tra tính hợp lệ của dữ liệu cập nhật.</li>
     *   <li>{@code @RequestBody}: Đọc dữ liệu JSON trong phần thân request và chuyển thành {@link ShowtimeRequest}.</li>
     * </ul>
     *
     * @param id Mã định danh (ID) của suất chiếu cần cập nhật.
     * @param request Đối tượng chứa thông tin mới để cập nhật cho suất chiếu.
     * @return {@link ResponseEntity} chứa mã HTTP 200 (OK) và thông tin suất chiếu sau khi cập nhật ({@link ShowtimeResponse}).
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<ApiResponse<ShowtimeResponse>> updateShowtime(
            @PathVariable Long id,
            @Valid @RequestBody ShowtimeRequest request) {
        // Bước 1: Gọi service cập nhật thông tin suất chiếu theo ID
        ShowtimeResponse updated = showtimeService.updateShowtime(id, request);
        // Bước 2: Trả về mã HTTP 200 (OK) kèm thông tin suất chiếu đã cập nhật
        return ResponseEntity.ok(ApiResponse.success("Cập nhật suất chiếu thành công", updated));
    }

    /**
     * API xóa một suất chiếu theo mã ID (Endpoint: DELETE /showtimes/{id}).
     * Chỉ tài khoản ADMIN hoặc STAFF mới có quyền thực hiện.
     *
     * <p>Giải thích annotation:</p>
     * <ul>
     *   <li>{@code @DeleteMapping("/{id}")}: Ánh xạ yêu cầu HTTP DELETE tới đường dẫn {@code /showtimes/{id}}.</li>
     *   <li>{@code @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")}: Chỉ cho phép tài khoản ADMIN hoặc STAFF xóa suất chiếu.</li>
     *   <li>{@code @PathVariable}: Lấy giá trị {@code id} từ URL.</li>
     * </ul>
     *
     * @param id Mã định danh (ID) của suất chiếu cần xóa.
     * @return {@link ResponseEntity} chứa mã HTTP 200 (OK) và thông báo xóa suất chiếu thành công.
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<ApiResponse<Void>> deleteShowtime(@PathVariable Long id) {
        // Bước 1: Gọi service xóa suất chiếu khỏi database theo ID
        showtimeService.deleteShowtime(id);
        // Bước 2: Trả về phản hồi JSON thông báo xóa thành công
        return ResponseEntity.ok(ApiResponse.success("Xóa suất chiếu thành công"));
    }
}
