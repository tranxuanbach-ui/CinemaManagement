package com.example.main.controller;

import com.example.main.dto.GenreRequest;
import com.example.main.dto.GenreResponse;
import com.example.main.service.GenreService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Bộ điều khiển (Controller) quản lý các API liên quan đến thể loại phim
 * (ví dụ: Hành động, Hài, Kinh dị, Tình cảm...) trong hệ thống quản lý rạp chiếu phim.
 *
 * <p>Kiến trúc hệ thống: Entity (Dữ liệu) → Repository (Truy xuất DB) → Service (Xử lý nghiệp vụ) → Controller (Tiếp nhận HTTP request).
 * Lớp này thuộc tầng <b>Controller</b>, tiếp nhận yêu cầu từ client, gọi tầng Service xử lý và trả về JSON.</p>
 *
 * <p>Giải thích các annotation trên class:</p>
 * <ul>
 *   <li>{@code @RestController}: Đánh dấu đây là bộ điều khiển xử lý HTTP request và trả về dữ liệu dạng JSON.</li>
 *   <li>{@code @RequestMapping("/genres")}: Quy định tất cả các đường dẫn API trong lớp này đều bắt đầu bằng {@code /genres}.</li>
 *   <li>{@code @RequiredArgsConstructor}: Annotation của Lombok, tự động tạo constructor cho các trường {@code final} để Spring tiêm (inject) phụ thuộc vào.</li>
 * </ul>
 */
@RestController
@RequestMapping("/genres")
@RequiredArgsConstructor
public class GenreController {

    /**
     * Service xử lý nghiệp vụ liên quan đến thể loại phim (lấy danh sách, xem chi tiết, thêm, sửa, xóa).
     */
    private final GenreService genreService;

    /**
     * API lấy danh sách toàn bộ các thể loại phim (Endpoint: GET /genres).
     *
     * <p>Giải thích annotation:</p>
     * <ul>
     *   <li>{@code @GetMapping}: Ánh xạ yêu cầu HTTP GET tới đường dẫn {@code /genres}.</li>
     * </ul>
     *
     * @return {@link ResponseEntity} chứa mã HTTP 200 (OK) và danh sách thể loại phim ({@link GenreResponse}).
     */
    @GetMapping
    public ResponseEntity<List<GenreResponse>> getAllGenres() {
        // Gọi service để lấy toàn bộ danh sách thể loại phim và trả về JSON với mã 200 (OK)
        return ResponseEntity.ok(genreService.getAllGenres());
    }

    /**
     * API lấy thông tin chi tiết của một thể loại phim theo ID (Endpoint: GET /genres/{id}).
     *
     * <p>Giải thích annotation:</p>
     * <ul>
     *   <li>{@code @GetMapping("/{id}")}: Ánh xạ yêu cầu HTTP GET tới đường dẫn {@code /genres/{id}}.</li>
     *   <li>{@code @PathVariable}: Trích xuất giá trị {@code id} từ đường dẫn URL truyền vào tham số hàm.</li>
     * </ul>
     *
     * @param id Mã định danh (ID) của thể loại phim cần xem.
     * @return {@link ResponseEntity} chứa mã HTTP 200 (OK) và thông tin chi tiết thể loại ({@link GenreResponse}).
     */
    @GetMapping("/{id}")
    public ResponseEntity<GenreResponse> getGenreById(
            @PathVariable Long id) {
        // Gọi service tìm thể loại theo ID và trả về kết quả cho client
        return ResponseEntity.ok(genreService.getGenreById(id));
    }

    /**
     * API tạo mới một thể loại phim (Endpoint: POST /genres).
     * Yêu cầu người dùng phải có quyền ADMIN hoặc STAFF.
     *
     * <p>Giải thích annotation:</p>
     * <ul>
     *   <li>{@code @PostMapping}: Ánh xạ yêu cầu HTTP POST tới đường dẫn {@code /genres}.</li>
     *   <li>{@code @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")}: Kiểm tra phân quyền trước khi thực thi; chỉ ADMIN hoặc STAFF được phép tạo thể loại mới.</li>
     *   <li>{@code @RequestBody}: Chuyển dữ liệu JSON trong thân request thành đối tượng {@link GenreRequest}.</li>
     * </ul>
     *
     * @param request Đối tượng chứa thông tin thể loại phim mới (tên thể loại, mô tả, v.v.).
     * @return {@link ResponseEntity} chứa mã HTTP 201 (Created) và thông tin thể loại vừa được tạo ({@link GenreResponse}).
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<GenreResponse> createGenre(
            @RequestBody GenreRequest request) {
        // Gọi service lưu thể loại mới và trả về mã HTTP 201 (Created) kèm dữ liệu vừa tạo
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(genreService.createGenre(request));
    }

    /**
     * API cập nhật thông tin thể loại phim theo ID (Endpoint: PUT /genres/{id}).
     * Yêu cầu người dùng phải có quyền ADMIN hoặc STAFF.
     *
     * <p>Giải thích annotation:</p>
     * <ul>
     *   <li>{@code @PutMapping("/{id}")}: Ánh xạ yêu cầu HTTP PUT tới đường dẫn {@code /genres/{id}}.</li>
     *   <li>{@code @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")}: Chỉ cho phép tài khoản có vai trò ADMIN hoặc STAFF cập nhật thể loại.</li>
     *   <li>{@code @PathVariable}: Lấy {@code id} của thể loại từ URL.</li>
     *   <li>{@code @RequestBody}: Đọc dữ liệu JSON mới từ phần thân request thành đối tượng {@link GenreRequest}.</li>
     * </ul>
     *
     * @param id Mã định danh (ID) của thể loại cần cập nhật.
     * @param request Đối tượng chứa thông tin mới của thể loại.
     * @return {@link ResponseEntity} chứa mã HTTP 200 (OK) và thông tin thể loại sau khi cập nhật ({@link GenreResponse}).
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<GenreResponse> updateGenre(
            @PathVariable Long id,
            @RequestBody GenreRequest request) {
        // Gọi service cập nhật thể loại theo ID và trả về kết quả với mã 200 (OK)
        return ResponseEntity.ok(
                genreService.updateGenre(id, request));
    }

    /**
     * API xóa một thể loại phim theo ID (Endpoint: DELETE /genres/{id}).
     * Yêu cầu người dùng phải có quyền ADMIN hoặc STAFF.
     *
     * <p>Giải thích annotation:</p>
     * <ul>
     *   <li>{@code @DeleteMapping("/{id}")}: Ánh xạ yêu cầu HTTP DELETE tới đường dẫn {@code /genres/{id}}.</li>
     *   <li>{@code @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")}: Chỉ cho phép tài khoản ADMIN hoặc STAFF thực hiện xóa thể loại.</li>
     *   <li>{@code @PathVariable}: Lấy giá trị {@code id} từ URL.</li>
     * </ul>
     *
     * @param id Mã định danh (ID) của thể loại cần xóa.
     * @return {@link ResponseEntity} rỗng với mã HTTP 204 (No Content - Xóa thành công).
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<Void> deleteGenre(
            @PathVariable Long id) {
        // Bước 1: Gọi service xóa thể loại khỏi database theo ID
        genreService.deleteGenre(id);
        // Bước 2: Trả về mã HTTP 204 (No Content) xác nhận đã xóa thành công
        return ResponseEntity.noContent().build();
    }
}
