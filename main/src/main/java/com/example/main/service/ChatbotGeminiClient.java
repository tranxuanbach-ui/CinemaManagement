package com.example.main.service;

import com.example.main.dto.ChatbotRequest;
import com.example.main.entity.Cinema;
import com.example.main.entity.Genre;
import com.example.main.entity.Movie;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Lớp Client tích hợp trực tiếp với API Google Gemini (thông qua giao thức HTTP REST) để sinh câu trả lời cho Chatbot tư vấn phim.
 * Lớp này đảm nhiệm việc đọc cấu hình API Key/Model (từ file properties, biến môi trường hoặc file {@code .env}),
 * xây dựng ngữ cảnh phim/rạp/vị trí khách hàng, gửi yêu cầu sang máy chủ Google và bóc tách văn bản trả về.
 * <p>
 * Vị trí trong kiến trúc phân tầng:
 * Entity → Repository → <b>Service / Integration Client (lớp này hỗ trợ cho ChatbotService)</b> → Controller.
 * </p>
 * <p>
 * Giải thích các annotation trên class:
 * <ul>
 *   <li>{@code @Component}: Đánh dấu lớp này là một thành phần (Bean) do Spring Boot tự động tạo và quản lý, tương tự {@code @Service} nhưng dùng chung cho các lớp tiện ích hoặc kết nối dịch vụ bên ngoài.</li>
 *   <li>{@code @Slf4j}: Annotation của Lombok tự động tạo biến {@code log} để ghi lại cảnh báo hoặc thông tin lỗi khi gọi API.</li>
 * </ul>
 * </p>
 */
@Component
@Slf4j
public class ChatbotGeminiClient {

    /**
     * Tên mô hình (model) Gemini mặc định sẽ sử dụng hoặc dùng để dự phòng (fallback) nếu model cấu hình gặp lỗi.
     */
    public static final String DEFAULT_MODEL = "gemini-flash-lite-latest";

    /**
     * Tên biến môi trường chứa khóa API của Google Gemini.
     */
    private static final String ENV_API_KEY = "GEMINI_API_KEY";

    /**
     * Tên biến môi trường cho phép chỉ định tên model Gemini muốn dùng.
     */
    private static final String ENV_MODEL = "GEMINI_MODEL";

    /**
     * Khóa API Gemini được cấu hình qua Spring properties ({@code app.ai.gemini.api-key}).
     */
    private final String configuredApiKey;

    /**
     * Tên model Gemini được cấu hình qua Spring properties ({@code app.ai.gemini.model}).
     */
    private final String configuredModel;

    /**
     * Đối tượng môi trường của Spring, dùng để tra cứu thêm cấu hình nếu cần.
     */
    private final Environment springEnvironment;

    /**
     * Bộ chuyển đổi dữ liệu qua lại giữa đối tượng Java và chuỗi JSON (Jackson ObjectMapper).
     */
    private final ObjectMapper objectMapper;

    /**
     * Danh sách các thư mục cần tìm file {@code .env} để đọc khóa API khi chạy ở môi trường cục bộ.
     */
    private final List<Path> dotenvSearchDirectories;

    /**
     * Cờ cho phép hay không cho phép tra cứu biến môi trường hệ điều hành ({@code System.getenv}).
     */
    private final boolean allowSystemEnvLookup;

    /**
     * Đối tượng gửi HTTP request chuẩn của Java, được khởi tạo trễ (lazy) và dùng lại cho các lần gọi sau.
     * Từ khóa {@code volatile} đảm bảo tính an toàn khi nhiều luồng (thread) cùng truy cập.
     */
    private volatile HttpClient httpClient;

