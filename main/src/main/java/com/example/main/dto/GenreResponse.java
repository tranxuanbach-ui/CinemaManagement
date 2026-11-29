package com.example.main.dto;

/**
 * Lớp DTO (Data Transfer Object - Đối tượng truyền dữ liệu) dùng để đóng gói thông tin thể loại phim
 * khi máy chủ (Server) trả kết quả JSON về cho phía giao diện (Client).
 *
 * <p>Kiến trúc tầng: Thuộc tầng DTO (Response DTO), đại diện cho dữ liệu đầu ra của bảng Genre (tầng Entity)
 * sau khi đi qua tầng Service và tầng Controller.
 * Lớp này không sử dụng annotation nào ở cấp class.</p>
 */
public class GenreResponse {

    /**
     * Mã định danh duy nhất (khóa chính) của thể loại phim trong cơ sở dữ liệu.
     */
    private Long id;

    /**
     * Tên của thể loại phim (ví dụ: "Hoạt hình", "Khoa học viễn tưởng").
     */
    private String name;

    /**
     * Hàm khởi tạo mặc định không tham số.
     * Dùng để khởi tạo đối tượng rỗng khi cần gán giá trị từng bước hoặc chuyển đổi JSON.
     */
    public GenreResponse() {}

    /**
     * Hàm khởi tạo đầy đủ thông tin thể loại phim.
     *
     * @param id Mã định danh của thể loại.
     * @param name Tên của thể loại phim.
     */
    public GenreResponse(Long id, String name) {
        // Gán mã ID và tên thể loại vào các thuộc tính của đối tượng
        this.id = id;
        this.name = name;
    }

    /**
     * Lấy mã định danh (ID) của thể loại phim.
     *
     * @return Số nguyên dài là ID thể loại.
     */
    public Long getId() {
        return id;
    }

    /**
     * Gán mã định danh (ID) cho thể loại phim.
     *
     * @param id ID thể loại cần thiết lập.
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Lấy tên của thể loại phim.
     *
     * @return Chuỗi tên thể loại.
     */
    public String getName() {
        return name;
    }

    /**
     * Gán tên cho thể loại phim.
     *
     * @param name Tên thể loại cần thiết lập.
     */
    public void setName(String name) {
        this.name = name;
    }
}