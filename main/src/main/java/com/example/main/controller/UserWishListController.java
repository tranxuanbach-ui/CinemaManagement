package com.example.main.controller;

import com.example.main.dto.ApiResponse;
import com.example.main.dto.WishListRequest;
import com.example.main.dto.WishListResponse;
import com.example.main.service.UserWishListService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Bộ điều khiển (Controller) quản lý danh sách phim yêu thích (Wish List) của người dùng
 * (thêm phim yêu thích, xóa khỏi danh sách, xem danh sách, kiểm tra phim đã thích hay chưa)
 * trong hệ thống quản lý rạp chiếu phim.
 *
 * <p>Kiến trúc hệ thống: Entity (Dữ liệu) → Repository (Truy xuất DB) → Service (Xử lý nghiệp vụ) → Controller (Tiếp nhận HTTP request).
 * Lớp này thuộc tầng <b>Controller</b>, tiếp nhận yêu cầu từ client, gọi Service xử lý và trả về JSON.</p>
 *
 * <p>Giải thích các annotation trên class:</p>
 * <ul>
 *   <li>{@code @RestController}: Đánh dấu lớp này là bộ điều khiển xử lý HTTP request và trả về dữ liệu dạng JSON.</li>
 *   <li>{@code @RequestMapping("/user/wishlist")}: Quy định đường dẫn gốc cho mọi API trong lớp này là {@code /user/wishlist}.</li>
 *   <li>{@code @RequiredArgsConstructor}: Annotation của Lombok, tự động tạo constructor cho các trường {@code final} để Spring tiêm (inject) Service vào.</li>
 *   <li>{@code @PreAuthorize("isAuthenticated()")}: Áp dụng cho toàn bộ các API trong lớp này — yêu cầu người dùng bắt buộc phải đăng nhập (đã xác thực) mới được phép truy cập.</li>
 * </ul>
 */
@RestController
@RequestMapping("/user/wishlist")
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
public class UserWishListController {

    /**
     * Service xử lý nghiệp vụ liên quan đến danh sách phim yêu thích của người dùng.
     */
    private final UserWishListService userWishListService;

    /**
     * API thêm một bộ phim vào danh sách yêu thích của người dùng hiện tại (Endpoint: POST /user/wishlist).
     *
     * <p>Giải thích annotation:</p>
     * <ul>
     *   <li>{@code @PostMapping}: Ánh xạ yêu cầu HTTP POST tới đường dẫn {@code /user/wishlist}.</li>
     *   <li>{@code @Valid}: Kiểm tra dữ liệu đầu vào phải hợp lệ (ví dụ: không để trống mã phim).</li>
     *   <li>{@code @RequestBody}: Đọc dữ liệu JSON trong phần thân request và chuyển thành đối tượng {@link WishListRequest}.</li>
     * </ul>
     *
     * @param request Đối tượng chứa mã phim cần thêm vào danh sách yêu thích.
     * @return {@link ResponseEntity} chứa mã HTTP 201 (Created) và thông tin mục yêu thích vừa tạo ({@link WishListResponse}).
     */
    @PostMapping
    public ResponseEntity<ApiResponse<WishListResponse>> addToWishList(@Valid @RequestBody WishListRequest request) {
        // Bước 1: Gọi service lưu phim vào danh sách yêu thích của người dùng đang đăng nhập
        WishListResponse response = userWishListService.addToWishList(request);
        // Bước 2: Trả về mã HTTP 201 (Created) kèm thông báo và thông tin mục vừa thêm
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Đã thêm phim vào danh sách yêu thích", response));
    }

    /**
     * API xóa một mục khỏi danh sách yêu thích theo mã ID của mục yêu thích (Endpoint: DELETE /user/wishlist/{id}).
     *
     * <p>Giải thích annotation:</p>
     * <ul>
     *   <li>{@code @DeleteMapping("/{id}")}: Ánh xạ yêu cầu HTTP DELETE tới đường dẫn {@code /user/wishlist/{id}}.</li>
     *   <li>{@code @PathVariable}: Lấy giá trị {@code id} của mục yêu thích cần xóa từ URL.</li>
     * </ul>
     *
     * @param id Mã định danh (ID) của bản ghi trong danh sách yêu thích cần xóa.
     * @return {@link ResponseEntity} chứa mã HTTP 200 (OK) và thông báo đã xóa thành công.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> removeFromWishList(@PathVariable Long id) {
        // Bước 1: Gọi service xóa bản ghi yêu thích theo ID
        userWishListService.removeFromWishList(id);
        // Bước 2: Trả về phản hồi JSON thông báo đã xóa thành công
        return ResponseEntity.ok(ApiResponse.success("Đã xóa khỏi danh sách yêu thích"));
    }

    /**
     * API xóa một bộ phim khỏi danh sách yêu thích dựa theo mã phim (Endpoint: DELETE /user/wishlist/movie/{movieId}).
     *
     * <p>Giải thích annotation:</p>
     * <ul>
     *   <li>{@code @DeleteMapping("/movie/{movieId}")}: Ánh xạ yêu cầu HTTP DELETE tới đường dẫn {@code /user/wishlist/movie/{movieId}}.</li>
     *   <li>{@code @PathVariable}: Lấy mã phim {@code movieId} từ URL.</li>
     * </ul>
     *
     * @param movieId Mã định danh (ID) của bộ phim muốn bỏ khỏi danh sách yêu thích.
     * @return {@link ResponseEntity} chứa mã HTTP 200 (OK) và thông báo đã xóa thành công.
     */
    @DeleteMapping("/movie/{movieId}")
    public ResponseEntity<ApiResponse<Void>> removeMovieFromWishList(@PathVariable Long movieId) {
        // Bước 1: Gọi service xóa bộ phim có mã movieId khỏi danh sách yêu thích của người dùng hiện tại
        userWishListService.removeMovieFromWishList(movieId);
        // Bước 2: Trả về phản hồi JSON thông báo xóa thành công
        return ResponseEntity.ok(ApiResponse.success("Đã xóa phim khỏi danh sách yêu thích"));
    }

