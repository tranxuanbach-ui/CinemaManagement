package com.example.main.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * Lớp thực thể (Entity) đại diện cho một lượt đánh giá (chấm điểm) của người dùng đối với một bộ phim.
 * Mỗi đối tượng {@code UserRating} tương ứng với một dòng trong bảng {@code user_rating} của cơ sở dữ liệu MySQL.
 *
 * <p>Kiến trúc tổng quan: <b>Entity</b> → Repository → Service → Controller.
 * Lớp này thuộc tầng <b>Entity</b> (tầng mô hình dữ liệu ánh xạ trực tiếp với bảng trong cơ sở dữ liệu).</p>
 *
 * <p>Giải thích các annotation trên lớp:</p>
 * <ul>
 *   <li>{@code @Entity}: Đánh dấu lớp này là một thực thể JPA ánh xạ tới 1 bảng trong database.</li>
 *   <li>{@code @Table(name = "user_rating", uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "movie_id"}))}:
 *       Chỉ định tên bảng là {@code user_rating} và đặt ràng buộc duy nhất trên cặp cột {@code (user_id, movie_id)} để mỗi người dùng chỉ được đánh giá mỗi bộ phim 1 lần (nếu đánh giá lại sẽ cập nhật bản ghi cũ).</li>
 * </ul>
 */
@Entity
@Table(
    name = "user_rating",
    uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "movie_id"})
)
public class UserRating {

    /**
     * Mã định danh duy nhất (khóa chính) của bản ghi đánh giá.
     * <ul>
     *   <li>{@code @Id}: Đánh dấu trường này là khóa chính (Primary Key) của bảng {@code user_rating}.</li>
     *   <li>{@code @GeneratedValue(strategy = GenerationType.IDENTITY)}: MySQL tự động tăng giá trị ID khi thêm lượt đánh giá mới.</li>
     * </ul>
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Người dùng đã thực hiện đánh giá bộ phim này.
     * <p>Quan hệ cơ sở dữ liệu: <b>N-1 (Nhiều - Một)</b> — một người dùng có thể có nhiều lượt đánh giá cho nhiều phim khác nhau.</p>
     * <ul>
     *   <li>{@code @ManyToOne(fetch = FetchType.LAZY)}: Quan hệ nhiều-một với {@code User}; chỉ tải dữ liệu người dùng khi thực sự truy cập vào trường này.</li>
     *   <li>{@code @JoinColumn(name = "user_id", nullable = false)}: Khai báo cột khóa ngoại {@code user_id} trong bảng {@code user_rating} trỏ tới bảng {@code users}, bắt buộc không được null.</li>
     * </ul>
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    /**
     * Bộ phim được người dùng đánh giá.
     * <p>Quan hệ cơ sở dữ liệu: <b>N-1 (Nhiều - Một)</b> — một bộ phim có thể nhận nhiều lượt đánh giá từ nhiều người dùng.</p>
     * <ul>
     *   <li>{@code @ManyToOne(fetch = FetchType.LAZY)}: Quan hệ nhiều-một với {@code Movie}; chỉ tải dữ liệu phim khi cần thiết.</li>
     *   <li>{@code @JoinColumn(name = "movie_id", nullable = false)}: Khai báo cột khóa ngoại {@code movie_id} trong bảng {@code user_rating} trỏ tới bảng {@code movie}, bắt buộc không được null.</li>
     * </ul>
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "movie_id", nullable = false)
    private Movie movie;

    /**
     * Số điểm đánh giá mà người dùng chấm cho bộ phim.
     * <ul>
     *   <li>{@code @Column(name = "rating", nullable = false)}: Ánh xạ tới cột {@code rating} và bắt buộc phải có giá trị (NOT NULL).</li>
     * </ul>
     */
    @Column(name = "rating", nullable = false)
    private Double rating;

    /**
     * Thời điểm người dùng tạo đánh giá lần đầu.
     * <ul>
     *   <li>{@code @Column(name = "created_at", nullable = false, updatable = false)}: Ánh xạ tới cột {@code created_at}, không được null và không bị ghi đè khi cập nhật bản ghi.</li>
     * </ul>
     */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * Thời điểm người dùng chỉnh sửa (cập nhật) lại điểm đánh giá gần nhất.
     * <ul>
     *   <li>{@code @Column(name = "updated_at")}: Ánh xạ tới cột {@code updated_at} trong bảng {@code user_rating}.</li>
     * </ul>
     */
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    /**
     * Hàm khởi tạo mặc định không tham số, bắt buộc để JPA/Hibernate khởi tạo đối tượng từ database.
     */
    public UserRating() {}

