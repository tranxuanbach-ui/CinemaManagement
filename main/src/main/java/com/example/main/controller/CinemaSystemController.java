package com.example.main.controller;

import com.example.main.dto.ApiResponse;
import com.example.main.dto.CinemaSystemRequest;
import com.example.main.dto.CinemaSystemResponse;
import com.example.main.service.CinemaSystemService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Bộ điều khiển (Controller) quản lý các API liên quan đến hệ thống/thương hiệu rạp chiếu phim
 * (ví dụ: CGV, Lotte Cinema, BHD Star, Galaxy...) trong hệ thống quản lý rạp chiếu phim.
 *
 * <p>Kiến trúc hệ thống: Entity (Dữ liệu) → Repository (Truy xuất DB) → Service (Xử lý nghiệp vụ) → Controller (Tiếp nhận HTTP request).
 * Lớp này thuộc tầng <b>Controller</b>, tiếp nhận yêu cầu từ client, gọi tầng Service xử lý và trả về JSON.</p>
 *
 * <p>Giải thích các annotation trên class:</p>
 * <ul>
 *   <li>{@code @RestController}: Đánh dấu lớp này là bộ điều khiển xử lý HTTP request và tự động trả về dữ liệu dạng JSON.</li>
 *   <li>{@code @RequestMapping("/cinema-systems")}: Quy định đường dẫn gốc cho mọi API trong lớp này là {@code /cinema-systems}.</li>
 *   <li>{@code @RequiredArgsConstructor}: Annotation của Lombok, tự động tạo constructor cho các trường {@code final} để Spring tiêm (inject) Service vào.</li>
 * </ul>
 */
@RestController
@RequestMapping("/cinema-systems")
@RequiredArgsConstructor
public class CinemaSystemController {

    /**
     * Service xử lý nghiệp vụ liên quan đến hệ thống rạp chiếu (xem danh sách, xem chi tiết, thêm, sửa, xóa).
     */
    private final CinemaSystemService cinemaSystemService;

