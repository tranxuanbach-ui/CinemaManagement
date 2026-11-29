package com.example.main.service;

import com.example.main.dto.WishListRequest;
import com.example.main.dto.WishListResponse;
import com.example.main.entity.Movie;
import com.example.main.entity.User;
import com.example.main.entity.UserWishList;
import com.example.main.enums.Role;
import com.example.main.repository.MovieRepository;
import com.example.main.repository.UserWishListRepository;
import com.example.main.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Lớp dịch vụ (Service) quản lý nghiệp vụ Danh sách phim yêu thích (Wish List) của từng người dùng.
 * Cho phép người dùng thêm phim vào mục yêu thích, xóa khỏi mục yêu thích, kiểm tra trạng thái yêu thích và xem danh sách của mình.
 * <p>
 * Vị trí trong kiến trúc phân tầng:
 * Entity → Repository → <b>Service (lớp này)</b> → Controller.
 * </p>
 * <p>
 * Giải thích các annotation trên class:
 * <ul>
 *   <li>{@code @Service}: Đánh dấu lớp này là tầng xử lý nghiệp vụ trong hệ thống Spring Boot.</li>
 *   <li>{@code @RequiredArgsConstructor}: Annotation của Lombok tự động tạo constructor cho các trường {@code final}, giúp Spring tự động tiêm (inject) các phụ thuộc vào lớp.</li>
 * </ul>
 * </p>
 */
@Service
@RequiredArgsConstructor
public class UserWishListService {

    /**
     * Đối tượng truy xuất bảng danh sách yêu thích (UserWishList) trong cơ sở dữ liệu.
     */
    private final UserWishListRepository userWishListRepository;

    /**
     * Đối tượng truy xuất bảng phim (Movie) trong cơ sở dữ liệu để kiểm tra phim có tồn tại hay không.
     */
    private final MovieRepository movieRepository;

    /**
     * Tiện ích bảo mật dùng để lấy thông tin người dùng đang đăng nhập hiện tại.
     */
    private final SecurityUtils securityUtils;

    /**
     * Thêm một bộ phim vào danh sách yêu thích của người dùng đang đăng nhập.
     * <p>
     * Giải thích annotation:
     * {@code @Transactional}: Đảm bảo các bước kiểm tra trùng lặp và lưu dữ liệu diễn ra trong một giao dịch an toàn.
     * </p>
     *
     * @param request Đối tượng {@link WishListRequest} chứa mã ID của bộ phim muốn thêm.
     * @return Đối tượng {@link WishListResponse} biểu diễn mục yêu thích vừa được tạo.
     * @throws IllegalArgumentException Nếu phim không tồn tại hoặc phim đã nằm trong danh sách yêu thích của người dùng này rồi.
     */
    @Transactional
    public WishListResponse addToWishList(WishListRequest request) {
        // Bước 1: Lấy thông tin người dùng đang đăng nhập
        User currentUser = securityUtils.getCurrentUser();

        // Bước 2: Kiểm tra phim cần thêm có tồn tại trong database không
        Movie movie = movieRepository.findById(request.getMovieId())
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy phim với ID: " + request.getMovieId()));

        // Bước 3: Kiểm tra tránh thêm trùng cùng một bộ phim vào danh sách yêu thích của người dùng
        if (userWishListRepository.existsByUserIdAndMovieId(currentUser.getId(), movie.getId())) {
            throw new IllegalArgumentException("Phim này đã có trong danh sách yêu thích của bạn");
        }

        // Bước 4: Tạo mới bản ghi UserWishList, lưu xuống database và trả về DTO
        UserWishList wishList = new UserWishList(currentUser, movie);
        UserWishList saved = userWishListRepository.save(wishList);

        return WishListResponse.fromEntity(saved);
    }