    /**
     * Constructor chính được Spring Boot sử dụng để khởi tạo bean và nạp các giá trị cấu hình.
     * <p>
     * Giải thích các annotation:
     * <ul>
     *   <li>{@code @Autowired}: Báo cho Spring Boot dùng constructor này để tự động truyền các phụ thuộc vào.</li>
     *   <li>{@code @Value("${app.ai.gemini.api-key:}")}: Đọc khóa API từ file cấu hình {@code application.properties/yml}; nếu không khai báo thì mặc định là chuỗi rỗng.</li>
     *   <li>{@code @Value("${app.ai.gemini.model:" + DEFAULT_MODEL + "}")}: Đọc tên model từ file cấu hình; nếu không khai báo thì lấy {@link #DEFAULT_MODEL}.</li>
     * </ul>
     * </p>
     *
     * @param configuredApiKey  API key đọc từ cấu hình Spring.
     * @param configuredModel   Tên model đọc từ cấu hình Spring.
     * @param springEnvironment Môi trường cấu hình Spring.
     * @param objectMapper      Bộ xử lý JSON.
     */
    @Autowired
    public ChatbotGeminiClient(
            @Value("${app.ai.gemini.api-key:}") String configuredApiKey,
            @Value("${app.ai.gemini.model:" + DEFAULT_MODEL + "}") String configuredModel,
            Environment springEnvironment,
            ObjectMapper objectMapper) {
        this(
                configuredApiKey,
                configuredModel,
                springEnvironment,
                objectMapper,
                defaultDotenvDirectories(),
                true
        );
    }

    /**
     * Constructor rút gọn (thường dùng trong unit test) không đọc biến môi trường hệ thống hay file {@code .env}.
     *
     * @param configuredApiKey API key truyền trực tiếp.
     * @param configuredModel  Tên model truyền trực tiếp.
     * @param objectMapper     Bộ xử lý JSON.
     */
    public ChatbotGeminiClient(String configuredApiKey, String configuredModel, ObjectMapper objectMapper) {
        this(configuredApiKey, configuredModel, null, objectMapper, List.of(), false);
    }

    /**
     * Constructor nội bộ đầy đủ tham số để tập trung logic khởi tạo cho các constructor khác gọi lại.
     */
    ChatbotGeminiClient(
            String configuredApiKey,
            String configuredModel,
            Environment springEnvironment,
            ObjectMapper objectMapper,
            List<Path> dotenvSearchDirectories,
            boolean allowSystemEnvLookup) {
        this.configuredApiKey = configuredApiKey;
        this.configuredModel = configuredModel;
        this.springEnvironment = springEnvironment;
        this.objectMapper = objectMapper;
        this.dotenvSearchDirectories = dotenvSearchDirectories != null ? dotenvSearchDirectories : List.of();
        this.allowSystemEnvLookup = allowSystemEnvLookup;
    }

    /**
     * Trả về danh sách các thư mục mặc định để tìm file {@code .env} (thư mục hiện tại, thư mục cha và thư mục {@code main}).
     *
     * @return Danh sách đường dẫn thư mục tìm kiếm.
     */
    private static List<Path> defaultDotenvDirectories() {
        return List.of(
                Path.of("."),
                Path.of(".."),
                Path.of("main")
        );
    }

    /**
     * Lấy đối tượng {@link HttpClient} (khởi tạo một lần duy nhất theo mẫu Double-Checked Locking để an toàn đa luồng).
     *
     * @return Đối tượng {@link HttpClient} có thời gian chờ kết nối tối đa 5 giây.
     */
    private HttpClient getOrCreateHttpClient() {
        HttpClient client = this.httpClient;
        if (client == null) {
            synchronized (this) {
                if (this.httpClient == null) {
                    this.httpClient = HttpClient.newBuilder()
                            .connectTimeout(Duration.ofSeconds(5))
                            .build();
                }
                client = this.httpClient;
            }
        }
        return client;
    }

    /**
     * Kiểm tra xem client đã tìm được API Key hợp lệ của Gemini hay chưa.
     *
     * @return {@code true} nếu đã cấu hình API Key, ngược lại {@code false}.
     */
    public boolean isConfigured() {
        return resolveApiKey() != null;
    }

