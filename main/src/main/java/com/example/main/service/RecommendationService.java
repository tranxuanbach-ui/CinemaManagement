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

@Service
@RequiredArgsConstructor
public class RecommendationService {

    private final MovieRepository movieRepository;
    private final UserRatingRepository userRatingRepository;
    private final UserWishListRepository userWishListRepository;
    private final SecurityUtils securityUtils;

    private static final int DEFAULT_TOP_LIMIT = 10;

    @Transactional(readOnly = true)
    public List<MovieResponse> getRecommendations(Integer limit) {
        int finalLimit = (limit != null && limit > 0) ? limit : DEFAULT_TOP_LIMIT;

        Optional<User> currentUserOpt = securityUtils.getCurrentUserSafely();
        if (currentUserOpt.isEmpty()) {
            return getColdStartRecommendations(finalLimit);
        }

        return getRecommendationsForUser(currentUserOpt.get().getId(), finalLimit);
    }

    @Transactional(readOnly = true)
    public List<MovieResponse> getColdStartRecommendations(int limit) {
        List<Movie> topMovies = movieRepository.findTopRatedMovies(PageRequest.of(0, limit));
        return topMovies.stream().map(m -> {
            double baseRating = m.getRating() != null ? m.getRating() :
                    (m.getDefaultRating() != null ? m.getDefaultRating() : 5.0);
            double ratingPercent = Math.min(100.0, Math.max(0.0, (baseRating / 10.0) * 100.0));
            return toResponse(m, ratingPercent);
        }).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<MovieResponse> getRecommendationsForUser(Long userId, int limit) {
        List<UserWishList> wishLists = userWishListRepository.findByUserId(userId);
        List<UserRating> ratings = userRatingRepository.findByUserId(userId);

        if (wishLists.isEmpty() && ratings.isEmpty()) {
            return getColdStartRecommendations(limit);
        }

        Map<Long, Double> genreRawWeights = new HashMap<>();

        for (UserWishList wl : wishLists) {
            if (wl.getMovie() != null && wl.getMovie().getGenres() != null) {
                for (Genre g : wl.getMovie().getGenres()) {
                    genreRawWeights.merge(g.getId(), 5.0, Double::sum);
                }
            }
        }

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

        double totalGenreWeight = genreRawWeights.values().stream()
                .mapToDouble(Double::doubleValue)
                .sum();

        if (totalGenreWeight <= 0) {
            return getColdStartRecommendations(limit);
        }

        Map<Long, Double> genrePercentageMap = new HashMap<>();
        for (Map.Entry<Long, Double> entry : genreRawWeights.entrySet()) {
            double percent = (entry.getValue() / totalGenreWeight) * 100.0;
            genrePercentageMap.put(entry.getKey(), percent);
        }

        Set<Long> excludedMovieIds = new HashSet<>();
        for (UserWishList wl : wishLists) {
            if (wl.getMovie() != null) excludedMovieIds.add(wl.getMovie().getId());
        }
        for (UserRating r : ratings) {
            if (r.getMovie() != null) excludedMovieIds.add(r.getMovie().getId());
        }

        List<Movie> allMovies = movieRepository.findAllWithGenres();

        class ScoredMovie {
            final Movie movie;
            final double finalPercentage;

            ScoredMovie(Movie movie, double finalPercentage) {
                this.movie = movie;
                this.finalPercentage = finalPercentage;
            }
        }

        List<ScoredMovie> scoredMovies = new ArrayList<>();
        for (Movie m : allMovies) {
            if (excludedMovieIds.contains(m.getId())) {
                continue;
            }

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

            double baseRating = m.getRating() != null ? m.getRating() :
                    (m.getDefaultRating() != null ? m.getDefaultRating() : 5.0);
            double ratingPercent = Math.min(100.0, Math.max(0.0, (baseRating / 10.0) * 100.0));

            double finalPriorityPercent = (genreMatchPercent * 0.7) + (ratingPercent * 0.3);

            if (genreMatchPercent > 0) {
                scoredMovies.add(new ScoredMovie(m, finalPriorityPercent));
            }
        }

        scoredMovies.sort((a, b) -> Double.compare(b.finalPercentage, a.finalPercentage));

        List<MovieResponse> recommendedResponses = new ArrayList<>();
        for (int i = 0; i < Math.min(limit, scoredMovies.size()); i++) {
            ScoredMovie sm = scoredMovies.get(i);
            recommendedResponses.add(toResponse(sm.movie, sm.finalPercentage));
        }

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

    private MovieResponse toResponse(Movie m, Double matchPercentage) {
        List<GenreResponse> genres = (m.getGenres() == null) ? Collections.emptyList() :
                m.getGenres().stream()
                        .map(g -> new GenreResponse(g.getId(), g.getName()))
                        .toList();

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