    /**
     * API lấy toàn bộ danh sách phim yêu thích của người dùng đang đăng nhập (Endpoint: GET /user/wishlist/my).
     *
     * <p>Giải thích annotation:</p>
     * <ul>
     *   <li>{@code @GetMapping("/my")}: Ánh xạ yêu cầu HTTP GET tới đường dẫn {@code /user/wishlist/my}.</li>
     * </ul>
     *
     * @return {@link ResponseEntity} chứa mã HTTP 200 (OK) và danh sách các phim yêu thích ({@link WishListResponse}).
     */
    @GetMapping("/my")
    public ResponseEntity<ApiResponse<List<WishListResponse>>> getMyWishList() {
        // Bước 1: Gọi service lấy toàn bộ phim trong danh sách yêu thích của người dùng hiện tại
        List<WishListResponse> responses = userWishListService.getMyWishList();
        // Bước 2: Trả về danh sách phim yêu thích với mã HTTP 200 (OK)
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách phim yêu thích thành công", responses));
    }

    /**
     * API kiểm tra xem một bộ phim có nằm trong danh sách yêu thích của người dùng hiện tại hay không
     * (Endpoint: GET /user/wishlist/check/{movieId}).
     *
     * <p>Giải thích annotation:</p>
     * <ul>
     *   <li>{@code @GetMapping("/check/{movieId}")}: Ánh xạ yêu cầu HTTP GET tới đường dẫn {@code /user/wishlist/check/{movieId}}.</li>
     *   <li>{@code @PathVariable}: Lấy mã phim {@code movieId} từ URL.</li>
     * </ul>
     *
     * @param movieId Mã định danh (ID) của bộ phim cần kiểm tra.
     * @return {@link ResponseEntity} chứa mã HTTP 200 (OK) và giá trị boolean ({@code true} nếu đã yêu thích, {@code false} nếu chưa).
     */
    @GetMapping("/check/{movieId}")
    public ResponseEntity<ApiResponse<Boolean>> checkWishList(@PathVariable Long movieId) {
        // Bước 1: Gọi service kiểm tra phim movieId đã có trong wishlist của người dùng chưa
        boolean isInWishList = userWishListService.isInWishList(movieId);
        // Bước 2: Trả về kết quả true/false cho client
        return ResponseEntity.ok(ApiResponse.success("Kiểm tra danh sách yêu thích thành công", isInWishList));
    }

    /**
     * API lấy thông tin chi tiết của một mục trong danh sách yêu thích theo mã ID (Endpoint: GET /user/wishlist/{id}).
     *
     * <p>Giải thích annotation:</p>
     * <ul>
     *   <li>{@code @GetMapping("/{id}")}: Ánh xạ yêu cầu HTTP GET tới đường dẫn {@code /user/wishlist/{id}}.</li>
     *   <li>{@code @PathVariable}: Lấy giá trị {@code id} của mục yêu thích từ URL.</li>
     * </ul>
     *
     * @param id Mã định danh (ID) của mục yêu thích cần xem chi tiết.
     * @return {@link ResponseEntity} chứa mã HTTP 200 (OK) và thông tin chi tiết mục yêu thích ({@link WishListResponse}).
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<WishListResponse>> getWishListById(@PathVariable Long id) {
        // Bước 1: Gọi service tìm chi tiết mục yêu thích theo ID
        WishListResponse response = userWishListService.getWishListById(id);
        // Bước 2: Trả về kết quả JSON với mã HTTP 200 (OK)
        return ResponseEntity.ok(ApiResponse.success("Lấy chi tiết mục yêu thích thành công", response));
    }
}
