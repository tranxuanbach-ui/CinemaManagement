package com.example.main.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Lớp thực thể (Entity) đại diện cho một suất chiếu phim cụ thể tại một rạp vào ngày và giờ nhất định.
 * Mỗi đối tượng {@code Showtime} tương ứng với một dòng trong bảng {@code showtime} của cơ sở dữ liệu MySQL.
 *
 * <p>Kiến trúc tổng quan: <b>Entity</b> → Repository → Service → Controller.
 * Lớp này thuộc tầng <b>Entity</b> (tầng mô hình dữ liệu ánh xạ trực tiếp với bảng trong cơ sở dữ liệu).</p>
 *
 * <p>Giải thích các annotation trên lớp:</p>
 * <ul>
 *   <li>{@code @Entity}: Đánh dấu lớp này là một thực thể JPA, tương ứng với 1 bảng trong database.</li>
 *   <li>{@code @Table(name = "showtime")}: Chỉ định tên bảng trong cơ sở dữ liệu là {@code showtime}.</li>
 * </ul>
 */
@Entity
@Table(name = "showtime")
public class Showtime {

    /**
     * Mã định danh duy nhất (khóa chính) của suất chiếu.
     * <ul>
     *   <li>{@code @Id}: Đánh dấu trường này là khóa chính (Primary Key) của bảng {@code showtime}.</li>
     *   <li>{@code @GeneratedValue(strategy = GenerationType.IDENTITY)}: Cơ sở dữ liệu tự động tăng giá trị ID khi thêm suất chiếu mới.</li>
     * </ul>
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Bộ phim được chiếu trong suất chiếu này.
     * <p>Quan hệ cơ sở dữ liệu: <b>N-1 (Nhiều - Một)</b> — nhiều suất chiếu có thể chiếu cùng một bộ phim.</p>
     * <ul>
     *   <li>{@code @ManyToOne(fetch = FetchType.LAZY)}: Quan hệ nhiều-một với {@code Movie}; chỉ tải dữ liệu phim từ database khi cần sử dụng để tránh truy vấn dư thừa.</li>
     *   <li>{@code @JoinColumn(name = "movie_id", nullable = false)}: Khai báo cột khóa ngoại {@code movie_id} trong bảng {@code showtime} trỏ tới bảng {@code movie}, không được để trống (NOT NULL).</li>
     * </ul>
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "movie_id", nullable = false)
    private Movie movie;

    /**
     * Rạp chiếu phim nơi suất chiếu diễn ra.
     * <p>Quan hệ cơ sở dữ liệu: <b>N-1 (Nhiều - Một)</b> — một rạp có thể tổ chức nhiều suất chiếu khác nhau.</p>
     * <ul>
     *   <li>{@code @ManyToOne(fetch = FetchType.LAZY)}: Quan hệ nhiều-một với {@code Cinema}; thông tin rạp được tải theo cơ chế lười (Lazy) khi code truy cập tới.</li>
     *   <li>{@code @JoinColumn(name = "cinema_id", nullable = false)}: Khai báo cột khóa ngoại {@code cinema_id} trong bảng {@code showtime} trỏ tới bảng {@code cinema}, bắt buộc phải có giá trị (NOT NULL).</li>
     * </ul>
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cinema_id", nullable = false)
    private Cinema cinema;

    /**
     * Ngày chiếu của suất chiếu (ví dụ: 2026-11-30).
     * <ul>
     *   <li>{@code @Column(name = "show_date", nullable = false)}: Ánh xạ tới cột {@code show_date} và không được phép null.</li>
     * </ul>
     */
    @Column(name = "show_date", nullable = false)
    private LocalDate showDate;

    /**
     * Giờ bắt đầu của suất chiếu (ví dụ: 19:30).
     * <ul>
     *   <li>{@code @Column(name = "show_time", nullable = false)}: Ánh xạ tới cột {@code show_time} và bắt buộc phải có giá trị.</li>
     * </ul>
     */
    @Column(name = "show_time", nullable = false)
    private LocalTime showTime;

    /**
     * Phiên bản / định dạng chiếu của suất chiếu (ví dụ: "2D Phụ đề", "2D Lồng tiếng", "3D", "IMAX").
     * <ul>
     *   <li>{@code @Column(name = "movie_version", length = 50, nullable = false)}: Ánh xạ tới cột {@code movie_version}, độ dài tối đa 50 ký tự và không được để trống.</li>
     * </ul>
     */
    @Column(name = "movie_version", length = 50, nullable = false)
    private String movieVersion;

    /**
     * Hàm khởi tạo mặc định không tham số, bắt buộc để JPA/Hibernate khởi tạo đối tượng từ database.
     */
    public Showtime() {}

    /**
     * Lấy mã định danh (ID) của suất chiếu.
     *
     * @return mã ID của suất chiếu
     */
    public Long getId() { return id; }

    /**
     * Gán mã định danh (ID) cho suất chiếu.
     *
     * @param id mã ID cần gán
     */
    public void setId(Long id) { this.id = id; }

    /**
     * Lấy bộ phim được chiếu trong suất chiếu này.
     *
     * @return đối tượng {@code Movie}
     */
    public Movie getMovie() { return movie; }

    /**
     * Gán bộ phim cho suất chiếu này.
     *
     * @param movie đối tượng {@code Movie} cần gán
     */
    public void setMovie(Movie movie) { this.movie = movie; }

    /**
     * Lấy rạp diễn ra suất chiếu này.
     *
     * @return đối tượng {@code Cinema}
     */
    public Cinema getCinema() { return cinema; }

    /**
     * Gán rạp cho suất chiếu này.
     *
     * @param cinema đối tượng {@code Cinema} cần gán
     */
    public void setCinema(Cinema cinema) { this.cinema = cinema; }

    /**
     * Lấy ngày chiếu của suất chiếu.
     *
     * @return ngày chiếu ({@code LocalDate})
     */
    public LocalDate getShowDate() { return showDate; }

    /**
     * Gán ngày chiếu cho suất chiếu.
     *
     * @param showDate ngày chiếu cần gán
     */
    public void setShowDate(LocalDate showDate) { this.showDate = showDate; }

    /**
     * Lấy giờ bắt đầu của suất chiếu.
     *
     * @return giờ chiếu ({@code LocalTime})
     */
    public LocalTime getShowTime() { return showTime; }

    /**
     * Gán giờ bắt đầu cho suất chiếu.
     *
     * @param showTime giờ chiếu cần gán
     */
    public void setShowTime(LocalTime showTime) { this.showTime = showTime; }

    /**
     * Lấy định dạng / phiên bản chiếu của suất chiếu.
     *
     * @return chuỗi mô tả phiên bản phim (ví dụ: 2D Phụ đề)
     */
    public String getMovieVersion() { return movieVersion; }

    /**
     * Gán định dạng / phiên bản chiếu cho suất chiếu.
     *
     * @param movieVersion chuỗi mô tả phiên bản phim cần gán
     */
    public void setMovieVersion(String movieVersion) { this.movieVersion = movieVersion; }
}