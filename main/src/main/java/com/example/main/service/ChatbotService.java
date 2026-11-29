package com.example.main.service;

import com.example.main.dto.*;
import com.example.main.dto.ChatbotMovieRecommendationDto.CinemaShowtimeGroupDto;
import com.example.main.dto.ChatbotMovieRecommendationDto.ShowtimeSlotDto;
import com.example.main.entity.Cinema;
import com.example.main.entity.Genre;
import com.example.main.entity.Movie;
import com.example.main.entity.Showtime;
import com.example.main.repository.CinemaRepository;
import com.example.main.repository.MovieRepository;
import com.example.main.repository.ShowtimeRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Lớp dịch vụ (Service) điều phối hoạt động của Trợ lý AI Chatbot tư vấn phim.
 * Lớp này tiếp nhận tin nhắn của người dùng, lấy dữ liệu phim & rạp từ database, gọi sang Google Gemini AI
 * thông qua {@link ChatbotGeminiClient}, rồi phân tích câu trả lời của AI để trích xuất danh sách thẻ phim gợi ý đính kèm.
 * <p>
 * Vị trí trong kiến trúc phân tầng:
 * Entity → Repository → <b>Service (lớp này)</b> → Controller.
 * </p>
 * <p>
 * Giải thích các annotation trên class:
 * <ul>
 *   <li>{@code @Service}: Đánh dấu lớp này là tầng xử lý nghiệp vụ trong Spring Boot.</li>
 *   <li>{@code @Slf4j}: Annotation của Lombok tự động tạo biến {@code log} để ghi log phục vụ theo dõi và kiểm tra lỗi.</li>
 * </ul>
 * </p>
 */
@Service
@Slf4j
public class ChatbotService {

    /**
     * Số lượng phim gợi ý tối đa được trích xuất đính kèm trong một phản hồi của chatbot.
     */
    private static final int MAX_RECOMMENDED_MOVIES = 5;

    /**
     * Số lượng cụm rạp tối đa hiển thị cho mỗi phim khi gom nhóm lịch chiếu.
     */
    private static final int MAX_CINEMAS_PER_MOVIE = 3;

    /**
     * Số lượng ngày chiếu tối đa hiển thị cho mỗi rạp khi gom nhóm lịch chiếu.
     */
    private static final int MAX_DATES_PER_CINEMA = 3;

    /**
     * Định dạng ngày theo chuẩn Việt Nam (ví dụ: 25/12/2025).
     */
    private static final DateTimeFormatter VN_DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    /**
     * Định dạng giờ:phút 24 giờ (ví dụ: 19:30).
     */
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm");

    /**
     * Lời chào mặc định khi người dùng bắt đầu cuộc trò chuyện hoặc gửi tin nhắn rỗng.
     */
    public static final String DEFAULT_GREETING =
            "Xin chào! Mình là **Trợ lý AI Tư Vấn Phim** 🎬\n" +
            "Hôm nay bạn đang muốn tìm một bộ phim như thế nào? Cứ thoải mái chia sẻ gu phim, thể loại yêu thích hoặc tâm trạng hôm nay, mình sẽ gợi ý những bộ phim đang chiếu rạp đỉnh nhất nhé! 🍿";

    /**
     * Thông báo dự phòng trả về khi API Gemini gặp sự cố, hết hạn mức hoặc chưa được cấu hình.
     */
    public static final String BUSY_FALLBACK_MESSAGE =
            "Hệ thống AI hiện đang bận hoặc tạm nghỉ do lượng truy cập cao. Bạn vui lòng thử lại sau giây lát nhé! 🎬🍿";

    /**
     * Repository truy xuất danh sách rạp chiếu kèm thông tin hệ thống rạp.
     */
    private final CinemaRepository cinemaRepository;

    /**
     * Repository truy xuất danh sách phim kèm thể loại để cung cấp ngữ cảnh cho AI.
     */
    private final MovieRepository movieRepository;

    /**
     * Repository truy xuất lịch chiếu phim.
     */
    private final ShowtimeRepository showtimeRepository;

