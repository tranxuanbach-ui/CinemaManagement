package com.example.main.service;

import com.example.main.dto.DataImportResponse;
import com.example.main.entity.Cinema;
import com.example.main.entity.CinemaSystem;
import com.example.main.entity.Genre;
import com.example.main.entity.Movie;
import com.example.main.entity.MovieSystemLink;
import com.example.main.entity.Showtime;
import com.example.main.repository.CinemaRepository;
import com.example.main.repository.CinemaSystemRepository;
import com.example.main.repository.GenreRepository;
import com.example.main.repository.MovieRepository;
import com.example.main.repository.MovieSystemLinkRepository;
import com.example.main.repository.ShowtimeRepository;
import com.example.main.repository.UserRatingRepository;
import com.example.main.repository.UserWishListRepository;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Lớp dịch vụ (Service) chịu trách nhiệm nạp và đồng bộ toàn bộ dữ liệu mẫu (Phim, Thể loại, Hệ thống rạp, Rạp, Liên kết và Suất chiếu)
 * từ file JSON vào cơ sở dữ liệu.
 * <p>
 * Vị trí trong kiến trúc phân tầng:
 * Entity → Repository → <b>Service (lớp này)</b> → Controller.
 * </p>
 * <p>
 * Giải thích các annotation trên class:
 * <ul>
 *   <li>{@code @Slf4j}: Annotation của Lombok tự động tạo biến {@code log} giúp ghi lại nhật ký (log) quá trình chạy ra console/file.</li>
 *   <li>{@code @Service}: Đánh dấu lớp này thuộc tầng xử lý nghiệp vụ để Spring Boot quản lý.</li>
 *   <li>{@code @RequiredArgsConstructor}: Annotation của Lombok tự động sinh constructor cho các trường {@code final} để Spring tiêm các Repository vào lớp.</li>
 * </ul>
 * </p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DataImportService {

    /**
     * Repository truy xuất bảng phim (Movie).
     */
    private final MovieRepository movieRepository;

    /**
     * Repository truy xuất bảng thể loại phim (Genre).
     */
    private final GenreRepository genreRepository;

    /**
     * Repository truy xuất bảng hệ thống rạp (CinemaSystem, ví dụ CGV, Lotte, Galaxy).
     */
    private final CinemaSystemRepository cinemaSystemRepository;

    /**
     * Repository truy xuất bảng rạp chiếu cụ thể (Cinema).
     */
    private final CinemaRepository cinemaRepository;

    /**
     * Repository truy xuất bảng suất chiếu (Showtime).
     */
    private final ShowtimeRepository showtimeRepository;

    /**
     * Repository truy xuất bảng liên kết đường dẫn chi tiết phim theo hệ thống rạp (MovieSystemLink).
     */
    private final MovieSystemLinkRepository movieSystemLinkRepository;

    /**
     * Repository truy xuất bảng danh sách yêu thích (UserWishList), dùng để dọn dẹp khi phim không còn trong JSON.
     */
    private final UserWishListRepository userWishListRepository;

    /**
     * Repository truy xuất bảng đánh giá phim (UserRating), dùng để tính lại điểm trung bình và dọn dẹp khi xóa phim.
     */
    private final UserRatingRepository userRatingRepository;

    /**
     * Định dạng ngày chuẩn đọc từ file JSON (ngày-tháng-năm, ví dụ: "25-12-2025").
     */
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    /**
     * Định dạng giờ chiếu đọc từ file JSON (giờ:phút, ví dụ: "9:30" hoặc "19:45").
     */
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("H:mm");

    /**
     * Đồng bộ toàn bộ dữ liệu từ file JSON vào cơ sở dữ liệu:
     * - Xóa các phim có trong DB nhưng không còn trong file JSON (kèm xóa wishlist, rating, showtime liên quan).
     * - Tạo mới các phim chưa có hoặc cập nhật thông tin phim đã có.
     * - Làm mới liên kết hệ thống rạp và toàn bộ lịch chiếu của từng phim.
     * <p>
     * Giải thích annotation:
     * {@code @Transactional}: Bọc toàn bộ tiến trình đồng bộ trong một giao dịch database; nếu có lỗi bất ngờ, toàn bộ thay đổi sẽ được hoàn tác để tránh dữ liệu bị lỗi nửa chừng.
     * </p>
     *
     * @return Đối tượng {@link DataImportResponse} tổng hợp số lượng phim thêm mới, cập nhật, đã xóa và số suất chiếu đã nạp.
     * @throws IllegalStateException Nếu không đọc được mảng JSON hợp lệ.
     */
    @Transactional
    public DataImportResponse importDataFromJson() {
        log.info("Bắt đầu tiến trình đồng bộ dữ liệu phim từ file JSON...");

        // Bước 1: Đọc dữ liệu JSON thành cây đối tượng JsonNode và kiểm tra phải là một mảng phim
        JsonNode rootNode = loadJsonNode();
        if (rootNode == null || !rootNode.isArray()) {
            throw new IllegalStateException("Không thể đọc được mảng phim từ file JSON!");
        }

        int totalJsonMovies = rootNode.size();
        log.info("Đã nạp thành công {} phim từ JSON", totalJsonMovies);

        // Bước 2: Tải sẵn danh mục Thể loại, Hệ thống rạp và Rạp vào bộ nhớ đệm (Map) để tra cứu nhanh, hạn chế truy vấn DB lặp lại
        Map<String, Genre> genreCache = new HashMap<>();
        genreRepository.findAll().forEach(g -> genreCache.put(g.getName().trim().toLowerCase(), g));

        Map<String, CinemaSystem> systemCache = new HashMap<>();
        cinemaSystemRepository.findAll().forEach(s -> systemCache.put(s.getName().trim().toLowerCase(), s));

        Map<String, Cinema> cinemaCache = new HashMap<>();
        cinemaRepository.findAll().forEach(c -> {
            Long sysId = c.getSystem() != null ? c.getSystem().getId() : 0L;
            cinemaCache.put(sysId + "_" + c.getName().trim().toLowerCase(), c);
        });

        // Bước 3: Thu thập tập hợp tên phim (đã chuẩn hóa chữ thường) hiện có trong file JSON
        Set<String> jsonNormalizedTitles = new HashSet<>();
        for (JsonNode mNode : rootNode) {
            String title = mNode.path("title").asText("").trim();
            if (!title.isEmpty()) {
                jsonNormalizedTitles.add(normalize(title));
            }
        }

        // Bước 4: So sánh với database; phim nào không còn trong file JSON thì xóa sạch cùng các dữ liệu phụ thuộc
        List<Movie> allDbMovies = movieRepository.findAll();
        List<String> deletedMovieTitles = new ArrayList<>();

        for (Movie m : allDbMovies) {
            if (!jsonNormalizedTitles.contains(normalize(m.getTitle()))) {
                Long movieId = m.getId();
                deletedMovieTitles.add(m.getTitle() + " (#" + movieId + ")");

                // Xóa phim khỏi danh sách yêu thích của người dùng
                userWishListRepository.deleteByMovieId(movieId);

                // Xóa các lượt đánh giá liên quan đến phim
                userRatingRepository.deleteByMovieId(movieId);

                // Xóa các suất chiếu của phim
                showtimeRepository.deleteByMovieId(movieId);

                // Xóa các đường dẫn liên kết hệ thống rạp của phim
                movieSystemLinkRepository.deleteByMovieId(movieId);

                // Gỡ liên kết bảng trung gian phim - thể loại trước khi xóa phim
                if (m.getGenres() != null) {
                    m.getGenres().clear();
                }

                // Cuối cùng mới xóa bản ghi phim
                movieRepository.delete(m);
                log.info("-> Đã xóa phim '{}' (#{}) và tự động xóa khỏi danh sách theo dõi của user", m.getTitle(), movieId);
            }
        }

        // Bước 5: Duyệt qua từng phim trong file JSON để thêm mới hoặc cập nhật thông tin, liên kết và lịch chiếu
        List<String> updatedMovieTitles = new ArrayList<>();
        List<String> createdMovieTitles = new ArrayList<>();
        int totalShowtimesImported = 0;

        for (JsonNode mNode : rootNode) {
            String title = mNode.path("title").asText("").trim();
            if (title.isEmpty()) continue;

            // Đọc và chuyển đổi ngày khởi chiếu từ chuỗi dd-MM-yyyy sang LocalDate
            String releaseDateStr = mNode.path("release_date").asText("").trim();
            LocalDate releaseDate = null;
            if (!releaseDateStr.isEmpty()) {
                try {
                    releaseDate = LocalDate.parse(releaseDateStr, DATE_FORMATTER);
                } catch (Exception ex) {
                    log.warn("Không thể parse release_date '{}' cho phim '{}'", releaseDateStr, title);
                }
            }

            // Đọc các trường thông tin cơ bản của phim từ JSON
            String description = mNode.path("description").asText("");
            String posterUrl = mNode.path("poster_url").asText("");
            String trailer = mNode.path("trailer").asText("");
            Double rating = mNode.path("rating").isNumber() ? mNode.path("rating").asDouble() : 0.0;
            Integer runtimeMinutes = mNode.path("runtime_minutes").isInt() ? mNode.path("runtime_minutes").asInt() : 0;

            // Đọc danh sách thể loại và tự động tạo mới nếu thể loại chưa có trong database
            Set<Genre> movieGenres = new HashSet<>();
            JsonNode genresArray = mNode.path("genres");
            if (genresArray.isArray()) {
                for (JsonNode gNode : genresArray) {
                    String gName = gNode.asText("").trim();
                    if (!gName.isEmpty()) {
                        movieGenres.add(getOrCreateGenre(gName, genreCache));
                    }
                }
            }

            // Kiểm tra xem phim đã tồn tại trong DB theo tên (không phân biệt hoa/thường) hay chưa
            Optional<Movie> existingOpt = movieRepository.findByTitleIgnoreCase(title);
            Movie currentMovie;
            boolean isExisting = existingOpt.isPresent();

            if (isExisting) {
                currentMovie = existingOpt.get();
                updatedMovieTitles.add(title);
            } else {
                currentMovie = new Movie();
                currentMovie.setTitle(title);
                createdMovieTitles.add(title);
            }

            // Cập nhật thông tin chi tiết và điểm gốc (defaultRating) cho phim
            currentMovie.setDefaultRating(rating);
            currentMovie.setReleaseDate(releaseDate);
            currentMovie.setDescription(description);
            currentMovie.setPosterUrl(posterUrl);
            currentMovie.setTrailer(trailer);
            currentMovie.setRuntimeMinutes(runtimeMinutes);
            currentMovie.setGenres(movieGenres);

            // Tính lại điểm trung bình (gồm điểm gốc từ JSON + các đánh giá hiện có của người dùng trong DB)
            double sumRating = rating > 0.0 ? rating : 0.0;
            int countRating = rating > 0.0 ? 1 : 0;
            if (currentMovie.getId() != null) {
                var userRatings = userRatingRepository.findByMovieId(currentMovie.getId());
                if (userRatings != null) {
                    for (var ur : userRatings) {
                        if (ur.getRating() != null && ur.getRating() > 0.0) {
                            sumRating += ur.getRating();
                            countRating++;
                        }
                    }
                }
            }
            if (countRating > 0) {
                currentMovie.setRating(Math.round((sumRating / countRating) * 10.0) / 10.0);
            } else {
                currentMovie.setRating(0.0);
            }

            // Lưu thông tin phim vào database
            currentMovie = movieRepository.save(currentMovie);

            // Bước 5a: Xóa các liên kết hệ thống rạp cũ của phim rồi nạp lại từ trường detail_link trong JSON
            movieSystemLinkRepository.deleteByMovieId(currentMovie.getId());
            JsonNode detailLinkNode = mNode.path("detail_link");
            if (detailLinkNode.isObject()) {
                for (Map.Entry<String, JsonNode> entry : detailLinkNode.properties()) {
                    String systemName = entry.getKey().trim();
                    String linkUrl = entry.getValue().asText("").trim();
                    if (!systemName.isEmpty() && !linkUrl.isEmpty()) {
                        CinemaSystem sys = getOrCreateSystem(systemName, systemCache);
                        MovieSystemLink link = new MovieSystemLink(currentMovie, sys, linkUrl);
                        movieSystemLinkRepository.save(link);
                    }
                }
            }

            // Bước 5b: Xóa toàn bộ suất chiếu cũ của phim để nạp lại lịch chiếu mới từ JSON
            showtimeRepository.deleteByMovieId(currentMovie.getId());

            // Duyệt cấu trúc lồng nhau: showtimes (hệ thống rạp) -> system_showtimes (rạp) -> schedule (ngày) -> versions (định dạng) -> times (giờ chiếu)
            List<Showtime> showtimesToSave = new ArrayList<>();
            JsonNode showtimesArray = mNode.path("showtimes");
            if (showtimesArray.isArray()) {
                for (JsonNode stNode : showtimesArray) {
                    String sysName = stNode.path("system").asText("").trim();
                    if (sysName.isEmpty()) continue;
                    CinemaSystem sys = getOrCreateSystem(sysName, systemCache);

                    JsonNode cinemaShowtimesArray = stNode.path("system_showtimes");
                    if (cinemaShowtimesArray.isArray()) {
                        for (JsonNode cNode : cinemaShowtimesArray) {
                            String cinemaName = cNode.path("cinema_name").asText("").trim();
                            if (cinemaName.isEmpty()) continue;
                            Cinema cin = getOrCreateCinema(cinemaName, sys, cinemaCache);

                            JsonNode scheduleArray = cNode.path("schedule");
                            if (scheduleArray.isArray()) {
                                for (JsonNode schNode : scheduleArray) {
                                    String dateStr = schNode.path("date").asText("").trim();
                                    LocalDate showDate;
                                    try {
                                        showDate = LocalDate.parse(dateStr, DATE_FORMATTER);
                                    } catch (Exception e) {
                                        // Bỏ qua nếu định dạng ngày không hợp lệ
                                        continue;
                                    }

                                    JsonNode versionsArray = schNode.path("versions");
                                    if (versionsArray.isArray()) {
                                        for (JsonNode vNode : versionsArray) {
                                            String version = vNode.path("version").asText("2D").trim();
                                            JsonNode timesArray = vNode.path("times");
                                            if (timesArray.isArray()) {
                                                for (JsonNode tNode : timesArray) {
                                                    String timeStr = tNode.asText("").trim();
                                                    LocalTime showTime;
                                                    try {
                                                        showTime = LocalTime.parse(timeStr, TIME_FORMATTER);
                                                    } catch (Exception e) {
                                                        // Bỏ qua nếu định dạng giờ không hợp lệ
                                                        continue;
                                                    }

                                                    // Tạo thực thể Showtime và đưa vào danh sách chờ lưu hàng loạt
                                                    Showtime st = new Showtime();
                                                    st.setMovie(currentMovie);
                                                    st.setCinema(cin);
                                                    st.setShowDate(showDate);
                                                    st.setShowTime(showTime);
                                                    st.setMovieVersion(version);
                                                    showtimesToSave.add(st);
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Lưu hàng loạt toàn bộ suất chiếu của phim hiện tại vào database
            if (!showtimesToSave.isEmpty()) {
                showtimeRepository.saveAll(showtimesToSave);
                totalShowtimesImported += showtimesToSave.size();
            }
        }

        // Bước 6: Tạo thông báo tổng kết và trả về kết quả đồng bộ dưới dạng DataImportResponse
        String summary = String.format(
                "Đồng bộ hoàn tất: Tổng %d phim từ JSON, %d phim cập nhật lịch chiếu, %d phim mới, %d phim đã xóa (tự động xóa theo dõi của user), %d suất chiếu đã lưu.",
                totalJsonMovies, updatedMovieTitles.size(), createdMovieTitles.size(), deletedMovieTitles.size(), totalShowtimesImported
        );
        log.info(summary);

        return DataImportResponse.builder()
                .message(summary)
                .totalJsonMovies(totalJsonMovies)
                .createdMovies(createdMovieTitles.size())
                .updatedMovies(updatedMovieTitles.size())
                .deletedMovies(deletedMovieTitles.size())
                .userWishlistsRemoved(deletedMovieTitles.size())
                .totalShowtimesImported(totalShowtimesImported)
                .deletedMovieTitles(deletedMovieTitles)
                .updatedMovieTitles(updatedMovieTitles)
                .createdMovieTitles(createdMovieTitles)
                .build();
    }

    /**
     * Tìm kiếm và đọc file dữ liệu JSON chứa danh sách phim.
     * Thử tìm từ đường dẫn hệ thống file trực tiếp trước, nếu không thấy sẽ tìm trong thư mục tài nguyên classpath của dự án.
     *
     * @return Cây dữ liệu {@link JsonNode} đọc từ file JSON.
     * @throws IllegalStateException Nếu không tìm thấy file JSON ở bất kỳ vị trí nào.
     */
    private JsonNode loadJsonNode() {
        String[] candidateFilePaths = {
                "main/src/main/resources/data/data_phim_java.json",
        };

        ObjectMapper mapper = new ObjectMapper();

        // Bước 1: Ưu tiên đọc từ đường dẫn file tương đối trong thư mục làm việc
        for (String path : candidateFilePaths) {
            File f = new File(path);
            if (f.exists() && f.isFile()) {
                try (InputStream is = new FileInputStream(f)) {
                    log.info("Tìm thấy file JSON tại đường dẫn: {}", f.getAbsolutePath());
                    return mapper.readTree(is);
                } catch (Exception e) {
                    log.warn("Lỗi khi đọc file từ đường dẫn {}: {}", path, e.getMessage());
                }
            }
        }

        // Bước 2: Nếu không tìm thấy file trực tiếp, tìm trong classpath resource (bên trong file JAR hoặc thư mục resources)
        String[] candidateResources = {
                "data/dataPhimJava.json", "data/data_phim_java.json",
                "data/data_phim_json.java"
        };
        for (String res : candidateResources) {
            try {
                ClassPathResource resource = new ClassPathResource(res);
                if (resource.exists()) {
                    try (InputStream is = resource.getInputStream()) {
                        log.info("Tìm thấy file JSON từ classpath resource: {}", res);
                        return mapper.readTree(is);
                    }
                }
            } catch (Exception e) {
                log.warn("Lỗi khi đọc resource {}: {}", res, e.getMessage());
            }
        }

        throw new IllegalStateException("Không tìm thấy file data_phim_java.json trong dự án!");
    }

    /**
     * Lấy thể loại phim từ bộ nhớ đệm (cache) hoặc database; nếu chưa tồn tại thì tạo mới rồi lưu lại.
     *
     * @param name  Tên thể loại phim.
     * @param cache Bộ nhớ đệm lưu các thể loại đã nạp.
     * @return Đối tượng {@link Genre} đã tồn tại hoặc vừa tạo.
     */
    private Genre getOrCreateGenre(String name, Map<String, Genre> cache) {
        String key = name.trim().toLowerCase();
        if (cache.containsKey(key)) {
            return cache.get(key);
        }
        Genre g = genreRepository.findByName(name.trim())
                .orElseGet(() -> genreRepository.save(new Genre(name.trim())));
        cache.put(key, g);
        return g;
    }

    /**
     * Lấy hệ thống rạp từ bộ nhớ đệm hoặc database; nếu chưa có thì tự động tạo mới.
     *
     * @param name  Tên hệ thống rạp (ví dụ: CGV, Beta, Lotte...).
     * @param cache Bộ nhớ đệm lưu các hệ thống rạp.
     * @return Đối tượng {@link CinemaSystem} tương ứng.
     */
    private CinemaSystem getOrCreateSystem(String name, Map<String, CinemaSystem> cache) {
        String key = name.trim().toLowerCase();
        if (cache.containsKey(key)) {
            return cache.get(key);
        }
        CinemaSystem sys = cinemaSystemRepository.findByNameIgnoreCase(name.trim())
                .orElseGet(() -> cinemaSystemRepository.save(new CinemaSystem(name.trim())));
        cache.put(key, sys);
        return sys;
    }

    /**
     * Lấy rạp chiếu cụ thể thuộc một hệ thống rạp từ bộ nhớ đệm hoặc database; nếu chưa có thì tự động tạo mới.
     *
     * @param name   Tên rạp chiếu.
     * @param system Hệ thống rạp chủ quản.
     * @param cache  Bộ nhớ đệm lưu danh sách rạp (khóa là {@code systemId_tênRạp}).
     * @return Đối tượng {@link Cinema} tương ứng.
     */
    private Cinema getOrCreateCinema(String name, CinemaSystem system, Map<String, Cinema> cache) {
        String key = system.getId() + "_" + name.trim().toLowerCase();
        if (cache.containsKey(key)) {
            return cache.get(key);
        }
        Cinema cin = cinemaRepository.findByNameIgnoreCaseAndSystemId(name.trim(), system.getId())
                .orElseGet(() -> {
                    Cinema c = new Cinema();
                    c.setName(name.trim());
                    c.setSystem(system);
                    return cinemaRepository.save(c);
                });
        cache.put(key, cin);
        return cin;
    }

    /**
     * Tự động kiểm tra và bổ sung điểm gốc ({@code defaultRating}) cho các phim cũ trong database nếu trường này đang bị thiếu ({@code null}).
     * <p>
     * Giải thích annotation:
     * {@code @PostConstruct}: Đánh dấu phương thức này sẽ được Spring Boot tự động gọi chạy một lần duy nhất ngay sau khi ứng dụng khởi động xong và khởi tạo lớp này.
     * </p>
     */
    @PostConstruct
    public void initDefaultRatingsIfMissing() {
        try {
            // Bước 1: Kiểm tra xem có phim nào trong DB đang bị thiếu defaultRating không; nếu đủ rồi thì thoát sớm
            List<Movie> allMovies = movieRepository.findAll();
            boolean needUpdate = allMovies.stream().anyMatch(m -> m.getDefaultRating() == null);
            if (!needUpdate) return;

            // Bước 2: Đọc file JSON để lấy bảng ánh xạ tên phim -> điểm gốc
            JsonNode rootNode = loadJsonNode();
            if (rootNode != null && rootNode.isArray()) {
                Map<String, Double> jsonRatings = new HashMap<>();
                for (JsonNode mNode : rootNode) {
                    String title = mNode.path("title").asText("").trim();
                    Double r = mNode.path("rating").isNumber() ? mNode.path("rating").asDouble() : 0.0;
                    if (!title.isEmpty()) {
                        jsonRatings.put(normalize(title), r);
                    }
                }

                // Bước 3: Cập nhật defaultRating và tính lại điểm trung bình (rating) cho các phim bị thiếu
                for (Movie m : allMovies) {
                    if (m.getDefaultRating() == null) {
                        Double defRating = jsonRatings.getOrDefault(normalize(m.getTitle()), 0.0);
                        m.setDefaultRating(defRating);

                        double sum = defRating > 0.0 ? defRating : 0.0;
                        int count = defRating > 0.0 ? 1 : 0;
                        var userRatings = userRatingRepository.findByMovieId(m.getId());
                        if (userRatings != null) {
                            for (var ur : userRatings) {
                                if (ur.getRating() != null && ur.getRating() > 0.0) {
                                    sum += ur.getRating();
                                    count++;
                                }
                            }
                        }
                        if (count > 0) {
                            m.setRating(Math.round((sum / count) * 10.0) / 10.0);
                        } else {
                            m.setRating(0.0);
                        }
                        movieRepository.save(m);
                    }
                }
                log.info("Đã đồng bộ lại điểm đánh giá gốc (default_rating) cho các phim trong DB");
            }
        } catch (Exception e) {
            log.warn("Không thể tự động khởi tạo default_rating: {}", e.getMessage());
        }
    }

    /**
     * Chuẩn hóa chuỗi văn bản (cắt khoảng trắng hai đầu và chuyển về chữ thường) để so sánh tên phim không phân biệt hoa/thường.
     *
     * @param s Chuỗi đầu vào.
     * @return Chuỗi đã được chuẩn hóa (trả về chuỗi rỗng nếu đầu vào là null).
     */
    private String normalize(String s) {
        return s == null ? "" : s.trim().toLowerCase();
    }
}
