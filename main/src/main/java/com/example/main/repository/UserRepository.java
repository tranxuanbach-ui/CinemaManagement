package com.example.main.repository;

import com.example.main.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Giao diện truy xuất dữ liệu cho bảng Người dùng (User) trong hệ thống quản lý rạp chiếu phim.
 *
 * <p>Vị trí trong kiến trúc phân tầng (Entity → Repository → Service → Controller):
 * Lớp này thuộc tầng <b>Repository</b> (tầng truy xuất dữ liệu / Data Access Layer),
 * phục vụ các nghiệp vụ như đăng nhập, đăng ký, kiểm tra trùng tên tài khoản hoặc email trong database.
 *
 * <p>Giải thích kế thừa {@code JpaRepository<User, Long>}:
 * Spring Data JPA tự động cung cấp sẵn các phương thức CRUD cơ bản (tìm tất cả, tìm theo ID, lưu, xóa)
 * mà không cần tự viết câu lệnh SQL. {@code User} là thực thể được quản lý và {@code Long} là kiểu khóa chính (id).
 *
 * <p>Giải thích annotation trên interface:
 * <ul>
 *   <li>{@code @Repository}: Đánh dấu đây là lớp truy xuất dữ liệu từ database.</li>
 * </ul>
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Tìm kiếm người dùng theo tên đăng nhập (username).
     *
     * <p>Spring Data JPA tự động tạo truy vấn tương đương {@code SELECT * FROM users WHERE username = ?} từ tên hàm này.
     *
     * @param username Tên đăng nhập cần tìm.
     * @return Đối tượng {@link Optional} chứa {@link User} nếu tìm thấy, hoặc rỗng nếu không có tài khoản nào khớp.
     */
    Optional<User> findByUsername(String username);

    /**
     * Tìm kiếm người dùng theo địa chỉ email.
     *
     * <p>Spring Data JPA tự động tạo truy vấn lọc theo cột {@code email}.
     *
     * @param email Địa chỉ email cần tìm.
     * @return Đối tượng {@link Optional} chứa {@link User} nếu tìm thấy, hoặc rỗng nếu không có.
     */
    Optional<User> findByEmail(String email);

    /**
     * Kiểm tra xem tên đăng nhập (username) đã có người sử dụng hay chưa.
     *
     * <p>Thường dùng khi đăng ký tài khoản mới để đảm bảo tên đăng nhập là duy nhất.
     * Spring Data JPA tự động tạo câu truy vấn kiểm tra từ tiền tố {@code existsBy...}.
     *
     * @param username Tên đăng nhập cần kiểm tra.
     * @return {@code true} nếu tên đăng nhập đã tồn tại, {@code false} nếu chưa có ai dùng.
     */
    boolean existsByUsername(String username);

    /**
     * Kiểm tra xem địa chỉ email đã được đăng ký trong hệ thống hay chưa.
     *
     * <p>Spring Data JPA tự động tạo câu truy vấn kiểm tra tồn tại trên cột {@code email}.
     *
     * @param email Địa chỉ email cần kiểm tra.
     * @return {@code true} nếu email đã tồn tại, {@code false} nếu chưa được dùng.
     */
    boolean existsByEmail(String email);

    /**
     * Kiểm tra xem địa chỉ email đã bị một tài khoản KHÁC (có ID khác với {@code id} truyền vào) sử dụng hay chưa.
     *
     * <p>Thường dùng khi người dùng cập nhật thông tin hồ sơ/đổi email:
     * cho phép giữ nguyên email hiện tại của chính họ, nhưng chặn nếu email đó trùng với người dùng khác.
     * Spring Data JPA tự động tạo điều kiện {@code email = ? AND id <> ?} từ tên phương thức.
     *
     * @param email Địa chỉ email mới cần kiểm tra.
     * @param id    Mã định danh (ID) của người dùng hiện tại cần loại trừ khỏi việc kiểm tra.
     * @return {@code true} nếu đã có người dùng khác dùng email này, {@code false} nếu hợp lệ (chưa trùng ai khác).
     */
    boolean existsByEmailAndIdNot(String email, Long id);
}
