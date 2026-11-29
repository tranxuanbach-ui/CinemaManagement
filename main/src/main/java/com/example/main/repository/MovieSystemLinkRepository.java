package com.example.main.repository;

import com.example.main.entity.MovieSystemLink;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Giao diện truy xuất dữ liệu cho bảng Liên kết Phim và Hệ thống rạp ({@link MovieSystemLink}).
 * Bảng này lưu thông tin phim nào đang được phân phối/chiếu ở hệ thống rạp nào (ví dụ: phim A chiếu ở hệ thống CGV).
 *
 * <p>Vị trí trong kiến trúc phân tầng (Entity → Repository → Service → Controller):
 * Lớp này thuộc tầng <b>Repository</b> (tầng truy xuất dữ liệu / Data Access Layer),
 * làm việc trực tiếp với database để thêm, tìm kiếm hoặc xóa các liên kết giữa phim và hệ thống rạp.
 *
 * <p>Giải thích kế thừa {@code JpaRepository<MovieSystemLink, Long>}:
 * Tự động có sẵn các hàm CRUD cơ bản ({@code findAll}, {@code findById}, {@code save}, {@code delete}) mà không cần viết SQL.
 * {@code MovieSystemLink} là thực thể được quản lý và {@code Long} là kiểu khóa chính.
 *
 * <p>Giải thích annotation trên interface:
 * <ul>
 *   <li>{@code @Repository}: Đánh dấu đây là lớp truy xuất dữ liệu từ database.</li>
 * </ul>
 */
@Repository
public interface MovieSystemLinkRepository extends JpaRepository<MovieSystemLink, Long> {

    /**
     * Lấy danh sách tất cả các liên kết hệ thống rạp của một bộ phim cụ thể.
     *
     * <p>Spring Data JPA tự động tạo câu truy vấn lọc theo mã phim ({@code movieId}).
     *
     * @param movieId Mã định danh (ID) của bộ phim.
     * @return Danh sách các bản ghi {@link MovieSystemLink} gắn với bộ phim đó.
     */
    List<MovieSystemLink> findByMovieId(Long movieId);

    /**
     * Lấy danh sách tất cả các liên kết phim thuộc về một hệ thống rạp cụ thể.
     *
     * <p>Spring Data JPA tự động tạo câu truy vấn lọc theo mã hệ thống rạp ({@code systemId}).
     *
     * @param systemId Mã định danh (ID) của hệ thống rạp.
     * @return Danh sách các bản ghi {@link MovieSystemLink} thuộc hệ thống rạp đó.
     */
    List<MovieSystemLink> findBySystemId(Long systemId);

    /**
     * Tìm kiếm bản ghi liên kết cụ thể giữa một bộ phim và một hệ thống rạp.
     *
     * <p>Spring Data JPA tự động sinh truy vấn kiểm tra đồng thời {@code movieId} và {@code systemId}.
     *
     * @param movieId  Mã định danh (ID) của bộ phim.
     * @param systemId Mã định danh (ID) của hệ thống rạp.
     * @return Đối tượng {@link Optional} chứa {@link MovieSystemLink} nếu đã liên kết, hoặc rỗng nếu chưa có.
     */
    Optional<MovieSystemLink> findByMovieIdAndSystemId(Long movieId, Long systemId);

    /**
     * Kiểm tra xem một bộ phim đã được liên kết với một hệ thống rạp cụ thể hay chưa.
     *
     * <p>Spring Data JPA tự động sinh truy vấn kiểm tra tồn tại từ tiền tố {@code existsBy...}.
     *
     * @param movieId  Mã định danh (ID) của bộ phim.
     * @param systemId Mã định danh (ID) của hệ thống rạp.
     * @return {@code true} nếu liên kết đã tồn tại, {@code false} nếu chưa có.
     */
    boolean existsByMovieIdAndSystemId(Long movieId, Long systemId);

    /**
     * Xóa toàn bộ các bản ghi liên kết của một bộ phim khỏi database (thường gọi trước khi xóa hẳn bộ phim đó).
     *
     * <p>Giải thích các annotation:
     * <ul>
     *   <li>{@code @Modifying}: Báo cho Spring Data JPA biết câu truy vấn này làm thay đổi dữ liệu trong database (DELETE/UPDATE), không phải câu lệnh lấy dữ liệu (SELECT).</li>
     *   <li>{@code @Query}: Câu truy vấn tùy chỉnh (JPQL) để xóa trực tiếp các bản ghi có {@code l.movie.id} khớp với tham số truyền vào.</li>
     *   <li>{@code @Param("movieId")}: Gắn giá trị của tham số Java {@code movieId} vào biến {@code :movieId} trong câu truy vấn {@code @Query}.</li>
     * </ul>
     *
     * @param movieId Mã định danh (ID) của bộ phim cần xóa hết liên kết.
     */
    @Modifying
    @Query("DELETE FROM MovieSystemLink l WHERE l.movie.id = :movieId")
    void deleteByMovieId(@Param("movieId") Long movieId);
}
