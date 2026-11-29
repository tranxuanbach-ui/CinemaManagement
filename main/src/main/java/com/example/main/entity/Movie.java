package com.example.main.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Lớp thực thể (Entity) đại diện cho một bộ phim trong hệ thống quản lý rạp chiếu phim.
 * Mỗi đối tượng {@code Movie} tương ứng với một dòng (bản ghi) trong bảng {@code movie} của cơ sở dữ liệu MySQL.
 *
 * <p>Kiến trúc tổng quan: <b>Entity</b> → Repository → Service → Controller.
 * Lớp này thuộc tầng <b>Entity</b> (tầng mô hình dữ liệu ánh xạ trực tiếp với bảng trong cơ sở dữ liệu).</p>
 *
 * <p>Giải thích các annotation trên lớp:</p>
 * <ul>
 *   <li>{@code @Entity}: Đánh dấu lớp Java này là một thực thể JPA, tương ứng với một bảng trong cơ sở dữ liệu.</li>
 *   <li>{@code @Table(name = "movie")}: Chỉ định tên bảng chính xác trong cơ sở dữ liệu là {@code movie}.</li>
 * </ul>
 */
@Entity
@Table(name = "movie")
public class Movie {

    /**
     * Mã định danh duy nhất (khóa chính) của bộ phim.
     * <ul>
     *   <li>{@code @Id}: Đánh dấu trường này là khóa chính (Primary Key) của bảng {@code movie}.</li>
     *   <li>{@code @GeneratedValue(strategy = GenerationType.IDENTITY)}: Giá trị ID sẽ được cơ sở dữ liệu MySQL tự động tăng (AUTO_INCREMENT) mỗi khi thêm phim mới.</li>
     * </ul>
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Tên (tiêu đề) của bộ phim.
     * <ul>
     *   <li>{@code @Column(name = "title", length = 255, nullable = false)}: Ánh xạ tới cột {@code title}, giới hạn tối đa 255 ký tự và không được để trống (NOT NULL).</li>
     * </ul>
     */
    @Column(name = "title", length = 255, nullable = false)
    private String title;

    /**
     * Ngày phát hành (công chiếu) của bộ phim.
     * <ul>
     *   <li>{@code @Column(name = "release_date")}: Ánh xạ tới cột {@code release_date} trong bảng {@code movie}.</li>
     * </ul>
     */
    @Column(name = "release_date")
    private LocalDate releaseDate;

    /**
     * Nội dung tóm tắt / mô tả chi tiết của bộ phim.
     * <ul>
     *   <li>{@code @Column(name = "description", columnDefinition = "TEXT")}: Ánh xạ tới cột {@code description} với kiểu dữ liệu {@code TEXT} trong MySQL để lưu được văn bản dài.</li>
     * </ul>
     */
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    /**
     * Đường dẫn (URL) tới ảnh áp phích (poster) của bộ phim.
     * <ul>
     *   <li>{@code @Column(name = "poster_url", length = 1000)}: Ánh xạ tới cột {@code poster_url}, cho phép chuỗi dài tối đa 1000 ký tự.</li>
     * </ul>
     */
    @Column(name = "poster_url", length = 1000)
    private String posterUrl;

    /**
     * Đường dẫn (URL) tới video giới thiệu (trailer) của bộ phim.
     * <ul>
     *   <li>{@code @Column(name = "trailer", length = 1000)}: Ánh xạ tới cột {@code trailer}, cho phép chuỗi dài tối đa 1000 ký tự.</li>
     * </ul>
     */
    @Column(name = "trailer", length = 1000)
    private String trailer;

    /**
     * Điểm đánh giá trung bình của người dùng dành cho bộ phim.
     * <ul>
     *   <li>{@code @Column(name = "rating")}: Ánh xạ tới cột {@code rating} trong bảng {@code movie}.</li>
     * </ul>
     */
    @Column(name = "rating")
    private Double rating;

