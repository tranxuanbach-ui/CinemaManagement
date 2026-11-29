package com.example.main.service;

import com.example.main.dto.MovieSystemLinkRequest;
import com.example.main.dto.MovieSystemLinkResponse;
import com.example.main.entity.CinemaSystem;
import com.example.main.entity.Movie;
import com.example.main.entity.MovieSystemLink;
import com.example.main.repository.CinemaSystemRepository;
import com.example.main.repository.MovieRepository;
import com.example.main.repository.MovieSystemLinkRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Lớp dịch vụ (Service) quản lý nghiệp vụ liên kết giữa Phim (Movie) và Hệ thống rạp (CinemaSystem),
 * ví dụ như đường dẫn trang chi tiết/đặt vé của một bộ phim trên website của CGV, Lotte, Galaxy...
 * <p>
 * Vị trí trong kiến trúc phân tầng:
 * Entity → Repository → <b>Service (lớp này)</b> → Controller.
 * </p>
 * <p>
 * Giải thích các annotation trên class:
 * <ul>
 *   <li>{@code @Service}: Đánh dấu lớp này thuộc tầng xử lý nghiệp vụ để Spring Boot tự động khởi tạo và quản lý.</li>
 *   <li>{@code @RequiredArgsConstructor}: Tự động sinh constructor cho các trường {@code final} (thuộc thư viện Lombok), hỗ trợ tiêm phụ thuộc (Dependency Injection) mà không cần viết constructor thủ công.</li>
 * </ul>
 * </p>
 */
@Service
@RequiredArgsConstructor
public class MovieSystemLinkService {

    /**
     * Đối tượng truy xuất dữ liệu bảng liên kết giữa phim và hệ thống rạp (MovieSystemLink).
     */
    private final MovieSystemLinkRepository linkRepository;

    /**
     * Đối tượng truy xuất dữ liệu bảng phim (Movie) trong database.
     */
    private final MovieRepository movieRepository;

    /**
     * Đối tượng truy xuất dữ liệu bảng hệ thống rạp (CinemaSystem) trong database.
     */
    private final CinemaSystemRepository cinemaSystemRepository;

    /**
     * Lấy danh sách các đường dẫn liên kết phim - hệ thống rạp, hỗ trợ lọc theo mã phim và/hoặc mã hệ thống rạp.
     * <p>
     * Giải thích annotation:
     * {@code @Transactional(readOnly = true)}: Khai báo giao dịch chỉ đọc, giúp tối ưu hiệu năng truy vấn database.
     * </p>
     *
     * @param movieId  Mã ID của phim cần lọc (có thể là {@code null}).
     * @param systemId Mã ID của hệ thống rạp cần lọc (có thể là {@code null}).
     * @return Danh sách các đối tượng {@link MovieSystemLinkResponse} tương ứng.
     */
    @Transactional(readOnly = true)
    public List<MovieSystemLinkResponse> getAllLinks(Long movieId, Long systemId) {
        // Bước 1: Truy vấn danh sách liên kết tùy theo tham số lọc được cung cấp
        List<MovieSystemLink> links;
        if (movieId != null && systemId != null) {
            // Có cả movieId và systemId -> tìm tối đa 1 liên kết duy nhất, nếu không có thì trả về danh sách rỗng
            links = linkRepository.findByMovieIdAndSystemId(movieId, systemId)
                    .map(List::of)
                    .orElseGet(List::of);
        } else if (movieId != null) {
            // Chỉ lọc theo mã phim
            links = linkRepository.findByMovieId(movieId);
        } else if (systemId != null) {
            // Chỉ lọc theo mã hệ thống rạp
            links = linkRepository.findBySystemId(systemId);
        } else {
            // Không lọc -> lấy toàn bộ liên kết
            links = linkRepository.findAll();
        }

        // Bước 2: Chuyển đổi danh sách Entity sang DTO trả về cho Controller
        return links.stream()
                .map(MovieSystemLinkResponse::fromEntity)
                .toList();
    }

    /**
     * Lấy thông tin chi tiết một liên kết theo ID.
     * <p>
     * Giải thích annotation:
     * {@code @Transactional(readOnly = true)}: Giao dịch chỉ đọc dữ liệu.
     * </p>
     *
     * @param id Mã ID của liên kết cần tìm.
     * @return Đối tượng {@link MovieSystemLinkResponse} tìm được.
     * @throws IllegalArgumentException Nếu không tồn tại liên kết có ID này.
     */
    @Transactional(readOnly = true)
    public MovieSystemLinkResponse getLinkById(Long id) {
        // Tìm liên kết theo ID, nếu không có thì ném ngoại lệ thông báo lỗi
        MovieSystemLink link = linkRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy liên kết với ID: " + id));
        return MovieSystemLinkResponse.fromEntity(link);
    }

