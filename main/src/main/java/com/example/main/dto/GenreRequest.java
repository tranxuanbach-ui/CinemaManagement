package com.example.main.dto;

/**
 * Lớp DTO (Data Transfer Object - Đối tượng truyền dữ liệu) dùng để đóng gói thông tin thể loại phim
 * khi phía giao diện (Client) gửi yêu cầu tạo mới hoặc chỉnh sửa tên thể loại lên máy chủ (Server).
 *
 * <p>Kiến trúc tầng: Thuộc tầng DTO (Request DTO), nhận dữ liệu JSON tại tầng Controller
 * và truyền vào tầng Service để xử lý lưu trữ vào bảng Genre ở tầng Entity.
 * Lớp này không sử dụng annotation nào ở cấp class.</p>
 */
public class GenreRequest {

    /**
     * Tên của thể loại phim (ví dụ: "Hành động", "Kinh dị", "Tình cảm").
     */
    private String name;

    /**
     * Hàm khởi tạo mặc định không tham số.
     * Dùng để Spring/Jackson tự động tạo đối tượng khi chuyển đổi JSON từ Client gửi lên.
     */
    public GenreRequest() {}

    /**
     * Lấy tên thể loại phim từ yêu cầu gửi lên.
     *
     * @return Chuỗi tên thể loại phim.
     */
    public String getName() {
        return name;
    }

    /**
     * Gán tên thể loại phim vào đối tượng yêu cầu.
     *
     * @param name Tên thể loại phim cần thiết lập.
     */
    public void setName(String name) {
        this.name = name;
    }
}