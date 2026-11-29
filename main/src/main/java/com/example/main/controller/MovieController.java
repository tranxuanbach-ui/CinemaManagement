package com.example.main.controller;

import com.example.main.dto.ApiResponse;
import com.example.main.dto.DataImportResponse;
import com.example.main.dto.MovieRequest;
import com.example.main.dto.MovieResponse;
import com.example.main.service.DataImportService;
import com.example.main.service.MovieService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Bộ điều khiển (Controller) quản lý các API liên quan đến thông tin phim
 * (xem danh sách phim, xem chi tiết phim, thêm, sửa, xóa phim và nhập dữ liệu phim từ file JSON)
 * trong hệ thống quản lý rạp chiếu phim.
 *
 * <p>Kiến trúc hệ thống: Entity (Dữ liệu) → Repository (Truy xuất DB) → Service (Xử lý nghiệp vụ) → Controller (Tiếp nhận HTTP request).
 * Lớp này thuộc tầng <b>Controller</b>, tiếp nhận HTTP request từ client, chuyển cho Service xử lý và trả về JSON.</p>
 *
 * <p>Giải thích các annotation trên class:</p>
 * <ul>
 *   <li>{@code @RestController}: Đánh dấu lớp này là bộ điều khiển xử lý HTTP request và trả về dữ liệu dạng JSON.</li>
 *   <li>{@code @RequestMapping("/movies")}: Định nghĩa đường dẫn gốc cho mọi API trong lớp này là {@code /movies}.</li>
 *   <li>{@code @RequiredArgsConstructor}: Annotation của Lombok, tự động tạo constructor cho các trường {@code final} để Spring tự động cung cấp (inject) các Service cần thiết.</li>
 * </ul>
 */
@RestController
@RequestMapping("/movies")
@RequiredArgsConstructor
public class MovieController {

    /**
     * Service xử lý các nghiệp vụ liên quan đến phim (lấy danh sách, tìm theo ID, tạo mới, cập nhật, xóa phim).
     */
    private final MovieService movieService;

    /**
     * Service chuyên xử lý việc đọc và nhập hàng loạt dữ liệu phim (và dữ liệu liên quan) từ file JSON vào database.
     */
    private final DataImportService dataImportService;

    /**
     * API nhập dữ liệu mẫu từ file JSON vào cơ sở dữ liệu (Endpoint: POST /movies/import-data).
     * Chỉ người dùng có quyền ADMIN hoặc STAFF mới được phép gọi API này.
     *
     * <p>Giải thích annotation:</p>
     * <ul>
     *   <li>{@code @PostMapping("/import-data")}: Ánh xạ yêu cầu HTTP POST tại đường dẫn {@code /movies/import-data}.</li>
     *   <li>{@code @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")}: Kiểm tra quyền truy cập trước khi chạy hàm; chỉ cho phép tài khoản có vai trò ADMIN (Quản trị viên) hoặc STAFF (Nhân viên).</li>
     * </ul>
     *
     * @return {@link ResponseEntity} chứa mã HTTP 200 (OK) kèm thông báo và thống kê kết quả nhập dữ liệu ({@link DataImportResponse}).
     */
    @PostMapping("/import-data")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<ApiResponse<DataImportResponse>> importDataFromJson() {
        // Bước 1: Gọi service đọc file JSON và lưu dữ liệu vào database
        DataImportResponse response = dataImportService.importDataFromJson();
        // Bước 2: Đóng gói kết quả vào ApiResponse và trả về cho client với mã HTTP 200 (OK)
        return ResponseEntity.ok(ApiResponse.success(response.getMessage(), response));
    }

    /**
     * API lấy danh sách tất cả các phim hiện có trong hệ thống (Endpoint: GET /movies).
     *
     * <p>Giải thích annotation:</p>
     * <ul>
     *   <li>{@code @GetMapping}: Ánh xạ yêu cầu HTTP GET tới đường dẫn gốc {@code /movies}.</li>
     * </ul>
     *
     * @return {@link ResponseEntity} chứa mã HTTP 200 (OK) và danh sách các đối tượng {@link MovieResponse}.
     */
    @GetMapping
    public ResponseEntity<List<MovieResponse>> getAllMovies() {
        // Gọi service lấy toàn bộ danh sách phim và trả về kết quả JSON với mã HTTP 200 (OK)
        return ResponseEntity.ok(movieService.getAllMovies());
    }

