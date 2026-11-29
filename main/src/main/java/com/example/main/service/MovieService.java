package com.example.main.service;

import com.example.main.dto.MovieRequest;
import com.example.main.dto.MovieResponse;
import com.example.main.dto.GenreResponse;
import com.example.main.entity.Movie;
import com.example.main.entity.Genre;
import com.example.main.repository.MovieRepository;
import com.example.main.repository.GenreRepository;
import com.example.main.repository.UserWishListRepository;
import com.example.main.repository.UserRatingRepository;
import com.example.main.repository.ShowtimeRepository;
import com.example.main.repository.MovieSystemLinkRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.HashSet;

/**
 * Lớp dịch vụ xử lý các nghiệp vụ quản lý phim (lấy danh sách phim, xem chi tiết,
 * thêm phim mới, cập nhật thông tin phim và xóa phim cùng với dữ liệu liên quan)
 * trong hệ thống quản lý rạp chiếu phim.
 *
 * <p>Vị trí trong kiến trúc (Entity → Repository → Service → Controller):
 * Lớp này thuộc tầng <b>Service</b> (tầng xử lý logic nghiệp vụ), nằm giữa
 * Controller (tiếp nhận yêu cầu HTTP) và các Repository (thao tác với cơ sở dữ liệu).
 *
 * <p>Giải thích các annotation trên class:
 * <ul>
 *   <li>{@code @Service}: Đánh dấu đây là lớp chứa logic xử lý nghiệp vụ để Spring tự động quản lý.</li>
 *   <li>{@code @RequiredArgsConstructor}: Của thư viện Lombok, tự động tạo constructor cho các trường {@code final} để Spring tự động đưa các Repository cần thiết vào lớp này.</li>
 * </ul>
 */
@Service
@RequiredArgsConstructor
public class MovieService {

    // Công cụ truy xuất và lưu trữ dữ liệu bảng phim (Movie) trong cơ sở dữ liệu.
    private final MovieRepository movieRepository;
    // Công cụ truy xuất bảng thể loại phim (Genre) để gán thể loại cho phim.
    private final GenreRepository genreRepository;
    // Công cụ thao tác với bảng danh sách phim yêu thích của người dùng (dùng để dọn dẹp khi xóa phim).
    private final UserWishListRepository userWishListRepository;
    // Công cụ thao tác với bảng đánh giá/chấm điểm phim của người dùng (dùng để dọn dẹp khi xóa phim).
    private final UserRatingRepository userRatingRepository;
    // Công cụ thao tác với bảng suất chiếu (dùng để xóa các suất chiếu thuộc phim khi xóa phim).
    private final ShowtimeRepository showtimeRepository;
    // Công cụ thao tác với bảng liên kết phim và hệ thống rạp (dùng để dọn dẹp liên kết khi xóa phim).
    private final MovieSystemLinkRepository movieSystemLinkRepository;

    /**
     * Phương thức nội bộ chuyển đổi một đối tượng thực thể {@link Movie} từ cơ sở dữ liệu
     * sang đối tượng {@link MovieResponse} để trả dữ liệu gọn gàng, an toàn ra ngoài API.
     *
     * @param m Đối tượng thực thể phim lấy từ cơ sở dữ liệu.
     * @return {@link MovieResponse} chứa thông tin phim kèm danh sách thể loại đã được chuyển đổi.
     */
    private MovieResponse toResponse(Movie m) {
        // Bước 1: Chuyển đổi danh sách các thực thể Genre của phim sang danh sách GenreResponse (chỉ gồm id và name).
        List<GenreResponse> genres = m.getGenres()
                .stream()
                .map(g -> new GenreResponse(g.getId(), g.getName()))
                .toList();

        // Bước 2: Đóng gói toàn bộ thông tin của phim và danh sách thể loại vào đối tượng MovieResponse.
        return new MovieResponse(
                m.getId(),
                m.getTitle(),
                m.getReleaseDate(),
                m.getDescription(),
                m.getPosterUrl(),
                m.getTrailer(),
                m.getRating(),
                m.getRuntimeMinutes(),
                genres
        );
    }

