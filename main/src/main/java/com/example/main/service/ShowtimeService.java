package com.example.main.service;

import com.example.main.dto.ShowtimeRequest;
import com.example.main.dto.ShowtimeResponse;
import com.example.main.entity.Cinema;
import com.example.main.entity.Movie;
import com.example.main.entity.Showtime;
import com.example.main.repository.CinemaRepository;
import com.example.main.repository.MovieRepository;
import com.example.main.repository.ShowtimeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * Lớp dịch vụ (Service) quản lý nghiệp vụ liên quan đến Suất chiếu (Showtime) trong hệ thống quản lý rạp chiếu phim.
 * <p>
 * Vị trí trong kiến trúc phân tầng:
 * Entity (dữ liệu bảng) → Repository (truy vấn database) → <b>Service (xử lý nghiệp vụ - lớp này)</b> → Controller (nhận/trả request HTTP).
 * </p>
 * <p>
 * Giải thích các annotation trên class:
 * <ul>
 *   <li>{@code @Service}: Đánh dấu lớp này là một Spring Service (lớp chứa logic xử lý nghiệp vụ), giúp Spring Boot tự động quản lý và tiêm vào Controller khi cần.</li>
 *   <li>{@code @RequiredArgsConstructor}: Annotation của thư viện Lombok, tự động tạo hàm khởi tạo (constructor) chứa tất cả các trường {@code private final} để Spring tự động truyền (inject) các Repository vào lớp này.</li>
 * </ul>
 * </p>
 */
@Service
@RequiredArgsConstructor
public class ShowtimeService {

    /**
     * Đối tượng truy xuất bảng suất chiếu (Showtime) trong cơ sở dữ liệu.
     * Được Spring tự động gán giá trị thông qua constructor do {@code @RequiredArgsConstructor} tạo ra.
     */
    private final ShowtimeRepository showtimeRepository;

    /**
     * Đối tượng truy xuất bảng phim (Movie) trong cơ sở dữ liệu, dùng để kiểm tra và lấy thông tin phim khi tạo hoặc sửa suất chiếu.
     */
    private final MovieRepository movieRepository;

    /**
     * Đối tượng truy xuất bảng rạp chiếu (Cinema) trong cơ sở dữ liệu, dùng để kiểm tra và lấy thông tin rạp khi tạo hoặc sửa suất chiếu.
     */
    private final CinemaRepository cinemaRepository;

    /**
     * Lấy danh sách các suất chiếu có hỗ trợ lọc linh hoạt theo mã phim, mã rạp và/hoặc ngày chiếu.
     * <p>
     * Giải thích annotation:
     * {@code @Transactional(readOnly = true)}: Mở một giao dịch cơ sở dữ liệu ở chế độ chỉ đọc (không thay đổi dữ liệu), giúp tối ưu hiệu năng khi truy vấn.
     * </p>
     *
     * @param movieId  Mã ID của phim cần lọc (có thể là {@code null} nếu không lọc theo phim).
     * @param cinemaId Mã ID của rạp chiếu cần lọc (có thể là {@code null} nếu không lọc theo rạp).
     * @param showDate Ngày chiếu cần lọc (có thể là {@code null} nếu không lọc theo ngày).
     * @return Danh sách các đối tượng {@link ShowtimeResponse} chứa thông tin suất chiếu đã chuyển đổi để trả về cho client.
     */
    @Transactional(readOnly = true)
    public List<ShowtimeResponse> getAllShowtimes(Long movieId, Long cinemaId, LocalDate showDate) {
        // Bước 1: Chọn phương thức truy vấn phù hợp dựa trên tổ hợp các tham số lọc được truyền vào
        List<Showtime> list;
        if (movieId != null && cinemaId != null && showDate != null) {
            // Lọc theo cả 3 tiêu chí: phim, rạp và ngày chiếu
            list = showtimeRepository.findByMovieIdAndCinemaIdAndShowDate(movieId, cinemaId, showDate);
        } else if (movieId != null && showDate != null) {
            // Lọc theo phim và ngày chiếu
            list = showtimeRepository.findByMovieIdAndShowDate(movieId, showDate);
        } else if (cinemaId != null && showDate != null) {
            // Lọc theo rạp và ngày chiếu
            list = showtimeRepository.findByCinemaIdAndShowDate(cinemaId, showDate);
        } else if (movieId != null) {
            // Chỉ lọc theo phim
            list = showtimeRepository.findByMovieId(movieId);
        } else if (cinemaId != null) {
            // Chỉ lọc theo rạp
            list = showtimeRepository.findByCinemaId(cinemaId);
        } else if (showDate != null) {
            // Chỉ lọc theo ngày chiếu
            list = showtimeRepository.findByShowDate(showDate);
        } else {
            // Không truyền bộ lọc nào -> lấy toàn bộ danh sách suất chiếu
            list = showtimeRepository.findAll();
        }

        // Bước 2: Chuyển đổi từng đối tượng Entity (Showtime) sang DTO phản hồi (ShowtimeResponse)
        return list.stream()
                .map(ShowtimeResponse::fromEntity)
                .toList();
    }

