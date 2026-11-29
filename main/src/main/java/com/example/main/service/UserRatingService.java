package com.example.main.service;

import com.example.main.dto.RatingRequest;
import com.example.main.dto.RatingResponse;
import com.example.main.entity.Movie;
import com.example.main.entity.User;
import com.example.main.entity.UserRating;
import com.example.main.enums.Role;
import com.example.main.repository.MovieRepository;
import com.example.main.repository.UserRatingRepository;
import com.example.main.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Lớp dịch vụ (Service) xử lý toàn bộ nghiệp vụ liên quan đến việc người dùng chấm điểm / đánh giá phim (UserRating).
 * Ngoài chức năng thêm, sửa, xóa, xem đánh giá, lớp này còn tự động tính lại điểm trung bình của bộ phim mỗi khi có thay đổi.
 * <p>
 * Vị trí trong kiến trúc phân tầng:
 * Entity → Repository → <b>Service (lớp này)</b> → Controller.
 * </p>
 * <p>
 * Giải thích các annotation trên class:
 * <ul>
 *   <li>{@code @Service}: Đánh dấu lớp này là tầng xử lý nghiệp vụ trong Spring Boot.</li>
 *   <li>{@code @RequiredArgsConstructor}: Annotation của Lombok tự động tạo constructor chứa các trường {@code final} để Spring tiêm phụ thuộc tự động.</li>
 * </ul>
 * </p>
 */
@Service
@RequiredArgsConstructor
public class UserRatingService {

    /**
     * Đối tượng truy xuất bảng đánh giá phim của người dùng (UserRating) trong database.
     */
    private final UserRatingRepository userRatingRepository;

    /**
     * Đối tượng truy xuất bảng phim (Movie) trong database, dùng để kiểm tra phim tồn tại và cập nhật điểm trung bình của phim.
     */
    private final MovieRepository movieRepository;

    /**
     * Tiện ích bảo mật dùng để lấy thông tin tài khoản người dùng đang đăng nhập hiện tại.
     */
    private final SecurityUtils securityUtils;

    /**
     * Tạo mới một đánh giá phim hoặc cập nhật lại điểm nếu người dùng hiện tại đã từng đánh giá phim đó trước đây.
     * <p>
     * Giải thích annotation:
     * {@code @Transactional}: Đảm bảo việc lưu đánh giá và cập nhật lại điểm trung bình của phim diễn ra đồng bộ trong một giao dịch; nếu một bước lỗi sẽ hoàn tác toàn bộ.
     * </p>
     *
     * @param request Đối tượng {@link RatingRequest} chứa mã phim (movieId) và điểm số người dùng chấm (rating).
     * @return Đối tượng {@link RatingResponse} chứa thông tin đánh giá vừa lưu.
     * @throws IllegalArgumentException Nếu phim không tồn tại trong database.
     */
    @Transactional
    public RatingResponse createOrUpdateRating(RatingRequest request) {
        // Bước 1: Lấy thông tin người dùng đang đăng nhập
        User currentUser = securityUtils.getCurrentUser();

        // Bước 2: Kiểm tra phim cần đánh giá có tồn tại không
        Movie movie = movieRepository.findById(request.getMovieId())
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy phim với ID: " + request.getMovieId()));

        // Bước 3: Kiểm tra xem người dùng này đã từng đánh giá phim này chưa
        Optional<UserRating> existingRatingOpt = userRatingRepository.findByUserIdAndMovieId(currentUser.getId(), movie.getId());

        // Bước 4: Nếu đã có đánh giá thì cập nhật điểm mới, ngược lại thì tạo bản ghi đánh giá mới
        UserRating ratingToSave;
        if (existingRatingOpt.isPresent()) {
            ratingToSave = existingRatingOpt.get();
            ratingToSave.setRating(request.getRating());
        } else {
            ratingToSave = new UserRating(currentUser, movie, request.getRating());
        }

        // Bước 5: Lưu đánh giá vào database và tính lại điểm trung bình cho bộ phim
        UserRating saved = userRatingRepository.save(ratingToSave);
        updateMovieAverageRating(movie.getId());

        return RatingResponse.fromEntity(saved);
    }

