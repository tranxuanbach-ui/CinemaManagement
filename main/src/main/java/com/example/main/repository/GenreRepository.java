package com.example.main.repository;

import com.example.main.entity.Genre;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Giao diện truy xuất dữ liệu cho bảng Thể loại phim (Genre) trong hệ thống quản lý rạp chiếu phim.
 *
 * <p>Vị trí trong kiến trúc phân tầng (Entity → Repository → Service → Controller):
 * Lớp này thuộc tầng <b>Repository</b> (tầng truy xuất dữ liệu / Data Access Layer),
 * chịu trách nhiệm làm việc trực tiếp với bảng dữ liệu {@link Genre} trong database.
 *
 * <p>Giải thích kế thừa {@code JpaRepository<Genre, Long>}:
 * Tự động cung cấp sẵn các phương thức thao tác dữ liệu cơ bản (thêm, sửa, xóa, lấy tất cả, tìm theo ID)
 * mà không cần tự viết câu lệnh SQL. {@code Genre} là kiểu thực thể được quản lý và {@code Long} là kiểu khóa chính (id).
 *
 * <p>Giải thích annotation trên interface:
 * <ul>
 *   <li>{@code @Repository}: Đánh dấu đây là lớp truy xuất dữ liệu từ database để Spring Boot nhận diện và quản lý.</li>
 * </ul>
 */
@Repository
public interface GenreRepository extends JpaRepository<Genre, Long> {

    /**
     * Tìm kiếm một thể loại phim theo tên thể loại (ví dụ: "Hành động", "Kinh dị").
     *
     * <p>Spring Data JPA tự động tạo câu lệnh SQL tìm kiếm theo cột {@code name} dựa vào tên phương thức này.
     *
     * @param name Tên thể loại phim cần tìm.
     * @return Đối tượng {@link Optional} chứa {@link Genre} nếu tìm thấy, hoặc rỗng nếu không tồn tại.
     */
    Optional<Genre> findByName(String name);
}