    /**
     * Lấy thông tin chi tiết của một suất chiếu dựa theo mã ID.
     * <p>
     * Giải thích annotation:
     * {@code @Transactional(readOnly = true)}: Giao dịch chỉ đọc dữ liệu, không thực hiện ghi/sửa.
     * </p>
     *
     * @param id Mã ID của suất chiếu cần tìm.
     * @return Đối tượng {@link ShowtimeResponse} chứa thông tin chi tiết của suất chiếu.
     * @throws IllegalArgumentException Nếu không tìm thấy suất chiếu có ID tương ứng trong cơ sở dữ liệu.
     */
    @Transactional(readOnly = true)
    public ShowtimeResponse getShowtimeById(Long id) {
        // Tìm suất chiếu theo ID, nếu không có thì báo lỗi
        Showtime st = showtimeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy suất chiếu với ID: " + id));
        // Chuyển đổi Entity sang DTO và trả về
        return ShowtimeResponse.fromEntity(st);
    }

    /**
     * Tạo mới một suất chiếu trong hệ thống.
     * <p>
     * Giải thích annotation:
     * {@code @Transactional}: Đảm bảo toàn bộ thao tác lưu dữ liệu diễn ra trong một giao dịch an toàn; nếu có lỗi xảy ra giữa chừng, mọi thay đổi sẽ được hoàn tác (rollback).
     * </p>
     *
     * @param request Đối tượng {@link ShowtimeRequest} chứa thông tin đầu vào (ID phim, ID rạp, ngày chiếu, giờ chiếu, định dạng phim).
     * @return Đối tượng {@link ShowtimeResponse} biểu diễn suất chiếu vừa được lưu thành công.
     * @throws IllegalArgumentException Nếu không tìm thấy phim hoặc rạp tương ứng với ID trong request.
     */
    @Transactional
    public ShowtimeResponse createShowtime(ShowtimeRequest request) {
        // Bước 1: Kiểm tra và lấy thông tin phim từ database
        Movie m = movieRepository.findById(request.getMovieId())
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy phim với ID: " + request.getMovieId()));

        // Bước 2: Kiểm tra và lấy thông tin rạp chiếu từ database
        Cinema c = cinemaRepository.findById(request.getCinemaId())
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy rạp chiếu với ID: " + request.getCinemaId()));

        // Bước 3: Khởi tạo đối tượng Showtime mới và gán đầy đủ các thông tin từ request
        Showtime st = new Showtime();
        st.setMovie(m);
        st.setCinema(c);
        st.setShowDate(request.getShowDate());
        st.setShowTime(request.getShowTime());
        st.setMovieVersion(request.getMovieVersion().trim());

        // Bước 4: Lưu suất chiếu xuống database và chuyển sang DTO để trả về
        Showtime saved = showtimeRepository.save(st);
        return ShowtimeResponse.fromEntity(saved);
    }

    /**
     * Cập nhật thông tin của một suất chiếu đã tồn tại.
     * <p>
     * Giải thích annotation:
     * {@code @Transactional}: Đảm bảo tính toàn vẹn dữ liệu khi cập nhật; tự động hoàn tác nếu phát sinh lỗi.
     * </p>
     *
     * @param id      Mã ID của suất chiếu cần cập nhật.
     * @param request Đối tượng {@link ShowtimeRequest} chứa các thông tin mới cần thay đổi.
     * @return Đối tượng {@link ShowtimeResponse} chứa thông tin suất chiếu sau khi đã cập nhật.
     * @throws IllegalArgumentException Nếu không tìm thấy suất chiếu, phim hoặc rạp tương ứng.
     */
    @Transactional
    public ShowtimeResponse updateShowtime(Long id, ShowtimeRequest request) {
        // Bước 1: Tìm suất chiếu hiện có theo ID, báo lỗi nếu không tồn tại
        Showtime existing = showtimeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy suất chiếu với ID: " + id));

        // Bước 2: Tìm phim mới theo movieId trong request
        Movie m = movieRepository.findById(request.getMovieId())
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy phim với ID: " + request.getMovieId()));

        // Bước 3: Tìm rạp chiếu mới theo cinemaId trong request
        Cinema c = cinemaRepository.findById(request.getCinemaId())
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy rạp chiếu với ID: " + request.getCinemaId()));

        // Bước 4: Cập nhật lại các trường dữ liệu cho suất chiếu
        existing.setMovie(m);
        existing.setCinema(c);
        existing.setShowDate(request.getShowDate());
        existing.setShowTime(request.getShowTime());
        existing.setMovieVersion(request.getMovieVersion().trim());

        // Bước 5: Lưu lại vào database và trả về dữ liệu mới dưới dạng DTO
        Showtime updated = showtimeRepository.save(existing);
        return ShowtimeResponse.fromEntity(updated);
    }

    /**
     * Xóa một suất chiếu khỏi hệ thống theo mã ID.
     * <p>
     * Giải thích annotation:
     * {@code @Transactional}: Quản lý giao dịch xóa dữ liệu trong database một cách an toàn.
     * </p>
     *
     * @param id Mã ID của suất chiếu cần xóa.
     * @throws IllegalArgumentException Nếu suất chiếu với ID này không tồn tại.
     */
    @Transactional
    public void deleteShowtime(Long id) {
        // Bước 1: Kiểm tra xem suất chiếu có tồn tại trước khi xóa hay không
        if (!showtimeRepository.existsById(id)) {
            throw new IllegalArgumentException("Không tìm thấy suất chiếu với ID: " + id);
        }
        // Bước 2: Thực hiện xóa bản ghi khỏi bảng suất chiếu
        showtimeRepository.deleteById(id);
    }
}