    /**
     * Tạo mới một liên kết đường dẫn chi tiết cho một bộ phim tại một hệ thống rạp.
     * <p>
     * Giải thích annotation:
     * {@code @Transactional}: Đảm bảo mọi thao tác kiểm tra và lưu vào database nằm trong cùng một giao dịch.
     * </p>
     *
     * @param request Đối tượng {@link MovieSystemLinkRequest} chứa movieId, systemId và đường dẫn chi tiết (detailLink).
     * @return Đối tượng {@link MovieSystemLinkResponse} vừa được lưu.
     * @throws IllegalArgumentException Nếu liên kết đã tồn tại hoặc không tìm thấy phim / hệ thống rạp.
     */
    @Transactional
    public MovieSystemLinkResponse createLink(MovieSystemLinkRequest request) {
        // Bước 1: Kiểm tra tránh trùng lặp (mỗi phim chỉ có 1 liên kết cho mỗi hệ thống rạp)
        if (linkRepository.existsByMovieIdAndSystemId(request.getMovieId(), request.getSystemId())) {
            throw new IllegalArgumentException("Liên kết cho phim này tại hệ thống rạp đã tồn tại");
        }

        // Bước 2: Kiểm tra phim có tồn tại trong database không
        Movie m = movieRepository.findById(request.getMovieId())
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy phim với ID: " + request.getMovieId()));

        // Bước 3: Kiểm tra hệ thống rạp có tồn tại trong database không
        CinemaSystem sys = cinemaSystemRepository.findById(request.getSystemId())
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy hệ thống rạp với ID: " + request.getSystemId()));

        // Bước 4: Tạo đối tượng MovieSystemLink mới (cắt khoảng trắng thừa ở URL) và lưu vào database
        MovieSystemLink newLink = new MovieSystemLink(m, sys, request.getDetailLink().trim());
        MovieSystemLink saved = linkRepository.save(newLink);
        return MovieSystemLinkResponse.fromEntity(saved);
    }

    /**
     * Cập nhật thông tin một liên kết đã có theo ID.
     * <p>
     * Giải thích annotation:
     * {@code @Transactional}: Đảm bảo cập nhật dữ liệu an toàn trong một giao dịch database.
     * </p>
     *
     * @param id      Mã ID của liên kết cần cập nhật.
     * @param request Thông tin mới cần cập nhật (movieId, systemId, detailLink).
     * @return Đối tượng {@link MovieSystemLinkResponse} sau khi cập nhật.
     * @throws IllegalArgumentException Nếu liên kết không tồn tại, cặp phim-hệ thống rạp mới bị trùng, hoặc phim/hệ thống rạp không tồn tại.
     */
    @Transactional
    public MovieSystemLinkResponse updateLink(Long id, MovieSystemLinkRequest request) {
        // Bước 1: Tìm bản ghi liên kết hiện tại theo ID
        MovieSystemLink existing = linkRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy liên kết với ID: " + id));

        // Bước 2: Kiểm tra xem người dùng có thay đổi phim hoặc hệ thống rạp sang cặp khác không
        boolean isSameMovie = existing.getMovie().getId().equals(request.getMovieId());
        boolean isSameSystem = existing.getSystem().getId().equals(request.getSystemId());

        // Nếu có thay đổi cặp phim - hệ thống rạp, kiểm tra xem cặp mới đã tồn tại chưa để tránh trùng lặp
        if ((!isSameMovie || !isSameSystem) &&
                linkRepository.existsByMovieIdAndSystemId(request.getMovieId(), request.getSystemId())) {
            throw new IllegalArgumentException("Liên kết cho phim này tại hệ thống rạp đã tồn tại");
        }

        // Bước 3: Lấy thông tin phim và hệ thống rạp từ database
        Movie m = movieRepository.findById(request.getMovieId())
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy phim với ID: " + request.getMovieId()));

        CinemaSystem sys = cinemaSystemRepository.findById(request.getSystemId())
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy hệ thống rạp với ID: " + request.getSystemId()));

        // Bước 4: Gán lại các giá trị mới cho bản ghi liên kết
        existing.setMovie(m);
        existing.setSystem(sys);
        existing.setDetailLink(request.getDetailLink().trim());

        // Bước 5: Lưu thay đổi vào database và trả về DTO
        MovieSystemLink updated = linkRepository.save(existing);
        return MovieSystemLinkResponse.fromEntity(updated);
    }

    /**
     * Xóa một liên kết phim - hệ thống rạp khỏi database theo ID.
     * <p>
     * Giải thích annotation:
     * {@code @Transactional}: Quản lý giao dịch xóa an toàn.
     * </p>
     *
     * @param id Mã ID của liên kết cần xóa.
     * @throws IllegalArgumentException Nếu không tìm thấy liên kết có ID tương ứng.
     */
    @Transactional
    public void deleteLink(Long id) {
        // Bước 1: Kiểm tra sự tồn tại của liên kết trước khi xóa
        if (!linkRepository.existsById(id)) {
            throw new IllegalArgumentException("Không tìm thấy liên kết với ID: " + id);
        }
        // Bước 2: Xóa bản ghi khỏi database
        linkRepository.deleteById(id);
    }
}
