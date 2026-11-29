package com.example.main.service;

import com.example.main.dto.GenreRequest;
import com.example.main.dto.GenreResponse;
import com.example.main.entity.Genre;
import com.example.main.repository.GenreRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Lớp dịch vụ xử lý các nghiệp vụ quản lý thể loại phim (như Hành động, Tình cảm, Kinh dị...)
 * gồm lấy danh sách, xem chi tiết, thêm mới, cập nhật và xóa thể loại
 * trong hệ thống quản lý rạp chiếu phim.
 *
 * <p>Vị trí trong kiến trúc (Entity → Repository → Service → Controller):
 * Lớp này thuộc tầng <b>Service</b> (tầng xử lý logic nghiệp vụ), nằm giữa
 * Controller (nhận yêu cầu từ người dùng) và Repository (truy xuất cơ sở dữ liệu).
 *
 * <p>Giải thích các annotation trên class:
 * <ul>
 *   <li>{@code @Service}: Đánh dấu đây là lớp chứa logic xử lý nghiệp vụ để Spring tự động quản lý và cung cấp cho tầng Controller.</li>
 *   <li>{@code @RequiredArgsConstructor}: Của thư viện Lombok, tự động tạo hàm khởi tạo cho trường {@code final} để Spring tự động đưa {@code GenreRepository} vào sử dụng.</li>
 * </ul>
 */
@Service
@RequiredArgsConstructor
public class GenreService {

    // Công cụ truy xuất và lưu trữ dữ liệu bảng thể loại phim (Genre) trong cơ sở dữ liệu.
    private final GenreRepository genreRepository;

    /**
     * Lấy danh sách toàn bộ các thể loại phim hiện có trong hệ thống.
     *
     * @return Danh sách các đối tượng {@link GenreResponse} gồm ID và tên của từng thể loại.
     */
    public List<GenreResponse> getAllGenres() {
        // Truy vấn tất cả thể loại từ DB và chuyển đổi từng đối tượng sang dạng GenreResponse để trả về.
        return genreRepository.findAll()
                .stream()
                .map(g -> new GenreResponse(g.getId(), g.getName()))
                .toList();
    }

    /**
     * Tìm kiếm và lấy thông tin chi tiết của một thể loại phim theo mã ID.
     *
     * @param id Mã ID của thể loại phim cần tìm.
     * @return {@link GenreResponse} chứa mã ID và tên của thể loại tìm được.
     */
    public GenreResponse getGenreById(Long id) {
        // Bước 1: Tìm thể loại theo ID trong cơ sở dữ liệu; nếu không tìm thấy thì báo lỗi.
        Genre g = genreRepository.findById(id)
                .orElseThrow(() ->
                    new RuntimeException("Không tìm thấy thể loại"));

        // Bước 2: Chuyển thực thể Genre thành GenreResponse và trả về.
        return new GenreResponse(g.getId(), g.getName());
    }

    /**
     * Tạo mới một thể loại phim vào cơ sở dữ liệu (có kiểm tra rỗng và kiểm tra trùng tên).
     *
     * @param request Đối tượng chứa tên thể loại mới cần tạo.
     * @return {@link GenreResponse} của thể loại vừa được lưu thành công.
     */
    public GenreResponse createGenre(GenreRequest request) {
        // Bước 1: Kiểm tra tên thể loại không được null hoặc chỉ gồm khoảng trắng.
        if (request.getName() == null || request.getName().isBlank()) {
            throw new IllegalArgumentException(
                "Tên thể loại không được để trống");
        }

        // Bước 2: Kiểm tra xem tên thể loại này đã tồn tại trong cơ sở dữ liệu chưa để tránh trùng lặp.
        if (genreRepository.findByName(request.getName()).isPresent()) {
            throw new IllegalArgumentException(
                "Thể loại đã tồn tại");
        }

        // Bước 3: Khởi tạo đối tượng Genre mới, gán tên và lưu vào cơ sở dữ liệu.
        Genre g = new Genre();
        g.setName(request.getName());

        Genre savedGenre = genreRepository.save(g);

        // Bước 4: Trả về thông tin thể loại vừa tạo dưới dạng GenreResponse.
        return new GenreResponse(
            savedGenre.getId(), savedGenre.getName());
    }

    /**
     * Cập nhật tên của một thể loại phim đã tồn tại theo mã ID.
     *
     * @param id      Mã ID của thể loại cần chỉnh sửa.
     * @param request Đối tượng chứa tên thể loại mới cần cập nhật.
     * @return {@link GenreResponse} chứa thông tin thể loại sau khi cập nhật.
     */
    public GenreResponse updateGenre(Long id, GenreRequest request) {
        // Bước 1: Kiểm tra tên thể loại mới không được để trống.
        if (request.getName() == null || request.getName().isBlank()) {
            throw new IllegalArgumentException(
                "Tên thể loại không được để trống");
        }

        // Bước 2: Tìm thể loại cần sửa theo ID; nếu không tồn tại thì báo lỗi.
        Genre g = genreRepository.findById(id)
                .orElseThrow(() ->
                    new RuntimeException("Không tìm thấy thể loại"));

        // Bước 3: Kiểm tra xem tên mới đã được một thể loại khác (có ID khác) sử dụng chưa.
        boolean nameExists = genreRepository.findByName(request.getName())
                .filter(existing -> !existing.getId().equals(id))
                .isPresent();

        if (nameExists) {
            throw new IllegalArgumentException(
                "Tên thể loại đã được sử dụng");
        }

        // Bước 4: Cập nhật tên mới, lưu xuống cơ sở dữ liệu và trả về kết quả dạng GenreResponse.
        g.setName(request.getName());

        Genre updatedGenre = genreRepository.save(g);

        return new GenreResponse(
            updatedGenre.getId(), updatedGenre.getName());
    }

    /**
     * Xóa một thể loại phim khỏi hệ thống theo mã ID, đồng thời gỡ bỏ liên kết giữa thể loại này với các bộ phim đang gắn nó.
     *
     * <p>Annotation {@code @Transactional}: Đảm bảo việc gỡ liên kết khỏi các phim và xóa thể loại
     * diễn ra trọn vẹn trong cùng một phiên làm việc; nếu có lỗi sẽ hủy bỏ toàn bộ thay đổi.
     *
     * @param id Mã ID của thể loại cần xóa.
     */
    @Transactional
    public void deleteGenre(Long id) {
        // Bước 1: Tìm thể loại cần xóa trong cơ sở dữ liệu; nếu không có thì báo lỗi.
        Genre g = genreRepository.findById(id)
                .orElseThrow(() ->
                    new RuntimeException("Không tìm thấy thể loại"));

        // Bước 2: Gỡ thể loại này khỏi danh sách thể loại của từng bộ phim đang liên kết (tránh lỗi khóa ngoại ở bảng trung gian).
        g.getMovies().forEach(movie ->
                movie.getGenres().remove(g));

        // Bước 3: Xóa thể loại khỏi cơ sở dữ liệu.
        genreRepository.delete(g);
    }
}
