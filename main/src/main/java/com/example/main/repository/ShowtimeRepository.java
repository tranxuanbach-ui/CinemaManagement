package com.example.main.repository;

import com.example.main.entity.Showtime;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/**
 * Giao diện truy xuất dữ liệu cho bảng Suất chiếu / Lịch chiếu (Showtime) trong hệ thống quản lý rạp chiếu phim.
 *
 * <p>Vị trí trong kiến trúc phân tầng (Entity → Repository → Service → Controller):
 * Lớp này thuộc tầng <b>Repository</b> (tầng truy xuất dữ liệu / Data Access Layer),
 * đảm nhiệm việc tìm kiếm, lọc và xóa các suất chiếu phim ({@link Showtime}) trong database.
 *
 * <p>Giải thích kế thừa {@code JpaRepository<Showtime, Long>}:
 * Tự động cung cấp sẵn các thao tác thêm, sửa, xóa, tìm kiếm cơ bản mà không cần viết SQL thủ công.
 * {@code Showtime} là thực thể được quản lý và {@code Long} là kiểu khóa chính (id).
 *
 * <p>Giải thích annotation trên interface:
 * <ul>
 *   <li>{@code @Repository}: Đánh dấu đây là lớp truy xuất dữ liệu từ database.</li>
 * </ul>
 */
@Repository
public interface ShowtimeRepository extends JpaRepository<Showtime, Long> {

    /**
     * Lấy danh sách tất cả các suất chiếu của một bộ phim theo ID phim.
     *
     * <p>Spring Data JPA tự động tạo câu truy vấn SQL lọc theo {@code movieId}.
     *
     * @param movieId Mã định danh (ID) của bộ phim.
     * @return Danh sách các suất chiếu ({@link Showtime}) của bộ phim đó.
     */
    List<Showtime> findByMovieId(Long movieId);

    /**
     * Lấy danh sách tất cả các suất chiếu tại một rạp cụ thể theo ID rạp.
     *
     * <p>Spring Data JPA tự động tạo câu truy vấn lọc theo {@code cinemaId}.
     *
     * @param cinemaId Mã định danh (ID) của rạp chiếu phim.
     * @return Danh sách các suất chiếu ({@link Showtime}) tại rạp đó.
     */
    List<Showtime> findByCinemaId(Long cinemaId);

    /**
     * Lấy danh sách tất cả các suất chiếu diễn ra trong một ngày cụ thể.
     *
     * <p>Spring Data JPA tự động tạo câu truy vấn lọc theo ngày chiếu ({@code showDate}).
     *
     * @param showDate Ngày chiếu cần tìm (theo định dạng ngày {@link LocalDate}).
     * @return Danh sách các suất chiếu trong ngày đó.
     */
    List<Showtime> findByShowDate(LocalDate showDate);

    /**
     * Lấy danh sách các suất chiếu của một bộ phim trong một ngày cụ thể.
     *
     * <p>Spring Data JPA tự động tạo truy vấn kết hợp cả hai điều kiện: mã phim và ngày chiếu.
     *
     * @param movieId  Mã định danh (ID) của bộ phim.
     * @param showDate Ngày chiếu cần lọc.
     * @return Danh sách các suất chiếu thỏa mãn cả phim và ngày chiếu.
     */
    List<Showtime> findByMovieIdAndShowDate(Long movieId, LocalDate showDate);

    /**
     * Lấy danh sách các suất chiếu tại một rạp cụ thể trong một ngày cụ thể.
     *
     * <p>Spring Data JPA tự động tạo truy vấn kết hợp cả hai điều kiện: mã rạp và ngày chiếu.
     *
     * @param cinemaId Mã định danh (ID) của rạp chiếu phim.
     * @param showDate Ngày chiếu cần lọc.
     * @return Danh sách các suất chiếu tại rạp đó trong ngày đã chọn.
     */
    List<Showtime> findByCinemaIdAndShowDate(Long cinemaId, LocalDate showDate);

    /**
     * Lấy danh sách các suất chiếu lọc theo cả 3 tiêu chí: bộ phim, rạp chiếu và ngày chiếu.
     *
     * <p>Spring Data JPA tự động tạo câu truy vấn kết hợp cả 3 điều kiện {@code movieId}, {@code cinemaId}, {@code showDate}.
     *
     * @param movieId  Mã định danh (ID) của bộ phim.
     * @param cinemaId Mã định danh (ID) của rạp chiếu phim.
     * @param showDate Ngày chiếu cần lọc.
     * @return Danh sách các suất chiếu phù hợp với cả 3 điều kiện trên.
     */
    List<Showtime> findByMovieIdAndCinemaIdAndShowDate(Long movieId, Long cinemaId, LocalDate showDate);

    /**
     * Lấy danh sách suất chiếu thuộc một tập hợp các rạp (theo danh sách ID rạp),
     * đồng thời tải đầy đủ thông tin chi tiết liên quan: phim, thể loại phim, rạp và hệ thống rạp.
     *
     * <p>Giải thích các annotation:
     * <ul>
     *   <li>{@code @Query}: Câu truy vấn tùy chỉnh (JPQL) sử dụng {@code JOIN FETCH} để lấy sẵn các đối tượng liên quan
     *       (phim, thể loại, rạp, hệ thống rạp) trong một lần truy vấn, rồi sắp xếp theo ngày chiếu tăng dần và giờ chiếu tăng dần.</li>
     *   <li>{@code @Param("cinemaIds")}: Gắn danh sách ID rạp truyền vào biến {@code :cinemaIds} trong điều kiện {@code WHERE c.id IN :cinemaIds}.</li>
     * </ul>
     *
     * @param cinemaIds Danh sách các mã ID rạp cần lấy lịch chiếu.
     * @return Danh sách các suất chiếu ({@link Showtime}) đã kèm đầy đủ thông tin chi tiết và được sắp xếp theo thời gian.
     */
    @Query("SELECT DISTINCT s FROM Showtime s " +
            "JOIN FETCH s.movie m " +
            "LEFT JOIN FETCH m.genres " +
            "JOIN FETCH s.cinema c " +
            "JOIN FETCH c.system " +
            "WHERE c.id IN :cinemaIds " +
            "ORDER BY s.showDate ASC, s.showTime ASC")
    List<Showtime> findWithDetailsByCinemaIds(@Param("cinemaIds") List<Long> cinemaIds);

    /**
     * Xóa toàn bộ các suất chiếu của một bộ phim theo ID phim (thường dùng khi xóa phim khỏi hệ thống).
     *
     * <p>Giải thích các annotation:
     * <ul>
     *   <li>{@code @Modifying}: Báo cho Spring Data JPA biết đây là câu lệnh thay đổi dữ liệu (DELETE), không phải truy vấn đọc (SELECT).</li>
     *   <li>{@code @Query}: Câu truy vấn tùy chỉnh xóa tất cả suất chiếu có {@code s.movie.id} khớp với tham số.</li>
     *   <li>{@code @Param("movieId")}: Gắn giá trị {@code movieId} vào biến {@code :movieId} trong câu truy vấn.</li>
     * </ul>
     *
     * @param movieId Mã định danh (ID) của bộ phim cần xóa tất cả suất chiếu.
     */
    @Modifying
    @Query("DELETE FROM Showtime s WHERE s.movie.id = :movieId")
    void deleteByMovieId(@Param("movieId") Long movieId);
}