    /**
     * API lấy thông tin chi tiết của một bộ phim theo mã ID (Endpoint: GET /movies/{id}).
     *
     * <p>Giải thích annotation:</p>
     * <ul>
     *   <li>{@code @GetMapping("/{id}")}: Ánh xạ yêu cầu HTTP GET tới đường dẫn {@code /movies/{id}} (ví dụ: {@code /movies/5}).</li>
     *   <li>{@code @PathVariable}: Lấy giá trị {@code id} trực tiếp từ đường dẫn URL và gán vào tham số {@code id}.</li>
     * </ul>
     *
     * @param id Mã định danh duy nhất (ID) của bộ phim cần xem chi tiết.
     * @return {@link ResponseEntity} chứa mã HTTP 200 (OK) và thông tin chi tiết phim ({@link MovieResponse}).
     */
    @GetMapping("/{id}")
    public ResponseEntity<MovieResponse> getMovieById(@PathVariable Long id) {
        // Gọi service tìm phim theo ID và trả về thông tin chi tiết cho client
        return ResponseEntity.ok(movieService.getMovieById(id));
    }

    /**
     * API tạo mới một bộ phim trong hệ thống (Endpoint: POST /movies).
     * Chỉ ADMIN hoặc STAFF mới có quyền thực hiện.
     *
     * <p>Giải thích annotation:</p>
     * <ul>
     *   <li>{@code @PostMapping}: Ánh xạ yêu cầu HTTP POST tới đường dẫn {@code /movies}.</li>
     *   <li>{@code @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")}: Kiểm tra người dùng phải có vai trò ADMIN hoặc STAFF trước khi cho phép thêm phim.</li>
     *   <li>{@code @RequestBody}: Đọc dữ liệu JSON từ phần thân request và chuyển thành đối tượng {@link MovieRequest}.</li>
     * </ul>
     *
     * @param request Đối tượng chứa thông tin phim mới cần tạo (tên phim, mô tả, thời lượng, thể loại, v.v.).
     * @return {@link ResponseEntity} chứa mã HTTP 201 (Created) và thông tin bộ phim vừa được tạo ({@link MovieResponse}).
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<MovieResponse> createMovie(
            @RequestBody MovieRequest request) {
        // Gọi service để lưu phim mới vào database và trả về mã 201 (Created) kèm dữ liệu phim vừa tạo
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(movieService.createMovie(request));
    }

    /**
     * API cập nhật thông tin một bộ phim đã tồn tại theo mã ID (Endpoint: PUT /movies/{id}).
     * Chỉ ADMIN hoặc STAFF mới có quyền thực hiện.
     *
     * <p>Giải thích annotation:</p>
     * <ul>
     *   <li>{@code @PutMapping("/{id}")}: Ánh xạ yêu cầu HTTP PUT (cập nhật dữ liệu) tới đường dẫn {@code /movies/{id}}.</li>
     *   <li>{@code @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")}: Chỉ cho phép tài khoản có vai trò ADMIN hoặc STAFF cập nhật phim.</li>
     *   <li>{@code @PathVariable}: Lấy giá trị {@code id} từ URL để xác định bộ phim cần sửa.</li>
     *   <li>{@code @RequestBody}: Chuyển dữ liệu JSON gửi lên thành đối tượng {@link MovieRequest} chứa các thông tin mới.</li>
     * </ul>
     *
     * @param id Mã định danh (ID) của bộ phim cần cập nhật.
     * @param request Đối tượng chứa thông tin mới để cập nhật cho bộ phim.
     * @return {@link ResponseEntity} chứa mã HTTP 200 (OK) và thông tin phim sau khi đã cập nhật ({@link MovieResponse}).
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<MovieResponse> updateMovie(
            @PathVariable Long id,
            @RequestBody MovieRequest request) {
        // Gọi service cập nhật thông tin phim theo ID và trả về kết quả mới nhất
        return ResponseEntity.ok(movieService.updateMovie(id, request));
    }

    /**
     * API xóa một bộ phim khỏi hệ thống theo mã ID (Endpoint: DELETE /movies/{id}).
     * Chỉ ADMIN hoặc STAFF mới có quyền thực hiện.
     *
     * <p>Giải thích annotation:</p>
     * <ul>
     *   <li>{@code @DeleteMapping("/{id}")}: Ánh xạ yêu cầu HTTP DELETE (xóa dữ liệu) tới đường dẫn {@code /movies/{id}}.</li>
     *   <li>{@code @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")}: Chỉ cho phép ADMIN hoặc STAFF thực hiện thao tác xóa phim.</li>
     *   <li>{@code @PathVariable}: Lấy mã {@code id} của phim cần xóa từ URL.</li>
     * </ul>
     *
     * @param id Mã định danh (ID) của bộ phim cần xóa.
     * @return {@link ResponseEntity} rỗng với mã trạng thái HTTP 204 (No Content - Đã xóa thành công và không cần trả về nội dung).
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<Void> deleteMovie(@PathVariable Long id) {
        // Bước 1: Gọi service xóa phim khỏi cơ sở dữ liệu theo ID
        movieService.deleteMovie(id);
        // Bước 2: Trả về mã HTTP 204 (No Content) báo hiệu thao tác xóa đã hoàn tất
        return ResponseEntity.noContent().build();
    }
}
