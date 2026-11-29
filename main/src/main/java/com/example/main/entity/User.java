package com.example.main.entity;

import com.example.main.enums.Role;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Lớp thực thể (Entity) đại diện cho một tài khoản người dùng trong hệ thống quản lý rạp chiếu phim.
 * Mỗi đối tượng {@code User} tương ứng với một dòng trong bảng {@code users} của cơ sở dữ liệu MySQL.
 *
 * <p>Kiến trúc tổng quan: <b>Entity</b> → Repository → Service → Controller.
 * Lớp này thuộc tầng <b>Entity</b> (tầng mô hình dữ liệu ánh xạ trực tiếp với bảng trong cơ sở dữ liệu).</p>
 *
 * <p>Giải thích các annotation trên lớp:</p>
 * <ul>
 *   <li>{@code @Entity}: Đánh dấu lớp này là một thực thể JPA, tương ứng với 1 bảng trong cơ sở dữ liệu.</li>
 *   <li>{@code @Table(name = "users")}: Chỉ định tên bảng trong database là {@code users} (tránh trùng từ khóa {@code user} của SQL).</li>
 *   <li>{@code @Getter}: Annotation của thư viện Lombok giúp tự động sinh sẵn toàn bộ các hàm lấy giá trị ({@code get...()}) cho mọi trường trong lớp.</li>
 *   <li>{@code @Setter}: Annotation của thư viện Lombok giúp tự động sinh sẵn toàn bộ các hàm gán giá trị ({@code set...()}) cho mọi trường trong lớp.</li>
 *   <li>{@code @NoArgsConstructor}: Lombok tự động tạo hàm khởi tạo mặc định không có tham số (bắt buộc cho JPA).</li>
 *   <li>{@code @AllArgsConstructor}: Lombok tự động tạo hàm khởi tạo nhận đầy đủ tất cả các trường làm tham số.</li>
 *   <li>{@code @Builder}: Lombok hỗ trợ tạo đối tượng theo mẫu Builder (ví dụ {@code User.builder().username("a").build()}), giúp khởi tạo đối tượng gọn gàng và dễ đọc.</li>
 * </ul>
 */
