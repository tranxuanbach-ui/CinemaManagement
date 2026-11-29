package com.example.main.dto;

import java.time.LocalDate;
import java.util.List;

/**
 * Lớp DTO (Data Transfer Object - Đối tượng truyền dữ liệu) dùng để đóng gói thông tin chi tiết của một bộ phim
 * khi máy chủ (Server) trả kết quả JSON về cho phía giao diện (Client) hiển thị.
 *
 * <p>Kiến trúc tầng: Thuộc tầng DTO (Response DTO). Dữ liệu thường được chuyển đổi từ tầng Entity (bảng Movie)
 * qua tầng Service rồi gửi ra ngoài qua tầng Controller, giúp kiểm soát những thông tin nào được hiển thị cho người dùng.
 * Lớp này không sử dụng annotation nào ở cấp class.</p>
 */
public class MovieResponse {

    /**
     * Mã định danh duy nhất (khóa chính) của bộ phim trong hệ thống.
     */
    private Long id;

    /**
     * Tên (tiêu đề) của bộ phim.
     */
    private String title;

    /**
     * Ngày khởi chiếu chính thức của bộ phim.
     */
    private LocalDate releaseDate;

    /**
     * Mô tả tóm tắt nội dung bộ phim.
     */
    private String description;

    /**
     * Đường dẫn (URL) tới hình ảnh áp phích (poster) của bộ phim.
     */
    private String posterUrl;

    /**
     * Đường dẫn (URL) tới video giới thiệu (trailer) của bộ phim.
     */
    private String trailer;

    /**
     * Điểm đánh giá trung bình của bộ phim.
     */
    private Double rating;

    /**
     * Thời lượng chiếu của bộ phim (tính bằng phút).
     */
    private Integer runtimeMinutes;

    /**
     * Danh sách các thể loại của bộ phim dưới dạng DTO (chứa cả ID và tên thể loại).
     * Thể hiện quan hệ N-N (nhiều-nhiều) giữa Phim và Thể loại khi trả dữ liệu ra API.
     */
    private List<GenreResponse> genres;

    /**
     * Tỷ lệ phần trăm phù hợp với sở thích người dùng hoặc từ khóa tìm kiếm (ví dụ: 85.0 tương ứng 85%).
     * Trường này có thể mang giá trị null nếu không nằm trong ngữ cảnh gợi ý hoặc tìm kiếm.
     */
    private Double matchPercentage;

    /**
     * Hàm khởi tạo mặc định không tham số.
     * Dùng để khởi tạo đối tượng rỗng khi cần thiết lập từng thuộc tính hoặc chuyển đổi JSON.
     */
    public MovieResponse() {}

    /**
     * Hàm khởi tạo đầy đủ thông tin cơ bản của một bộ phim (chưa bao gồm tỷ lệ phù hợp matchPercentage).
     *
     * @param id Mã định danh của phim.
     * @param title Tên bộ phim.
     * @param releaseDate Ngày khởi chiếu.
     * @param description Nội dung mô tả phim.
     * @param posterUrl Đường dẫn ảnh poster.
     * @param trailer Đường dẫn video trailer.
     * @param rating Điểm đánh giá phim.
     * @param runtimeMinutes Thời lượng phim (phút).
     * @param genres Danh sách các thể loại của phim.
     */
    public MovieResponse(Long id, String title, LocalDate releaseDate,
                         String description, String posterUrl,
                         String trailer, Double rating,
                         Integer runtimeMinutes, List<GenreResponse> genres) {
        // Gán lần lượt các thông tin phim được truyền vào cho từng thuộc tính của đối tượng
        this.id = id;
        this.title = title;
        this.releaseDate = releaseDate;
        this.description = description;
        this.posterUrl = posterUrl;
        this.trailer = trailer;
        this.rating = rating;
        this.runtimeMinutes = runtimeMinutes;
        this.genres = genres;
    }

    /**
     * Hàm khởi tạo đầy đủ thông tin bộ phim kèm theo tỷ lệ phần trăm phù hợp (dùng cho tính năng gợi ý/tìm kiếm).
     *
     * @param id Mã định danh của phim.
     * @param title Tên bộ phim.
     * @param releaseDate Ngày khởi chiếu.
     * @param description Nội dung mô tả phim.
     * @param posterUrl Đường dẫn ảnh poster.
     * @param trailer Đường dẫn video trailer.
     * @param rating Điểm đánh giá phim.
     * @param runtimeMinutes Thời lượng phim (phút).
     * @param genres Danh sách các thể loại của phim.
     * @param matchPercentage Tỷ lệ phần trăm mức độ phù hợp của phim.
     */
    public MovieResponse(Long id, String title, LocalDate releaseDate,
                         String description, String posterUrl,
                         String trailer, Double rating,
                         Integer runtimeMinutes, List<GenreResponse> genres,
                         Double matchPercentage) {
        // Bước 1: Gọi lại hàm khởi tạo 9 tham số ở trên để gán các thông tin cơ bản của phim
        this(id, title, releaseDate, description, posterUrl, trailer, rating, runtimeMinutes, genres);
        // Bước 2: Gán thêm phần trăm độ phù hợp
        this.matchPercentage = matchPercentage;
    }