    /**
     * Hàm khởi tạo có tham số để tạo nhanh một bản ghi đánh giá phim của người dùng.
     *
     * @param user người dùng thực hiện đánh giá
     * @param movie bộ phim được đánh giá
     * @param rating điểm số người dùng chấm
     */
    public UserRating(User user, Movie movie, Double rating) {
        // Bước 1: Gán người dùng thực hiện đánh giá
        this.user = user;
        // Bước 2: Gán bộ phim được đánh giá
        this.movie = movie;
        // Bước 3: Gán điểm số đánh giá
        this.rating = rating;
    }

    /**
     * Phương thức vòng đời JPA tự động chạy trước khi thêm mới bản ghi đánh giá vào cơ sở dữ liệu.
     * <p>Giải thích annotation:</p>
     * <ul>
     *   <li>{@code @PrePersist}: Đánh dấu phương thức được tự động kích hoạt ngay trước lệnh INSERT.</li>
     * </ul>
     */
    @PrePersist
    protected void onCreate() {
        // Bước 1: Ghi nhận thời điểm tạo đánh giá là thời gian hiện tại
        createdAt = LocalDateTime.now();
        // Bước 2: Khởi tạo thời điểm cập nhật ban đầu bằng với thời điểm tạo
        updatedAt = createdAt;
    }

    /**
     * Phương thức vòng đời JPA tự động chạy trước khi cập nhật bản ghi đánh giá trong cơ sở dữ liệu.
     * <p>Giải thích annotation:</p>
     * <ul>
     *   <li>{@code @PreUpdate}: Đánh dấu phương thức được tự động kích hoạt ngay trước lệnh UPDATE.</li>
     * </ul>
     */
    @PreUpdate
    protected void onUpdate() {
        // Cập nhật thời điểm sửa đánh giá thành thời gian hiện tại
        updatedAt = LocalDateTime.now();
    }

    /**
     * Lấy mã định danh (ID) của bản ghi đánh giá.
     *
     * @return mã ID của đánh giá
     */
    public Long getId() { return id; }

    /**
     * Gán mã định danh (ID) cho bản ghi đánh giá.
     *
     * @param id mã ID cần gán
     */
    public void setId(Long id) { this.id = id; }

    /**
     * Lấy người dùng đã thực hiện đánh giá này.
     *
     * @return đối tượng {@code User}
     */
    public User getUser() { return user; }

    /**
     * Gán người dùng cho bản ghi đánh giá này.
     *
     * @param user đối tượng {@code User} cần gán
     */
    public void setUser(User user) { this.user = user; }

    /**
     * Lấy bộ phim được đánh giá trong bản ghi này.
     *
     * @return đối tượng {@code Movie}
     */
    public Movie getMovie() { return movie; }

    /**
     * Gán bộ phim cho bản ghi đánh giá này.
     *
     * @param movie đối tượng {@code Movie} cần gán
     */
    public void setMovie(Movie movie) { this.movie = movie; }

    /**
     * Lấy số điểm đánh giá của người dùng.
     *
     * @return điểm đánh giá ({@code Double})
     */
    public Double getRating() { return rating; }

    /**
     * Gán số điểm đánh giá cho bản ghi này.
     *
     * @param rating điểm đánh giá cần gán
     */
    public void setRating(Double rating) { this.rating = rating; }

    /**
     * Lấy thời điểm tạo đánh giá.
     *
     * @return ngày giờ tạo ({@code LocalDateTime})
     */
    public LocalDateTime getCreatedAt() { return createdAt; }

    /**
     * Gán thời điểm tạo đánh giá.
     *
     * @param createdAt ngày giờ tạo cần gán
     */
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    /**
     * Lấy thời điểm cập nhật đánh giá gần nhất.
     *
     * @return ngày giờ cập nhật ({@code LocalDateTime})
     */
    public LocalDateTime getUpdatedAt() { return updatedAt; }

    /**
     * Gán thời điểm cập nhật đánh giá.
     *
     * @param updatedAt ngày giờ cập nhật cần gán
     */
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
