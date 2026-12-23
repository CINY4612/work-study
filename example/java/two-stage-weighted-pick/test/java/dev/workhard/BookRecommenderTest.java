package dev.workhard;

import static org.junit.jupiter.api.Assertions.assertEquals;

import dev.workhard.BookRecommender.Book;
import dev.workhard.BookRecommender.Genre;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;

class BookRecommenderTest {

    private static Genre genre(String name, double weight, int count, boolean firstLiked) {
        List<Book> books = java.util.stream.IntStream.range(0, count)
                .mapToObj(i -> new Book(name + i, firstLiked && i == 0))
                .toList();
        return new Genre(name, weight, books);
    }

    @Test
    void bookCountDoesNotChangeGenreProbability() {
        Genre small = genre("essay", 1.0, 1, false);
        Genre big = genre("novel", 1.0, 100, false);
        var weights = BookRecommender.genreWeights(List.of(small, big));

        assertEquals(0.5, BookRecommender.probability(weights, big), 1e-9);
    }

    @Test
    void likedBookBoostsGenreAndBook() {
        Genre common = genre("common", 1.0, 3, false);
        Genre liked = genre("sf", 0.8, 5, true);
        var genres = new java.util.ArrayList<>(List.of(common, liked));
        for (int i = 0; i < 4; i++) {
            genres.add(genre("other" + i, 0.8, 3, false));
        }

        var weights = BookRecommender.genreWeights(genres);
        assertEquals(1.2 / 5.4, BookRecommender.probability(weights, liked), 1e-9);

        var books = BookRecommender.bookWeights(liked);
        assertEquals(2.0 / 6.0, BookRecommender.probability(books, liked.books().get(0)), 1e-9);
    }

    @Test
    void sameSeedGivesSameRecommendation() {
        var genres = List.of(genre("a", 1.0, 3, false), genre("b", 0.8, 3, true));

        assertEquals(
                BookRecommender.recommend(genres, new Random(7)),
                BookRecommender.recommend(genres, new Random(7)));
    }
}
