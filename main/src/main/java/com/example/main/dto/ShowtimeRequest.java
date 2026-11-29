package com.example.main.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import tools.jackson.databind.annotation.JsonDeserialize;
import tools.jackson.databind.ext.javatime.deser.LocalDateDeserializer;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Lớp DTO (Data Transfer Object - Đối tượng truyền dữ liệu) dùng để đóng gói thông tin đầu vào
 * khi phía Client gửi yêu cầu tạo mới hoặc cập nhật một suất chiếu phim (lịch chiếu) lên máy chủ.
 *
 * <p>Kiến trúc tầng: Thuộc tầng DTO (Request DTO), đứng ở lớp tiếp nhận dữ liệu từ API (tầng Controller),
 * kiểm tra định dạng ngày/giờ và tính hợp lệ trước khi chuyển xuống tầng Service lưu vào bảng Showtime (tầng Entity).</p>
 *
 * <p>Giải thích các annotation trên class:
 * <ul>
 *   <li>{@code @Data}: Annotation của thư viện Lombok, tự động tạo sẵn các hàm getter, setter, toString, equals, hashCode.</li>
 *   <li>{@code @Builder}: Annotation của Lombok, hỗ trợ tạo đối tượng theo mẫu Builder.</li>
 *   <li>{@code @NoArgsConstructor}: Annotation của Lombok, tự động tạo hàm khởi tạo không tham số.</li>
 *   <li>{@code @AllArgsConstructor}: Annotation của Lombok, tự động tạo hàm khởi tạo gồm tất cả các trường.</li>
 *   <li>{@code @JsonIgnoreProperties(ignoreUnknown = true)}: Nếu JSON từ Client gửi lên có các trường thừa không khai báo ở đây thì tự động bỏ qua, không báo lỗi.</li>
 * </ul></p>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class ShowtimeRequest {

    /**
     * Mã định danh (ID) của bộ phim được chiếu trong suất này.
     * Đây là giá trị khóa ngoại liên kết đến bảng Movie (quan hệ 1-N: 1 phim có nhiều suất chiếu).
     *
     * <ul>
     *   <li>{@code @NotNull}: Bắt buộc phải truyền lên ID phim, không được để trống (null).</li>
     *   <li>{@code @JsonProperty("movieId")}: Tên trường tương ứng trong chuỗi JSON gửi lên là "movieId".</li>
     * </ul>
     */
    @NotNull(message = "ID phim (movieId) không được để trống")
    @JsonProperty("movieId")
    private Long movieId;

    /**
     * Mã định danh (ID) của rạp chiếu nơi diễn ra suất chiếu này.
     * Đây là giá trị khóa ngoại liên kết đến bảng Cinema (quan hệ 1-N: 1 rạp có nhiều suất chiếu).
     *
     * <ul>
     *   <li>{@code @NotNull}: Bắt buộc phải truyền lên ID rạp chiếu, không được để trống (null).</li>
     *   <li>{@code @JsonProperty("cinemaId")}: Tên trường tương ứng trong chuỗi JSON gửi lên là "cinemaId".</li>
     * </ul>
     */
    @NotNull(message = "ID rạp chiếu (cinemaId) không được để trống")
    @JsonProperty("cinemaId")
    private Long cinemaId;

    /**
     * Ngày diễn ra suất chiếu (ví dụ: "2026-11-30").
     *
     * <ul>
     *   <li>{@code @NotNull}: Bắt buộc phải có ngày chiếu.</li>
     *   <li>{@code @JsonFormat(pattern = "yyyy-MM-dd")}: Quy định định dạng ngày trong JSON phải theo chuẩn Năm-Tháng-Ngày (ví dụ: 2026-11-30).</li>
     *   <li>{@code @JsonProperty("showDate")}: Tên trường tương ứng trong JSON là "showDate".</li>
     * </ul>
     */
    @NotNull(message = "Ngày chiếu (showDate) không được để trống (định dạng yyyy-MM-dd)")
    @JsonFormat(pattern = "yyyy-MM-dd")
    @JsonProperty("showDate")
    private LocalDate showDate;

    /**
     * Giờ bắt đầu của suất chiếu (ví dụ: "19:30" hoặc "19:30:00").
     *
     * <ul>
     *   <li>{@code @NotNull}: Bắt buộc phải có giờ chiếu.</li>
     *   <li>{@code @JsonFormat(pattern = "HH:mm[:ss]")}: Quy định định dạng giờ trong JSON theo chuẩn Giờ:Phút (và tùy chọn có thể kèm :Giây).</li>
     *   <li>{@code @JsonProperty("showTime")}: Tên trường tương ứng trong JSON là "showTime".</li>
     * </ul>
     */
    @NotNull(message = "Giờ chiếu (showTime) không được để trống (định dạng HH:mm hoặc HH:mm:ss)")
    @JsonFormat(pattern = "HH:mm[:ss]")
    @JsonProperty("showTime")
    private LocalTime showTime;

    /**
     * Phiên bản / định dạng chiếu của bộ phim (ví dụ: "2D Phụ đề", "3D Lồng tiếng", "IMAX").
     *
     * <ul>
     *   <li>{@code @NotBlank}: Không được null, rỗng hoặc chỉ gồm toàn khoảng trắng.</li>
     *   <li>{@code @Size(max = 50)}: Độ dài tối đa 50 ký tự.</li>
     *   <li>{@code @JsonProperty("movieVersion")}: Tên trường tương ứng trong JSON là "movieVersion".</li>
     * </ul>
     */
    @NotBlank(message = "Phiên bản phim (movieVersion) không được để trống")
    @Size(max = 50, message = "Phiên bản phim không được vượt quá 50 ký tự")
    @JsonProperty("movieVersion")
    private String movieVersion;
}