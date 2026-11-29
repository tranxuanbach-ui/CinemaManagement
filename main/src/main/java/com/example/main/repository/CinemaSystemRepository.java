package com.example.main.repository;

import com.example.main.entity.CinemaSystem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Giao diện truy xuất dữ liệu cho bảng Hệ thống rạp chiếu phim (CinemaSystem),
 * ví dụ như: CGV, Lotte Cinema, Galaxy Cinema, BHD Star.
 *
 * <p>Vị trí trong kiến trúc phân tầng (Entity → Repository → Service → Controller):
 * Lớp này thuộc tầng <b>Repository</b> (tầng truy xuất dữ liệu / Data Access Layer),
 * đảm nhiệm việc đọc và ghi dữ liệu đối tượng {@link CinemaSystem} với database.
 *
 * <p>Giải thích kế thừa {@code JpaRepository<CinemaSystem, Long>}:
 * Spring Data JPA tự động cung cấp các hàm thêm/sửa/xóa/tìm kiếm cơ bản mà không cần tự viết SQL.
 * {@code CinemaSystem} là thực thể được quản lý, còn {@code Long} là kiểu dữ liệu của khóa chính (id).
 *
 * <p>Giải thích annotation trên interface:
 * <ul>
 *   <li>{@code @Repository}: Đánh dấu đây là lớp truy xuất dữ liệu từ database.</li>
 * </ul>
 */
@Repository
public interface CinemaSystemRepository extends JpaRepository<CinemaSystem, Long> {

    /**
     * Kiểm tra xem tên hệ thống rạp đã tồn tại trong database hay chưa (KHÔNG phân biệt chữ hoa/thường).
     *
     * <p>Dùng để kiểm tra trùng lặp trước khi tạo mới hệ thống rạp (ví dụ tránh tạo cả "CGV" và "cgv").
     * Spring Data JPA tự động sinh truy vấn từ tên phương thức.
     *
     * @param name Tên hệ thống rạp cần kiểm tra.
     * @return {@code true} nếu tên hệ thống rạp đã tồn tại, {@code false} nếu chưa có.
     */
    boolean existsByNameIgnoreCase(String name);

    /**
     * Tìm kiếm thông tin một hệ thống rạp theo tên (KHÔNG phân biệt chữ hoa/thường).
     *
     * <p>Spring Data JPA tự động tạo câu lệnh SQL tìm kiếm trên cột {@code name} của bảng hệ thống rạp.
     *
     * @param name Tên hệ thống rạp cần tìm.
     * @return Đối tượng {@link Optional} chứa {@link CinemaSystem} nếu tìm thấy, hoặc rỗng nếu không tìm thấy.
     */
    Optional<CinemaSystem> findByNameIgnoreCase(String name);
}