    /**
     * Client chuyên trách gọi API của Google Gemini để sinh câu trả lời hội thoại.
     */
    private final ChatbotGeminiClient geminiClient;

    /**
     * Đồng hồ hệ thống (mặc định múi giờ Việt Nam Asia/Ho_Chi_Minh), tách ra thành trường riêng để dễ kiểm thử (unit test).
     */
    private final Clock clock;

    /**
     * Constructor chính được Spring Boot sử dụng để khởi tạo bean {@code ChatbotService} với múi giờ Việt Nam.
     * <p>
     * Giải thích annotation:
     * {@code @Autowired}: Chỉ định cho Spring Boot biết hãy dùng hàm khởi tạo này khi tự động tiêm (inject) các Repository và Client vào lớp.
     * </p>
     *
     * @param cinemaRepository   Repository rạp chiếu.
     * @param movieRepository    Repository phim.
     * @param showtimeRepository Repository suất chiếu.
     * @param geminiClient       Client giao tiếp với Google Gemini API.
     */
    @Autowired
    public ChatbotService(
            CinemaRepository cinemaRepository,
            MovieRepository movieRepository,
            ShowtimeRepository showtimeRepository,
            ChatbotGeminiClient geminiClient
    ) {
        this(
                cinemaRepository,
                movieRepository,
                showtimeRepository,
                geminiClient,
                Clock.system(ZoneId.of("Asia/Ho_Chi_Minh"))
        );
    }

    /**
     * Constructor đầy đủ cho phép truyền {@link Clock} tùy chỉnh (hữu ích khi viết unit test cố định ngày giờ).
     *
     * @param cinemaRepository   Repository rạp chiếu.
     * @param movieRepository    Repository phim.
     * @param showtimeRepository Repository suất chiếu.
     * @param geminiClient       Client giao tiếp với Google Gemini API.
     * @param clock              Đồng hồ xác định ngày hiện tại.
     */
    public ChatbotService(
            CinemaRepository cinemaRepository,
            MovieRepository movieRepository,
            ShowtimeRepository showtimeRepository,
            ChatbotGeminiClient geminiClient,
            Clock clock
    ) {
        this.cinemaRepository = cinemaRepository;
        this.movieRepository = movieRepository;
        this.showtimeRepository = showtimeRepository;
        this.geminiClient = geminiClient;
        this.clock = clock;
    }

