package com.example.main.entity;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Lớp thực thể (Entity) đại diện cho một hệ thống / thương hiệu rạp chiếu phim (ví dụ: CGV, Lotte Cinema, BHD Star, Galaxy...).
 * Mỗi đối tượng {@code CinemaSystem} tương ứng với một dòng trong bảng {@code cinema_system} của cơ sở dữ liệu MySQL.
 *
 * <p>Kiến trúc tổng quan: <b>Entity</b> → Repository → Service → Controller.
 * Lớp này thuộc tầng <b>Entity</b> (tầng mô hình dữ liệu ánh xạ trực tiếp với bảng trong cơ sở dữ liệu).</p>
 *
 * <p>Giải thích các annotation trên lớp:</p>
 * <ul>
 *   <li>{@code @Entity}: Đánh dấu lớp này là một thực thể JPA, tương ứng với 1 bảng trong cơ sở dữ liệu.</li>
 *   <li>{@code @Table(name = "cinema_system")}: Chỉ định tên bảng trong cơ sở dữ liệu là {@code cinema_system}.</li>
 * </ul>
 */
@Entity
@Table(name = "cinema_system")
public class CinemaSystem {

    /**
     * Mã định danh duy nhất (khóa chính) của hệ thống rạp.
     * <ul>
     *   <li>{@code @Id}: Đánh dấu trường này là khóa chính (Primary Key) của bảng {@code cinema_system}.</li>
     *   <li>{@code @GeneratedValue(strategy = GenerationType.IDENTITY)}: Giá trị ID do MySQL tự động tăng khi thêm hệ thống rạp mới.</li>
     * </ul>
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Tên thương hiệu của hệ thống rạp chiếu phim.
     * <ul>
     *   <li>{@code @Column(name = "name", length = 100, nullable = false, unique = true)}: Ánh xạ tới cột {@code name}, tối đa 100 ký tự, không được để trống (NOT NULL) và không được trùng tên giữa các hệ thống rạp (UNIQUE).</li>
     * </ul>
     */
    @Column(name = "name", length = 100, nullable = false, unique = true)
    private String name;

    /**
     * Danh sách các rạp chiếu (chi nhánh) thuộc hệ thống rạp này.
     * <p>Quan hệ cơ sở dữ liệu: <b>1-N (Một - Nhiều)</b> — một hệ thống rạp có nhiều rạp con trực thuộc.</p>
     * <ul>
     *   <li>{@code @OneToMany(mappedBy = "system")}: Khai báo phía "Một" trong quan hệ 1-N với thực thể {@code Cinema}; khóa ngoại {@code system_id} được lưu ở bảng {@code cinema} thông qua trường {@code system}.</li>
     *   <li>{@code cascade = CascadeType.ALL}: Mọi thao tác thêm/sửa/xóa trên {@code CinemaSystem} sẽ tự động áp dụng xuống các {@code Cinema} thuộc hệ thống đó.</li>
     *   <li>{@code orphanRemoval = true}: Nếu một rạp con bị loại bỏ khỏi danh sách {@code cinemas}, bản ghi của rạp đó trong database cũng sẽ bị xóa.</li>
     * </ul>
     */
    @OneToMany(mappedBy = "system", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Cinema> cinemas = new ArrayList<>();

    /**
     * Danh sách các liên kết dẫn tới trang chi tiết phim trên website của hệ thống rạp này.
     * <p>Quan hệ cơ sở dữ liệu: <b>1-N (Một - Nhiều)</b> — một hệ thống rạp có nhiều đường dẫn chi tiết ứng với từng bộ phim đang chiếu.</p>
     * <ul>
     *   <li>{@code @OneToMany(mappedBy = "system", cascade = CascadeType.ALL, orphanRemoval = true)}: Quan hệ 1-N với thực thể {@code MovieSystemLink}; trường {@code system} bên {@code MovieSystemLink} quản lý khóa ngoại {@code system_id}. Khi xóa hệ thống rạp, các liên kết phim tương ứng cũng bị xóa theo.</li>
     * </ul>
     */
    @OneToMany(mappedBy = "system", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MovieSystemLink> movieLinks = new ArrayList<>();

    /**
     * Hàm khởi tạo mặc định không tham số, cần thiết để JPA/Hibernate khởi tạo đối tượng từ cơ sở dữ liệu.
     */
    public CinemaSystem() {}

    /**
     * Hàm khởi tạo có tham số để tạo nhanh một hệ thống rạp mới với tên cho trước.
     *
     * @param name tên của hệ thống rạp
     */
    public CinemaSystem(String name) {
        // Gán tên hệ thống rạp truyền vào cho thuộc tính name
        this.name = name;
    }

    /**
     * Lấy mã định danh (ID) của hệ thống rạp.
     *
     * @return mã ID của hệ thống rạp
     */
    public Long getId() { return id; }

    /**
     * Gán mã định danh (ID) cho hệ thống rạp.
     *
     * @param id mã ID cần gán
     */
    public void setId(Long id) { this.id = id; }

    /**
     * Lấy tên của hệ thống rạp.
     *
     * @return tên hệ thống rạp
     */
    public String getName() { return name; }

    /**
     * Gán tên cho hệ thống rạp.
     *
     * @param name tên hệ thống rạp mới
     */
    public void setName(String name) { this.name = name; }

    /**
     * Lấy danh sách các chi nhánh rạp thuộc hệ thống rạp này.
     *
     * @return danh sách {@code List<Cinema>}
     */
    public List<Cinema> getCinemas() { return cinemas; }

    /**
     * Gán danh sách các chi nhánh rạp cho hệ thống rạp này.
     *
     * @param cinemas danh sách rạp cần gán
     */
    public void setCinemas(List<Cinema> cinemas) { this.cinemas = cinemas; }

    /**
     * Lấy danh sách các liên kết trang chi tiết phim thuộc hệ thống rạp này.
     *
     * @return danh sách {@code List<MovieSystemLink>}
     */
    public List<MovieSystemLink> getMovieLinks() { return movieLinks; }

    /**
     * Gán danh sách các liên kết trang chi tiết phim cho hệ thống rạp này.
     *
     * @param movieLinks danh sách liên kết cần gán
     */
    public void setMovieLinks(List<MovieSystemLink> movieLinks) { this.movieLinks = movieLinks; }
}