    /**
     * Lấy mã định danh (ID) của bộ phim.
     *
     * @return Số nguyên dài là ID của phim.
     */
    public Long getId() {
        return id;
    }

    /**
     * Gán mã định danh (ID) cho bộ phim.
     *
     * @param id ID phim cần thiết lập.
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Lấy tên bộ phim.
     *
     * @return Chuỗi tên phim.
     */
    public String getTitle() {
        return title;
    }

    /**
     * Gán tên bộ phim.
     *
     * @param title Tên phim cần thiết lập.
     */
    public void setTitle(String title) {
        this.title = title;
    }

    /**
     * Lấy ngày khởi chiếu của bộ phim.
     *
     * @return Ngày phát hành kiểu LocalDate.
     */
    public LocalDate getReleaseDate() {
        return releaseDate;
    }

    /**
     * Gán ngày khởi chiếu cho bộ phim.
     *
     * @param releaseDate Ngày phát hành cần thiết lập.
     */
    public void setReleaseDate(LocalDate releaseDate) {
        this.releaseDate = releaseDate;
    }

    /**
     * Lấy nội dung mô tả bộ phim.
     *
     * @return Chuỗi mô tả phim.
     */
    public String getDescription() {
        return description;
    }

    /**
     * Gán nội dung mô tả cho bộ phim.
     *
     * @param description Đoạn mô tả cần thiết lập.
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * Lấy đường dẫn ảnh poster của bộ phim.
     *
     * @return Chuỗi URL ảnh poster.
     */
    public String getPosterUrl() {
        return posterUrl;
    }

    /**
     * Gán đường dẫn ảnh poster cho bộ phim.
     *
     * @param posterUrl Chuỗi URL ảnh poster cần thiết lập.
     */
    public void setPosterUrl(String posterUrl) {
        this.posterUrl = posterUrl;
    }

    /**
     * Lấy đường dẫn video trailer của bộ phim.
     *
     * @return Chuỗi URL video trailer.
     */
    public String getTrailer() {
        return trailer;
    }

    /**
     * Gán đường dẫn video trailer cho bộ phim.
     *
     * @param trailer Chuỗi URL video trailer cần thiết lập.
     */
    public void setTrailer(String trailer) {
        this.trailer = trailer;
    }

    /**
     * Lấy điểm đánh giá của bộ phim.
     *
     * @return Số thực biểu diễn điểm đánh giá.
     */
    public Double getRating() {
        return rating;
    }

    /**
     * Gán điểm đánh giá cho bộ phim.
     *
     * @param rating Điểm đánh giá cần thiết lập.
     */
    public void setRating(Double rating) {
        this.rating = rating;
    }

    /**
     * Lấy thời lượng chiếu của bộ phim (tính bằng phút).
     *
     * @return Số nguyên biểu diễn số phút.
     */
    public Integer getRuntimeMinutes() {
        return runtimeMinutes;
    }

    /**
     * Gán thời lượng chiếu cho bộ phim (tính bằng phút).
     *
     * @param runtimeMinutes Số phút cần thiết lập.
     */
    public void setRuntimeMinutes(Integer runtimeMinutes) {
        this.runtimeMinutes = runtimeMinutes;
    }

    /**
     * Lấy danh sách thể loại của bộ phim.
     *
     * @return Danh sách các đối tượng GenreResponse.
     */
    public List<GenreResponse> getGenres() {
        return genres;
    }

    /**
     * Gán danh sách thể loại cho bộ phim.
     *
     * @param genres Danh sách các đối tượng GenreResponse cần thiết lập.
     */
    public void setGenres(List<GenreResponse> genres) {
        this.genres = genres;
    }

    /**
     * Lấy tỷ lệ phần trăm phù hợp của bộ phim.
     *
     * @return Số thực biểu diễn phần trăm phù hợp (hoặc null nếu không áp dụng).
     */
    public Double getMatchPercentage() {
        return matchPercentage;
    }

    /**
     * Gán tỷ lệ phần trăm phù hợp cho bộ phim.
     *
     * @param matchPercentage Tỷ lệ phần trăm cần thiết lập.
     */
    public void setMatchPercentage(Double matchPercentage) {
        this.matchPercentage = matchPercentage;
    }
}