    /**
     * Xác định tên model Gemini chính thức sẽ sử dụng (có chuẩn hóa một số tên viết tắt phổ biến về đúng mã model của Google).
     *
     * @return Tên model chuẩn để ghép vào URL API của Gemini.
     */
    public String resolveModel() {
        String resolved = resolveConfigValue(configuredModel, ENV_MODEL, null);
        if (resolved != null && !resolved.isBlank()) {
            String m = resolved.trim();
            // Chuẩn hóa các tên gọi tắt của bản Flash Lite về model mặc định mới nhất
            if (m.equalsIgnoreCase("3.8 flash lite")
                    || m.equalsIgnoreCase("3.8-flash-lite")
                    || m.equalsIgnoreCase("gemini-3.8-flash-lite")
                    || m.equalsIgnoreCase("gemini-3.8-flashlite")) {
                return "gemini-flash-lite-latest";
            }
            if (m.equalsIgnoreCase("3.8 flash") || m.equalsIgnoreCase("3.8-flash")) {
                return "gemini-3.8-flash";
            }
            return m;
        }
        return DEFAULT_MODEL;
    }

    /**
     * Gửi HTTP POST request tới endpoint {@code generateContent} của Google Gemini API.
     *
     * @param apiKey      Khóa API dùng để xác thực qua header {@code x-goog-api-key}.
     * @param model       Tên model Gemini muốn gọi.
     * @param requestBody Nội dung JSON của yêu cầu (gồm lịch sử chat, hướng dẫn hệ thống và cấu hình sinh văn bản).
     * @return Phản hồi HTTP dạng chuỗi từ máy chủ Google.
     * @throws Exception Nếu có lỗi kết nối mạng, timeout hoặc lỗi tuần tự hóa JSON.
     */
    private HttpResponse<String> sendGenerateContent(String apiKey, String model, Map<String, Object> requestBody) throws Exception {
        String endpoint = "https://generativelanguage.googleapis.com/v1beta/models/"
                + model + ":generateContent";

        // Chuyển đổi Map cấu trúc dữ liệu Java sang chuỗi JSON
        String jsonPayload = objectMapper.writeValueAsString(requestBody);

        // Tạo HTTP POST request với thời gian chờ phản hồi tối đa 10 giây
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(endpoint))
                .timeout(Duration.ofSeconds(10))
                .header("Content-Type", "application/json")
                .header("x-goog-api-key", apiKey)
                .POST(HttpRequest.BodyPublishers.ofString(jsonPayload, StandardCharsets.UTF_8))
                .build();

