package dev.mediaportal.article;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;

@Entity
@Table(name = "articles")
class Article {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(nullable = false, columnDefinition = "text")
    private String text;

    @Column(nullable = false, length = 150)
    private String author;

    @Column(nullable = false)
    private LocalDate publishedOn;

    protected Article() {
    }

    Article(String title, String text, String author, LocalDate publishedOn) {
        update(title, text, author, publishedOn);
    }

    void update(String title, String text, String author, LocalDate publishedOn) {
        this.title = title;
        this.text = text;
        this.author = author;
        this.publishedOn = publishedOn;
    }

    Long getId() {
        return id;
    }

    String getTitle() {
        return title;
    }

    String getText() {
        return text;
    }

    String getAuthor() {
        return author;
    }

    LocalDate getPublishedOn() {
        return publishedOn;
    }
}