    /**
     * API lấy danh sách tất cả các hệ thống rạp chiếu phim (Endpoint: GET /cinema-systems).
     *
     * <p>Giải thích annotation:</p>
     * <ul>
     *   <li>{@code @GetMapping}: Ánh xạ yêu cầu HTTP GET tới đường dẫn {@code /cinema-systems}.</li>
     * </ul>
     *
     * @return {@link ResponseEntity} chứa mã HTTP 200 (OK) và danh sách các hệ thống rạp ({@link CinemaSystemResponse}).
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<CinemaSystemResponse>>> getAllSystems() {
        // Bước 1: Gọi service lấy toàn bộ danh sách hệ thống rạp từ database
        List<CinemaSystemResponse> list = cinemaSystemService.getAllSystems();
        // Bước 2: Đóng gói danh sách vào ApiResponse và trả về mã HTTP 200 (OK)
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách hệ thống rạp thành công", list));
    }

    /**
     * API lấy thông tin chi tiết của một hệ thống rạp theo mã ID (Endpoint: GET /cinema-systems/{id}).
     *
     * <p>Giải thích annotation:</p>
     * <ul>
     *   <li>{@code @GetMapping("/{id}")}: Ánh xạ yêu cầu HTTP GET tới đường dẫn {@code /cinema-systems/{id}}.</li>
     *   <li>{@code @PathVariable}: Lấy giá trị {@code id} từ đường dẫn URL truyền vào tham số hàm.</li>
     * </ul>
     *
     * @param id Mã định danh (ID) của hệ thống rạp cần xem thông tin.
     * @return {@link ResponseEntity} chứa mã HTTP 200 (OK) và thông tin chi tiết hệ thống rạp ({@link CinemaSystemResponse}).
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CinemaSystemResponse>> getSystemById(@PathVariable Long id) {
        // Bước 1: Gọi service tìm thông tin hệ thống rạp theo ID
        CinemaSystemResponse response = cinemaSystemService.getSystemById(id);
        // Bước 2: Trả về kết quả JSON với mã HTTP 200 (OK)
        return ResponseEntity.ok(ApiResponse.success("Lấy thông tin hệ thống rạp thành công", response));
    }

    /**
     * API tạo mới một hệ thống rạp chiếu phim (Endpoint: POST /cinema-systems).
     * Chỉ tài khoản có vai trò ADMIN hoặc STAFF mới được phép gọi.
     *
     * <p>Giải thích annotation:</p>
     * <ul>
     *   <li>{@code @PostMapping}: Ánh xạ yêu cầu HTTP POST tới đường dẫn {@code /cinema-systems}.</li>
     *   <li>{@code @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")}: Kiểm tra quyền truy cập trước khi chạy hàm; chỉ ADMIN hoặc STAFF mới được tạo mới.</li>
     *   <li>{@code @Valid}: Kiểm tra tính hợp lệ của dữ liệu đầu vào trước khi xử lý.</li>
     *   <li>{@code @RequestBody}: Đọc dữ liệu JSON trong phần thân request và chuyển thành đối tượng {@link CinemaSystemRequest}.</li>
     * </ul>
     *
     * @param request Đối tượng chứa thông tin hệ thống rạp mới cần tạo (tên, logo, mô tả, v.v.).
     * @return {@link ResponseEntity} chứa mã HTTP 201 (Created) và thông tin hệ thống rạp vừa tạo ({@link CinemaSystemResponse}).
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<ApiResponse<CinemaSystemResponse>> createSystem(
            @Valid @RequestBody CinemaSystemRequest request) {
        // Bước 1: Gọi service lưu hệ thống rạp mới vào database
        CinemaSystemResponse created = cinemaSystemService.createSystem(request);
        // Bước 2: Trả về mã HTTP 201 (Created) kèm thông tin hệ thống rạp vừa tạo
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Tạo hệ thống rạp thành công", created));
    }

    /**
     * API cập nhật thông tin hệ thống rạp theo mã ID (Endpoint: PUT /cinema-systems/{id}).
     * Chỉ tài khoản ADMIN hoặc STAFF mới có quyền thực hiện.
     *
     * <p>Giải thích annotation:</p>
     * <ul>
     *   <li>{@code @PutMapping("/{id}")}: Ánh xạ yêu cầu HTTP PUT tới đường dẫn {@code /cinema-systems/{id}}.</li>
     *   <li>{@code @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")}: Chỉ cho phép ADMIN hoặc STAFF thực hiện cập nhật.</li>
     *   <li>{@code @PathVariable}: Lấy giá trị {@code id} từ URL.</li>
     *   <li>{@code @Valid}: Kiểm tra tính hợp lệ của dữ liệu gửi lên.</li>
     *   <li>{@code @RequestBody}: Chuyển dữ liệu JSON từ phần thân request thành đối tượng {@link CinemaSystemRequest}.</li>
     * </ul>
     *
     * @param id Mã định danh (ID) của hệ thống rạp cần cập nhật.
     * @param request Đối tượng chứa thông tin mới để cập nhật.
     * @return {@link ResponseEntity} chứa mã HTTP 200 (OK) và thông tin hệ thống rạp sau khi cập nhật ({@link CinemaSystemResponse}).
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<ApiResponse<CinemaSystemResponse>> updateSystem(
            @PathVariable Long id,
            @Valid @RequestBody CinemaSystemRequest request) {
        // Bước 1: Gọi service cập nhật thông tin hệ thống rạp theo ID
        CinemaSystemResponse updated = cinemaSystemService.updateSystem(id, request);
        // Bước 2: Trả về mã HTTP 200 (OK) kèm dữ liệu đã cập nhật
        return ResponseEntity.ok(ApiResponse.success("Cập nhật hệ thống rạp thành công", updated));
    }

    /**
     * API xóa một hệ thống rạp theo mã ID (Endpoint: DELETE /cinema-systems/{id}).
     * Chỉ tài khoản ADMIN hoặc STAFF mới có quyền thực hiện.
     *
     * <p>Giải thích annotation:</p>
     * <ul>
     *   <li>{@code @DeleteMapping("/{id}")}: Ánh xạ yêu cầu HTTP DELETE tới đường dẫn {@code /cinema-systems/{id}}.</li>
     *   <li>{@code @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")}: Chỉ cho phép ADMIN hoặc STAFF xóa hệ thống rạp.</li>
     *   <li>{@code @PathVariable}: Lấy giá trị {@code id} từ URL.</li>
     * </ul>
     *
     * @param id Mã định danh (ID) của hệ thống rạp cần xóa.
     * @return {@link ResponseEntity} chứa mã HTTP 200 (OK) và thông báo xóa thành công.
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<ApiResponse<Void>> deleteSystem(@PathVariable Long id) {
        // Bước 1: Gọi service xóa hệ thống rạp khỏi database theo ID
        cinemaSystemService.deleteSystem(id);
        // Bước 2: Trả về phản hồi JSON thông báo xóa thành công
        return ResponseEntity.ok(ApiResponse.success("Xóa hệ thống rạp thành công"));
    }
}
