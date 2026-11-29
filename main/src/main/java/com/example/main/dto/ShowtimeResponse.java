package com.example.main.dto;

import com.example.main.entity.Showtime;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Lớp DTO (Data Transfer Object - Đối tượng truyền dữ liệu) dùng để đóng gói đầy đủ thông tin một suất chiếu phim
 * khi máy chủ (Server) trả dữ liệu JSON về cho phía giao diện (Client).
 *
 * <p>Kiến trúc tầng: Thuộc tầng DTO (Response DTO), làm phẳng dữ liệu từ bảng Showtime (tầng Entity) cùng với
 * thông tin liên quan từ các bảng Movie, Cinema và CinemaSystem để Client dễ dàng hiển thị lịch chiếu.</p>
 *
 * <p>Giải thích các annotation trên class:
 * <ul>
 *   <li>{@code @Data}: Annotation của thư viện Lombok, tự động tạo các hàm getter, setter, toString, equals và hashCode.</li>
 *   <li>{@code @Builder}: Annotation của Lombok, cho phép tạo đối tượng theo mẫu Builder gọn gàng.</li>
 *   <li>{@code @NoArgsConstructor}: Annotation của Lombok, tự động tạo hàm khởi tạo không tham số.</li>
 *   <li>{@code @AllArgsConstructor}: Annotation của Lombok, tự động tạo hàm khởi tạo gồm tất cả các trường.</li>
 * </ul></p>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ShowtimeResponse {

    /**
     * Mã định danh duy nhất (khóa chính) của suất chiếu trong cơ sở dữ liệu.
     */
    private Long id;

    /**
     * Mã định danh (ID) của bộ phim được chiếu (khóa ngoại trỏ sang bảng Movie, quan hệ 1-N).
     */
    private Long movieId;

    /**
     * Tên của bộ phim được chiếu (lấy từ bảng Movie để Client hiển thị trực tiếp).
     */
    private String movieTitle;

    /**
     * Mã định danh (ID) của rạp chiếu phim (khóa ngoại trỏ sang bảng Cinema, quan hệ 1-N).
     */
    private Long cinemaId;

    /**
     * Tên của rạp chiếu phim (lấy từ bảng Cinema, ví dụ: "CGV Vincom Center").
     */
    private String cinemaName;

    /**
     * Mã định danh (ID) của hệ thống rạp chủ quản (lấy gián tiếp từ Cinema -> CinemaSystem).
     */
    private Long systemId;

    /**
     * Tên của hệ thống rạp chủ quản (ví dụ: "CGV", "Lotte Cinema").
     */
    private String systemName;

    /**
     * Ngày chiếu phim.
     *
     * <ul>
     *   <li>{@code @JsonFormat(pattern = "yyyy-MM-dd")}: Định dạng ngày xuất ra JSON theo chuẩn Năm-Tháng-Ngày (ví dụ: "2026-11-30").</li>
     * </ul>
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate showDate;

    /**
     * Giờ bắt đầu suất chiếu.
     *
     * <ul>
     *   <li>{@code @JsonFormat(pattern = "HH:mm")}: Định dạng giờ xuất ra JSON theo chuẩn Giờ:Phút (ví dụ: "19:30").</li>
     * </ul>
     */
    @JsonFormat(pattern = "HH:mm")
    private LocalTime showTime;

    /**
     * Phiên bản chiếu của bộ phim (ví dụ: "2D Phụ đề", "3D Lồng tiếng", "IMAX").
     */
    private String movieVersion;

    /**
     * Phương thức tiện ích (hàm tĩnh) chuyển đổi từ đối tượng Entity {@link Showtime} (lấy từ cơ sở dữ liệu)
     * sang đối tượng {@link ShowtimeResponse} để trả về cho API.
     *
     * @param entity Đối tượng Showtime lấy từ cơ sở dữ liệu.
     * @return Đối tượng ShowtimeResponse đã tổng hợp đủ thông tin phim, rạp, hệ thống rạp và ngày giờ chiếu; hoặc {@code null} nếu đầu vào là null.
     */
    public static ShowtimeResponse fromEntity(Showtime entity) {
        // Bước 1: Kiểm tra nếu đối tượng Entity truyền vào là null thì trả về null ngay để tránh lỗi
        if (entity == null) return null;

        // Bước 2: Khởi tạo biến tạm và trích xuất thông tin hệ thống rạp (CinemaSystem) thông qua đối tượng rạp (Cinema) nếu có
        Long sysId = null;
        String sysName = null;
        if (entity.getCinema() != null && entity.getCinema().getSystem() != null) {
            sysId = entity.getCinema().getSystem().getId();
            sysName = entity.getCinema().getSystem().getName();
        }

        // Bước 3: Dùng Builder để đóng gói toàn bộ thông tin suất chiếu, phim, rạp và hệ thống rạp thành DTO trả về
        return ShowtimeResponse.builder()
                .id(entity.getId())
                .movieId(entity.getMovie() != null ? entity.getMovie().getId() : null)
                .movieTitle(entity.getMovie() != null ? entity.getMovie().getTitle() : null)
                .cinemaId(entity.getCinema() != null ? entity.getCinema().getId() : null)
                .cinemaName(entity.getCinema() != null ? entity.getCinema().getName() : null)
                .systemId(sysId)
                .systemName(sysName)
                .showDate(entity.getShowDate())
                .showTime(entity.getShowTime())
                .movieVersion(entity.getMovieVersion())
                .build();
    }
}