    /**
     * Xử lý một lượt nhắn tin giữa người dùng và Chatbot AI.
     * <p>
     * Giải thích annotation:
     * {@code @Transactional(readOnly = true)}: Giao dịch chỉ đọc dữ liệu khi lấy danh sách phim và rạp từ database.
     * </p>
     *
     * @param request      Yêu cầu chat từ client (chứa tin nhắn, lịch sử chat, conversationId và vị trí người dùng nếu có).
     * @param sessionState Trạng thái phiên hội thoại hiện tại (có thể null).
     * @return Đối tượng {@link ChatbotResponse} chứa câu trả lời của AI và danh sách thẻ phim được nhắc tới (nếu có).
     */
    @Transactional(readOnly = true)
    public ChatbotResponse chat(ChatbotRequest request, ChatbotStateDto sessionState) {
        // Bước 1: Xác định mã phiên trò chuyện (giữ nguyên ID cũ hoặc tạo mới nếu chưa có) và làm sạch tin nhắn
        String conversationId = resolveConversationId(request);
        String userMessage = request != null && request.getMessage() != null ? request.getMessage().trim() : "";

        // Bước 2: Nếu tin nhắn trống, trả về câu chào mặc định
        if (userMessage.isBlank()) {
            return ChatbotResponse.builder()
                    .conversationId(conversationId)
                    .reply(DEFAULT_GREETING)
                    .state(new ChatbotStateDto())
                    .matchedCinemas(List.of())
                    .recommendations(List.of())
                    .quickReplies(List.of())
                    .aiProvider("gemini-flash-lite")
                    .build();
        }

        // Bước 3: Nếu người dùng nhập lệnh làm mới ("reset", "làm mới"...), tạo conversationId mới và khởi động lại hội thoại
        if (isResetCommand(userMessage)) {
            return ChatbotResponse.builder()
                    .conversationId(UUID.randomUUID().toString())
                    .reply("Đã làm mới phiên trò chuyện!\n" + DEFAULT_GREETING)
                    .state(new ChatbotStateDto())
                    .matchedCinemas(List.of())
                    .recommendations(List.of())
                    .quickReplies(List.of())
                    .aiProvider("gemini-flash-lite")
                    .build();
        }

        // Bước 4: Tải toàn bộ danh sách phim (kèm thể loại) và danh sách rạp (kèm hệ thống rạp) làm ngữ cảnh cho AI
        List<Movie> allMovies = movieRepository.findAllWithGenres();
        List<Cinema> allCinemas = cinemaRepository.findAllWithSystem();

        // Bước 5: Trích xuất lịch sử trò chuyện và vị trí người dùng (nếu có), sau đó gọi Google Gemini API
        List<ChatbotRequest.ChatbotHistoryItemDto> history = (request != null && request.getHistory() != null)
                ? request.getHistory()
                : List.of();
        String userLocation = (request != null && request.getUserLocation() != null && !request.getUserLocation().isBlank())
                ? request.getUserLocation().trim()
                : null;
        Optional<String> geminiReplyOpt = geminiClient.generateChatResponse(userMessage, history, allMovies, allCinemas, userLocation);

        // Bước 6: Nếu AI không trả về kết quả (do lỗi mạng, lỗi key hoặc quá tải), trả về thông báo bận
        if (geminiReplyOpt.isEmpty()) {
            return ChatbotResponse.builder()
                    .conversationId(conversationId)
                    .reply(BUSY_FALLBACK_MESSAGE)
                    .state(sessionState != null ? sessionState : new ChatbotStateDto())
                    .matchedCinemas(List.of())
                    .recommendations(List.of())
                    .quickReplies(List.of())
                    .aiProvider("ai-busy")
                    .build();
        }

        // Bước 7: Tìm các bộ phim được AI nhắc tên trong câu trả lời để đính kèm thẻ phim gợi ý cho giao diện
        String replyText = geminiReplyOpt.get();
        LocalDate today = LocalDate.now(clock);

        List<ChatbotMovieRecommendationDto> recommendations = matchRecommendedMovies(replyText, allMovies, today);

        // Bước 8: Đóng gói và trả về kết quả hoàn chỉnh cho Controller
        return ChatbotResponse.builder()
                .conversationId(conversationId)
                .reply(replyText)
                .state(sessionState != null ? sessionState : new ChatbotStateDto())
                .matchedCinemas(List.of())
                .recommendations(recommendations)
                .quickReplies(List.of())
                .aiProvider("gemini-flash-lite")
                .build();
    }

    /**
     * Kiểm tra xem tin nhắn của người dùng có phải là lệnh yêu cầu làm mới cuộc trò chuyện hay không.
     *
     * @param msg Tin nhắn người dùng gửi lên.
     * @return {@code true} nếu là lệnh reset/làm mới/bắt đầu lại.
     */
    private boolean isResetCommand(String msg) {
        if (msg == null) {
            return false;
        }
        String clean = msg.trim().toLowerCase(Locale.ROOT);
        return clean.equals("reset")
                || clean.equals("làm mới")
                || clean.equals("lam moi")
                || clean.equals("bắt đầu lại")
                || clean.equals("bat dau lai")
                || clean.equals("bắt đầu");
    }

