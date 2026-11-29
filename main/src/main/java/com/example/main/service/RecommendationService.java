package com.example.main.service;

import com.example.main.dto.GenreResponse;
import com.example.main.dto.MovieResponse;
import com.example.main.entity.Genre;
import com.example.main.entity.Movie;
import com.example.main.entity.User;
import com.example.main.entity.UserRating;
import com.example.main.entity.UserWishList;
import com.example.main.repository.MovieRepository;
import com.example.main.repository.UserRatingRepository;
import com.example.main.repository.UserWishListRepository;
import com.example.main.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Lớp dịch vụ (Service) thực hiện thuật toán gợi ý phim (Recommendation) cá nhân hóa cho từng người dùng
 * dựa trên danh sách phim yêu thích (Wish List) và lịch sử chấm điểm phim (Rating) của họ.
 * Nếu người dùng chưa đăng nhập hoặc chưa có dữ liệu sở thích, hệ thống sẽ chuyển sang gợi ý các phim có điểm cao nhất (Cold-Start).
 * <p>
 * Vị trí trong kiến trúc phân tầng:
 * Entity → Repository → <b>Service (lớp này)</b> → Controller.
 * </p>
 * <p>
 * Giải thích các annotation trên class:
 * <ul>
 *   <li>{@code @Service}: Đánh dấu lớp này là tầng xử lý nghiệp vụ để Spring Boot quản lý.</li>
 *   <li>{@code @RequiredArgsConstructor}: Annotation của Lombok tự động tạo constructor cho các trường {@code final}, giúp Spring tự động tiêm các phụ thuộc cần thiết.</li>
 * </ul>
 * </p>
 */
@Service
@RequiredArgsConstructor
public class RecommendationService {

    /**
     * Đối tượng truy xuất dữ liệu bảng phim (Movie) và danh sách phim kèm thể loại / điểm cao.
     */
    private final MovieRepository movieRepository;

    /**
     * Đối tượng truy xuất dữ liệu bảng đánh giá (UserRating) để biết người dùng chấm điểm cao cho những phim nào.
     */
    private final UserRatingRepository userRatingRepository;

    /**
     * Đối tượng truy xuất dữ liệu bảng yêu thích (UserWishList) để biết người dùng đã thích những phim nào.
     */
    private final UserWishListRepository userWishListRepository;

    /**
     * Tiện ích bảo mật dùng để kiểm tra an toàn xem có người dùng đang đăng nhập hay không.
     */
    private final SecurityUtils securityUtils;

    /**
     * Số lượng phim gợi ý tối đa mặc định nếu phía client không truyền tham số {@code limit}.
     */
    private static final int DEFAULT_TOP_LIMIT = 10;

    /**
     * Lấy danh sách phim gợi ý phù hợp với ngữ cảnh người dùng hiện tại (đã đăng nhập hay khách vãng lai).
     * <p>
     * Giải thích annotation:
     * {@code @Transactional(readOnly = true)}: Giao dịch chỉ đọc dữ liệu, tối ưu cho thao tác truy vấn và tính toán gợi ý.
     * </p>
     *
     * @param limit Số lượng phim muốn lấy tối đa (nếu null hoặc nhỏ hơn hoặc bằng 0 sẽ dùng mặc định {@link #DEFAULT_TOP_LIMIT}).
     * @return Danh sách {@link MovieResponse} kèm phần trăm độ phù hợp ({@code matchPercentage}).
     */
    @Transactional(readOnly = true)
    public List<MovieResponse> getRecommendations(Integer limit) {
        // Bước 1: Xác định số lượng phim cần trả về (mặc định là 10 nếu limit không hợp lệ)
        int finalLimit = (limit != null && limit > 0) ? limit : DEFAULT_TOP_LIMIT;

        // Bước 2: Kiểm tra người dùng hiện tại; nếu chưa đăng nhập (khách) thì trả về gợi ý Cold-Start (top phim điểm cao)
        Optional<User> currentUserOpt = securityUtils.getCurrentUserSafely();
        if (currentUserOpt.isEmpty()) {
            return getColdStartRecommendations(finalLimit);
        }

        // Bước 3: Nếu đã đăng nhập, chạy thuật toán gợi ý cá nhân hóa theo userId
        return getRecommendationsForUser(currentUserOpt.get().getId(), finalLimit);
    }

    /**
     * Gợi ý phim khi chưa có dữ liệu sở thích của người dùng (Cold-Start),
     * bằng cách lấy các bộ phim có điểm đánh giá cao nhất trong hệ thống.
     * <p>
     * Giải thích annotation:
     * {@code @Transactional(readOnly = true)}: Giao dịch chỉ đọc dữ liệu.
     * </p>
     *
     * @param limit Số lượng phim tối đa cần lấy.
     * @return Danh sách {@link MovieResponse} xếp theo điểm đánh giá từ cao xuống thấp.
     */
    @Transactional(readOnly = true)
    public List<MovieResponse> getColdStartRecommendations(int limit) {
        // Bước 1: Lấy top 'limit' bộ phim có điểm đánh giá cao nhất từ database
        List<Movie> topMovies = movieRepository.findTopRatedMovies(PageRequest.of(0, limit));
        // Bước 2: Quy đổi điểm phim (thang 10) sang phần trăm (0 - 100%) để hiển thị độ phù hợp
        return topMovies.stream().map(m -> {
            double baseRating = m.getRating() != null ? m.getRating() :
                    (m.getDefaultRating() != null ? m.getDefaultRating() : 5.0);
            double ratingPercent = Math.min(100.0, Math.max(0.0, (baseRating / 10.0) * 100.0));
            return toResponse(m, ratingPercent);
        }).collect(Collectors.toList());
    }

