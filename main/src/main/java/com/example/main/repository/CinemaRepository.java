package com.example.main.repository;

import com.example.main.entity.Cinema;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Giao diện truy xuất dữ liệu cho bảng Rạp chiếu phim (Cinema) trong hệ thống quản lý rạp chiếu phim.
 *
 * <p>Vị trí trong kiến trúc phân tầng (Entity → Repository → Service → Controller):
 * Lớp này thuộc tầng <b>Repository</b> (tầng truy xuất dữ liệu / Data Access Layer),
 * thực hiện các thao tác đọc/ghi dữ liệu cho từng cơ sở rạp cụ thể ({@link Cinema}), ví dụ: CGV Vincom, Lotte Gò Vấp.
 *
 * <p>Giải thích kế thừa {@code JpaRepository<Cinema, Long>}:
 * Giúp có sẵn toàn bộ các phương thức CRUD cơ bản ({@code findAll}, {@code findById}, {@code save}, {@code delete})
 * mà không cần viết SQL thủ công. {@code Cinema} là thực thể quản lý và {@code Long} là kiểu dữ liệu khóa chính.
 *
 * <p>Giải thích annotation trên interface:
 * <ul>
 *   <li>{@code @Repository}: Đánh dấu đây là lớp truy xuất dữ liệu từ database.</li>
 * </ul>
 */
@Repository
public interface CinemaRepository extends JpaRepository<Cinema, Long> {

    /**
     * Lấy tất cả các rạp chiếu phim kèm theo thông tin hệ thống rạp chủ quản (ví dụ: CGV, Lotte, Galaxy),
     * đồng thời sắp xếp tăng dần theo tên hệ thống rạp trước rồi đến tên rạp.
     *
     * <p>Giải thích annotation:
     * <ul>
     *   <li>{@code @Query}: Khai báo câu truy vấn tùy chỉnh (JPQL) để lấy rạp và tải kèm luôn thông tin {@code system} qua {@code JOIN FETCH c.system} trong cùng một lần truy vấn database.</li>
     * </ul>
     *
     * @return Danh sách tất cả các rạp ({@link Cinema}) đã gắn kèm thông tin hệ thống rạp và được sắp xếp theo thứ tự bảng chữ cái.
     */
    @Query("SELECT c FROM Cinema c JOIN FETCH c.system ORDER BY c.system.name ASC, c.name ASC")
    List<Cinema> findAllWithSystem();

    /**
     * Lấy danh sách tất cả các rạp thuộc về một hệ thống rạp cụ thể (theo ID hệ thống rạp).
     *
     * <p>Spring Data JPA tự động phân tích tên hàm {@code findBySystemId} để sinh câu truy vấn lọc theo khóa ngoại trỏ tới hệ thống rạp.
     *
     * @param systemId Mã định danh (ID) của hệ thống rạp (ví dụ: ID của hệ thống CGV).
     * @return Danh sách các rạp ({@link Cinema}) thuộc hệ thống rạp đó.
     */
    List<Cinema> findBySystemId(Long systemId);

    /**
     * Kiểm tra xem trong cùng một hệ thống rạp đã tồn tại rạp có tên này hay chưa (KHÔNG phân biệt hoa/thường).
     *
     * <p>Hữu ích để tránh tạo trùng hai rạp cùng tên trong cùng một hệ thống (ví dụ cùng thuộc CGV).
     * Spring Data JPA tự động tạo truy vấn kiểm tra từ tên phương thức.
     *
     * @param name     Tên rạp cần kiểm tra.
     * @param systemId Mã định danh (ID) của hệ thống rạp chứa rạp đó.
     * @return {@code true} nếu đã tồn tại rạp trùng tên trong hệ thống này, ngược lại trả về {@code false}.
     */
    boolean existsByNameIgnoreCaseAndSystemId(String name, Long systemId);

    /**
     * Tìm một rạp cụ thể theo tên rạp (KHÔNG phân biệt hoa/thường) và theo ID của hệ thống rạp chủ quản.
     *
     * <p>Spring Data JPA tự động tạo câu truy vấn lọc đồng thời cả hai điều kiện: tên rạp và mã hệ thống rạp.
     *
     * @param name     Tên rạp cần tìm.
     * @param systemId Mã định danh (ID) của hệ thống rạp.
     * @return Đối tượng {@link Optional} chứa {@link Cinema} nếu tìm thấy, hoặc rỗng nếu không có rạp nào khớp.
     */
    Optional<Cinema> findByNameIgnoreCaseAndSystemId(String name, Long systemId);
}
