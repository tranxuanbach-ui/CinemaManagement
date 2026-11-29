
package com.example.main.dto;

import java.time.LocalDate;
import java.util.List;

/**
 * Lớp DTO (Data Transfer Object - Đối tượng truyền dữ liệu) dùng để đóng gói thông tin phim
 * do người dùng hoặc phía giao diện (Client) gửi lên máy chủ (Server) khi tạo mới hoặc cập nhật phim.
 *
 * <p>Kiến trúc tầng: Thuộc tầng DTO, đứng ở lớp ngoài cùng để nhận dữ liệu từ API (tầng Controller),
 * sau đó truyền xuống tầng Service xử lý trước khi lưu vào tầng Entity (bảng trong cơ sở dữ liệu).
 * Lớp này không sử dụng annotation nào ở cấp class.</p>
 */
public class MovieRequest {

    /**
     * Tên (tiêu đề) của bộ phim.
     */
    private String title;

    /**
     * Ngày khởi chiếu / phát hành chính thức của bộ phim (định dạng ngày tháng năm).
     */
    private LocalDate releaseDate;

    /**
     * Đoạn mô tả tóm tắt nội dung chính của bộ phim.
     */
    private String description;

    /**
     * Đường dẫn (URL) tới hình ảnh áp phích (poster) đại diện cho bộ phim.
     */
    private String posterUrl;

    /**
     * Đường dẫn (URL) tới video giới thiệu (trailer) của bộ phim.
     */
    private String trailer;

    /**
     * Điểm đánh giá trung bình của bộ phim (ví dụ: 8.5 trên thang 10).
     */
    private Double rating;

    /**
     * Tổng thời lượng chiếu của bộ phim, tính bằng phút.
     */
    private Integer runtimeMinutes;

    /**
     * Danh sách các mã định danh (ID) của thể loại phim được chọn (ví dụ: [1, 3] ứng với Hành động, Hài).
     * Thể hiện mối quan hệ N-N (nhiều-nhiều) giữa Phim và Thể loại: một phim có thể thuộc nhiều thể loại.
     */
    private List<Long> genreIds;

    /**
     * Hàm khởi tạo mặc định không tham số.
     * Cần thiết để thư viện chuyển đổi JSON tự động tạo đối tượng khi nhận dữ liệu từ Client gửi lên.
     */
    public MovieRequest() {}

    /**
     * Lấy tên của bộ phim từ dữ liệu gửi lên.
     *
     * @return Chuỗi chứa tên phim.
     */
    public String getTitle() {
        return title;
    }

    /**
     * Gán tên của bộ phim vào đối tượng yêu cầu.
     *
     * @param title Tên phim cần thiết lập.
     */
    public void setTitle(String title) {
        this.title = title;
    }

    /**
     * Lấy ngày khởi chiếu của bộ phim.
     *
     * @return Đối tượng LocalDate biểu diễn ngày phát hành.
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
     * Lấy nội dung mô tả chi tiết của bộ phim.
     *
     * @return Chuỗi mô tả nội dung phim.
     */
    public String getDescription() {
        return description;
    }

    /**
     * Gán nội dung mô tả cho bộ phim.
     *
     * @param description Đoạn mô tả phim cần thiết lập.
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * Lấy đường dẫn ảnh poster của bộ phim.
     *
     * @return Chuỗi URL của ảnh poster.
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
     * @return Chuỗi URL của video trailer.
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
     * @return Số nguyên biểu diễn số phút chiếu phim.
     */
    public Integer getRuntimeMinutes() {
        return runtimeMinutes;
    }

    /**
     * Gán thời lượng chiếu cho bộ phim (tính bằng phút).
     *
     * @param runtimeMinutes Số phút thời lượng phim cần thiết lập.
     */
    public void setRuntimeMinutes(Integer runtimeMinutes) {
        this.runtimeMinutes = runtimeMinutes;
    }

    /**
     * Lấy danh sách mã định danh (ID) các thể loại của bộ phim.
     *
     * @return Danh sách các số nguyên dài (ID thể loại).
     */
    public List<Long> getGenreIds() {
        return genreIds;
    }

    /**
     * Gán danh sách mã định danh (ID) các thể loại cho bộ phim.
     *
     * @param genreIds Danh sách ID thể loại cần thiết lập.
     */
    public void setGenreIds(List<Long> genreIds) {
        this.genreIds = genreIds;
    }
}
