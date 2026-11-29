package com.example.main.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Lớp DTO (Data Transfer Object - đối tượng truyền dữ liệu) đại diện cho thông tin tóm tắt
 * của một rạp chiếu phim dùng trong phản hồi của Chatbot AI.
 *
 * <p>Vị trí trong kiến trúc: Lớp DTO phụ trợ nằm trong dữ liệu trả về của tầng Controller/Service
 * (trong mô hình Entity → Repository → Service → Controller), giúp hiển thị nhanh tên rạp
 * và hệ thống rạp khớp với vị trí người dùng yêu cầu.
 *
 * <p>Giải thích các annotation trên class:
 * <ul>
 *   <li>{@code @Data}: Thư viện Lombok tự động tạo getter, setter, toString, equals, hashCode.</li>
 *   <li>{@code @Builder}: Hỗ trợ khởi tạo đối tượng theo kiểu chuỗi Builder.</li>
 *   <li>{@code @NoArgsConstructor}: Tạo hàm khởi tạo không tham số.</li>
 *   <li>{@code @AllArgsConstructor}: Tạo hàm khởi tạo đầy đủ các trường.</li>
 * </ul>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatbotCinemaDto {
    /** Mã định danh (ID) duy nhất của rạp chiếu phim trong hệ thống. */
    private Long id;

    /** Tên chi nhánh rạp chiếu phim (ví dụ: "CGV Vincom Đồng Khởi"). */
    private String name;

    /**
     * Tên hệ thống/chuỗi rạp chiếu phim mà rạp này trực thuộc (ví dụ: "CGV", "Lotte Cinema", "Galaxy").
     * - {@code @JsonProperty("system_name")}: Khi xuất sang dữ liệu JSON sẽ có tên trường là "system_name".
     */
    @JsonProperty("system_name")
    private String systemName;
}
