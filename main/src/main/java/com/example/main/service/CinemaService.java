package com.example.main.service;

import com.example.main.dto.CinemaRequest;
import com.example.main.dto.CinemaResponse;
import com.example.main.entity.Cinema;
import com.example.main.entity.CinemaSystem;
import com.example.main.repository.CinemaRepository;
import com.example.main.repository.CinemaSystemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Lớp dịch vụ xử lý các nghiệp vụ quản lý rạp chiếu phim cụ thể (ví dụ: CGV Vincom, Lotte Cầu Giấy...)
 * gồm lấy danh sách rạp (có thể lọc theo hệ thống rạp), xem chi tiết, thêm mới, cập nhật và xóa rạp
 * trong hệ thống quản lý rạp chiếu phim.
 *
 * <p>Vị trí trong kiến trúc (Entity → Repository → Service → Controller):
 * Lớp này thuộc tầng <b>Service</b> (tầng xử lý logic nghiệp vụ), nằm giữa
 * Controller (tiếp nhận yêu cầu HTTP) và Repository (truy xuất cơ sở dữ liệu).
 *
 * <p>Giải thích các annotation trên class:
 * <ul>
 *   <li>{@code @Service}: Đánh dấu đây là lớp chứa logic xử lý nghiệp vụ để Spring tự động quản lý.</li>
 *   <li>{@code @RequiredArgsConstructor}: Của thư viện Lombok, tự động tạo constructor cho các trường {@code final} để Spring tự động đưa các Repository vào lớp này.</li>
 * </ul>
 */
@Service
@RequiredArgsConstructor
public class CinemaService {

    // Công cụ truy xuất và lưu trữ dữ liệu bảng rạp chiếu (Cinema) trong cơ sở dữ liệu.
    private final CinemaRepository cinemaRepository;
    // Công cụ truy xuất bảng hệ thống rạp (CinemaSystem) để kiểm tra rạp thuộc hệ thống nào (như CGV, Lotte, BHD...).
    private final CinemaSystemRepository cinemaSystemRepository;

    /**
     * Lấy danh sách các rạp chiếu phim; có thể lọc theo mã hệ thống rạp nếu được truyền vào.
     *
     * <p>Annotation {@code @Transactional(readOnly = true)}: Đánh dấu phương thức chỉ đọc dữ liệu từ cơ sở dữ liệu,
     * giúp tối ưu hiệu năng truy vấn.
     *
     * @param systemId Mã ID của hệ thống rạp cần lọc (nếu bằng {@code null} thì lấy tất cả các rạp của mọi hệ thống).
     * @return Danh sách các đối tượng {@link CinemaResponse} chứa thông tin từng rạp chiếu.
     */
    @Transactional(readOnly = true)
    public List<CinemaResponse> getAllCinemas(Long systemId) {
        // Bước 1: Nếu có truyền systemId thì chỉ lấy các rạp thuộc hệ thống đó; ngược lại lấy toàn bộ danh sách rạp.
        List<Cinema> cinemas = (systemId != null)
                ? cinemaRepository.findBySystemId(systemId)
                : cinemaRepository.findAll();

        // Bước 2: Chuyển đổi danh sách thực thể Cinema sang danh sách CinemaResponse để trả về.
        return cinemas.stream()
                .map(CinemaResponse::fromEntity)
                .toList();
    }

    /**
     * Tìm kiếm và lấy thông tin chi tiết của một rạp chiếu phim theo mã ID.
     *
     * <p>Annotation {@code @Transactional(readOnly = true)}: Chỉ đọc dữ liệu, không thực hiện thay đổi trong database.
     *
     * @param id Mã ID của rạp chiếu cần tìm.
     * @return {@link CinemaResponse} chứa thông tin chi tiết của rạp chiếu.
     */
    @Transactional(readOnly = true)
    public CinemaResponse getCinemaById(Long id) {
        // Tìm rạp theo ID trong cơ sở dữ liệu; nếu không có thì ném ngoại lệ báo không tìm thấy.
        Cinema c = cinemaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy rạp chiếu với ID: " + id));
        return CinemaResponse.fromEntity(c);
    }