    /**
     * Thuật toán gợi ý phim cá nhân hóa cho một người dùng cụ thể dựa trên:
     * - Điểm trọng số thể loại từ danh sách yêu thích (mỗi phim thích cộng +5.0 điểm cho từng thể loại của phim đó).
     * - Điểm trọng số thể loại từ đánh giá (chỉ tính đánh giá tích cực > 4.0: cộng {@code rating - 4.0} điểm cho từng thể loại).
     * - Kết hợp 70% độ khớp thể loại và 30% chất lượng (điểm số) của phim để xếp hạng các phim chưa xem/chưa tương tác.
     * <p>
     * Giải thích annotation:
     * {@code @Transactional(readOnly = true)}: Giao dịch chỉ đọc dữ liệu.
     * </p>
     *
     * @param userId Mã ID của người dùng cần gợi ý.
     * @param limit  Số lượng phim gợi ý tối đa cần trả về.
     * @return Danh sách {@link MovieResponse} được sắp xếp theo mức độ phù hợp giảm dần.
     */
    @Transactional(readOnly = true)
    public List<MovieResponse> getRecommendationsForUser(Long userId, int limit) {
        // Bước 1: Lấy danh sách phim yêu thích và lịch sử đánh giá của người dùng
        List<UserWishList> wishLists = userWishListRepository.findByUserId(userId);
        List<UserRating> ratings = userRatingRepository.findByUserId(userId);

        // Nếu người dùng hoàn toàn chưa có dữ liệu nào -> chuyển về gợi ý top phim điểm cao
        if (wishLists.isEmpty() && ratings.isEmpty()) {
            return getColdStartRecommendations(limit);
        }

        // Bước 2: Tính tổng trọng số thô cho từng thể loại phim (Key: genreId, Value: tổng điểm trọng số)
        Map<Long, Double> genreRawWeights = new HashMap<>();

        // Cộng 5.0 điểm trọng số cho mỗi thể loại xuất hiện trong danh sách yêu thích
        for (UserWishList wl : wishLists) {
            if (wl.getMovie() != null && wl.getMovie().getGenres() != null) {
                for (Genre g : wl.getMovie().getGenres()) {
                    genreRawWeights.merge(g.getId(), 5.0, Double::sum);
                }
            }
        }

        // Cộng trọng số tích cực (điểm > 4.0) cho mỗi thể loại từ lịch sử đánh giá
        for (UserRating r : ratings) {
            if (r.getMovie() != null && r.getMovie().getGenres() != null && r.getRating() != null) {
                double positiveWeight = Math.max(0.0, r.getRating() - 4.0);
                if (positiveWeight > 0) {
                    for (Genre g : r.getMovie().getGenres()) {
                        genreRawWeights.merge(g.getId(), positiveWeight, Double::sum);
                    }
                }
            }
        }

        // Bước 3: Tính tổng trọng số của tất cả thể loại để chuẩn hóa sang phần trăm
        double totalGenreWeight = genreRawWeights.values().stream()
                .mapToDouble(Double::doubleValue)
                .sum();

        // Nếu không có thể loại nào mang trọng số dương (ví dụ chỉ đánh giá thấp <= 4.0) -> dùng Cold-Start
        if (totalGenreWeight <= 0) {
            return getColdStartRecommendations(limit);
        }

        // Bước 4: Quy đổi trọng số từng thể loại thành tỷ lệ phần trăm (%) sở thích của người dùng
        Map<Long, Double> genrePercentageMap = new HashMap<>();
        for (Map.Entry<Long, Double> entry : genreRawWeights.entrySet()) {
            double percent = (entry.getValue() / totalGenreWeight) * 100.0;
            genrePercentageMap.put(entry.getKey(), percent);
        }

        // Bước 5: Tạo tập hợp các ID phim cần loại trừ (những phim đã nằm trong wishlist hoặc đã được đánh giá)
        Set<Long> excludedMovieIds = new HashSet<>();
        for (UserWishList wl : wishLists) {
            if (wl.getMovie() != null) excludedMovieIds.add(wl.getMovie().getId());
        }
        for (UserRating r : ratings) {
            if (r.getMovie() != null) excludedMovieIds.add(r.getMovie().getId());
        }

        // Bước 6: Lấy toàn bộ danh sách phim kèm thể loại để chấm điểm mức độ phù hợp
        List<Movie> allMovies = movieRepository.findAllWithGenres();

        // Lớp nội bộ (local class) lưu tạm cặp phim và điểm ưu tiên cuối cùng để sắp xếp
        class ScoredMovie {
            final Movie movie;
            final double finalPercentage;

            ScoredMovie(Movie movie, double finalPercentage) {
                this.movie = movie;
                this.finalPercentage = finalPercentage;
            }
        }

        // Bước 7: Duyệt qua từng phim ứng viên và tính điểm gợi ý
        List<ScoredMovie> scoredMovies = new ArrayList<>();
        for (Movie m : allMovies) {
            // Bỏ qua phim người dùng đã biết/đã tương tác
            if (excludedMovieIds.contains(m.getId())) {
                continue;
            }

            // Tính % khớp thể loại bằng cách cộng % sở thích của các thể loại mà phim sở hữu (tối đa 100%)
            double genreMatchPercent = 0.0;
            if (m.getGenres() != null) {
                for (Genre g : m.getGenres()) {
                    Double p = genrePercentageMap.get(g.getId());
                    if (p != null) {
                        genreMatchPercent += p;
                    }
                }
            }
            genreMatchPercent = Math.min(100.0, genreMatchPercent);

            // Tính % chất lượng phim dựa trên điểm đánh giá (mặc định 5.0 nếu chưa có điểm)
            double baseRating = m.getRating() != null ? m.getRating() :
                    (m.getDefaultRating() != null ? m.getDefaultRating() : 5.0);
            double ratingPercent = Math.min(100.0, Math.max(0.0, (baseRating / 10.0) * 100.0));

            // Công thức điểm tổng hợp: 70% khớp thể loại + 30% điểm đánh giá
            double finalPriorityPercent = (genreMatchPercent * 0.7) + (ratingPercent * 0.3);

            // Chỉ đưa vào danh sách gợi ý nếu có ít nhất 1 thể loại khớp với sở thích
            if (genreMatchPercent > 0) {
                scoredMovies.add(new ScoredMovie(m, finalPriorityPercent));
            }
        }

        // Bước 8: Sắp xếp các phim theo điểm ưu tiên giảm dần
        scoredMovies.sort((a, b) -> Double.compare(b.finalPercentage, a.finalPercentage));

        // Bước 9: Lấy tối đa 'limit' phim có điểm cao nhất chuyển sang DTO phản hồi
        List<MovieResponse> recommendedResponses = new ArrayList<>();
        for (int i = 0; i < Math.min(limit, scoredMovies.size()); i++) {
            ScoredMovie sm = scoredMovies.get(i);
            recommendedResponses.add(toResponse(sm.movie, sm.finalPercentage));
        }

        // Bước 10: Nếu số lượng phim khớp thể loại vẫn chưa đủ 'limit', bổ sung thêm từ các phim điểm cao chưa xem
        if (recommendedResponses.size() < limit) {
            Set<Long> alreadyChosenIds = recommendedResponses.stream()
                    .map(MovieResponse::getId)
                    .collect(Collectors.toSet());

            List<Movie> topRatedMovies = movieRepository.findTopRatedMovies(PageRequest.of(0, limit * 2));
            for (Movie topMovie : topRatedMovies) {
                if (recommendedResponses.size() >= limit) break;
                if (!excludedMovieIds.contains(topMovie.getId()) && !alreadyChosenIds.contains(topMovie.getId())) {
                    double baseRating = topMovie.getRating() != null ? topMovie.getRating() :
                            (topMovie.getDefaultRating() != null ? topMovie.getDefaultRating() : 5.0);
                    double ratingPercent = Math.min(100.0, Math.max(0.0, (baseRating / 10.0) * 100.0));
                    recommendedResponses.add(toResponse(topMovie, ratingPercent));
                    alreadyChosenIds.add(topMovie.getId());
                }
            }
        }

        return recommendedResponses;
    }