    /**
     * Quét nội dung phản hồi của AI để nhận diện những bộ phim đang có trong database được nhắc tới,
     * giúp frontend hiển thị kèm các thẻ thông tin phim (poster, điểm, thể loại...).
     *
     * @param replyText Văn bản câu trả lời từ Gemini AI.
     * @param allMovies Danh sách tất cả phim hiện có trong hệ thống.
     * @param today     Ngày hiện tại.
     * @return Danh sách tối đa {@link #MAX_RECOMMENDED_MOVIES} phim được nhắc đến trong câu trả lời.
     */
    private List<ChatbotMovieRecommendationDto> matchRecommendedMovies(String replyText, List<Movie> allMovies, LocalDate today) {
        if (replyText == null || replyText.isBlank() || allMovies == null || allMovies.isEmpty()) {
            return List.of();
        }

        List<ChatbotMovieRecommendationDto> list = new ArrayList<>();
        Set<Long> addedMovieIds = new HashSet<>();

        // Duyệt danh sách phim, tránh trùng lặp ID và dừng khi đạt giới hạn tối đa
        for (Movie movie : allMovies) {
            if (movie == null || movie.getId() == null || movie.getTitle() == null) {
                continue;
            }
            if (addedMovieIds.contains(movie.getId())) {
                continue;
            }

            if (isMovieMentioned(replyText, movie)) {
                addedMovieIds.add(movie.getId());
                list.add(buildMovieRecommendation(movie, today));
                if (list.size() >= MAX_RECOMMENDED_MOVIES) {
                    break;
                }
            }
        }
        return list;
    }