    /**
     * Phương thức nội bộ dùng để kiểm tra và lấy tập hợp các đối tượng {@link Genre} từ danh sách ID thể loại.
     *
     * @param genreIds Danh sách các mã ID thể loại được gửi lên từ client.
     * @return Tập hợp ({@link Set}) các đối tượng {@link Genre} hợp lệ tìm thấy trong cơ sở dữ liệu.
     */
    private Set<Genre> getGenres(List<Long> genreIds) {
        // Bước 1: Nếu không truyền danh sách thể loại hoặc danh sách rỗng thì trả về tập rỗng.
        if (genreIds == null || genreIds.isEmpty()) {
            return new HashSet<>();
        }

        // Bước 2: Kiểm tra xem trong danh sách ID có phần tử nào bị null không; nếu có thì báo lỗi.
        if (genreIds.stream().anyMatch(id -> id == null)) {
            throw new IllegalArgumentException("ID thể loại không được để trống");
        }

        // Bước 3: Loại bỏ các ID trùng lặp bằng Set, rồi truy vấn toàn bộ thể loại tương ứng từ cơ sở dữ liệu.
        Set<Long> ids = new HashSet<>(genreIds);

        List<Genre> genres = genreRepository.findAllById(ids);

        // Bước 4: Nếu số lượng thể loại tìm được ít hơn số lượng ID yêu cầu nghĩa là có ID không tồn tại -> báo lỗi.
        if (genres.size() != ids.size()) {
            throw new IllegalArgumentException("Có ID thể loại không tồn tại");
        }

        // Bước 5: Trả về tập hợp các thực thể Genre hợp lệ.
        return new HashSet<>(genres);
    }

