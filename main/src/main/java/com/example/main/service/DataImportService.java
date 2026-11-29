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
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class DataImportService {

    private final MovieRepository movieRepository;
    private final GenreRepository genreRepository;
    private final CinemaSystemRepository cinemaSystemRepository;
    private final CinemaRepository cinemaRepository;
    private final ShowtimeRepository showtimeRepository;
    private final MovieSystemLinkRepository movieSystemLinkRepository;
    private final UserWishListRepository userWishListRepository;
    private final UserRatingRepository userRatingRepository;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("H:mm");
    private static final ZoneId APP_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");

    @Transactional
    public DataImportResponse importDataFromJson() {
        log.info("Bắt đầu tiến trình đồng bộ dữ liệu phim từ file JSON...");

        JsonNode rootNode = loadJsonNode();
        if (rootNode == null || !rootNode.isArray()) {
            throw new IllegalStateException("Không thể đọc được mảng phim từ file JSON!");
        }

        int totalJsonMovies = rootNode.size();
        log.info("Đã nạp thành công {} phim từ JSON", totalJsonMovies);

        LocalDate today = LocalDate.now(APP_ZONE);

        int pastShowtimesDeleted = showtimeRepository.deleteByShowDateBefore(today);
        log.info("Đã xóa {} suất chiếu cũ (trước ngày {})", pastShowtimesDeleted, today);

        Map<String, Genre> genreCache = new HashMap<>();
        genreRepository.findAll().forEach(g -> genreCache.put(g.getName().trim().toLowerCase(), g));

        Map<String, CinemaSystem> systemCache = new HashMap<>();
        cinemaSystemRepository.findAll().forEach(s -> systemCache.put(s.getName().trim().toLowerCase(), s));

        Map<String, Cinema> cinemaCache = new HashMap<>();
        cinemaRepository.findAll().forEach(c -> {
            Long sysId = c.getSystem() != null ? c.getSystem().getId() : 0L;
            cinemaCache.put(sysId + "_" + c.getName().trim().toLowerCase(), c);
        });

        List<String> updatedMovieTitles = new ArrayList<>();
        List<String> createdMovieTitles = new ArrayList<>();
        List<String> deletedMovieTitles = new ArrayList<>();
        int totalShowtimesImported = 0;

        // Phim trong DB khớp với JSON (theo tên hoặc trailer); phim không khớp sẽ bị xóa ở cuối
        Set<Long> matchedMovieIds = new HashSet<>();
        Map<String, Movie> moviesByTrailerId = new HashMap<>();
        for (Movie m : movieRepository.findAll()) {
            String tid = extractTrailerId(m.getTrailer());
            if (tid != null) moviesByTrailerId.putIfAbsent(tid, m);
        }

        for (JsonNode mNode : rootNode) {
            String title = mNode.path("title").asText("").trim();
            if (title.isEmpty()) continue;

            List<ParsedShowtime> upcomingShowtimes = parseUpcomingShowtimes(mNode, today);
            Optional<Movie> existingOpt = movieRepository.findByTitleIgnoreCase(title)
                    .filter(m -> !matchedMovieIds.contains(m.getId()));
            if (existingOpt.isEmpty()) {
                // Cùng phim nhưng đổi tên (vd "Điểm Mù" -> "You Can See Everything - Điểm Mù"): khớp theo trailer
                String tid = extractTrailerId(mNode.path("trailer").asText(""));
                Movie byTrailer = tid != null ? moviesByTrailerId.get(tid) : null;
                if (byTrailer != null && !matchedMovieIds.contains(byTrailer.getId())) {
                    log.info("-> Phim '{}' (#{}) được đổi tên thành '{}' (khớp trailer)", byTrailer.getTitle(), byTrailer.getId(), title);
                    byTrailer.setTitle(title);
                    existingOpt = Optional.of(byTrailer);
                }
            }
            boolean isExisting = existingOpt.isPresent();
            existingOpt.ifPresent(m -> matchedMovieIds.add(m.getId()));

            if (upcomingShowtimes.isEmpty()) {
                if (isExisting) {
                    showtimeRepository.deleteByMovieId(existingOpt.get().getId());
                } else {
                    log.info("-> Bỏ qua phim mới '{}' vì không còn lịch chiếu từ hôm nay", title);
                }
                continue;
            }

            String releaseDateStr = mNode.path("release_date").asText("").trim();
            LocalDate releaseDate = null;
            if (!releaseDateStr.isEmpty()) {
                try {
                    releaseDate = LocalDate.parse(releaseDateStr, DATE_FORMATTER);
                } catch (Exception ex) {
                    log.warn("Không thể parse release_date '{}' cho phim '{}'", releaseDateStr, title);
                }
            }

            String description = mNode.path("description").asText("");
            String posterUrl = mNode.path("poster_url").asText("");
            String trailer = mNode.path("trailer").asText("");
            Double rating = mNode.path("rating").isNumber() ? mNode.path("rating").asDouble() : 0.0;
            Integer runtimeMinutes = mNode.path("runtime_minutes").isInt() ? mNode.path("runtime_minutes").asInt() : 0;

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

            Movie currentMovie;
            if (isExisting) {
                currentMovie = existingOpt.get();
                updatedMovieTitles.add(title);
            } else {
                currentMovie = new Movie();
                currentMovie.setTitle(title);
                createdMovieTitles.add(title);
            }

            currentMovie.setDefaultRating(rating);
            currentMovie.setReleaseDate(releaseDate);
            currentMovie.setDescription(description);
            currentMovie.setPosterUrl(posterUrl);
            currentMovie.setTrailer(trailer);
            currentMovie.setRuntimeMinutes(runtimeMinutes);
            currentMovie.setGenres(movieGenres);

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

            currentMovie = movieRepository.save(currentMovie);
            matchedMovieIds.add(currentMovie.getId());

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

            showtimeRepository.deleteByMovieId(currentMovie.getId());

            List<Showtime> showtimesToSave = new ArrayList<>();
            for (ParsedShowtime ps : upcomingShowtimes) {
                CinemaSystem sys = getOrCreateSystem(ps.systemName(), systemCache);
                Cinema cin = getOrCreateCinema(ps.cinemaName(), sys, cinemaCache);

                Showtime st = new Showtime();
                st.setMovie(currentMovie);
                st.setCinema(cin);
                st.setShowDate(ps.date());
                st.setShowTime(ps.time());
                st.setMovieVersion(ps.version());
                showtimesToSave.add(st);
            }

            showtimeRepository.saveAll(showtimesToSave);
            totalShowtimesImported += showtimesToSave.size();
        }
        showtimeRepository.flush();

        for (Movie m : movieRepository.findAll()) {
            if (!matchedMovieIds.contains(m.getId()) || !showtimeRepository.existsByMovieId(m.getId())) {
                deletedMovieTitles.add(m.getTitle() + " (#" + m.getId() + ")");
                deleteMovieCompletely(m);
            }
        }

        String summary = String.format(
                "Đồng bộ hoàn tất: Tổng %d phim từ JSON, %d phim cập nhật lịch chiếu, %d phim mới, %d phim hết lịch chiếu đã xóa, %d suất chiếu cũ đã xóa, %d suất chiếu đã lưu.",
                totalJsonMovies, updatedMovieTitles.size(), createdMovieTitles.size(), deletedMovieTitles.size(), pastShowtimesDeleted, totalShowtimesImported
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
                .pastShowtimesDeleted(pastShowtimesDeleted)
                .deletedMovieTitles(deletedMovieTitles)
                .updatedMovieTitles(updatedMovieTitles)
                .createdMovieTitles(createdMovieTitles)
                .build();
    }

    private record ParsedShowtime(String systemName, String cinemaName, LocalDate date, LocalTime time, String version) {}

    private List<ParsedShowtime> parseUpcomingShowtimes(JsonNode mNode, LocalDate today) {
        List<ParsedShowtime> result = new ArrayList<>();
        JsonNode showtimesArray = mNode.path("showtimes");
        if (!showtimesArray.isArray()) return result;

        for (JsonNode stNode : showtimesArray) {
            String sysName = stNode.path("system").asText("").trim();
            if (sysName.isEmpty()) continue;

            for (JsonNode cNode : stNode.path("system_showtimes")) {
                String cinemaName = cNode.path("cinema_name").asText("").trim();
                if (cinemaName.isEmpty()) continue;

                for (JsonNode schNode : cNode.path("schedule")) {
                    LocalDate showDate;
                    try {
                        showDate = LocalDate.parse(schNode.path("date").asText("").trim(), DATE_FORMATTER);
                    } catch (Exception e) {
                        continue;
                    }
                    if (showDate.isBefore(today)) continue;

                    for (JsonNode vNode : schNode.path("versions")) {
                        String version = vNode.path("version").asText("2D").trim();
                        for (JsonNode tNode : vNode.path("times")) {
                            try {
                                LocalTime showTime = LocalTime.parse(tNode.asText("").trim(), TIME_FORMATTER);
                                result.add(new ParsedShowtime(sysName, cinemaName, showDate, showTime, version));
                            } catch (Exception ignored) {
                            }
                        }
                    }
                }
            }
        }
        return result;
    }

    private void deleteMovieCompletely(Movie m) {
        Long movieId = m.getId();
        userWishListRepository.deleteByMovieId(movieId);
        userRatingRepository.deleteByMovieId(movieId);
        showtimeRepository.deleteByMovieId(movieId);
        movieSystemLinkRepository.deleteByMovieId(movieId);
        if (m.getGenres() != null) {
            m.getGenres().clear();
        }
        movieRepository.delete(m);
        log.info("-> Đã xóa phim '{}' (#{}) vì không còn lịch chiếu (tự động xóa khỏi danh sách theo dõi của user)", m.getTitle(), movieId);
    }

    private JsonNode loadJsonNode() {
        String[] candidateFilePaths = {
                "main/src/main/resources/data/data_phim_java.json",
        };

        ObjectMapper mapper = new ObjectMapper();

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

        String[] candidateResources = {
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

    @PostConstruct
    public void initDefaultRatingsIfMissing() {
        try {
            List<Movie> allMovies = movieRepository.findAll();
            boolean needUpdate = allMovies.stream().anyMatch(m -> m.getDefaultRating() == null);
            if (!needUpdate) return;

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

    private static final java.util.regex.Pattern YT_ID =
            java.util.regex.Pattern.compile("(?:v=|embed/|youtu\\.be/)([\\w-]{11})");

    private String extractTrailerId(String url) {
        if (url == null || url.isBlank()) return null;
        var m = YT_ID.matcher(url);
        return m.find() ? m.group(1) : null;
    }

    private String normalize(String s) {
        return s == null ? "" : s.trim().toLowerCase();
    }
}
