package com.example.main.entity;

import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Set;

/**
 * Lớp thực thể (Entity) đại diện cho một thể loại phim trong hệ thống quản lý rạp chiếu phim
 * (ví dụ: Hành động, Tình cảm, Hoạt hình, Kinh dị...).
 * Mỗi đối tượng {@code Genre} tương ứng với một dòng trong bảng {@code genre} của cơ sở dữ liệu MySQL.
 *
 * <p>Kiến trúc tổng quan: <b>Entity</b> → Repository → Service → Controller.
 * Lớp này thuộc tầng <b>Entity</b> (tầng mô hình dữ liệu ánh xạ trực tiếp với bảng trong cơ sở dữ liệu).</p>
 *
 * <p>Giải thích các annotation trên lớp:</p>
 * <ul>
 *   <li>{@code @Entity}: Đánh dấu lớp này là một bảng dữ liệu được JPA quản lý.</li>
 *   <li>{@code @Table(name = "genre")}: Chỉ định tên bảng tương ứng trong cơ sở dữ liệu là {@code genre}.</li>
 * </ul>
 */
@Entity
@Table(name = "genre")
public class Genre {

    /**
     * Mã định danh duy nhất (khóa chính) của thể loại phim.
     * <ul>
     *   <li>{@code @Id}: Đánh dấu trường này là khóa chính (Primary Key) của bảng {@code genre}.</li>
     *   <li>{@code @GeneratedValue(strategy = GenerationType.IDENTITY)}: Cơ sở dữ liệu tự động tăng giá trị ID khi thêm thể loại mới.</li>
     * </ul>
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Tên của thể loại phim.
     * <ul>
     *   <li>{@code @Column(name = "name", length = 100, nullable = false, unique = true)}: Ánh xạ tới cột {@code name}, tối đa 100 ký tự, bắt buộc phải có giá trị (NOT NULL) và không được trùng lặp giữa các dòng (UNIQUE).</li>
     * </ul>
     */
    @Column(name = "name", length = 100, nullable = false, unique = true)
    private String name;

    /**
     * Tập hợp các bộ phim thuộc thể loại này.
     * <p>Quan hệ cơ sở dữ liệu: <b>N-N (Nhiều - Nhiều)</b> — một thể loại có nhiều phim, và một phim có nhiều thể loại.</p>
     * <ul>
     *   <li>{@code @ManyToMany(mappedBy = "genres")}: Đánh dấu phía nghịch đảo của quan hệ nhiều-nhiều với thực thể {@code Movie}. Thuộc tính {@code mappedBy = "genres"} cho biết bảng trung gian {@code movie_genre} đã được cấu hình ở trường {@code genres} bên lớp {@code Movie}, nên không cần khai báo lại {@code @JoinTable}.</li>
     * </ul>
     */
    @ManyToMany(mappedBy = "genres")
    private Set<Movie> movies = new HashSet<>();

    /**
     * Hàm khởi tạo mặc định không tham số, cần thiết để JPA/Hibernate khởi tạo đối tượng khi đọc dữ liệu từ database.
     */
    public Genre() {}

    /**
     * Hàm khởi tạo có tham số để tạo nhanh một thể loại mới kèm tên thể loại.
     *
     * @param name tên của thể loại phim cần tạo
     */
    public Genre(String name) {
        // Gán tên thể loại truyền vào cho thuộc tính name của đối tượng
        this.name = name;
    }

    /**
     * Lấy mã định danh (ID) của thể loại phim.
     *
     * @return mã ID của thể loại
     */
    public Long getId() { return id; }

    /**
     * Gán mã định danh (ID) cho thể loại phim.
     *
     * @param id mã ID cần gán
     */
    public void setId(Long id) { this.id = id; }

    /**
     * Lấy tên của thể loại phim.
     *
     * @return tên thể loại
     */
    public String getName() { return name; }

    /**
     * Gán tên cho thể loại phim.
     *
     * @param name tên thể loại mới
     */
    public void setName(String name) { this.name = name; }

    /**
     * Lấy tập hợp các bộ phim thuộc thể loại này.
     *
     * @return tập hợp {@code Set<Movie>}
     */
    public Set<Movie> getMovies() { return movies; }

    /**
     * Gán tập hợp các bộ phim thuộc thể loại này.
     *
     * @param movies tập hợp phim cần gán
     */
    public void setMovies(Set<Movie> movies) { this.movies = movies; }
}