    /**
     * Xóa một mục khỏi danh sách yêu thích dựa theo ID của mục yêu thích (wishListId).
     * Chỉ chính chủ sở hữu hoặc quản trị viên (ADMIN) mới có quyền xóa.
     * <p>
     * Giải thích annotation:
     * {@code @Transactional}: Quản lý giao dịch xóa dữ liệu trong database.
     * </p>
     *
     * @param wishListId Mã ID của bản ghi trong bảng danh sách yêu thích.
     * @throws IllegalArgumentException Nếu không tìm thấy mục yêu thích theo ID.
     * @throws AccessDeniedException    Nếu người dùng hiện tại không phải chủ sở hữu và cũng không phải ADMIN.
     */
    @Transactional
    public void removeFromWishList(Long wishListId) {
        // Bước 1: Lấy người dùng hiện tại và tìm bản ghi mục yêu thích
        User currentUser = securityUtils.getCurrentUser();

        UserWishList item = userWishListRepository.findById(wishListId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy mục trong danh sách yêu thích với ID: " + wishListId));

        // Bước 2: Kiểm tra quyền xóa (phải là chủ sở hữu hoặc ADMIN)
        if (!item.getUser().getId().equals(currentUser.getId()) && currentUser.getRole() != Role.ADMIN) {
            throw new AccessDeniedException("Bạn không có quyền xóa mục yêu thích này");
        }

        // Bước 3: Xóa bản ghi khỏi database
        userWishListRepository.delete(item);
    }

    /**
     * Xóa một bộ phim khỏi danh sách yêu thích của người dùng đang đăng nhập dựa theo mã phim (movieId).
     * <p>
     * Giải thích annotation:
     * {@code @Transactional}: Quản lý giao dịch xóa dữ liệu theo userId và movieId.
     * </p>
     *
     * @param movieId Mã ID của bộ phim cần bỏ thích.
     * @throws IllegalArgumentException Nếu bộ phim này không có trong danh sách yêu thích của người dùng.
     */
    @Transactional
    public void removeMovieFromWishList(Long movieId) {
        // Bước 1: Lấy thông tin người dùng hiện tại
        User currentUser = securityUtils.getCurrentUser();

        // Bước 2: Kiểm tra phim có thực sự nằm trong danh sách yêu thích của người dùng không
        if (!userWishListRepository.existsByUserIdAndMovieId(currentUser.getId(), movieId)) {
            throw new IllegalArgumentException("Phim này không có trong danh sách yêu thích của bạn");
        }

        // Bước 3: Thực hiện xóa theo cặp userId và movieId
        userWishListRepository.deleteByUserIdAndMovieId(currentUser.getId(), movieId);
    }

    /**
     * Lấy toàn bộ danh sách phim yêu thích của người dùng đang đăng nhập.
     * <p>
     * Giải thích annotation:
     * {@code @Transactional(readOnly = true)}: Giao dịch chỉ đọc dữ liệu, tối ưu cho thao tác truy vấn.
     * </p>
     *
     * @return Danh sách các đối tượng {@link WishListResponse} của người dùng hiện tại.
     */
    @Transactional(readOnly = true)
    public List<WishListResponse> getMyWishList() {
        // Lấy người dùng hiện tại và chuyển đổi các mục yêu thích của họ sang DTO
        User currentUser = securityUtils.getCurrentUser();
        return userWishListRepository.findByUserId(currentUser.getId()).stream()
                .map(WishListResponse::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Kiểm tra xem một bộ phim có đang nằm trong danh sách yêu thích của người dùng hiện tại hay không.
     * <p>
     * Giải thích annotation:
     * {@code @Transactional(readOnly = true)}: Giao dịch chỉ đọc dữ liệu.
     * </p>
     *
     * @param movieId Mã ID của bộ phim cần kiểm tra.
     * @return {@code true} nếu đã có trong danh sách yêu thích, {@code false} nếu chưa có.
     */
    @Transactional(readOnly = true)
    public boolean isInWishList(Long movieId) {
        User currentUser = securityUtils.getCurrentUser();
        return userWishListRepository.existsByUserIdAndMovieId(currentUser.getId(), movieId);
    }

    /**
     * Lấy chi tiết một mục trong danh sách yêu thích theo ID.
     * Chỉ chủ sở hữu hoặc ADMIN mới được phép xem.
     * <p>
     * Giải thích annotation:
     * {@code @Transactional(readOnly = true)}: Giao dịch chỉ đọc dữ liệu.
     * </p>
     *
     * @param id Mã ID của mục yêu thích.
     * @return Đối tượng {@link WishListResponse} tương ứng.
     * @throws IllegalArgumentException Nếu không tìm thấy mục yêu thích.
     * @throws AccessDeniedException    Nếu người dùng không có quyền xem mục này.
     */
    @Transactional(readOnly = true)
    public WishListResponse getWishListById(Long id) {
        // Bước 1: Lấy người dùng hiện tại và tìm bản ghi theo ID
        User currentUser = securityUtils.getCurrentUser();

        UserWishList item = userWishListRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy mục yêu thích với ID: " + id));

        // Bước 2: Kiểm tra quyền truy cập (chủ sở hữu hoặc ADMIN)
        if (!item.getUser().getId().equals(currentUser.getId()) && currentUser.getRole() != Role.ADMIN) {
            throw new AccessDeniedException("Bạn không có quyền xem mục yêu thích này");
        }

        // Bước 3: Chuyển đổi sang DTO và trả về
        return WishListResponse.fromEntity(item);
    }
}