    /**
     * Điểm đánh giá mặc định ban đầu của bộ phim (ví dụ điểm lấy từ nguồn bên ngoài trước khi có đánh giá từ người dùng).
     * <ul>
     *   <li>{@code @Column(name = "default_rating")}: Ánh xạ tới cột {@code default_rating} trong bảng {@code movie}.</li>
     * </ul>
     */
    @Column(name = "default_rating")
    private Double defaultRating;

    /**
     * Thời lượng của bộ phim, tính theo đơn vị phút.
     * <ul>
     *   <li>{@code @Column(name = "runtime_minutes")}: Ánh xạ tới cột {@code runtime_minutes} trong bảng {@code movie}.</li>
     * </ul>
     */
    @Column(name = "runtime_minutes")
    private Integer runtimeMinutes;

    /**
     * Tập hợp các thể loại của bộ phim (ví dụ: Hành động, Hài, Kinh dị).
     * <p>Quan hệ cơ sở dữ liệu: <b>N-N (Nhiều - Nhiều)</b> — một phim có thể thuộc nhiều thể loại, và một thể loại có thể gắn với nhiều phim.</p>
     * <ul>
     *   <li>{@code @ManyToMany(fetch = FetchType.LAZY)}: Khai báo quan hệ nhiều-nhiều với thực thể {@code Genre}. {@code fetch = FetchType.LAZY} nghĩa là danh sách thể loại chỉ được tải từ database khi code thực sự gọi tới (giúp tiết kiệm bộ nhớ và tăng tốc độ truy vấn).</li>
     *   <li>{@code @JoinTable(...)}: Chỉ định bảng trung gian tên {@code movie_genre} để nối 2 bảng {@code movie} và {@code genre}.</li>
     *   <li>{@code joinColumns = @JoinColumn(name = "movie_id")}: Cột khóa ngoại trong bảng trung gian trỏ về khóa chính của bảng {@code movie}.</li>
     *   <li>{@code inverseJoinColumns = @JoinColumn(name = "genre_id")}: Cột khóa ngoại trong bảng trung gian trỏ về khóa chính của bảng {@code genre}.</li>
     * </ul>
     */
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "movie_genre",
        joinColumns = @JoinColumn(name = "movie_id"),
        inverseJoinColumns = @JoinColumn(name = "genre_id")
    )
    private Set<Genre> genres = new HashSet<>();

    /**
     * Danh sách các suất chiếu của bộ phim này tại các rạp.
     * <p>Quan hệ cơ sở dữ liệu: <b>1-N (Một - Nhiều)</b> — một bộ phim có thể có nhiều suất chiếu.</p>
     * <ul>
     *   <li>{@code @OneToMany}: Đánh dấu phía "Một" trong quan hệ 1-N với thực thể {@code Showtime}.</li>
     *   <li>{@code mappedBy = "movie"}: Chỉ ra rằng khóa ngoại nằm ở trường {@code movie} bên trong lớp {@code Showtime} (bảng {@code showtime} giữ cột khóa ngoại {@code movie_id}).</li>
     *   <li>{@code cascade = CascadeType.ALL}: Mọi thao tác (thêm, sửa, xóa) trên {@code Movie} sẽ tự động áp dụng dây chuyền xuống các {@code Showtime} liên quan.</li>
     *   <li>{@code orphanRemoval = true}: Nếu một suất chiếu bị gỡ khỏi danh sách {@code showtimes} của phim, bản ghi suất chiếu đó cũng sẽ bị xóa khỏi cơ sở dữ liệu.</li>
     * </ul>
     */
    @OneToMany(mappedBy = "movie", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Showtime> showtimes = new ArrayList<>();

    /**
     * Danh sách các liên kết dẫn tới trang chi tiết của bộ phim trên từng hệ thống rạp (như CGV, Lotte, Beta...).
     * <p>Quan hệ cơ sở dữ liệu: <b>1-N (Một - Nhiều)</b> — một bộ phim có nhiều liên kết tương ứng với các hệ thống rạp khác nhau.</p>
     * <ul>
     *   <li>{@code @OneToMany(mappedBy = "movie", cascade = CascadeType.ALL, orphanRemoval = true)}: Quan hệ 1-N do trường {@code movie} bên {@code MovieSystemLink} quản lý khóa ngoại; xóa/cập nhật phim sẽ tự động đồng bộ và xóa các liên kết mồ côi.</li>
     * </ul>
     */
    @OneToMany(mappedBy = "movie", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MovieSystemLink> systemLinks = new ArrayList<>();

    /**
     * Danh sách các lượt đánh giá (chấm điểm) mà người dùng đã gửi cho bộ phim này.
     * <p>Quan hệ cơ sở dữ liệu: <b>1-N (Một - Nhiều)</b> — một bộ phim có thể nhận nhiều lượt đánh giá từ nhiều người dùng.</p>
     * <ul>
     *   <li>{@code @OneToMany(mappedBy = "movie", cascade = CascadeType.ALL, orphanRemoval = true)}: Quan hệ 1-N do trường {@code movie} bên {@code UserRating} giữ khóa ngoại; nếu xóa phim, toàn bộ đánh giá của phim đó cũng bị xóa theo.</li>
     * </ul>
     */
    @OneToMany(mappedBy = "movie", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<UserRating> userRatings = new ArrayList<>();

    /**
     * Danh sách các mục yêu thích (wishlist) của những người dùng đã lưu bộ phim này.
     * <p>Quan hệ cơ sở dữ liệu: <b>1-N (Một - Nhiều)</b> — một bộ phim có thể nằm trong danh sách yêu thích của nhiều người dùng.</p>
     * <ul>
     *   <li>{@code @OneToMany(mappedBy = "movie", cascade = CascadeType.ALL, orphanRemoval = true)}: Quan hệ 1-N do trường {@code movie} bên {@code UserWishList} giữ khóa ngoại; xóa phim sẽ tự động xóa các bản ghi yêu thích liên quan.</li>
     * </ul>
     */
    @OneToMany(mappedBy = "movie", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<UserWishList> wishListedBy = new ArrayList<>();

    /**
     * Hàm khởi tạo mặc định không tham số.
     * Bắt buộc phải có để JPA/Hibernate có thể tự động tạo đối tượng {@code Movie} khi đọc dữ liệu từ cơ sở dữ liệu.
     */
    public Movie() {}

    /**
     * Lấy mã định danh (ID) của bộ phim.
     *
     * @return mã ID của phim
     */
    public Long getId() { return id; }

    /**
     * Gán mã định danh (ID) cho bộ phim.
     *
     * @param id mã ID cần gán
     */
    public void setId(Long id) { this.id = id; }

    /**
     * Lấy tên (tiêu đề) của bộ phim.
     *
     * @return tên bộ phim
     */
    public String getTitle() { return title; }

    /**
     * Gán tên (tiêu đề) cho bộ phim.
     *
     * @param title tên bộ phim mới
     */
    public void setTitle(String title) { this.title = title; }

    /**
     * Lấy ngày phát hành của bộ phim.
     *
     * @return ngày phát hành
     */
    public LocalDate getReleaseDate() { return releaseDate; }

    /**
     * Gán ngày phát hành cho bộ phim.
     *
     * @param releaseDate ngày phát hành cần gán
     */
    public void setReleaseDate(LocalDate releaseDate) { this.releaseDate = releaseDate; }

    /**
     * Lấy nội dung mô tả chi tiết của bộ phim.
     *
     * @return đoạn văn bản mô tả phim
     */
    public String getDescription() { return description; }

    /**
     * Gán nội dung mô tả chi tiết cho bộ phim.
     *
     * @param description nội dung mô tả cần gán
     */
    public void setDescription(String description) { this.description = description; }

    /**
     * Lấy đường dẫn URL ảnh poster của bộ phim.
     *
     * @return chuỗi URL ảnh poster
     */
    public String getPosterUrl() { return posterUrl; }

    /**
     * Gán đường dẫn URL ảnh poster cho bộ phim.
     *
     * @param posterUrl chuỗi URL ảnh poster cần gán
     */
    public void setPosterUrl(String posterUrl) { this.posterUrl = posterUrl; }

    /**
     * Lấy đường dẫn URL video trailer của bộ phim.
     *
     * @return chuỗi URL trailer
     */
    public String getTrailer() { return trailer; }

    /**
     * Gán đường dẫn URL video trailer cho bộ phim.
     *
     * @param trailer chuỗi URL trailer cần gán
     */
    public void setTrailer(String trailer) { this.trailer = trailer; }

    /**
     * Lấy điểm đánh giá trung bình của bộ phim.
     *
     * @return điểm đánh giá hiện tại
     */
    public Double getRating() { return rating; }

    /**
     * Gán điểm đánh giá trung bình cho bộ phim.
     *
     * @param rating điểm đánh giá cần gán
     */
    public void setRating(Double rating) { this.rating = rating; }

    /**
     * Lấy điểm đánh giá mặc định ban đầu của bộ phim.
     *
     * @return điểm đánh giá mặc định
     */
    public Double getDefaultRating() { return defaultRating; }

    /**
     * Gán điểm đánh giá mặc định ban đầu cho bộ phim.
     *
     * @param defaultRating điểm mặc định cần gán
     */
    public void setDefaultRating(Double defaultRating) { this.defaultRating = defaultRating; }

    /**
     * Lấy thời lượng chiếu của bộ phim (tính bằng phút).
     *
     * @return số phút của bộ phim
     */
    public Integer getRuntimeMinutes() { return runtimeMinutes; }

    /**
     * Gán thời lượng chiếu của bộ phim (tính bằng phút).
     *
     * @param runtimeMinutes số phút cần gán
     */
    public void setRuntimeMinutes(Integer runtimeMinutes) { this.runtimeMinutes = runtimeMinutes; }

    /**
     * Lấy tập hợp các thể loại gắn với bộ phim.
     *
     * @return tập hợp {@code Set<Genre>} chứa các thể loại của phim
     */
    public Set<Genre> getGenres() { return genres; }

    /**
     * Gán tập hợp các thể loại cho bộ phim.
     *
     * @param genres tập hợp thể loại cần gán
     */
    public void setGenres(Set<Genre> genres) { this.genres = genres; }

    /**
     * Lấy danh sách các suất chiếu của bộ phim.
     *
     * @return danh sách {@code List<Showtime>} của phim
     */
    public List<Showtime> getShowtimes() { return showtimes; }

    /**
     * Gán danh sách các suất chiếu cho bộ phim.
     *
     * @param showtimes danh sách suất chiếu cần gán
     */
    public void setShowtimes(List<Showtime> showtimes) { this.showtimes = showtimes; }

    /**
     * Lấy danh sách liên kết trang chi tiết phim tại các hệ thống rạp.
     *
     * @return danh sách {@code List<MovieSystemLink>}
     */
    public List<MovieSystemLink> getSystemLinks() { return systemLinks; }

    /**
     * Gán danh sách liên kết trang chi tiết phim tại các hệ thống rạp.
     *
     * @param systemLinks danh sách liên kết cần gán
     */
    public void setSystemLinks(List<MovieSystemLink> systemLinks) { this.systemLinks = systemLinks; }

    /**
     * Lấy danh sách các đánh giá của người dùng dành cho bộ phim.
     *
     * @return danh sách {@code List<UserRating>}
     */
    public List<UserRating> getUserRatings() { return userRatings; }

    /**
     * Gán danh sách các đánh giá của người dùng cho bộ phim.
     *
     * @param userRatings danh sách đánh giá cần gán
     */
    public void setUserRatings(List<UserRating> userRatings) { this.userRatings = userRatings; }

    /**
     * Lấy danh sách các bản ghi yêu thích (wishlist) trỏ tới bộ phim này.
     *
     * @return danh sách {@code List<UserWishList>}
     */
    public List<UserWishList> getWishListedBy() { return wishListedBy; }

    /**
     * Gán danh sách các bản ghi yêu thích (wishlist) cho bộ phim này.
     *
     * @param wishListedBy danh sách wishlist cần gán
     */
    public void setWishListedBy(List<UserWishList> wishListedBy) { this.wishListedBy = wishListedBy; }
}