@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    /**
     * Mã định danh duy nhất (khóa chính) của người dùng.
     * <ul>
     *   <li>{@code @Id}: Đánh dấu trường này là khóa chính (Primary Key) của bảng {@code users}.</li>
     *   <li>{@code @GeneratedValue(strategy = GenerationType.IDENTITY)}: MySQL tự động tăng giá trị ID mỗi khi có người dùng mới đăng ký.</li>
     * </ul>
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Tên đăng nhập của người dùng.
     * <ul>
     *   <li>{@code @Column(nullable = false, unique = true, length = 50)}: Bắt buộc phải có (NOT NULL), không được trùng nhau giữa các tài khoản (UNIQUE) và tối đa 50 ký tự.</li>
     * </ul>
     */
    @Column(nullable = false, unique = true, length = 50)
    private String username;

    /**
     * Địa chỉ email của người dùng.
     * <ul>
     *   <li>{@code @Column(nullable = false, unique = true, length = 100)}: Bắt buộc phải có (NOT NULL), duy nhất trên toàn hệ thống (UNIQUE) và tối đa 100 ký tự.</li>
     * </ul>
     */
    @Column(nullable = false, unique = true, length = 100)
    private String email;

    /**
     * Mật khẩu đã được mã hóa của người dùng.
     * <ul>
     *   <li>{@code @Column(nullable = false)}: Không được phép để trống trong cơ sở dữ liệu.</li>
     * </ul>
     */
    @Column(nullable = false)
    private String password;

    /**
     * Đường dẫn (URL) tới ảnh đại diện (avatar) của người dùng; mặc định dùng ảnh logo hệ thống.
     * <ul>
     *   <li>{@code @Column(length = 1000)}: Cho phép đường dẫn ảnh dài tối đa 1000 ký tự.</li>
     *   <li>{@code @Builder.Default}: Báo cho Lombok {@code @Builder} giữ nguyên giá trị mặc định {@code "/media/logo.png"} nếu người tạo đối tượng không truyền vào trường này.</li>
     * </ul>
     */
    @Column(length = 1000)
    @Builder.Default
    private String avatar_url = "/media/logo.png";

    /**
     * Trạng thái kích hoạt của tài khoản ({@code true} = đang hoạt động, {@code false} = bị khóa/vô hiệu hóa).
     * <ul>
     *   <li>{@code @Column(nullable = false)}: Bắt buộc phải có giá trị (NOT NULL).</li>
     *   <li>{@code @Builder.Default}: Giữ giá trị mặc định là {@code true} khi khởi tạo bằng {@code @Builder}.</li>
     * </ul>
     */
    @Column(nullable = false)
    @Builder.Default
    private Boolean enabled = true;

    /**
     * Vai trò / quyền hạn của người dùng trong hệ thống (ví dụ: {@code USER}, {@code ADMIN}).
     * <ul>
     *   <li>{@code @Enumerated(EnumType.STRING)}: Lưu giá trị của kiểu liệt kê {@code Role} xuống database dưới dạng chuỗi chữ (ví dụ {@code "USER"}) thay vì số thứ tự (0, 1), giúp dữ liệu dễ đọc và an toàn khi thêm vai trò mới.</li>
     *   <li>{@code @Column(nullable = false, length = 20)}: Không được để trống và tối đa 20 ký tự.</li>
     *   <li>{@code @Builder.Default}: Mặc định gán quyền là {@code Role.USER} khi tạo đối tượng bằng {@code @Builder}.</li>
     * </ul>
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private Role role = com.example.main.enums.Role.USER;

    /**
     * Thời điểm tài khoản người dùng được tạo lần đầu.
     * <ul>
     *   <li>{@code @Column(nullable = false, updatable = false)}: Bắt buộc phải có giá trị và {@code updatable = false} đảm bảo không bị thay đổi khi cập nhật bản ghi về sau.</li>
     * </ul>
     */
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * Thời điểm thông tin tài khoản người dùng được cập nhật gần nhất.
     */
    private LocalDateTime updatedAt;

    /**
     * Danh sách các lượt đánh giá phim mà người dùng này đã thực hiện.
     * <p>Quan hệ cơ sở dữ liệu: <b>1-N (Một - Nhiều)</b> — một người dùng có thể đánh giá nhiều bộ phim.</p>
     * <ul>
     *   <li>{@code @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)}: Quan hệ 1-N với {@code UserRating}, khóa ngoại {@code user_id} do trường {@code user} bên {@code UserRating} quản lý. Xóa người dùng sẽ tự động xóa các đánh giá của họ.</li>
     *   <li>{@code @Builder.Default}: Giữ danh sách rỗng mặc định ({@code new ArrayList<>()}) khi dùng {@code @Builder}.</li>
     * </ul>
     */
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<UserRating> ratings = new ArrayList<>();

    /**
     * Danh sách các bộ phim yêu thích (wishlist) mà người dùng này đã lưu lại.
     * <p>Quan hệ cơ sở dữ liệu: <b>1-N (Một - Nhiều)</b> — một người dùng có thể thêm nhiều phim vào danh sách yêu thích.</p>
     * <ul>
     *   <li>{@code @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)}: Quan hệ 1-N với {@code UserWishList}, khóa ngoại {@code user_id} nằm ở trường {@code user} bên {@code UserWishList}. Xóa người dùng sẽ xóa luôn danh sách yêu thích của họ.</li>
     *   <li>{@code @Builder.Default}: Giữ danh sách rỗng mặc định ({@code new ArrayList<>()}) khi dùng {@code @Builder}.</li>
     * </ul>
     */
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<UserWishList> wishList = new ArrayList<>();

    /**
     * Phương thức vòng đời JPA tự động chạy ngay trước khi lưu một người dùng mới vào cơ sở dữ liệu.
     * <p>Giải thích annotation:</p>
     * <ul>
     *   <li>{@code @PrePersist}: Đánh dấu phương thức được JPA tự động gọi trước thao tác INSERT lần đầu.</li>
     * </ul>
     */
    @PrePersist
    protected void onCreate() {
        // Bước 1: Lấy thời gian hiện tại làm thời điểm tạo tài khoản
        createdAt = LocalDateTime.now();
        // Bước 2: Gán thời điểm cập nhật ban đầu trùng với thời điểm tạo
        updatedAt = createdAt;
    }

    /**
     * Phương thức vòng đời JPA tự động chạy ngay trước khi cập nhật thông tin người dùng vào cơ sở dữ liệu.
     * <p>Giải thích annotation:</p>
     * <ul>
     *   <li>{@code @PreUpdate}: Đánh dấu phương thức được JPA tự động gọi trước mỗi thao tác UPDATE.</li>
     * </ul>
     */
    @PreUpdate
    protected void onUpdate() {
        // Cập nhật lại mốc thời gian chỉnh sửa thành thời điểm hiện tại
        updatedAt = LocalDateTime.now();
    }
}
