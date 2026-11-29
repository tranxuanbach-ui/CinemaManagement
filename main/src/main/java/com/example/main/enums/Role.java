package com.example.main.enums;

/**
 * Enum định nghĩa các vai trò (quyền hạn) của tài khoản người dùng trong hệ thống quản lý rạp chiếu phim.
 * <p>
 * Vai trò trong hệ thống: Dùng để phân biệt các nhóm người dùng (khách hàng, nhân viên, quản trị viên),
 * làm cơ sở cho việc kiểm tra quyền truy cập các chức năng và API bảo mật.
 * <p>
 * Vị trí trong kiến trúc: Thuộc nhóm hằng số/kiểu liệt kê (Enum) dùng chung xuyên suốt các tầng
 * (Entity → Repository → Service → Controller và tầng cấu hình bảo mật Config).
 */
public enum Role {
    /**
     * Người dùng thông thường (khách hàng): được xem thông tin phim, suất chiếu, viết đánh giá và lưu danh sách yêu thích.
     */
    USER,

    /**
     * Nhân viên rạp chiếu phim: có quyền hỗ trợ quản lý các nghiệp vụ rạp và dữ liệu liên quan theo phân quyền.
     */
    STAFF,

    /**
     * Quản trị viên hệ thống: có quyền cao nhất để quản lý toàn bộ rạp, phim, suất chiếu và tài khoản người dùng.
     */
    ADMIN
}