        return getOrCreateHttpClient().send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
    }

    /**
     * Phiên bản gọi Gemini không truyền thông tin vị trí người dùng (chuyển tiếp sang phương thức đầy đủ với {@code userLocation = null}).
     *
     * @param userMessage      Tin nhắn hiện tại của người dùng.
     * @param history          Lịch sử các lượt chat trước đó.
     * @param availableMovies  Danh sách phim đang có trong database.
     * @param availableCinemas Danh sách cụm rạp đang có trong database.
     * @return Câu trả lời của AI bọc trong {@link Optional} (rỗng nếu gặp lỗi).
     */
    public Optional<String> generateChatResponse(
            String userMessage,
            List<ChatbotRequest.ChatbotHistoryItemDto> history,
            List<Movie> availableMovies,
            List<Cinema> availableCinemas
    ) {
        return generateChatResponse(userMessage, history, availableMovies, availableCinemas, null);
    }

    /**
     * Gửi tin nhắn người dùng cùng ngữ cảnh phim, rạp, vị trí và lịch sử chat lên Google Gemini API để nhận câu tư vấn.
     * Có cơ chế tự động thử lại (fallback) bằng {@link #DEFAULT_MODEL} nếu model cấu hình trả về mã lỗi 503/404/429.
     *
     * @param userMessage      Tin nhắn hiện tại của người dùng.
     * @param history          Lịch sử các lượt hội thoại trước đó.
     * @param availableMovies  Danh sách phim hiện có để AI tư vấn đúng dữ liệu rạp.
     * @param availableCinemas Danh sách rạp chiếu trong hệ thống.
     * @param userLocation     Vị trí ước tính của khách hàng từ trình duyệt (có thể null).
     * @return {@link Optional} chứa câu trả lời văn bản của AI, hoặc {@link Optional#empty()} nếu chưa cấu hình key hoặc gọi API thất bại.
     */
    public Optional<String> generateChatResponse(
            String userMessage,
            List<ChatbotRequest.ChatbotHistoryItemDto> history,
            List<Movie> availableMovies,
            List<Cinema> availableCinemas,
            String userLocation
    ) {
        // Bước 1: Kiểm tra API Key và tin nhắn đầu vào có hợp lệ không
        String apiKey = resolveApiKey();
        if (apiKey == null || apiKey.isBlank()) {
            log.warn("Gemini API key is not configured");
            return Optional.empty();
        }
        if (userMessage == null || userMessage.isBlank()) {
            return Optional.empty();
        }

        try {
            // Bước 2: Xây dựng hướng dẫn hệ thống (danh sách phim, rạp, quy tắc trả lời) và nội dung hội thoại
            String systemInstruction = buildSystemInstruction(availableMovies, availableCinemas, userLocation);
            List<Map<String, Object>> contents = buildContentsPayload(userMessage, history);

            // Bước 3: Đóng gói thân request theo chuẩn Gemini API (temperature = 0.7 cho câu trả lời tự nhiên, tối đa 1024 token)
            Map<String, Object> requestBody = Map.of(
                    "contents", contents,
                    "system_instruction", Map.of(
                            "parts", List.of(Map.of("text", systemInstruction))
                    ),
                    "generationConfig", Map.of(
                            "temperature", 0.7,
                            "maxOutputTokens", 1024
                    )
            );

            // Bước 4: Gọi API với model đã cấu hình
            String model = resolveModel();
            HttpResponse<String> response = sendGenerateContent(apiKey, model, requestBody);

            // Bước 5: Nếu gặp lỗi quá tải/không tìm thấy/giới hạn lượt gọi (503, 404, 429) và đang dùng model khác mặc định -> thử lại với model mặc định
            if ((response.statusCode() == 503 || response.statusCode() == 404 || response.statusCode() == 429)
                    && !DEFAULT_MODEL.equals(model)) {
                log.warn("Gemini model '{}' returned {}, retrying with fallback model '{}'",
                        model, response.statusCode(), DEFAULT_MODEL);
                response = sendGenerateContent(apiKey, DEFAULT_MODEL, requestBody);
            }

            // Bước 6: Kiểm tra mã HTTP trả về; nếu không phải nhóm thành công (2xx) thì ghi cảnh báo và trả về rỗng
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                log.warn("Gemini API call returned error status {}: {}", response.statusCode(), response.body());
                return Optional.empty();
            }

            // Bước 7: Đọc JSON phản hồi và trích xuất văn bản tại đường dẫn candidates[0].content.parts[0].text
            JsonNode root = objectMapper.readTree(response.body());
            JsonNode textNode = root.path("candidates").path(0).path("content").path("parts").path(0).path("text");
            if (textNode.isMissingNode() || textNode.asText().isBlank()) {
                return Optional.empty();
            }

            return Optional.of(textNode.asText().trim());
        } catch (Exception ex) {
            log.warn("Gemini chat request failed: {}", ex.getMessage());
            return Optional.empty();
        }
    }

    /**
     * Chuyển đổi lịch sử hội thoại và câu nhắn mới nhất thành cấu trúc mảng {@code contents} đúng chuẩn của Gemini API.
     * Đảm bảo tin nhắn đầu tiên phải thuộc về {@code user} và gộp các tin nhắn liên tiếp cùng một vai trò (role) để tránh lỗi định dạng API.
     *
     * @param userMessage Tin nhắn mới của người dùng.
     * @param history     Lịch sử hội thoại trước đó.
     * @return Danh sách các lượt hội thoại đã chuẩn hóa để gửi cho Gemini.
     */
    List<Map<String, Object>> buildContentsPayload(String userMessage, List<ChatbotRequest.ChatbotHistoryItemDto> history) {
        List<Map<String, Object>> contents = new ArrayList<>();

        // Bước 1: Duyệt qua lịch sử hội thoại để chuyển đổi vai trò sang "user" hoặc "model"
        if (history != null && !history.isEmpty()) {
            for (ChatbotRequest.ChatbotHistoryItemDto item : history) {
                if (item == null || item.getContent() == null || item.getContent().isBlank()) {
                    continue;
                }
                String role = "user";
                if ("bot".equalsIgnoreCase(item.getRole())
                        || "model".equalsIgnoreCase(item.getRole())
                        || "assistant".equalsIgnoreCase(item.getRole())) {
                    role = "model";
                }

                // Gemini yêu cầu lượt đầu tiên trong hội thoại bắt buộc phải là từ "user"
                if (contents.isEmpty() && !"user".equals(role)) {
                    continue;
                }

                // Nếu lượt trước đó có cùng role với lượt này -> gộp thêm vào phần parts để tránh 2 lượt cùng role đứng cạnh nhau
                if (!contents.isEmpty() && contents.get(contents.size() - 1).get("role").equals(role)) {
                    // @SuppressWarnings("unchecked"): Tắt cảnh báo của Java khi ép kiểu từ Object sang List<Map<String, Object>>
                    @SuppressWarnings("unchecked")
                    List<Map<String, Object>> parts = (List<Map<String, Object>>) contents.get(contents.size() - 1).get("parts");
                    parts.add(Map.of("text", item.getContent().trim()));
                    continue;
                }

                List<Map<String, Object>> parts = new ArrayList<>();
                parts.add(Map.of("text", item.getContent().trim()));

                Map<String, Object> contentItem = new HashMap<>();
                contentItem.put("role", role);
                contentItem.put("parts", parts);
                contents.add(contentItem);
            }
        }

        // Bước 2: Thêm tin nhắn mới nhất của người dùng vào cuối danh sách (hoặc gộp vào lượt user cuối nếu chưa có)
        String cleanUserMsg = userMessage.trim();
        if (contents.isEmpty() || !"user".equals(contents.get(contents.size() - 1).get("role"))) {
            List<Map<String, Object>> parts = new ArrayList<>();
            parts.add(Map.of("text", cleanUserMsg));

            Map<String, Object> contentItem = new HashMap<>();
            contentItem.put("role", "user");
            contentItem.put("parts", parts);
            contents.add(contentItem);
        } else {
            // @SuppressWarnings("unchecked"): Tắt cảnh báo ép kiểu không kiểm tra kiểu dữ liệu lồng bên trong tại thời điểm biên dịch
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> parts = (List<Map<String, Object>>) contents.get(contents.size() - 1).get("parts");
            boolean alreadyPresent = parts.stream().anyMatch(p -> cleanUserMsg.equals(p.get("text")));
            if (!alreadyPresent) {
                parts.add(Map.of("text", cleanUserMsg));
            }
        }

        return contents;
    }

    /**
     * Tạo chuỗi hướng dẫn hệ thống (System Prompt) cho Gemini khi không có vị trí người dùng.
     *
     * @param movies  Danh sách phim đang chiếu.
     * @param cinemas Danh sách cụm rạp.
     * @return Văn bản hướng dẫn hệ thống.
     */
    String buildSystemInstruction(List<Movie> movies, List<Cinema> cinemas) {
        return buildSystemInstruction(movies, cinemas, null);
    }

    /**
     * Xây dựng bản hướng dẫn hệ thống (System Instruction) chứa toàn bộ ngữ cảnh về phim đang chiếu,
     * danh sách cụm rạp, vị trí của khách hàng và bộ quy tắc giao tiếp để Gemini đóng vai Trợ lý Tư Vấn Phim.
     *
     * @param movies       Danh sách phim hiện có trong database.
     * @param cinemas      Danh sách rạp hiện có trong database.
     * @param userLocation Vị trí ước tính từ trình duyệt/thiết bị của khách hàng (có thể null).
     * @return Chuỗi văn bản System Prompt hoàn chỉnh.
     */
    String buildSystemInstruction(List<Movie> movies, List<Cinema> cinemas, String userLocation) {
        StringBuilder sb = new StringBuilder();
        sb.append("Bạn là Trợ lý AI Tư Vấn Phim chuyên nghiệp, vui tính và am hiểu điện ảnh của hệ thống rạp chiếu phim.\n");
        sb.append("Nhiệm vụ hàng đầu của bạn là trò chuyện thuần, cởi mở, lắng nghe sở thích, tâm trạng, thể loại người dùng muốn xem và tư vấn nhiệt tình các bộ phim đang chiếu rạp thật hấp dẫn.\n\n");

        // Bước 1: Đưa danh sách các bộ phim đang chiếu (tên, thể loại, điểm, thời lượng, mô tả ngắn) vào prompt
        sb.append("DANH SÁCH PHIM ĐANG CHIẾU TẠI RẠP HIỆN TẠI:\n");
        if (movies != null && !movies.isEmpty()) {
            for (Movie m : movies) {
                sb.append("- Phim: \"").append(m.getTitle()).append("\"");
                if (m.getGenres() != null && !m.getGenres().isEmpty()) {
                    String genres = m.getGenres().stream().map(Genre::getName).collect(Collectors.joining(", "));
                    sb.append(" | Thể loại: ").append(genres);
                }
                Double rating = m.getRating() != null ? m.getRating() : m.getDefaultRating();
                if (rating != null && rating > 0) {
                    sb.append(" | Đánh giá: ").append(String.format(Locale.US, "%.1f", rating)).append("/10");
                }
                if (m.getRuntimeMinutes() != null && m.getRuntimeMinutes() > 0) {
                    sb.append(" | Thời lượng: ").append(m.getRuntimeMinutes()).append(" phút");
                }
                if (m.getDescription() != null && !m.getDescription().isBlank()) {
                    String desc = m.getDescription().trim();
                    // Cắt gọn mô tả dài quá 120 ký tự để tiết kiệm token gửi lên API
                    if (desc.length() > 120) {
                        desc = desc.substring(0, 117) + "...";
                    }
                    sb.append(" | Nội dung: ").append(desc);
                }
                sb.append("\n");
            }
        } else {
            sb.append("(Hiện chưa có thông tin danh sách phim)\n");
        }

        // Bước 2: Đưa danh sách cụm rạp thuộc các hệ thống rạp vào prompt
        sb.append("\nDANH SÁCH CÁC CỤM RẠP TRONG HỆ THỐNG:\n");
        if (cinemas != null && !cinemas.isEmpty()) {
            for (Cinema c : cinemas) {
                String sysName = (c.getSystem() != null) ? c.getSystem().getName() : "Rạp";
                sb.append("- [").append(sysName).append("] ").append(c.getName()).append("\n");
            }
        } else {
            sb.append("(Hiện chưa có thông tin danh sách rạp)\n");
        }

        // Bước 3: Cung cấp vị trí định vị hiện tại của khách hàng (nếu frontend gửi kèm)
        sb.append("\nTHÔNG TIN ĐỊNH VỊ HIỆN TẠI TỪ THIẾT BỊ/WEB CỦA KHÁCH:\n");
        if (userLocation != null && !userLocation.isBlank()) {
            sb.append("Vị trí ước tính từ định vị của web: \"").append(userLocation.trim()).append("\"\n");
        } else {
            sb.append("Chưa có dữ liệu GPS hoặc không xác định được vị trí tương đối từ web.\n");
        }

        // Bước 4: Quy định các nguyên tắc ứng xử, giọng điệu và cách xử lý câu hỏi lạc đề cho AI
        sb.append("\nNGUYÊN TẮC PHỤC VỤ VÀ GIAO TIẾP QUAN TRỌNG:\n");
        sb.append("1. Giao tiếp tự nhiên, thân thiện bằng tiếng Việt, xưng \"mình\" và gọi khách là \"bạn\". Dùng emoji sinh động (🎬🍿✨).\n");
        sb.append("2. TẬP TRUNG TƯ VẤN PHIM: Trò chuyện và gợi ý phim theo đúng cảm xúc, nhu cầu, thể loại của khách. TUYỆT ĐỐI KHÔNG bắt người dùng phải chọn rạp hay chọn khu vực ngay từ đầu.\n");
        sb.append("3. XỬ LÝ ĐỊA ĐIỂM/RẠP CHIẾU (CHỈ KHI KHÁCH ĐÃ CHỌN ĐƯỢC PHIM HOẶC CHỦ ĐỘNG HỎI RẠP/SUẤT CHIẾU):\n");
        sb.append("   - NẾU ĐÃ CÓ VỊ TRÍ ĐỊNH VỊ TỪ WEB Ở TRÊN: Trước khi hỏi khách, hãy dùng ngay vị trí định vị này để gợi ý các cụm rạp gần nhất trong danh sách rạp (VD: \"Theo định vị của bạn ở khu vực [Địa điểm], mình thấy có các cụm rạp gần bạn nhất là: ... Nếu bạn đang ở khu vực khác, cứ nhắn lại cho mình nhé!\").\n");
        sb.append("   - NẾU ĐỊNH VỊ BỊ SAI VÀ KHÁCH SỬA LẠI ĐỊA CHỈ: Nếu khách nói định vị sai hoặc cung cấp địa chỉ khác trong câu chat (VD: \"Không, mình ở Đống Đa\", \"Mình ở Quận 7\"), BẠN PHẢI LẬP TỨC ƯU TIÊN SỬ DỤNG ĐỊA CHỈ DO KHÁCH CUNG CẤP để gợi ý rạp phù hợp nhất!\n");
        sb.append("   - NẾU KHÔNG CÓ DỮ LIỆU GPS / KHÔNG XÁC ĐỊNH ĐƯỢC VỊ TRÍ: Lúc này bạn mới hỏi khách đang ở khu vực, quận hoặc thành phố nào để gợi ý rạp gần nhất. Cho khách tự nhập tự nhiên, không bắt ép chọn ô.\n");
        sb.append("4. TÊN PHIM: Luôn in đậm tên phim chính xác như trong danh sách (VD: **Doraemon: Nobita và Bản Giao Hưởng Địa Cầu**).\n");
        sb.append("5. GIỮ ĐÚNG VAI TRÒ: Nếu khách hỏi những câu không liên quan đến phim ảnh (như viết code, giải toán, bài tập...), hãy từ chối khéo léo, hóm hỉnh và dẫn dắt người dùng quay trở lại với phim ảnh.\n");

        return sb.toString();
    }

    /**
     * Tìm kiếm API Key của Google Gemini từ các nguồn cấu hình theo thứ tự ưu tiên.
     *
     * @return Chuỗi API Key nếu tìm thấy, hoặc {@code null} nếu chưa được cấu hình.
     */
    String resolveApiKey() {
        return resolveConfigValue(configuredApiKey, ENV_API_KEY, null);
    }

    /**
     * Đọc một giá trị cấu hình theo thứ tự ưu tiên:
     * (1) Thuộc tính Spring đã tiêm -> (2) Spring Environment -> (3) Biến môi trường hệ điều hành -> (4) File {@code .env} -> (5) Giá trị dự phòng.
     *
     * @param springPropertyValue Giá trị nhận qua {@code @Value}.
     * @param envName             Tên biến môi trường (ví dụ: {@code GEMINI_API_KEY}).
     * @param fallbackValue       Giá trị mặc định nếu không tìm thấy ở đâu.
     * @return Giá trị cấu hình tìm được.
     */
    private String resolveConfigValue(String springPropertyValue, String envName, String fallbackValue) {
        // Ưu tiên 1: Giá trị khai báo trực tiếp trong application.properties/yml (trừ trường hợp model chỉ đang mang giá trị mặc định)
        if (springPropertyValue != null && !springPropertyValue.isBlank()
                && !(ENV_MODEL.equals(envName) && DEFAULT_MODEL.equals(springPropertyValue.trim()))) {
            return springPropertyValue.trim();
        }

        // Ưu tiên 2: Đọc từ đối tượng Environment của Spring
        if (springEnvironment != null) {
            String fromSpringEnv = springEnvironment.getProperty(envName);
            if (fromSpringEnv != null && !fromSpringEnv.isBlank()) {
                return fromSpringEnv.trim();
            }
        }

        // Ưu tiên 3: Đọc từ biến môi trường của hệ điều hành (nếu được cho phép)
        if (allowSystemEnvLookup) {
            String fromSystemEnv = System.getenv(envName);
            if (fromSystemEnv != null && !fromSystemEnv.isBlank()) {
                return fromSystemEnv.trim();
            }
        }

        // Ưu tiên 4: Đọc từ file .env trong các thư mục tìm kiếm
        String fromDotenv = readFromDotenvFiles(envName);
        if (fromDotenv != null && !fromDotenv.isBlank()) {
            return fromDotenv.trim();
        }

        // Cuối cùng trả về giá trị mặc định ban đầu hoặc fallbackValue
        return (springPropertyValue != null && !springPropertyValue.isBlank())
                ? springPropertyValue.trim()
                : fallbackValue;
    }

    /**
     * Lần lượt tìm và đọc giá trị của khóa {@code key} trong các file {@code .env} ở các thư mục đã cấu hình.
     *
     * @param key Tên khóa cần tìm trong file {@code .env}.
     * @return Giá trị tìm thấy hoặc {@code null} nếu không có.
     */
    private String readFromDotenvFiles(String key) {
        for (Path dir : dotenvSearchDirectories) {
            if (dir == null) {
                continue;
            }
            Path envFile = dir.toAbsolutePath().normalize().resolve(".env");
            if (!Files.isRegularFile(envFile)) {
                continue;
            }
            try {
                String val = parseKeyFromDotenvFile(envFile, key);
                if (val != null && !val.isBlank()) {
                    return val;
                }
            } catch (Exception ex) {
                log.debug("Unable to read {} from {}: {}", key, envFile, ex.getMessage());
            }
        }
        return null;
    }

    /**
     * Phân tích từng dòng trong một file {@code .env} để tìm cặp {@code KEY=VALUE} khớp với {@code targetKey}.
     * Hỗ trợ bỏ qua dòng chú thích ({@code #}) và tiền tố {@code export }.
     *
     * @param envFile   Đường dẫn tới file {@code .env}.
     * @param targetKey Tên khóa cần trích xuất.
     * @return Giá trị của khóa sau khi làm sạch dấu ngoặc kép/chú thích, hoặc {@code null} nếu không thấy.
     * @throws Exception Nếu có lỗi đọc file.
     */
    private String parseKeyFromDotenvFile(Path envFile, String targetKey) throws Exception {
        List<String> lines = Files.readAllLines(envFile, StandardCharsets.UTF_8);
        for (String rawLine : lines) {
            String line = rawLine.trim();
            // Bỏ qua dòng trống hoặc dòng comment bắt đầu bằng '#'
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            // Hỗ trợ cú pháp shell có từ khóa 'export ' ở đầu dòng
            if (line.startsWith("export ")) {
                line = line.substring("export ".length()).trim();
            }
            int eqIdx = line.indexOf('=');
            if (eqIdx <= 0) {
                continue;
            }
            String key = line.substring(0, eqIdx).trim();
            if (!targetKey.equals(key)) {
                continue;
            }
            String rawVal = line.substring(eqIdx + 1).trim();
            return stripOptionalQuotesAndInlineComment(rawVal);
        }
        return null;
    }

    /**
     * Loại bỏ dấu ngoặc kép/ngoặc đơn bao quanh giá trị hoặc phần chú thích inline ({@code # ...}) ở cuối dòng trong file {@code .env}.
     *
     * @param rawVal Chuỗi giá trị thô nằm sau dấu {@code =}.
     * @return Giá trị sạch đã được cắt gọn.
     */
    private String stripOptionalQuotesAndInlineComment(String rawVal) {
        if (rawVal == null || rawVal.isEmpty()) {
            return "";
        }
        // Nếu giá trị nằm trong cặp "..." hoặc '...' thì tách bỏ 2 dấu ngoặc ở đầu và cuối
        if ((rawVal.startsWith("\"") && rawVal.endsWith("\"") && rawVal.length() >= 2)
                || (rawVal.startsWith("'") && rawVal.endsWith("'") && rawVal.length() >= 2)) {
            return rawVal.substring(1, rawVal.length() - 1).trim();
        }
        // Cắt bỏ phần ghi chú nằm sau chuỗi " #" nếu có
        int commentIdx = rawVal.indexOf(" #");
        if (commentIdx >= 0) {
            rawVal = rawVal.substring(0, commentIdx).trim();
        }
        return rawVal.trim();
    }
}