    /**
     * Cập nhật điểm số của một đánh giá cụ thể theo ID của đánh giá.
     * Chỉ chủ sở hữu đánh giá hoặc quản trị viên (ADMIN) mới có quyền chỉnh sửa.
     * <p>
     * Giải thích annotation:
     * {@code @Transactional}: Đảm bảo việc sửa điểm và tính lại điểm trung bình phim diễn ra nhất quán.
     * </p>
     *
     * @param id        Mã ID của bản ghi đánh giá cần sửa.
     * @param newRating Điểm đánh giá mới (hợp lệ từ 0.0 đến 10.0).
     * @return Đối tượng {@link RatingResponse} sau khi cập nhật.
     * @throws IllegalArgumentException Nếu điểm không hợp lệ hoặc không tìm thấy đánh giá.
     * @throws AccessDeniedException    Nếu người dùng hiện tại không phải người tạo đánh giá và cũng không phải ADMIN.
     */
    @Transactional
    public RatingResponse updateRating(Long id, Double newRating) {
        // Bước 1: Kiểm tra tính hợp lệ của điểm số (phải nằm trong khoảng 0.0 đến 10.0)
        if (newRating == null || newRating < 0.0 || newRating > 10.0) {
            throw new IllegalArgumentException("Điểm đánh giá phải từ 0.0 đến 10.0");
        }

        // Bước 2: Lấy người dùng đang đăng nhập và tìm bản ghi đánh giá theo ID
        User currentUser = securityUtils.getCurrentUser();

        UserRating rating = userRatingRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy đánh giá với ID: " + id));

        // Bước 3: Kiểm tra quyền sở hữu (chỉ chính người tạo hoặc ADMIN mới được sửa)
        if (!rating.getUser().getId().equals(currentUser.getId()) && currentUser.getRole() != Role.ADMIN) {
            throw new AccessDeniedException("Bạn không có quyền chỉnh sửa đánh giá này");
        }

        // Bước 4: Cập nhật điểm mới, lưu xuống database và tính lại điểm trung bình của phim
        rating.setRating(newRating);
        UserRating saved = userRatingRepository.save(rating);

        updateMovieAverageRating(rating.getMovie().getId());

        return RatingResponse.fromEntity(saved);
    }

    /**
     * Xóa một đánh giá theo ID của bản ghi đánh giá.
     * Chỉ chủ sở hữu hoặc ADMIN mới có quyền xóa.
     * <p>
     * Giải thích annotation:
     * {@code @Transactional}: Đảm bảo xóa đánh giá và cập nhật lại điểm trung bình phim trong cùng một giao dịch.
     * </p>
     *
     * @param id Mã ID của đánh giá cần xóa.
     * @throws IllegalArgumentException Nếu không tìm thấy đánh giá.
     * @throws AccessDeniedException    Nếu người dùng không có quyền xóa đánh giá này.
     */
    @Transactional
    public void deleteRating(Long id) {
        // Bước 1: Lấy thông tin người dùng hiện tại và tìm đánh giá cần xóa
        User currentUser = securityUtils.getCurrentUser();

        UserRating rating = userRatingRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy đánh giá với ID: " + id));

        // Bước 2: Kiểm tra quyền xóa (chủ sở hữu hoặc ADMIN)
        if (!rating.getUser().getId().equals(currentUser.getId()) && currentUser.getRole() != Role.ADMIN) {
            throw new AccessDeniedException("Bạn không có quyền xóa đánh giá này");
        }

        // Bước 3: Lưu lại movieId trước khi xóa, tiến hành xóa và cập nhật lại điểm trung bình phim
        Long movieId = rating.getMovie().getId();
        userRatingRepository.delete(rating);

        updateMovieAverageRating(movieId);
    }

    /**
     * Xóa đánh giá của chính người dùng đang đăng nhập đối với một bộ phim cụ thể.
     * <p>
     * Giải thích annotation:
     * {@code @Transactional}: Thực hiện xóa và tính lại điểm trung bình phim trong cùng giao dịch.
     * </p>
     *
     * @param movieId Mã ID của bộ phim mà người dùng muốn gỡ bỏ đánh giá.
     * @throws IllegalArgumentException Nếu người dùng chưa từng đánh giá bộ phim này.
     */
    @Transactional
    public void deleteRatingByMovieId(Long movieId) {
        // Bước 1: Lấy thông tin người dùng đang đăng nhập
        User currentUser = securityUtils.getCurrentUser();

        // Bước 2: Tìm đánh giá của người dùng đối với phim này
        UserRating rating = userRatingRepository.findByUserIdAndMovieId(currentUser.getId(), movieId)
                .orElseThrow(() -> new IllegalArgumentException("Bạn chưa đánh giá phim này"));

        // Bước 3: Xóa đánh giá và cập nhật lại điểm trung bình của phim
        userRatingRepository.delete(rating);
        updateMovieAverageRating(movieId);
    }

