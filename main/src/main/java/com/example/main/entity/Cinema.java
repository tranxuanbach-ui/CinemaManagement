package com.example.main.entity;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Lớp thực thể (Entity) đại diện cho một rạp chiếu phim cụ thể (chi nhánh rạp, ví dụ: "CGV Vincom Bà Triệu", "Lotte Cầu Giấy").
 * Mỗi đối tượng {@code Cinema} tương ứng với một dòng trong bảng {@code cinema} của cơ sở dữ liệu MySQL.
 *
 * <p>Kiến trúc tổng quan: <b>Entity</b> → Repository → Service → Controller.
 * Lớp này thuộc tầng <b>Entity</b> (tầng mô hình dữ liệu ánh xạ trực tiếp với bảng trong cơ sở dữ liệu).</p>
 *
 * <p>Giải thích các annotation trên lớp:</p>
 * <ul>
 *   <li>{@code @Entity}: Đánh dấu lớp này là một thực thể JPA, tương ứng với 1 bảng trong database.</li>
 *   <li>{@code @Table(name = "cinema")}: Chỉ định tên bảng trong cơ sở dữ liệu là {@code cinema}.</li>
 * </ul>
 */
@Entity
@Table(name = "cinema")
public class Cinema {

    /**
     * Mã định danh duy nhất (khóa chính) của rạp chiếu phim.
     * <ul>
     *   <li>{@code @Id}: Đánh dấu trường này là khóa chính (Primary Key) của bảng {@code cinema}.</li>
     *   <li>{@code @GeneratedValue(strategy = GenerationType.IDENTITY)}: Giá trị ID do MySQL tự động tăng khi thêm rạp mới.</li>
     * </ul>
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Hệ thống rạp (chuỗi rạp) mà rạp chiếu này trực thuộc (ví dụ: CGV, Lotte Cinema, Galaxy, BHD...).
     * <p>Quan hệ cơ sở dữ liệu: <b>N-1 (Nhiều - Một)</b> — nhiều chi nhánh rạp thuộc về một hệ thống rạp.</p>
     * <ul>
     *   <li>{@code @ManyToOne(fetch = FetchType.LAZY)}: Khai báo nhiều {@code Cinema} liên kết tới một {@code CinemaSystem}. {@code FetchType.LAZY} giúp chỉ tải thông tin hệ thống rạp khi thực sự cần truy cập.</li>
     *   <li>{@code @JoinColumn(name = "system_id", nullable = false)}: Chỉ định cột khóa ngoại tên {@code system_id} trong bảng {@code cinema} trỏ tới khóa chính của bảng {@code cinema_system}, và bắt buộc phải có giá trị (NOT NULL).</li>
     * </ul>
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "system_id", nullable = false)
    private CinemaSystem system;

    /**
     * Tên của rạp chiếu phim cụ thể.
     * <ul>
     *   <li>{@code @Column(name = "name", length = 255, nullable = false)}: Ánh xạ tới cột {@code name}, tối đa 255 ký tự và không được để trống (NOT NULL).</li>
     * </ul>
     */
    @Column(name = "name", length = 255, nullable = false)
    private String name;

    /**
     * Danh sách các suất chiếu diễn ra tại rạp này.
     * <p>Quan hệ cơ sở dữ liệu: <b>1-N (Một - Nhiều)</b> — một rạp có thể tổ chức nhiều suất chiếu phim.</p>
     * <ul>
     *   <li>{@code @OneToMany(mappedBy = "cinema")}: Quan hệ 1-N với thực thể {@code Showtime}, trong đó trường {@code cinema} bên {@code Showtime} là nơi giữ khóa ngoại {@code cinema_id}.</li>
     *   <li>{@code cascade = CascadeType.ALL}: Thao tác lưu, cập nhật hay xóa rạp sẽ tự động lan truyền xuống danh sách suất chiếu của rạp đó.</li>
     *   <li>{@code orphanRemoval = true}: Nếu một suất chiếu bị xóa khỏi danh sách {@code showtimes} của rạp, bản ghi suất chiếu đó cũng bị xóa khỏi database.</li>
     * </ul>
     */
    @OneToMany(mappedBy = "cinema", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Showtime> showtimes = new ArrayList<>();

    /**
     * Hàm khởi tạo mặc định không tham số, bắt buộc để JPA/Hibernate khởi tạo đối tượng từ database.
     */
    public Cinema() {}

    /**
     * Lấy mã định danh (ID) của rạp chiếu phim.
     *
     * @return mã ID của rạp
     */
    public Long getId() { return id; }

    /**
     * Gán mã định danh (ID) cho rạp chiếu phim.
     *
     * @param id mã ID cần gán
     */
    public void setId(Long id) { this.id = id; }

    /**
     * Lấy thông tin hệ thống rạp mà rạp này trực thuộc.
     *
     * @return đối tượng {@code CinemaSystem}
     */
    public CinemaSystem getSystem() { return system; }

    /**
     * Gán hệ thống rạp chủ quản cho rạp chiếu này.
     *
     * @param system đối tượng {@code CinemaSystem} cần gán
     */
    public void setSystem(CinemaSystem system) { this.system = system; }

    /**
     * Lấy tên của rạp chiếu phim.
     *
     * @return tên rạp
     */
    public String getName() { return name; }

    /**
     * Gán tên cho rạp chiếu phim.
     *
     * @param name tên rạp mới
     */
    public void setName(String name) { this.name = name; }

    /**
     * Lấy danh sách các suất chiếu tại rạp này.
     *
     * @return danh sách {@code List<Showtime>}
     */
    public List<Showtime> getShowtimes() { return showtimes; }

    /**
     * Gán danh sách các suất chiếu cho rạp này.
     *
     * @param showtimes danh sách suất chiếu cần gán
     */
    public void setShowtimes(List<Showtime> showtimes) { this.showtimes = showtimes; }
}
