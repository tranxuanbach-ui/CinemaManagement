package com.example.main;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Lớp khởi chạy chính (Entry Point) của ứng dụng quản lý rạp chiếu phim Spring Boot.
 * <p>
 * Vai trò trong hệ thống: Là điểm bắt đầu để chạy toàn bộ chương trình, tự động khởi tạo máy chủ web nhúng (Tomcat),
 * kết nối cơ sở dữ liệu và nạp tất cả các thành phần của hệ thống.
 * <p>
 * Giải thích annotation trên class:
 * <ul>
 *     <li>{@code @SpringBootApplication}: Annotation tổng hợp quan trọng nhất của Spring Boot, tự động thực hiện 3 nhiệm vụ:
 *         (1) Đánh dấu đây là lớp cấu hình gốc của ứng dụng,
 *         (2) Tự động cấu hình các thư viện Spring Boot (Web, JPA/Database, Security...) dựa trên các thư viện có sẵn trong dự án,
 *         (3) Tự động quét (Component Scan) toàn bộ các lớp trong gói {@code com.example.main} và các gói con để đăng ký chúng vào hệ thống.</li>
 * </ul>
 * <p>
 * Vị trí trong kiến trúc: Đứng ở điểm khởi đầu bên ngoài cùng để kích hoạt và kết nối toàn bộ các tầng
 * (Config → Controller → Service → Repository → Entity).
 */
@SpringBootApplication
public class MainApplication {

	/**
	 * Phương thức {@code main} — điểm bắt đầu thực thi đầu tiên khi chương trình Java được chạy.
	 *
	 * @param args Danh sách tham số dòng lệnh truyền vào khi khởi chạy ứng dụng (nếu có).
	 */
	public static void main(String[] args) {
		// Khởi động toàn bộ ứng dụng Spring Boot, tạo ngữ cảnh ứng dụng (ApplicationContext) và mở cổng web lắng nghe request.
		SpringApplication.run(MainApplication.class, args);
	}

}