    /**
     * Hàm hỗ trợ chuyển đổi một đối tượng thực thể {@link Movie} sang {@link MovieResponse} kèm tỷ lệ phần trăm phù hợp đã làm tròn.
     *
     * @param m               Đối tượng phim cần chuyển đổi.
     * @param matchPercentage Tỷ lệ phần trăm phù hợp tính được (có thể null).
     * @return Đối tượng {@link MovieResponse} đầy đủ thông tin để trả về cho frontend.
     */
    private MovieResponse toResponse(Movie m, Double matchPercentage) {
        // Chuyển danh sách thể loại từ Entity sang GenreResponse
        List<GenreResponse> genres = (m.getGenres() == null) ? Collections.emptyList() :
                m.getGenres().stream()
                        .map(g -> new GenreResponse(g.getId(), g.getName()))
                        .toList();

        // Làm tròn phần trăm phù hợp tới 1 chữ số thập phân (ví dụ: 85.67 -> 85.7)
        Double roundedPercentage = (matchPercentage != null) ?
                Math.round(matchPercentage * 10.0) / 10.0 : null;

        return new MovieResponse(
                m.getId(),
                m.getTitle(),
                m.getReleaseDate(),
                m.getDescription(),
                m.getPosterUrl(),
                m.getTrailer(),
                m.getRating(),
                m.getRuntimeMinutes(),
                genres,
                roundedPercentage
        );
    }
}