    /**
     * Kiểm tra một bộ phim có được nhắc đến trong văn bản hay không (so khớp cả tên đầy đủ lẫn các phần tên tách bởi dấu ':' hoặc '-').
     *
     * @param text  Văn bản câu trả lời của AI.
     * @param movie Đối tượng phim cần kiểm tra.
     * @return {@code true} nếu tên phim hoặc phần tên chính (>= 5 ký tự) xuất hiện trong văn bản.
     */
    private boolean isMovieMentioned(String text, Movie movie) {
        String fullTitle = movie.getTitle().trim();
        if (containsIgnoreCase(text, fullTitle)) {
            return true;
        }
        // Nếu tên phim có phần phụ (ví dụ "Doraemon: Nobita và..."), kiểm tra từng đoạn có độ dài >= 5 ký tự
        if (fullTitle.contains(":") || fullTitle.contains("-")) {
            String[] segments = fullTitle.split("[:\\-]");
            for (String seg : segments) {
                String clean = seg.trim();
                if (clean.length() >= 5 && containsIgnoreCase(text, clean)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Kiểm tra chuỗi {@code source} có chứa chuỗi {@code target} hay không (không phân biệt chữ hoa/chữ thường).
     *
     * @param source Chuỗi nguồn.
     * @param target Chuỗi cần tìm.
     * @return {@code true} nếu tìm thấy.
     */
    private boolean containsIgnoreCase(String source, String target) {
        if (source == null || target == null || target.isEmpty()) {
            return false;
        }
        return source.toLowerCase(Locale.ROOT).contains(target.toLowerCase(Locale.ROOT));
    }

    /**
     * Chuyển đổi một đối tượng {@link Movie} thành DTO {@link ChatbotMovieRecommendationDto} để hiển thị thẻ phim trên giao diện chat.
     *
     * @param movie Đối tượng phim.
     * @param today Ngày hiện tại.
     * @return DTO chứa thông tin tóm tắt của phim.
     */
    private ChatbotMovieRecommendationDto buildMovieRecommendation(Movie movie, LocalDate today) {
        List<String> genres = (movie.getGenres() != null)
                ? movie.getGenres().stream().map(Genre::getName).toList()
                : List.of();

        Double rating = movie.getRating() != null ? movie.getRating() : movie.getDefaultRating();

        return ChatbotMovieRecommendationDto.builder()
                .movieId(movie.getId())
                .title(movie.getTitle())
                .rating(rating)
                .posterUrl(movie.getPosterUrl())
                .runtimeMinutes(movie.getRuntimeMinutes())
                .genres(genres)
                .cinemaShowtimes(List.of())
                .build();
    }

    /**
     * Gom nhóm danh sách các suất chiếu từ ngày hôm nay trở đi theo từng Rạp -> từng Ngày -> danh sách Giờ chiếu.
     *
     * @param showtimes Danh sách suất chiếu thô của một phim.
     * @param today     Ngày hiện tại (chỉ lấy các suất chiếu từ ngày này trở đi).
     * @return Danh sách suất chiếu đã được gom nhóm gọn gàng theo rạp và ngày.
     */
    private List<CinemaShowtimeGroupDto> groupShowtimesByCinema(List<Showtime> showtimes, LocalDate today) {
        if (showtimes == null || showtimes.isEmpty()) {
            return List.of();
        }

        // Bước 1: Lọc các suất chiếu hợp lệ (từ hôm nay trở đi) và gom nhóm theo Rạp (giữ nguyên thứ tự xuất hiện)
        Map<Cinema, List<Showtime>> byCinema = showtimes.stream()
                .filter(s -> s.getCinema() != null && s.getShowDate() != null && !s.getShowDate().isBefore(today))
                .collect(Collectors.groupingBy(Showtime::getCinema, LinkedHashMap::new, Collectors.toList()));

        List<CinemaShowtimeGroupDto> result = new ArrayList<>();
        // Bước 2: Với mỗi rạp (tối đa MAX_CINEMAS_PER_MOVIE rạp), tiếp tục gom các giờ chiếu theo từng ngày tăng dần
        for (Map.Entry<Cinema, List<Showtime>> entry : byCinema.entrySet()) {
            if (result.size() >= MAX_CINEMAS_PER_MOVIE) {
                break;
            }
            Cinema cinema = entry.getKey();
            List<Showtime> cinemaShowtimes = entry.getValue();

            // Dùng TreeMap để các ngày tự động sắp xếp theo thứ tự thời gian tăng dần
            Map<LocalDate, List<String>> byDate = cinemaShowtimes.stream()
                    .collect(Collectors.groupingBy(
                            Showtime::getShowDate,
                            TreeMap::new,
                            Collectors.mapping(s -> s.getShowTime() != null ? s.getShowTime().format(TIME_FMT) : "", Collectors.toList())
                    ));

            List<ShowtimeSlotDto> slots = new ArrayList<>();
            for (Map.Entry<LocalDate, List<String>> dateEntry : byDate.entrySet()) {
                if (slots.size() >= MAX_DATES_PER_CINEMA) {
                    break;
                }
                LocalDate date = dateEntry.getKey();
                // Sắp xếp và loại bỏ các khung giờ bị trùng hoặc rỗng
                List<String> times = dateEntry.getValue().stream().filter(t -> !t.isBlank()).sorted().distinct().toList();
                // Gắn nhãn thân thiện "Hôm nay" hoặc "Ngày mai" nếu khớp ngày
                String dateLabel = date.equals(today) ? "Hôm nay (" + date.format(VN_DATE_FMT) + ")"
                        : (date.equals(today.plusDays(1)) ? "Ngày mai (" + date.format(VN_DATE_FMT) + ")" : date.format(VN_DATE_FMT));

                slots.add(ShowtimeSlotDto.builder()
                        .date(date)
                        .dateLabel(dateLabel)
                        .times(times)
                        .build());
            }

            String sysName = (cinema.getSystem() != null) ? cinema.getSystem().getName() : "Rạp";
            result.add(CinemaShowtimeGroupDto.builder()
                    .cinemaId(cinema.getId())
                    .cinemaName(cinema.getName())
                    .systemName(sysName)
                    .schedules(slots)
                    .build());
        }
        return result;
    }

    /**
     * Lấy mã phiên trò chuyện từ request; nếu client chưa gửi hoặc gửi rỗng thì tự sinh một mã UUID ngẫu nhiên mới.
     *
     * @param request Yêu cầu chat đầu vào.
     * @return Chuỗi mã định danh cuộc trò chuyện.
     */
    private String resolveConversationId(ChatbotRequest request) {
        if (request != null && request.getConversationId() != null && !request.getConversationId().isBlank()) {
            return request.getConversationId().trim();
        }
        return UUID.randomUUID().toString();
    }
}
