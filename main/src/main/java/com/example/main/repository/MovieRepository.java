package com.example.main.repository;

import com.example.main.entity.Movie;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Giao diện truy xuất dữ liệu cho bảng Phim (Movie) trong hệ thống quản lý rạp chiếu phim.
 *
 * <p>Vị trí trong kiến trúc phân tầng (Entity → Repository → Service → Controller):
 * Lớp này thuộc tầng <b>Repository</b> (tầng truy xuất dữ liệu / Data Access Layer),
 * đóng vai trò làm cầu nối giao tiếp trực tiếp với cơ sở dữ liệu (database) cho đối tượng {@link Movie}.
 *
 * <p>Giải thích kế thừa {@code JpaRepository<Movie, Long>}:
 * Nhờ kế thừa {@code JpaRepository}, Spring Boot tự động cung cấp sẵn các thao tác
 * thêm, sửa, xóa, tìm kiếm cơ bản (như {@code findAll}, {@code findById}, {@code save}, {@code delete})
 * mà lập trình viên KHÔNG cần tự viết câu lệnh SQL.
 * Trong đó, {@code Movie} là thực thể (bảng) được quản lý, còn {@code Long} là kiểu dữ liệu của khóa chính (id).
 *
 * <p>Giải thích annotation trên interface:
 * <ul>
 *   <li>{@code @Repository}: Đánh dấu đây là lớp truy xuất dữ liệu từ database, giúp Spring quản lý và tự động tạo đối tượng thực thi khi chương trình chạy.</li>
 * </ul>
 */
@Repository
public interface MovieRepository extends JpaRepository<Movie, Long> {

    /**
     * Tìm kiếm một bộ phim theo tên phim, KHÔNG phân biệt chữ hoa hay chữ thường.
     *
     * <p>Spring Data JPA tự động dịch tên phương thức này thành câu truy vấn tìm theo cột {@code title}
     * (bỏ qua hoa/thường), không cần viết SQL thủ công.
     *
     * @param title Tên bộ phim cần tìm (ví dụ: "avengers" vẫn khớp với "Avengers").
     * @return Đối tượng {@link Optional} chứa {@link Movie} nếu tìm thấy, hoặc rỗng nếu không có phim nào khớp.
     */
    Optional<Movie> findByTitleIgnoreCase(String title);

    /**
     * Tìm kiếm một bộ phim theo tên phim chính xác (CÓ phân biệt chữ hoa, chữ thường).
     *
     * <p>Spring Data JPA tự động tạo truy vấn kiểm tra chính xác giá trị cột {@code title}.
     *
     * @param title Tên bộ phim cần tìm chính xác.
     * @return Đối tượng {@link Optional} chứa {@link Movie} nếu tìm thấy, hoặc rỗng nếu không có.
     */
    Optional<Movie> findByTitle(String title);

    /**
     * Kiểm tra xem trong database đã có phim nào mang tên này hay chưa (KHÔNG phân biệt hoa/thường).
     *
     * <p>Thường dùng trước khi thêm phim mới để tránh tạo trùng tên phim.
     * Spring Data JPA tự động sinh truy vấn đếm/kiểm tra tồn tại từ tiền tố {@code existsBy...}.
     *
     * @param title Tên bộ phim cần kiểm tra.
     * @return {@code true} nếu đã tồn tại phim có tên này, {@code false} nếu chưa có.
     */
    boolean existsByTitleIgnoreCase(String title);

    /**
     * Lấy danh sách toàn bộ phim kèm theo thông tin các thể loại (genres) của từng phim trong một lần truy vấn.
     *
     * <p>Giải thích annotation:
     * <ul>
     *   <li>{@code @Query}: Dùng để viết câu truy vấn tùy chỉnh (theo cú pháp JPQL - làm việc với tên lớp và thuộc tính Java thay vì tên bảng SQL).</li>
     * </ul>
     * Câu truy vấn dùng {@code LEFT JOIN FETCH m.genres} để tải luôn danh sách thể loại ngay lập tức
     * (tránh lỗi thiếu dữ liệu khi lấy danh sách lớn hoặc phải truy vấn lại nhiều lần),
     * kết hợp {@code DISTINCT} để loại bỏ các dòng phim bị lặp lại do một phim có nhiều thể loại.
     *
     * @return Danh sách ({@link List}) tất cả các bộ phim cùng thể loại tương ứng.
     */
    @Query("SELECT DISTINCT m FROM Movie m LEFT JOIN FETCH m.genres")
    List<Movie> findAllWithGenres();

    /**
     * Lấy danh sách các bộ phim được đánh giá cao nhất, có hỗ trợ giới hạn số lượng/phân trang.
     *
     * <p>Giải thích annotation:
     * <ul>
     *   <li>{@code @Query}: Khai báo câu truy vấn tùy chỉnh để sắp xếp phim theo điểm đánh giá giảm dần ({@code DESC}).</li>
     * </ul>
     * Hàm {@code COALESCE(m.rating, m.defaultRating, 0.0)} sẽ ưu tiên lấy điểm người dùng đánh giá ({@code rating});
     * nếu chưa có thì lấy điểm mặc định ({@code defaultRating}); nếu vẫn chưa có thì coi là {@code 0.0}.
     * Nếu hai phim bằng điểm nhau, phim có ngày phát hành ({@code releaseDate}) mới hơn sẽ được xếp trước.
     *
     * @param pageable Đối tượng quy định phân trang và giới hạn số lượng kết quả trả về (ví dụ: chỉ lấy Top 5 hoặc Top 10 phim).
     * @return Danh sách các bộ phim đứng đầu theo thứ tự điểm cao nhất.
     */
    @Query("SELECT m FROM Movie m ORDER BY COALESCE(m.rating, m.defaultRating, 0.0) DESC, m.releaseDate DESC")
    List<Movie> findTopRatedMovies(Pageable pageable);
}
