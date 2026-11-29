package com.example.main.enums;

/**
 * Enum định nghĩa các bước hội thoại của tính năng Chatbot gợi ý phim trong hệ thống quản lý rạp chiếu phim.
 * <p>
 * Vai trò trong hệ thống: Lưu vết trạng thái hiện tại trong cuộc trò chuyện giữa khách hàng và Chatbot,
 * giúp hệ thống biết được Chatbot đang hỏi thông tin gì để hướng dẫn người dùng theo đúng trình tự.
 * <p>
 * Vị trí trong kiến trúc: Thuộc nhóm hằng số/kiểu liệt kê (Enum) dùng chung ở tầng xử lý nghiệp vụ (Service)
 * và tầng tiếp nhận yêu cầu (Controller) của chức năng Chatbot.
 */
public enum ChatbotStep {
    /**
     * Bước 1: Chatbot đang ở bước hỏi và chờ người dùng cung cấp khu vực / địa điểm rạp muốn xem.
     */
    LOCATION,

    /**
     * Bước 2: Chatbot đang ở bước hỏi và chờ người dùng chọn thể loại phim yêu thích.
     */
    GENRE,

    /**
     * Bước 3: Chatbot đang ở bước hỏi và chờ người dùng chọn khung thời gian xem phim.
     */
    TIME,

    /**
     * Bước 4: Đã thu thập xong tất cả tiêu chí và hoàn tất quá trình tư vấn, trả về kết quả gợi ý phim.
     */
    COMPLETED
}
