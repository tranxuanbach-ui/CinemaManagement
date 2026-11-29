package com.example.main.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.config.annotation.PathMatchConfigurer;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Lớp cấu hình định tuyến đường dẫn (URL) và giao diện Web MVC cho hệ thống quản lý rạp chiếu phim.
 * <p>
 * Vai trò trong hệ thống: Tự động gắn tiền tố {@code /api} cho tất cả các API Controller trả về JSON
 * và điều hướng các đường dẫn giao diện quản trị ({@code /admin}) về đúng file HTML tương ứng.
 * <p>
 * Giải thích annotation trên class:
 * <ul>
 *     <li>{@code @Configuration}: Đánh dấu đây là lớp cấu hình của Spring Boot; khi ứng dụng khởi động, Spring sẽ nạp các thiết lập trong lớp này.</li>
 * </ul>
 * <p>
 * Vị trí trong kiến trúc: Thuộc tầng Cấu hình (Config), hỗ trợ chuẩn hóa đường dẫn cho tầng Controller
 * (Request → WebMvcConfig định tuyến → Controller → Service → Repository → Entity).
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    /**
     * Tùy chỉnh quy tắc khớp đường dẫn URL cho các bộ điều khiển (Controller).
     * <p>
     * Giải thích annotation: {@code @Override} cho biết phương thức này ghi đè (cài đặt lại) hàm có sẵn
     * từ giao diện {@link WebMvcConfigurer} của Spring MVC.
     *
     * @param configurer Đối tượng dùng để cấu hình quy tắc ghép đường dẫn URL của Spring MVC.
     */
    @Override
    public void configurePathMatch(PathMatchConfigurer configurer) {
        // Tự động thêm tiền tố "/api" vào trước đường dẫn của tất cả các class có gắn annotation @RestController.
        // Ví dụ: Nếu một @RestController khai báo đường dẫn "/movies", đường dẫn thực tế để gọi API sẽ là "/api/movies".
        configurer.addPathPrefix("/api", c -> c.isAnnotationPresent(RestController.class));
    }

    /**
     * Đăng ký các bộ điều hướng giao diện đơn giản (View Controller) không cần viết code logic ở Controller riêng.
     * <p>
     * Giải thích annotation: {@code @Override} ghi đè phương thức từ giao diện {@link WebMvcConfigurer}.
     *
     * @param registry Đối tượng lưu danh sách ánh xạ giữa đường dẫn URL và trang giao diện đích.
     */
    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        // Khi người dùng truy cập đường dẫn "/admin", chuyển tiếp nội bộ (forward) sang file giao diện tĩnh "/admin.html".
        registry.addViewController("/admin").setViewName("forward:/admin.html");
        // Tương tự, khi truy cập "/admin/" (có dấu gạch chéo ở cuối), cũng chuyển tiếp sang "/admin.html".
        registry.addViewController("/admin/").setViewName("forward:/admin.html");
    }
}