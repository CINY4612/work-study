package dev.workhard;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public final class BookRecommender {

    public record Book(String title, boolean liked) {}

    public record Genre(String name, double baseWeight, List<Book> books) {}

    // 1단계: 장르 가중치. 책이 몇 권인지는 보지 않는다
    public static Map<Genre, Double> genreWeights(List<Genre> genres) {
        Map<Genre, Double> weights = new LinkedHashMap<>();
        for (Genre g : genres) {
            boolean hasLiked = g.books().stream().anyMatch(Book::liked);
            weights.put(g, g.baseWeight() * (hasLiked ? 1.5 : 1.0));
        }
        return weights;
    }

    // 2단계: 고른 장르 안의 책 가중치
    public static Map<Book, Double> bookWeights(Genre genre) {
        Map<Book, Double> weights = new LinkedHashMap<>();
        for (Book b : genre.books()) {
            weights.put(b, b.liked() ? 2.0 : 1.0);
        }
        return weights;
    }

    public static <K> double probability(Map<K, Double> weights, K key) {
        return weights.get(key) / total(weights);
    }

    // r은 0 이상 1 미만
    public static <K> K pick(Map<K, Double> weights, double r) {
        double target = r * total(weights);
        double cumulative = 0;
        K last = null;
        for (var e : weights.entrySet()) {
            cumulative += e.getValue();
            last = e.getKey();
            if (target < cumulative) {
                return last;
            }
        }
        return last;
    }

    public static Book recommend(List<Genre> genres, Random random) {
        Genre genre = pick(genreWeights(genres), random.nextDouble());
        return pick(bookWeights(genre), random.nextDouble());
    }

    private static <K> double total(Map<K, Double> weights) {
        return weights.values().stream().mapToDouble(Double::doubleValue).sum();
    }
}