    /**
     * Lấy danh sách toàn bộ phim hiện có trong hệ thống.
     *
     * <p>Annotation {@code @Transactional(readOnly = true)}: Đánh dấu phương thức chỉ đọc dữ liệu,
     * đảm bảo giữ phiên làm việc khi đọc các mối quan hệ (như danh sách thể loại) và tối ưu hiệu năng truy vấn.
     *
     * @return Danh sách các đối tượng {@link MovieResponse}.
     */
    @Transactional(readOnly = true)
    public List<MovieResponse> getAllMovies() {
        // Lấy tất cả bản ghi phim trong DB và chuyển đổi từng phim sang dạng MovieResponse.
        return movieRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    /**
     * Tìm kiếm và trả về thông tin chi tiết của một bộ phim theo mã ID.
     *
     * <p>Annotation {@code @Transactional(readOnly = true)}: Chỉ đọc dữ liệu từ cơ sở dữ liệu, không ghi/sửa.
     *
     * @param id Mã ID của bộ phim cần xem.
     * @return {@link MovieResponse} chứa thông tin chi tiết của bộ phim.
     */
    @Transactional(readOnly = true)
    public MovieResponse getMovieById(Long id) {
        // Bước 1: Tìm phim theo ID trong cơ sở dữ liệu; nếu không có thì báo lỗi không tìm thấy phim.
        Movie m = movieRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy phim"));

        // Bước 2: Chuyển đổi thực thể phim sang MovieResponse và trả về.
        return toResponse(m);
    }

    /**
     * Tạo mới một bộ phim trong hệ thống kèm theo thông tin chi tiết và các thể loại của phim.
     *
     * <p>Annotation {@code @Transactional}: Đảm bảo toàn bộ thao tác lưu phim và liên kết thể loại
     * hoàn tất trọn vẹn hoặc tự động hủy bỏ nếu có lỗi xảy ra.
     *
     * @param request Đối tượng chứa thông tin phim cần tạo mới (tên phim, ngày phát hành, mô tả, poster, trailer, thời lượng, thể loại...).
     * @return {@link MovieResponse} của bộ phim vừa được lưu thành công.
     */
    @Transactional
    public MovieResponse createMovie(MovieRequest request) {
        // Bước 1: Kiểm tra tên phim không được null hoặc chỉ chứa khoảng trắng.
        if (request.getTitle() == null || request.getTitle().isBlank()) {
            throw new IllegalArgumentException("Tên phim không được để trống");
        }

        // Bước 2: Tạo đối tượng Movie mới và gán các thuộc tính từ request vào.
        Movie m = new Movie();

        m.setTitle(request.getTitle());
        m.setReleaseDate(request.getReleaseDate());
        m.setDescription(request.getDescription());
        m.setPosterUrl(request.getPosterUrl());
        m.setTrailer(request.getTrailer());
        m.setRating(request.getRating());
        m.setRuntimeMinutes(request.getRuntimeMinutes());
        // Chuyển danh sách ID thể loại thành tập các thực thể Genre hợp lệ rồi gán cho phim.
        m.setGenres(getGenres(request.getGenreIds()));

        // Bước 3: Lưu phim xuống cơ sở dữ liệu và chuyển sang dạng MovieResponse để trả về.
        Movie savedMovie = movieRepository.save(m);

        return toResponse(savedMovie);
    }

    /**
     * Cập nhật thông tin của một bộ phim đã tồn tại theo mã ID.
     *
     * <p>Annotation {@code @Transactional}: Đảm bảo cập nhật thông tin phim và danh sách thể loại đồng bộ,
     * tránh lưu dở dang nếu phát sinh lỗi.
     *
     * @param id      Mã ID của bộ phim cần chỉnh sửa.
     * @param request Dữ liệu mới của bộ phim cần cập nhật.
     * @return {@link MovieResponse} chứa thông tin phim sau khi đã cập nhật.
     */
    @Transactional
    public MovieResponse updateMovie(Long id, MovieRequest request) {
        // Bước 1: Kiểm tra tên phim mới không được để trống.
        if (request.getTitle() == null || request.getTitle().isBlank()) {
            throw new IllegalArgumentException("Tên phim không được để trống");
        }

        // Bước 2: Tìm bộ phim cần sửa trong cơ sở dữ liệu theo ID; nếu không thấy thì báo lỗi.
        Movie m = movieRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy phim"));

        // Bước 3: Cập nhật toàn bộ thông tin mới (bao gồm cả tập thể loại mới) cho đối tượng phim.
        m.setTitle(request.getTitle());
        m.setReleaseDate(request.getReleaseDate());
        m.setDescription(request.getDescription());
        m.setPosterUrl(request.getPosterUrl());
        m.setTrailer(request.getTrailer());
        m.setRating(request.getRating());
        m.setRuntimeMinutes(request.getRuntimeMinutes());
        m.setGenres(getGenres(request.getGenreIds()));

        // Bước 4: Lưu các thay đổi xuống cơ sở dữ liệu và trả về kết quả dạng DTO.
        Movie updatedMovie = movieRepository.save(m);

        return toResponse(updatedMovie);
    }

    /**
     * Xóa một bộ phim khỏi hệ thống cùng toàn bộ dữ liệu phụ thuộc liên quan đến phim đó
     * (danh sách yêu thích, đánh giá, suất chiếu, liên kết hệ thống rạp và liên kết thể loại).
     *
     * <p>Annotation {@code @Transactional}: Rất quan trọng ở đây để đảm bảo tất cả các bước xóa dữ liệu liên quan
     * và xóa phim đều thành công cùng lúc; nếu một bước lỗi thì toàn bộ dữ liệu được khôi phục nguyên trạng.
     *
     * @param id Mã ID của bộ phim cần xóa.
     */
    @Transactional
    public void deleteMovie(Long id) {
        // Bước 1: Kiểm tra phim có tồn tại trong cơ sở dữ liệu hay không.
        Movie m = movieRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy phim với ID: " + id));

        // Bước 2: Xóa các bản ghi ở bảng yêu thích, đánh giá, suất chiếu và liên kết hệ thống rạp tham chiếu tới phim này (tránh lỗi ràng buộc khóa ngoại).
        userWishListRepository.deleteByMovieId(id);

        userRatingRepository.deleteByMovieId(id);

        showtimeRepository.deleteByMovieId(id);

        movieSystemLinkRepository.deleteByMovieId(id);

        // Bước 3: Gỡ bỏ liên kết nhiều-nhiều giữa phim và các thể loại trong bảng trung gian.
        if (m.getGenres() != null) {
            m.getGenres().clear();
        }

        // Bước 4: Cuối cùng mới xóa chính bản ghi phim khỏi bảng Movie.
        movieRepository.delete(m);
    }
}
