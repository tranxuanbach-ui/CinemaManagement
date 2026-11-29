package com.example.main.repository;

import com.example.main.entity.UserWishList;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Giao diện truy xuất dữ liệu cho bảng Danh sách phim yêu thích / muốn xem của người dùng ({@link UserWishList}).
 *
 * <p>Vị trí trong kiến trúc phân tầng (Entity → Repository → Service → Controller):
 * Lớp này thuộc tầng <b>Repository</b> (tầng truy xuất dữ liệu / Data Access Layer),
 * xử lý các thao tác thêm, kiểm tra, lấy danh sách và xóa phim khỏi danh sách yêu thích trong database.
 *
 * <p>Giải thích kế thừa {@code JpaRepository<UserWishList, Long>}:
 * Spring Data JPA tự động cung cấp các hàm CRUD cơ bản ({@code findAll}, {@code findById}, {@code save}, {@code delete})
 * mà không cần tự viết câu lệnh SQL. {@code UserWishList} là thực thể được quản lý và {@code Long} là kiểu khóa chính.
 *
 * <p>Giải thích annotation trên interface:
 * <ul>
 *   <li>{@code @Repository}: Đánh dấu đây là lớp truy xuất dữ liệu từ database.</li>
 * </ul>
 */
@Repository
public interface UserWishListRepository extends JpaRepository<UserWishList, Long> {

    /**
     * Tìm bản ghi danh sách yêu thích ứng với một người dùng và một bộ phim cụ thể.
     *
     * <p>Spring Data JPA tự động tạo truy vấn kiểm tra đồng thời {@code userId} và {@code movieId}.
     *
     * @param userId  Mã định danh (ID) của người dùng.
     * @param movieId Mã định danh (ID) của bộ phim.
     * @return Đối tượng {@link Optional} chứa {@link UserWishList} nếu phim có trong danh sách yêu thích, hoặc rỗng nếu không có.
     */
    Optional<UserWishList> findByUserIdAndMovieId(Long userId, Long movieId);

    /**
     * Lấy toàn bộ danh sách phim yêu thích của một người dùng cụ thể.
     *
     * <p>Spring Data JPA tự động tạo câu truy vấn lọc theo {@code userId}.
     *
     * @param userId Mã định danh (ID) của người dùng.
     * @return Danh sách các bản ghi {@link UserWishList} thuộc về người dùng đó.
     */
    List<UserWishList> findByUserId(Long userId);

    /**
     * Kiểm tra xem một bộ phim đã nằm trong danh sách yêu thích của người dùng hay chưa.
     *
     * <p>Spring Data JPA tự động tạo câu truy vấn kiểm tra tồn tại từ tiền tố {@code existsBy...}.
     *
     * @param userId  Mã định danh (ID) của người dùng.
     * @param movieId Mã định danh (ID) của bộ phim.
     * @return {@code true} nếu phim đã có trong danh sách yêu thích, {@code false} nếu chưa có.
     */
    boolean existsByUserIdAndMovieId(Long userId, Long movieId);

    /**
     * Xóa một bộ phim khỏi danh sách yêu thích của một người dùng.
     *
     * <p>Spring Data JPA tự động tạo câu lệnh xóa dựa theo tên phương thức {@code deleteByUserIdAndMovieId}.
     *
     * @param userId  Mã định danh (ID) của người dùng.
     * @param movieId Mã định danh (ID) của bộ phim cần bỏ khỏi danh sách yêu thích.
     */
    void deleteByUserIdAndMovieId(Long userId, Long movieId);

    /**
     * Xóa tất cả các bản ghi yêu thích liên quan đến một bộ phim (thường dùng khi xóa hẳn bộ phim đó khỏi hệ thống).
     *
     * <p>Giải thích các annotation:
     * <ul>
     *   <li>{@code @Modifying}: Báo cho Spring Data JPA biết đây là câu lệnh làm thay đổi dữ liệu (DELETE), không phải truy vấn đọc (SELECT).</li>
     *   <li>{@code @Query}: Câu truy vấn tùy chỉnh (JPQL) xóa tất cả mục yêu thích có {@code w.movie.id} khớp với tham số.</li>
     *   <li>{@code @Param("movieId")}: Gắn giá trị của tham số {@code movieId} vào biến {@code :movieId} trong câu truy vấn.</li>
     * </ul>
     *
     * @param movieId Mã định danh (ID) của bộ phim cần xóa khỏi danh sách yêu thích của mọi người dùng.
     */
    @Modifying
    @Query("DELETE FROM UserWishList w WHERE w.movie.id = :movieId")
    void deleteByMovieId(@Param("movieId") Long movieId);
}