    /**
     * Lấy danh sách tất cả các đánh giá mà người dùng đang đăng nhập đã thực hiện.
     * <p>
     * Giải thích annotation:
     * {@code @Transactional(readOnly = true)}: Giao dịch chỉ đọc dữ liệu.
     * </p>
     *
     * @return Danh sách {@link RatingResponse} của người dùng hiện tại.
     */
    @Transactional(readOnly = true)
    public List<RatingResponse> getMyRatings() {
        // Lấy người dùng hiện tại và truy vấn toàn bộ đánh giá của họ
        User currentUser = securityUtils.getCurrentUser();
        return userRatingRepository.findByUserId(currentUser.getId()).stream()
                .map(RatingResponse::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Lấy đánh giá của người dùng hiện tại đối với một bộ phim cụ thể.
     * <p>
     * Giải thích annotation:
     * {@code @Transactional(readOnly = true)}: Giao dịch chỉ đọc dữ liệu.
     * </p>
     *
     * @param movieId Mã ID của bộ phim cần kiểm tra.
     * @return Đối tượng {@link RatingResponse} nếu đã đánh giá, hoặc {@code null} nếu người dùng chưa đánh giá phim này.
     */
    @Transactional(readOnly = true)
    public RatingResponse getMyRatingForMovie(Long movieId) {
        // Lấy người dùng hiện tại và tìm đánh giá tương ứng với movieId
        User currentUser = securityUtils.getCurrentUser();
        return userRatingRepository.findByUserIdAndMovieId(currentUser.getId(), movieId)
                .map(RatingResponse::fromEntity)
                .orElse(null);
    }

    /**
     * Lấy tất cả đánh giá của mọi người dùng cho một bộ phim cụ thể.
     * <p>
     * Giải thích annotation:
     * {@code @Transactional(readOnly = true)}: Giao dịch chỉ đọc dữ liệu.
     * </p>
     *
     * @param movieId Mã ID của bộ phim cần xem danh sách đánh giá.
     * @return Danh sách {@link RatingResponse} thuộc về bộ phim đó.
     */
    @Transactional(readOnly = true)
    public List<RatingResponse> getRatingsByMovieId(Long movieId) {
        return userRatingRepository.findByMovieId(movieId).stream()
                .map(RatingResponse::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Lấy thông tin chi tiết một đánh giá theo ID. Yêu cầu người dùng phải đăng nhập.
     * <p>
     * Giải thích annotation:
     * {@code @Transactional(readOnly = true)}: Giao dịch chỉ đọc dữ liệu.
     * </p>
     *
     * @param id Mã ID của đánh giá cần xem.
     * @return Đối tượng {@link RatingResponse} tìm thấy.
     * @throws IllegalArgumentException Nếu không tìm thấy đánh giá có ID này.
     */
    @Transactional(readOnly = true)
    public RatingResponse getRatingById(Long id) {
        // Xác thực người dùng đã đăng nhập trước khi cho phép truy xuất
        securityUtils.getCurrentUser();
        return userRatingRepository.findById(id)
                .map(RatingResponse::fromEntity)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy đánh giá với ID: " + id));
    }

    /**
     * Tính toán lại và cập nhật điểm đánh giá trung bình cho một bộ phim.
     * Công thức tính bao gồm điểm mặc định ban đầu của phim (nếu có và > 0) cộng với toàn bộ điểm đánh giá hợp lệ (> 0) của người dùng,
     * sau đó làm tròn đến 1 chữ số thập phân.
     * <p>
     * Giải thích annotation:
     * {@code @Transactional}: Đảm bảo việc đọc danh sách điểm và lưu điểm trung bình mới vào bảng Movie là nhất quán.
     * </p>
     *
     * @param movieId Mã ID của bộ phim cần tính lại điểm trung bình.
     */
    @Transactional
    public void updateMovieAverageRating(Long movieId) {
        // Bước 1: Tìm phim theo ID; nếu phim không còn tồn tại thì dừng lại
        Movie movie = movieRepository.findById(movieId).orElse(null);
        if (movie == null) return;

        // Bước 2: Lấy tất cả các lượt đánh giá của người dùng cho phim này
        List<UserRating> ratings = userRatingRepository.findByMovieId(movieId);

        // Bước 3: Kiểm tra xem phim có điểm mặc định ban đầu hợp lệ (lớn hơn 0) hay không
        Double defaultRating = movie.getDefaultRating();
        boolean hasValidDefault = defaultRating != null && defaultRating > 0.0;

        double sum = 0.0;
        int count = 0;

        // Nếu có điểm mặc định hợp lệ, tính nó như một lượt điểm ban đầu
        if (hasValidDefault) {
            sum += defaultRating;
            count++;
        }

        // Bước 4: Cộng dồn tất cả điểm đánh giá hợp lệ (> 0.0) từ người dùng
        if (ratings != null && !ratings.isEmpty()) {
            for (UserRating ur : ratings) {
                if (ur.getRating() != null && ur.getRating() > 0.0) {
                    sum += ur.getRating();
                    count++;
                }
            }
        }

        // Bước 5: Tính trung bình và làm tròn 1 chữ số thập phân (ví dụ: 8.34 -> 8.3); nếu chưa có điểm nào thì gán 0.0
        if (count > 0) {
            double avg = sum / count;
            movie.setRating(Math.round(avg * 10.0) / 10.0);
        } else {
            movie.setRating(0.0);
        }

        // Bước 6: Lưu điểm trung bình mới vào bảng Movie
        movieRepository.save(movie);
    }
}