    /**
     * Tạo mới một rạp chiếu phim và gắn vào một hệ thống rạp đã có trong cơ sở dữ liệu.
     *
     * <p>Annotation {@code @Transactional}: Đảm bảo quá trình kiểm tra và lưu rạp mới được thực hiện trọn vẹn,
     * nếu có lỗi sẽ hủy bỏ toàn bộ thao tác.
     *
     * @param request Đối tượng chứa tên rạp mới và mã ID của hệ thống rạp chủ quản.
     * @return {@link CinemaResponse} của rạp chiếu vừa được tạo thành công.
     */
    @Transactional
    public CinemaResponse createCinema(CinemaRequest request) {
        // Bước 1: Kiểm tra hệ thống rạp (CinemaSystem) theo systemId có tồn tại hay không.
        CinemaSystem system = cinemaSystemRepository.findById(request.getSystemId())
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy hệ thống rạp với ID: " + request.getSystemId()));

        // Bước 2: Cắt khoảng trắng thừa ở tên rạp và kiểm tra tên rạp này đã tồn tại trong cùng hệ thống rạp đó chưa (không phân biệt hoa thường).
        String trimmedName = request.getName().trim();
        if (cinemaRepository.existsByNameIgnoreCaseAndSystemId(trimmedName, system.getId())) {
            throw new IllegalArgumentException("Rạp '" + trimmedName + "' đã tồn tại trong hệ thống " + system.getName());
        }

        // Bước 3: Khởi tạo đối tượng Cinema mới, gán tên rạp và hệ thống rạp tương ứng.
        Cinema newCinema = new Cinema();
        newCinema.setName(trimmedName);
        newCinema.setSystem(system);

        // Bước 4: Lưu rạp mới xuống cơ sở dữ liệu và chuyển sang dạng CinemaResponse để trả về.
        Cinema saved = cinemaRepository.save(newCinema);
        return CinemaResponse.fromEntity(saved);
    }

    /**
     * Cập nhật thông tin (tên rạp hoặc hệ thống rạp chủ quản) của một rạp chiếu đã tồn tại.
     *
     * <p>Annotation {@code @Transactional}: Đảm bảo mọi thay đổi được lưu đồng bộ hoặc hoàn tác nếu phát sinh lỗi.
     *
     * @param id      Mã ID của rạp chiếu cần cập nhật.
     * @param request Thông tin mới cần cập nhật (tên rạp mới và mã hệ thống rạp mới).
     * @return {@link CinemaResponse} chứa thông tin rạp sau khi đã chỉnh sửa.
     */
    @Transactional
    public CinemaResponse updateCinema(Long id, CinemaRequest request) {
        // Bước 1: Tìm rạp chiếu hiện có theo ID; nếu không thấy thì báo lỗi.
        Cinema existingCinema = cinemaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy rạp chiếu với ID: " + id));

        // Bước 2: Tìm hệ thống rạp mới theo systemId; nếu không tồn tại thì báo lỗi.
        CinemaSystem system = cinemaSystemRepository.findById(request.getSystemId())
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy hệ thống rạp với ID: " + request.getSystemId()));

        // Bước 3: Kiểm tra xem tên rạp hoặc hệ thống rạp có thay đổi so với trước không.
        String trimmedName = request.getName().trim();
        boolean isSameName = existingCinema.getName().equalsIgnoreCase(trimmedName);
        boolean isSameSystem = existingCinema.getSystem().getId().equals(system.getId());

        // Bước 4: Nếu có thay đổi tên hoặc chuyển sang hệ thống rạp khác, kiểm tra xem tên rạp mới có bị trùng trong hệ thống đích không.
        if ((!isSameName || !isSameSystem) && cinemaRepository.existsByNameIgnoreCaseAndSystemId(trimmedName, system.getId())) {
            throw new IllegalArgumentException("Rạp '" + trimmedName + "' đã tồn tại trong hệ thống " + system.getName());
        }

        // Bước 5: Gán tên rạp mới và hệ thống rạp mới, lưu xuống database và trả về dữ liệu phản hồi.
        existingCinema.setName(trimmedName);
        existingCinema.setSystem(system);

        Cinema updated = cinemaRepository.save(existingCinema);
        return CinemaResponse.fromEntity(updated);
    }

    /**
     * Xóa một rạp chiếu phim khỏi cơ sở dữ liệu theo mã ID.
     *
     * <p>Annotation {@code @Transactional}: Đảm bảo thao tác xóa được thực hiện trọn vẹn trong một giao dịch.
     *
     * @param id Mã ID của rạp chiếu cần xóa.
     */
    @Transactional
    public void deleteCinema(Long id) {
        // Bước 1: Kiểm tra rạp có tồn tại trong cơ sở dữ liệu hay không; nếu không thì báo lỗi.
        if (!cinemaRepository.existsById(id)) {
            throw new IllegalArgumentException("Không tìm thấy rạp chiếu với ID: " + id);
        }
        // Bước 2: Thực hiện xóa rạp khỏi cơ sở dữ liệu theo ID.
        cinemaRepository.deleteById(id);
    }
}
