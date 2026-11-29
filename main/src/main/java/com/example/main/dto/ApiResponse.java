package com.example.main.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Lớp DTO dùng để chuẩn hóa cấu trúc dữ liệu JSON trả về cho client (Response DTO) trong hệ thống quản lý rạp chiếu phim.
 * Mọi API sau khi xử lý xong đều có thể bọc kết quả vào lớp này để frontend dễ dàng kiểm tra thành công hay thất bại.
 *
 * <p>Giải thích các annotation trên class:
 * <ul>
 *   <li>{@code @Data}: Tự động tạo sẵn các hàm lấy/gán giá trị (getter/setter), toString, equals và hashCode để không phải viết thủ công.</li>
 *   <li>{@code @Builder}: Cho phép tạo nhanh đối tượng theo kiểu lắp ghép từng trường (ví dụ: ApiResponse.builder().success(true).build()).</li>
 *   <li>{@code @NoArgsConstructor}: Tự động tạo hàm khởi tạo không có tham số.</li>
 *   <li>{@code @AllArgsConstructor}: Tự động tạo hàm khởi tạo nhận vào đầy đủ tất cả các trường của lớp.</li>
 * </ul>
 *
 * <p>Vị trí kiến trúc: Thuộc tầng DTO (Data Transfer Object), làm cầu nối đóng gói dữ liệu phản hồi từ tầng Controller trả về cho Client,
 * tách biệt khỏi tầng Entity (bảng database) và Repository/Service.
 *
 * @param <T> Kiểu dữ liệu linh hoạt của phần nội dung trả về (ví dụ: thông tin User, danh sách Phim, hoặc không có dữ liệu).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApiResponse<T> {
    /**
     * Cờ trạng thái cho biết yêu cầu gọi API có thành công hay không (true = thành công, false = thất bại).
     * Trường DTO thuần túy, không ánh xạ cột hay quan hệ database.
     */
    private boolean success;

    /**
     * Thông báo ngắn gọn bằng chữ mô tả kết quả xử lý (ví dụ: "Đăng nhập thành công" hoặc thông báo lỗi).
     * Trường DTO thuần túy, không ánh xạ cột hay quan hệ database.
     */
    private String message;

    /**
     * Dữ liệu thực tế đi kèm trong phản hồi (có thể là một đối tượng, danh sách hoặc null nếu chỉ cần trả thông báo).
     * Trường DTO thuần túy với kiểu dữ liệu tổng quát T, không có quan hệ database trực tiếp.
     */
    private T data;

    /**
     * Hàm tiện ích tạo nhanh một phản hồi API ở trạng thái THÀNH CÔNG có kèm theo dữ liệu trả về.
     *
     * @param message Nội dung thông báo kết quả thành công gửi cho client.
     * @param data    Dữ liệu kết quả cần trả về (ví dụ: thông tin người dùng, vé đã đặt...).
     * @param <T>     Kiểu dữ liệu của phần data.
     * @return Đối tượng ApiResponse với success = true, message và data tương ứng.
     */
    public static <T> ApiResponse<T> success(String message, T data) {
        // Bước 1: Dùng Builder khởi tạo đối tượng ApiResponse với trạng thái thành công (true)
        // Bước 2: Gán thông báo và dữ liệu đi kèm rồi trả về kết quả
        return ApiResponse.<T>builder()
                .success(true)
                .message(message)
                .data(data)
                .build();
    }

    /**
     * Hàm tiện ích tạo nhanh một phản hồi API ở trạng thái THÀNH CÔNG nhưng không cần trả kèm dữ liệu (data = null).
     *
     * @param message Nội dung thông báo kết quả thành công gửi cho client.
     * @param <T>     Kiểu dữ liệu tổng quát (trong trường hợp này data mang giá trị null).
     * @return Đối tượng ApiResponse với success = true, message tương ứng và data = null.
     */
    public static <T> ApiResponse<T> success(String message) {
        // Bước 1: Dùng Builder khởi tạo đối tượng ApiResponse với trạng thái thành công (true)
        // Bước 2: Gán thông báo, đặt data là null vì API này không cần trả dữ liệu chi tiết
        return ApiResponse.<T>builder()
                .success(true)
                .message(message)
                .data(null)
                .build();
    }

    /**
     * Hàm tiện ích tạo nhanh một phản hồi API ở trạng thái THẤT BẠI (lỗi) kèm thông báo lỗi.
     *
     * @param message Thông báo giải thích nguyên nhân lỗi để hiển thị cho người dùng.
     * @param <T>     Kiểu dữ liệu tổng quát (trong trường hợp lỗi thì data thường là null).
     * @return Đối tượng ApiResponse với success = false, thông báo lỗi và data = null.
     */
    public static <T> ApiResponse<T> error(String message) {
        // Bước 1: Dùng Builder khởi tạo đối tượng ApiResponse với trạng thái thất bại (false)
        // Bước 2: Gán thông báo lỗi và đặt data là null rồi trả về
        return ApiResponse.<T>builder()
                .success(false)
                .message(message)
                .data(null)
                .build();
    }
}
