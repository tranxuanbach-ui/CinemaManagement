package com.example.main.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * Lớp thực thể (Entity) đại diện cho một mục trong danh sách phim yêu thích (wishlist) của người dùng.
 * Lớp này đóng vai trò như bảng trung gian (kèm thời gian thêm) nối giữa {@code users} và {@code movie}.
 * Mỗi đối tượng {@code UserWishList} tương ứng với một dòng trong bảng {@code user_wishlist} của MySQL.
 *
 * <p>Kiến trúc tổng quan: <b>Entity</b> → Repository → Service → Controller.
 * Lớp này thuộc tầng <b>Entity</b> (tầng mô hình dữ liệu ánh xạ trực tiếp với bảng trong cơ sở dữ liệu).</p>
 *
 * <p>Giải thích các annotation trên lớp:</p>
 * <ul>
 *   <li>{@code @Entity}: Đánh dấu lớp này là một thực thể JPA, tương ứng với 1 bảng trong cơ sở dữ liệu.</li>
 *   <li>{@code @Table(name = "user_wishlist", uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "movie_id"}))}:
 *       Chỉ định tên bảng là {@code user_wishlist} và đặt ràng buộc duy nhất trên cặp cột {@code (user_id, movie_id)} để một người dùng không thể thêm trùng cùng một bộ phim vào danh sách yêu thích nhiều lần.</li>
 * </ul>
 */
@Entity
@Table(
    name = "user_wishlist",
    uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "movie_id"})
)
public class UserWishList {

    /**
     * Mã định danh duy nhất (khóa chính) của bản ghi trong danh sách yêu thích.
     * <ul>
     *   <li>{@code @Id}: Đánh dấu trường này là khóa chính (Primary Key) của bảng {@code user_wishlist}.</li>
     *   <li>{@code @GeneratedValue(strategy = GenerationType.IDENTITY)}: MySQL tự động tăng giá trị ID khi người dùng lưu thêm phim yêu thích.</li>
     * </ul>
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Người dùng sở hữu mục yêu thích này.
     * <p>Quan hệ cơ sở dữ liệu: <b>N-1 (Nhiều - Một)</b> — một người dùng có thể lưu nhiều bộ phim vào danh sách yêu thích.</p>
     * <ul>
     *   <li>{@code @ManyToOne(fetch = FetchType.LAZY)}: Quan hệ nhiều-một với {@code User}; chỉ tải dữ liệu người dùng từ database khi cần thiết.</li>
     *   <li>{@code @JoinColumn(name = "user_id", nullable = false)}: Khai báo cột khóa ngoại {@code user_id} trong bảng {@code user_wishlist} trỏ tới bảng {@code users}, bắt buộc không được null.</li>
     * </ul>
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    /**
     * Bộ phim được người dùng thêm vào danh sách yêu thích.
     * <p>Quan hệ cơ sở dữ liệu: <b>N-1 (Nhiều - Một)</b> — một bộ phim có thể được nhiều người dùng khác nhau lưu vào danh sách yêu thích.</p>
     * <ul>
     *   <li>{@code @ManyToOne(fetch = FetchType.LAZY)}: Quan hệ nhiều-một với {@code Movie}; chỉ tải dữ liệu phim khi thực sự truy cập vào trường này.</li>
     *   <li>{@code @JoinColumn(name = "movie_id", nullable = false)}: Khai báo cột khóa ngoại {@code movie_id} trong bảng {@code user_wishlist} trỏ tới bảng {@code movie}, bắt buộc không được null.</li>
     * </ul>
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "movie_id", nullable = false)
    private Movie movie;

    /**
     * Thời điểm người dùng thêm bộ phim này vào danh sách yêu thích.
     * <ul>
     *   <li>{@code @Column(name = "created_at", nullable = false, updatable = false)}: Ánh xạ tới cột {@code created_at}, không được phép null và không bị thay đổi khi cập nhật bản ghi.</li>
     * </ul>
     */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * Hàm khởi tạo mặc định không tham số, bắt buộc để JPA/Hibernate khởi tạo đối tượng từ database.
     */
    public UserWishList() {}

    /**
     * Hàm khởi tạo có tham số để tạo nhanh một bản ghi phim yêu thích của người dùng.
     *
     * @param user người dùng thêm phim vào yêu thích
     * @param movie bộ phim được thêm vào yêu thích
     */
    public UserWishList(User user, Movie movie) {
        // Bước 1: Gán người dùng sở hữu danh sách yêu thích
        this.user = user;
        // Bước 2: Gán bộ phim được yêu thích
        this.movie = movie;
    }

    /**
     * Phương thức vòng đời JPA tự động chạy ngay trước khi lưu bản ghi yêu thích mới vào cơ sở dữ liệu.
     * <p>Giải thích annotation:</p>
     * <ul>
     *   <li>{@code @PrePersist}: Đánh dấu phương thức được JPA tự động gọi trước thao tác INSERT.</li>
     * </ul>
     */
    @PrePersist
    protected void onCreate() {
        // Ghi nhận thời điểm thêm phim vào danh sách yêu thích là thời gian hiện tại
        createdAt = LocalDateTime.now();
    }

    /**
     * Lấy mã định danh (ID) của bản ghi yêu thích.
     *
     * @return mã ID của bản ghi
     */
    public Long getId() { return id; }

    /**
     * Gán mã định danh (ID) cho bản ghi yêu thích.
     *
     * @param id mã ID cần gán
     */
    public void setId(Long id) { this.id = id; }

    /**
     * Lấy người dùng sở hữu mục yêu thích này.
     *
     * @return đối tượng {@code User}
     */
    public User getUser() { return user; }

    /**
     * Gán người dùng sở hữu mục yêu thích này.
     *
     * @param user đối tượng {@code User} cần gán
     */
    public void setUser(User user) { this.user = user; }

    /**
     * Lấy bộ phim nằm trong mục yêu thích này.
     *
     * @return đối tượng {@code Movie}
     */
    public Movie getMovie() { return movie; }

    /**
     * Gán bộ phim cho mục yêu thích này.
     *
     * @param movie đối tượng {@code Movie} cần gán
     */
    public void setMovie(Movie movie) { this.movie = movie; }

    /**
     * Lấy thời điểm phim được thêm vào danh sách yêu thích.
     *
     * @return ngày giờ thêm ({@code LocalDateTime})
     */
    public LocalDateTime getCreatedAt() { return createdAt; }

    /**
     * Gán thời điểm phim được thêm vào danh sách yêu thích.
     *
     * @param createdAt ngày giờ cần gán
     */
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
