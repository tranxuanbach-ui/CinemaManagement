package com.example.main.exception;

import com.example.main.dto.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

/**
 * Lớp xử lý ngoại lệ (lỗi) tập trung toàn hệ thống cho tất cả các API của ứng dụng quản lý rạp chiếu phim.
 *
 * <p>Thay vì để ứng dụng sập hoặc trả về trang lỗi HTML mặc định khó đọc khi có sự cố,
 * lớp này sẽ tự động "bắt" mọi lỗi phát sinh từ tầng Controller hoặc Service,
 * rồi chuyển đổi thành phản hồi dạng JSON chuẩn ({@link ApiResponse}) kèm mã trạng thái HTTP phù hợp
 * để frontend (giao diện web/mobile) dễ dàng đọc và hiển thị thông báo cho người dùng.
 *
 * <p><b>Giải thích các annotation trên class:</b>
 * <ul>
 *   <li>{@code @RestControllerAdvice}: Đánh dấu lớp này là bộ xử lý ngoại lệ toàn cục cho các REST API; nó lắng nghe mọi lỗi ném ra từ các {@code @RestController} trong toàn bộ ứng dụng và tự động trả kết quả về dưới dạng JSON.</li>
 * </ul>
 *
 * <p><b>Vị trí trong kiến trúc:</b> Lớp này đứng bao bọc bên ngoài tầng <b>Controller (Giao tiếp HTTP)</b>
 * (trong chuỗi Entity → Repository → Service → Controller), đóng vai trò trạm kiểm soát lỗi cuối cùng trước khi trả phản hồi về cho người dùng.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Bắt và xử lý lỗi kiểm tra dữ liệu đầu vào không hợp lệ (Validation) khi client gửi dữ liệu lên API
     * (ví dụ: bỏ trống trường bắt buộc {@code @NotBlank}, sai định dạng email, số lượng âm,...).
     *
     * <p><b>Giải thích annotation:</b>
     * <ul>
     *   <li>{@code @ExceptionHandler(MethodArgumentNotValidException.class)}: Chỉ định phương thức này tự động chạy mỗi khi có lỗi kiểm tra dữ liệu {@link MethodArgumentNotValidException} (thường phát sinh khi dùng {@code @Valid} ở Controller).</li>
     * </ul>
     *
     * @param ex Đối tượng ngoại lệ chứa danh sách các trường bị nhập sai và thông báo lỗi tương ứng.
     * @return Phản hồi HTTP mã {@code 400 Bad Request} kèm JSON chứa danh sách lỗi chi tiết theo từng tên trường.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Map<String, String>>> handleValidationException(MethodArgumentNotValidException ex) {
        // Bước 1: Tạo một Map (cặp key-value) để gom tên trường bị lỗi và thông báo lỗi tương ứng
        Map<String, String> errors = new HashMap<>();

        // Bước 2: Duyệt qua từng lỗi của các trường dữ liệu và đưa vào Map
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            errors.put(error.getField(), error.getDefaultMessage());
        }

        // Bước 3: Đóng gói danh sách lỗi vào cấu trúc ApiResponse chuẩn (success = false)
        ApiResponse<Map<String, String>> response = ApiResponse.<Map<String, String>>builder()
                .success(false)
                .message("Dữ liệu đầu vào không hợp lệ")
                .data(errors)
                .build();

        // Bước 4: Trả về mã lỗi HTTP 400 (Bad Request - Yêu cầu không hợp lệ) kèm nội dung JSON
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    /**
     * Bắt và xử lý lỗi khi chuỗi JSON gửi lên từ client bị sai cú pháp, sai kiểu dữ liệu hoặc không đọc được
     * (ví dụ: gửi chữ vào trường kiểu số, thiếu dấu ngoặc JSON, hoặc truyền sai giá trị Enum).
     *
     * <p><b>Giải thích annotation:</b>
     * <ul>
     *   <li>{@code @ExceptionHandler(HttpMessageNotReadableException.class)}: Chỉ định phương thức này tự động xử lý khi Spring không thể giải mã nội dung JSON trong request.</li>
     * </ul>
     *
     * @param ex Đối tượng ngoại lệ mô tả nguyên nhân không đọc được dữ liệu JSON.
     * @return Phản hồi HTTP mã {@code 400 Bad Request} kèm thông báo lỗi JSON không hợp lệ.
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiResponse<Void>> handleHttpMessageNotReadable(HttpMessageNotReadableException ex) {
        // Bước 1: Lấy thông tin nguyên nhân gốc rễ cụ thể nhất của lỗi phân tích JSON
        String detail = ex.getMostSpecificCause() != null ? ex.getMostSpecificCause().getMessage() : ex.getMessage();

        // Bước 2: Trả về mã lỗi 400 (Bad Request) với thông báo lỗi chuẩn JSON
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.error("Dữ liệu JSON gửi lên không hợp lệ: " + detail));
    }

    /**
     * Bắt và xử lý lỗi khi người dùng đăng nhập sai tên đăng nhập hoặc sai mật khẩu.
     *
     * <p><b>Giải thích annotation:</b>
     * <ul>
     *   <li>{@code @ExceptionHandler(BadCredentialsException.class)}: Tự động chạy khi Spring Security báo lỗi sai thông tin xác thực {@link BadCredentialsException}.</li>
     * </ul>
     *
     * @param ex Đối tượng ngoại lệ sai thông tin đăng nhập.
     * @return Phản hồi HTTP mã {@code 401 Unauthorized} (Chưa xác thực / sai thông tin đăng nhập) cùng thông báo thân thiện.
     */
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ApiResponse<Void>> handleBadCredentials(BadCredentialsException ex) {
        // Trả về mã 401 (Unauthorized) báo tên đăng nhập hoặc mật khẩu không chính xác
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(ApiResponse.error("Tên đăng nhập hoặc mật khẩu không chính xác"));
    }

    /**
     * Bắt và xử lý lỗi khi người dùng cố đăng nhập nhưng tài khoản đã bị vô hiệu hóa / bị khóa.
     *
     * <p><b>Giải thích annotation:</b>
     * <ul>
     *   <li>{@code @ExceptionHandler(DisabledException.class)}: Tự động chạy khi Spring Security phát hiện tài khoản đang ở trạng thái bị khóa ({@code disabled}).</li>
     * </ul>
     *
     * @param ex Đối tượng ngoại lệ tài khoản bị khóa.
     * @return Phản hồi HTTP mã {@code 403 Forbidden} (Bị cấm truy cập) kèm thông báo tài khoản đã bị khóa.
     */
    @ExceptionHandler(DisabledException.class)
    public ResponseEntity<ApiResponse<Void>> handleDisabledAccount(DisabledException ex) {
        // Trả về mã 403 (Forbidden) thông báo tài khoản đã bị khóa
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(ApiResponse.error("Tài khoản của bạn đã bị khóa"));
    }

    /**
     * Bắt và xử lý lỗi khi người dùng chưa đăng nhập hoặc không đủ quyền hạn (vai trò) để thực hiện chức năng
     * (ví dụ: khách hàng thường cố truy cập API quản trị của Admin).
     *
     * <p><b>Giải thích annotation:</b>
     * <ul>
     *   <li>{@code @ExceptionHandler(AccessDeniedException.class)}: Tự động chạy khi phát sinh lỗi từ chối quyền truy cập {@link AccessDeniedException} (từ {@code @PreAuthorize} hoặc kiểm tra thủ công).</li>
     * </ul>
     *
     * @param ex Đối tượng ngoại lệ từ chối truy cập.
     * @return Phản hồi HTTP mã {@code 403 Forbidden} kèm thông báo lý do bị từ chối quyền.
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiResponse<Void>> handleAccessDenied(AccessDeniedException ex) {
        // Bước 1: Lấy thông báo lỗi gốc; nếu rỗng hoặc là thông báo tiếng Anh mặc định "Access Denied" thì thay bằng câu tiếng Việt dễ hiểu
        String msg = ex.getMessage();
        if (msg == null || msg.isBlank() || msg.equalsIgnoreCase("Access Denied")) {
            msg = "Bạn không đủ quyền thực hiện thao tác này";
        }

        // Bước 2: Trả về mã lỗi 403 (Forbidden) kèm thông báo JSON
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(ApiResponse.error(msg));
    }

    /**
     * Bắt và xử lý lỗi khi không tìm thấy tài khoản người dùng trong hệ thống.
     *
     * <p><b>Giải thích annotation:</b>
     * <ul>
     *   <li>{@code @ExceptionHandler(UsernameNotFoundException.class)}: Tự động chạy khi xảy ra lỗi không tìm thấy tài khoản {@link UsernameNotFoundException}.</li>
     * </ul>
     *
     * @param ex Đối tượng ngoại lệ không tìm thấy tài khoản.
     * @return Phản hồi HTTP mã {@code 404 Not Found} (Không tìm thấy) kèm thông báo lỗi.
     */
    @ExceptionHandler(UsernameNotFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handleUsernameNotFound(UsernameNotFoundException ex) {
        // Trả về mã 404 (Not Found) kèm thông điệp của ngoại lệ
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.error(ex.getMessage()));
    }

    /**
     * Bắt và xử lý lỗi tham số truyền vào không hợp lệ trong logic nghiệp vụ
     * (ví dụ: ID phim không tồn tại, mật khẩu xác nhận không khớp, email đã được đăng ký,...).
     *
     * <p><b>Giải thích annotation:</b>
     * <ul>
     *   <li>{@code @ExceptionHandler(IllegalArgumentException.class)}: Tự động chạy khi tầng Service hoặc Controller chủ động ném ra {@link IllegalArgumentException}.</li>
     * </ul>
     *
     * @param ex Đối tượng ngoại lệ tham số không hợp lệ.
     * @return Phản hồi HTTP mã {@code 400 Bad Request} kèm thông báo chi tiết từ nơi phát sinh lỗi.
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiResponse<Void>> handleIllegalArgument(IllegalArgumentException ex) {
        // Trả về mã 400 (Bad Request) kèm thông báo lỗi cụ thể
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.error(ex.getMessage()));
    }

    /**
     * Bắt và xử lý lỗi trạng thái nghiệp vụ không hợp lệ
     * (ví dụ: đặt ghế đã có người mua, hủy vé khi suất chiếu đã bắt đầu,...).
     *
     * <p><b>Giải thích annotation:</b>
     * <ul>
     *   <li>{@code @ExceptionHandler(IllegalStateException.class)}: Tự động chạy khi tầng Service ném ra {@link IllegalStateException} do thao tác không phù hợp với trạng thái hiện tại.</li>
     * </ul>
     *
     * @param ex Đối tượng ngoại lệ trạng thái không hợp lệ.
     * @return Phản hồi HTTP mã {@code 400 Bad Request} kèm thông báo lỗi cụ thể.
     */
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ApiResponse<Void>> handleIllegalState(IllegalStateException ex) {
        // Trả về mã 400 (Bad Request) kèm thông báo lỗi trạng thái
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.error(ex.getMessage()));
    }

    /**
     * Bắt và xử lý tất cả các lỗi không lường trước còn lại trong hệ thống
     * mà chưa được các phương thức xử lý riêng ở trên bắt lại (ví dụ: lỗi kết nối database, NullPointerException,...).
     *
     * <p><b>Giải thích annotation:</b>
     * <ul>
     *   <li>{@code @ExceptionHandler(Exception.class)}: Đóng vai trò "lưới an toàn" cuối cùng, bắt mọi loại ngoại lệ kế thừa từ {@link Exception}.</li>
     * </ul>
     *
     * @param ex Đối tượng ngoại lệ chung phát sinh trong quá trình chạy.
     * @return Phản hồi HTTP mã {@code 500 Internal Server Error} (Lỗi máy chủ nội bộ) kèm thông báo lỗi hệ thống.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleGeneralException(Exception ex) {
        // Trả về mã 500 (Internal Server Error) kèm thông báo lỗi hệ thống dạng JSON
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error("Đã xảy ra lỗi hệ thống: " + ex.getMessage()));
    }
}
