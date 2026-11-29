package com.example.main.repository;

import com.example.main.entity.UserRating;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Giao diện truy xuất dữ liệu cho bảng Đánh giá phim của người dùng ({@link UserRating}).
 *
 * <p>Vị trí trong kiến trúc phân tầng (Entity → Repository → Service → Controller):
 * Lớp này thuộc tầng <b>Repository</b> (tầng truy xuất dữ liệu / Data Access Layer),
 * quản lý việc đọc, ghi, xóa và tính điểm trung bình các lượt đánh giá phim của người dùng trong database.
 *
 * <p>Giải thích kế thừa {@code JpaRepository<UserRating, Long>}:
 * Tự động cung cấp sẵn các phương thức CRUD cơ bản ({@code findAll}, {@code findById}, {@code save}, {@code delete})
 * mà không cần tự viết câu lệnh SQL. {@code UserRating} là thực thể được quản lý và {@code Long} là kiểu khóa chính.
 *
 * <p>Giải thích annotation trên interface:
 * <ul>
 *   <li>{@code @Repository}: Đánh dấu đây là lớp truy xuất dữ liệu từ database.</li>
 * </ul>
 */
@Repository
public interface UserRatingRepository extends JpaRepository<UserRating, Long> {

    /**
     * Tìm bản ghi đánh giá của một người dùng cụ thể đối với một bộ phim cụ thể.
     *
     * <p>Spring Data JPA tự động tạo truy vấn kiểm tra đồng thời {@code userId} và {@code movieId}.
     *
     * @param userId  Mã định danh (ID) của người dùng.
     * @param movieId Mã định danh (ID) của bộ phim.
     * @return Đối tượng {@link Optional} chứa {@link UserRating} nếu người dùng đã đánh giá phim này, hoặc rỗng nếu chưa.
     */
    Optional<UserRating> findByUserIdAndMovieId(Long userId, Long movieId);

    /**
     * Lấy danh sách tất cả các lượt đánh giá mà một người dùng đã thực hiện.
     *
     * <p>Spring Data JPA tự động tạo truy vấn lọc theo {@code userId}.
     *
     * @param userId Mã định danh (ID) của người dùng.
     * @return Danh sách các đánh giá ({@link UserRating}) của người dùng đó.
     */
    List<UserRating> findByUserId(Long userId);

    /**
     * Lấy danh sách tất cả các lượt đánh giá dành cho một bộ phim cụ thể.
     *
     * <p>Spring Data JPA tự động tạo truy vấn lọc theo {@code movieId}.
     *
     * @param movieId Mã định danh (ID) của bộ phim.
     * @return Danh sách các đánh giá ({@link UserRating}) của bộ phim đó.
     */
    List<UserRating> findByMovieId(Long movieId);

    /**
     * Kiểm tra xem người dùng đã từng đánh giá bộ phim này hay chưa.
     *
     * <p>Spring Data JPA tự động tạo truy vấn kiểm tra tồn tại từ tiền tố {@code existsBy...}.
     *
     * @param userId  Mã định danh (ID) của người dùng.
     * @param movieId Mã định danh (ID) của bộ phim.
     * @return {@code true} nếu đã có đánh giá, {@code false} nếu chưa đánh giá.
     */
    boolean existsByUserIdAndMovieId(Long userId, Long movieId);

    /**
     * Xóa lượt đánh giá của một người dùng đối với một bộ phim cụ thể.
     *
     * <p>Spring Data JPA tự động tạo câu lệnh xóa dựa trên tên hàm {@code deleteByUserIdAndMovieId}.
     *
     * @param userId  Mã định danh (ID) của người dùng.
     * @param movieId Mã định danh (ID) của bộ phim.
     */
    void deleteByUserIdAndMovieId(Long userId, Long movieId);

    /**
     * Xóa toàn bộ các lượt đánh giá của một bộ phim theo ID phim (thường dùng trước khi xóa bộ phim đó khỏi database).
     *
     * <p>Giải thích các annotation:
     * <ul>
     *   <li>{@code @org.springframework.data.jpa.repository.Modifying}: Báo cho Spring biết truy vấn này làm thay đổi dữ liệu (DELETE), không phải đọc dữ liệu.</li>
     *   <li>{@code @Query}: Câu truy vấn tùy chỉnh (JPQL) xóa tất cả đánh giá có {@code r.movie.id} khớp với tham số.</li>
     *   <li>{@code @Param("movieId")}: Gắn tham số {@code movieId} vào biến {@code :movieId} trong câu truy vấn.</li>
     * </ul>
     *
     * @param movieId Mã định danh (ID) của bộ phim cần xóa toàn bộ đánh giá.
     */
    @org.springframework.data.jpa.repository.Modifying
    @Query("DELETE FROM UserRating r WHERE r.movie.id = :movieId")
    void deleteByMovieId(@Param("movieId") Long movieId);

    /**
     * Tính điểm đánh giá trung bình của tất cả người dùng cho một bộ phim cụ thể.
     *
     * <p>Giải thích các annotation:
     * <ul>
     *   <li>{@code @Query}: Dùng hàm tổng hợp {@code AVG(r.rating)} trong JPQL để tính trung bình cộng cột {@code rating} của phim đó ngay tại database.</li>
     *   <li>{@code @Param("movieId")}: Gắn giá trị {@code movieId} vào biến {@code :movieId} trong câu truy vấn.</li>
     * </ul>
     *
     * @param movieId Mã định danh (ID) của bộ phim cần tính điểm trung bình.
     * @return Điểm trung bình dưới dạng số thực ({@link Double}), hoặc {@code null} nếu phim chưa có lượt đánh giá nào.
     */
    @Query("SELECT AVG(r.rating) FROM UserRating r WHERE r.movie.id = :movieId")
    Double getAverageRatingByMovieId(@Param("movieId") Long movieId);
}
