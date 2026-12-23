package dev.mediaportal.article;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record ArticleDto(Long id, String title, String text, String author, LocalDate publishedOn) {
    public record Request(
            @NotBlank @Size(max = 200) String title,
            @NotBlank String text,
            @NotBlank @Size(max = 150) String author,
            @NotNull LocalDate publishedOn
    ) {
    }

    static ArticleDto from(Article article) {
        return new ArticleDto(article.getId(), article.getTitle(), article.getText(),
                article.getAuthor(), article.getPublishedOn());
    }
}
