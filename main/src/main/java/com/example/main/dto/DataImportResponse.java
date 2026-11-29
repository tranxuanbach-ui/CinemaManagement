package com.example.main.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Lớp DTO (Data Transfer Object - Đối tượng truyền dữ liệu) dùng để đóng gói báo cáo kết quả tổng hợp
 * sau khi hệ thống thực hiện chức năng nhập/đồng bộ dữ liệu phim và suất chiếu từ tệp JSON.
 *
 * <p>Kiến trúc tầng: Thuộc tầng DTO (Response DTO). Tầng Service sẽ thống kê các số liệu trong quá trình đồng bộ
 * (bao nhiêu phim được thêm mới, cập nhật, xóa...) vào đối tượng này để tầng Controller trả về dạng JSON cho quản trị viên.</p>
 *
 * <p>Giải thích các annotation trên class:
 * <ul>
 *   <li>{@code @Data}: Annotation của thư viện Lombok, tự động sinh các hàm getter, setter, toString, equals và hashCode.</li>
 *   <li>{@code @Builder}: Annotation của Lombok, hỗ trợ tạo đối tượng theo mẫu Builder rất tiện lợi khi gán nhiều số liệu thống kê.</li>
 *   <li>{@code @NoArgsConstructor}: Annotation của Lombok, tự động tạo hàm khởi tạo không tham số.</li>
 *   <li>{@code @AllArgsConstructor}: Annotation của Lombok, tự động tạo hàm khởi tạo chứa đầy đủ tất cả các trường.</li>
 * </ul></p>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DataImportResponse {

    /**
     * Thông báo tóm tắt trạng thái hoặc kết quả của quá trình nhập dữ liệu (ví dụ: "Đồng bộ dữ liệu thành công").
     */
    private String message;

    /**
     * Tổng số bộ phim đọc được từ tệp JSON đầu vào.
     */
    private int totalJsonMovies;

    /**
     * Số lượng phim mới được thêm vào cơ sở dữ liệu trong lần đồng bộ này.
     */
    private int createdMovies;

    /**
     * Số lượng phim đã tồn tại trước đó và được cập nhật lại thông tin.
     */
    private int updatedMovies;

    /**
     * Số lượng phim cũ trong cơ sở dữ liệu đã bị xóa (do không còn trong danh sách JSON mới).
     */
    private int deletedMovies;

    /**
     * Số lượng bản ghi phim yêu thích (wishlist) của người dùng đã bị gỡ bỏ theo các phim bị xóa.
     */
    private int userWishlistsRemoved;

    /**
     * Tổng số suất chiếu đã được nhập vào hệ thống trong quá trình đồng bộ.
     */
    private int totalShowtimesImported;

    /**
     * Danh sách tên các bộ phim đã bị xóa khỏi cơ sở dữ liệu để quản trị viên dễ kiểm tra.
     */
    private List<String> deletedMovieTitles;

    /**
     * Danh sách tên các bộ phim đã được cập nhật thông tin.
     */
    private List<String> updatedMovieTitles;

    /**
     * Danh sách tên các bộ phim mới được tạo thêm vào hệ thống.
     */
    private List<String> createdMovieTitles;
}
