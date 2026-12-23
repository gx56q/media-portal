package dev.mediaportal.video;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "videos")
class Video {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(nullable = false, length = 2048)
    private String url;

    @Column(nullable = false)
    private int durationSeconds;

    protected Video() {
    }

    Video(String title, String url, int durationSeconds) {
        update(title, url, durationSeconds);
    }

    void update(String title, String url, int durationSeconds) {
        this.title = title;
        this.url = url;
        this.durationSeconds = durationSeconds;
    }

    Long getId() {
        return id;
    }

    String getTitle() {
        return title;
    }

    String getUrl() {
        return url;
    }

    int getDurationSeconds() {
        return durationSeconds;
    }
}
