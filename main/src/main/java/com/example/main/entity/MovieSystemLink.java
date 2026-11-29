package com.example.main.entity;

import jakarta.persistence.*;

/**
 * Lớp thực thể (Entity) đại diện cho liên kết (URL) trang chi tiết / đặt vé của một bộ phim
 * trên website của một hệ thống rạp cụ thể.
 * Lớp này đóng vai trò như bảng nối (có thêm thông tin {@code detail_link}) giữa bảng {@code movie} và {@code cinema_system}.
 * Mỗi đối tượng {@code MovieSystemLink} tương ứng với một dòng trong bảng {@code movie_system_link} của MySQL.
 *
 * <p>Kiến trúc tổng quan: <b>Entity</b> → Repository → Service → Controller.
 * Lớp này thuộc tầng <b>Entity</b> (tầng mô hình dữ liệu ánh xạ trực tiếp với bảng trong cơ sở dữ liệu).</p>
 *
 * <p>Giải thích các annotation trên lớp:</p>
 * <ul>
 *   <li>{@code @Entity}: Đánh dấu lớp này là một thực thể JPA ánh xạ tới 1 bảng trong cơ sở dữ liệu.</li>
 *   <li>{@code @Table(name = "movie_system_link", uniqueConstraints = @UniqueConstraint(columnNames = {"movie_id", "system_id"}))}:
 *       Chỉ định tên bảng là {@code movie_system_link}, đồng thời tạo ràng buộc duy nhất (Unique Constraint) trên cặp cột {@code (movie_id, system_id)} để đảm bảo một bộ phim chỉ có tối đa 1 liên kết cho mỗi hệ thống rạp.</li>
 * </ul>
 */
@Entity
@Table(
    name = "movie_system_link",
    uniqueConstraints = @UniqueConstraint(columnNames = {"movie_id", "system_id"})
)
public class MovieSystemLink {

    /**
     * Mã định danh duy nhất (khóa chính) của bản ghi liên kết.
     * <ul>
     *   <li>{@code @Id}: Đánh dấu trường này là khóa chính (Primary Key) của bảng {@code movie_system_link}.</li>
     *   <li>{@code @GeneratedValue(strategy = GenerationType.IDENTITY)}: MySQL tự động tăng giá trị ID khi thêm bản ghi mới.</li>
     * </ul>
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Bộ phim được gắn liên kết.
     * <p>Quan hệ cơ sở dữ liệu: <b>N-1 (Nhiều - Một)</b> — nhiều bản ghi liên kết (tại các hệ thống rạp khác nhau) có thể trỏ tới cùng một bộ phim.</p>
     * <ul>
     *   <li>{@code @ManyToOne(fetch = FetchType.LAZY)}: Quan hệ nhiều-một với {@code Movie}; chỉ tải dữ liệu phim từ database khi có lệnh truy cập vào trường này.</li>
     *   <li>{@code @JoinColumn(name = "movie_id", nullable = false)}: Khai báo cột khóa ngoại {@code movie_id} trong bảng {@code movie_system_link} trỏ tới bảng {@code movie}, bắt buộc không được null.</li>
     * </ul>
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "movie_id", nullable = false)
    private Movie movie;

    /**
     * Hệ thống rạp sở hữu đường dẫn chi tiết phim này.
     * <p>Quan hệ cơ sở dữ liệu: <b>N-1 (Nhiều - Một)</b> — một hệ thống rạp có thể có nhiều liên kết cho nhiều bộ phim khác nhau.</p>
     * <ul>
     *   <li>{@code @ManyToOne(fetch = FetchType.LAZY)}: Quan hệ nhiều-một với {@code CinemaSystem}; tải dữ liệu hệ thống rạp theo cơ chế lười (Lazy) để tối ưu hiệu năng.</li>
     *   <li>{@code @JoinColumn(name = "system_id", nullable = false)}: Khai báo cột khóa ngoại {@code system_id} trong bảng {@code movie_system_link} trỏ tới bảng {@code cinema_system}, không được để trống.</li>
     * </ul>
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "system_id", nullable = false)
    private CinemaSystem system;

    /**
     * Đường dẫn URL tới trang chi tiết hoặc trang đặt vé của bộ phim trên website hệ thống rạp.
     * <ul>
     *   <li>{@code @Column(name = "detail_link", length = 1000, nullable = false)}: Ánh xạ tới cột {@code detail_link}, độ dài tối đa 1000 ký tự và bắt buộc phải có giá trị (NOT NULL).</li>
     * </ul>
     */
    @Column(name = "detail_link", length = 1000, nullable = false)
    private String detailLink;

    /**
     * Hàm khởi tạo mặc định không tham số, bắt buộc để JPA/Hibernate khởi tạo đối tượng từ database.
     */
    public MovieSystemLink() {}

    /**
     * Hàm khởi tạo đầy đủ tham số để tạo nhanh một liên kết giữa bộ phim và hệ thống rạp.
     *
     * @param movie bộ phim cần liên kết
     * @param system hệ thống rạp tương ứng
     * @param detailLink đường dẫn URL chi tiết phim trên hệ thống rạp đó
     */
    public MovieSystemLink(Movie movie, CinemaSystem system, String detailLink) {
        // Bước 1: Gán đối tượng phim
        this.movie = movie;
        // Bước 2: Gán đối tượng hệ thống rạp
        this.system = system;
        // Bước 3: Gán đường dẫn URL chi tiết phim
        this.detailLink = detailLink;
    }

    /**
     * Lấy mã định danh (ID) của liên kết.
     *
     * @return mã ID của bản ghi liên kết
     */
    public Long getId() { return id; }

    /**
     * Gán mã định danh (ID) cho liên kết.
     *
     * @param id mã ID cần gán
     */
    public void setId(Long id) { this.id = id; }

    /**
     * Lấy đối tượng bộ phim của liên kết này.
     *
     * @return đối tượng {@code Movie}
     */
    public Movie getMovie() { return movie; }

    /**
     * Gán đối tượng bộ phim cho liên kết này.
     *
     * @param movie đối tượng {@code Movie} cần gán
     */
    public void setMovie(Movie movie) { this.movie = movie; }

    /**
     * Lấy đối tượng hệ thống rạp của liên kết này.
     *
     * @return đối tượng {@code CinemaSystem}
     */
    public CinemaSystem getSystem() { return system; }

    /**
     * Gán đối tượng hệ thống rạp cho liên kết này.
     *
     * @param system đối tượng {@code CinemaSystem} cần gán
     */
    public void setSystem(CinemaSystem system) { this.system = system; }

    /**
     * Lấy đường dẫn URL chi tiết của bộ phim trên hệ thống rạp.
     *
     * @return chuỗi URL trang chi tiết
     */
    public String getDetailLink() { return detailLink; }

    /**
     * Gán đường dẫn URL chi tiết của bộ phim trên hệ thống rạp.
     *
     * @param detailLink chuỗi URL trang chi tiết cần gán
     */
    public void setDetailLink(String detailLink) { this.detailLink = detailLink; }
}
