package com.example.main.service;

import com.example.main.dto.CinemaSystemRequest;
import com.example.main.dto.CinemaSystemResponse;
import com.example.main.entity.CinemaSystem;
import com.example.main.repository.CinemaSystemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Lớp dịch vụ xử lý các nghiệp vụ quản lý hệ thống/chuỗi rạp chiếu phim (ví dụ: CGV, Lotte Cinema, BHD Star, Galaxy...)
 * gồm lấy danh sách, xem chi tiết, thêm mới, cập nhật và xóa hệ thống rạp
 * trong hệ thống quản lý rạp chiếu phim.
 *
 * <p>Vị trí trong kiến trúc (Entity → Repository → Service → Controller):
 * Lớp này thuộc tầng <b>Service</b> (tầng xử lý logic nghiệp vụ), nằm giữa
 * Controller (tiếp nhận yêu cầu HTTP) và Repository (truy xuất cơ sở dữ liệu).
 *
 * <p>Giải thích các annotation trên class:
 * <ul>
 *   <li>{@code @Service}: Đánh dấu đây là lớp chứa logic xử lý nghiệp vụ để Spring tự động quản lý.</li>
 *   <li>{@code @RequiredArgsConstructor}: Của thư viện Lombok, tự động tạo hàm khởi tạo cho trường {@code final} để Spring tự động đưa {@code CinemaSystemRepository} vào sử dụng.</li>
 * </ul>
 */
@Service
@RequiredArgsConstructor
public class CinemaSystemService {

    // Công cụ truy xuất và lưu trữ dữ liệu bảng hệ thống rạp (CinemaSystem) trong cơ sở dữ liệu.
    private final CinemaSystemRepository cinemaSystemRepository;

    /**
     * Lấy danh sách toàn bộ các hệ thống rạp hiện có trong cơ sở dữ liệu.
     *
     * <p>Annotation {@code @Transactional(readOnly = true)}: Đánh dấu phương thức chỉ đọc dữ liệu,
     * giúp tối ưu tốc độ truy vấn và đảm bảo tính nhất quán khi đọc dữ liệu.
     *
     * @return Danh sách các đối tượng {@link CinemaSystemResponse} chứa thông tin từng hệ thống rạp.
     */
    @Transactional(readOnly = true)
    public List<CinemaSystemResponse> getAllSystems() {
        // Truy vấn tất cả bản ghi hệ thống rạp trong DB và chuyển đổi sang dạng CinemaSystemResponse.
        return cinemaSystemRepository.findAll().stream()
                .map(CinemaSystemResponse::fromEntity)
                .toList();
    }

    /**
     * Tìm kiếm và lấy thông tin chi tiết của một hệ thống rạp theo mã ID.
     *
     * <p>Annotation {@code @Transactional(readOnly = true)}: Chỉ đọc dữ liệu từ cơ sở dữ liệu, không thêm/sửa/xóa.
     *
     * @param id Mã ID của hệ thống rạp cần tìm.
     * @return {@link CinemaSystemResponse} chứa thông tin chi tiết của hệ thống rạp tìm được.
     */
    @Transactional(readOnly = true)
    public CinemaSystemResponse getSystemById(Long id) {
        // Tìm hệ thống rạp theo ID; nếu không tồn tại thì ném ngoại lệ báo lỗi.
        CinemaSystem system = cinemaSystemRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy hệ thống rạp với ID: " + id));
        return CinemaSystemResponse.fromEntity(system);
    }

    /**
     * Tạo mới một hệ thống rạp chiếu phim vào cơ sở dữ liệu (có kiểm tra trùng tên).
     *
     * <p>Annotation {@code @Transactional}: Đảm bảo quá trình tạo mới được thực hiện trọn vẹn;
     * nếu có lỗi xảy ra thì toàn bộ thay đổi sẽ bị hủy bỏ.
     *
     * @param request Đối tượng chứa tên hệ thống rạp mới cần tạo.
     * @return {@link CinemaSystemResponse} của hệ thống rạp vừa được lưu thành công.
     */
    @Transactional
    public CinemaSystemResponse createSystem(CinemaSystemRequest request) {
        // Bước 1: Cắt khoảng trắng thừa ở hai đầu tên hệ thống rạp và kiểm tra tên đã tồn tại chưa (không phân biệt chữ hoa/thường).
        String trimmedName = request.getName().trim();
        if (cinemaSystemRepository.existsByNameIgnoreCase(trimmedName)) {
            throw new IllegalArgumentException("Hệ thống rạp '" + trimmedName + "' đã tồn tại");
        }

        // Bước 2: Khởi tạo đối tượng CinemaSystem mới, lưu xuống database và chuyển sang DTO để trả về.
        CinemaSystem newSystem = new CinemaSystem(trimmedName);
        CinemaSystem saved = cinemaSystemRepository.save(newSystem);
        return CinemaSystemResponse.fromEntity(saved);
    }

    /**
     * Cập nhật tên của một hệ thống rạp đã tồn tại theo mã ID.
     *
     * <p>Annotation {@code @Transactional}: Đảm bảo mọi thay đổi được lưu đồng bộ xuống cơ sở dữ liệu hoặc hoàn tác khi có lỗi.
     *
     * @param id      Mã ID của hệ thống rạp cần sửa.
     * @param request Đối tượng chứa tên mới cần cập nhật.
     * @return {@link CinemaSystemResponse} chứa thông tin sau khi đã cập nhật.
     */
    @Transactional
    public CinemaSystemResponse updateSystem(Long id, CinemaSystemRequest request) {
        // Bước 1: Tìm hệ thống rạp cần cập nhật theo ID; nếu không thấy thì báo lỗi.
        CinemaSystem system = cinemaSystemRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy hệ thống rạp với ID: " + id));

        // Bước 2: Chuẩn hóa tên mới và kiểm tra xem tên đó có bị trùng với một hệ thống rạp khác (khác ID hiện tại) hay không.
        String trimmedName = request.getName().trim();
        cinemaSystemRepository.findByNameIgnoreCase(trimmedName)
                .ifPresent(existing -> {
                    if (!existing.getId().equals(id)) {
                        throw new IllegalArgumentException("Tên hệ thống rạp '" + trimmedName + "' đã được sử dụng");
                    }
                });

        // Bước 3: Cập nhật tên mới, lưu xuống database và trả về kết quả dạng DTO.
        system.setName(trimmedName);
        CinemaSystem updated = cinemaSystemRepository.save(system);
        return CinemaSystemResponse.fromEntity(updated);
    }

    /**
     * Xóa một hệ thống rạp khỏi cơ sở dữ liệu theo mã ID.
     *
     * <p>Annotation {@code @Transactional}: Đảm bảo thao tác xóa diễn ra an toàn, trọn vẹn trong một giao dịch.
     *
     * @param id Mã ID của hệ thống rạp cần xóa.
     */
    @Transactional
    public void deleteSystem(Long id) {
        // Bước 1: Kiểm tra hệ thống rạp có tồn tại trong database hay không; nếu không thì báo lỗi.
        if (!cinemaSystemRepository.existsById(id)) {
            throw new IllegalArgumentException("Không tìm thấy hệ thống rạp với ID: " + id);
        }
        // Bước 2: Thực hiện xóa hệ thống rạp khỏi cơ sở dữ liệu.
        cinemaSystemRepository.deleteById(id);
    }
}
