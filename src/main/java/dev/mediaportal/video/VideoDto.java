package dev.mediaportal.video;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

public record VideoDto(Long id, String title, String url, int durationSeconds) {
    public record Request(
            @NotBlank @Size(max = 200) String title,
            @NotBlank @Size(max = 2048) @URL(regexp = "https?://[^/\\s?#]+[^\\s]*") String url,
            @NotNull @Positive Integer durationSeconds
    ) {
    }

    static VideoDto from(Video video) {
        return new VideoDto(video.getId(), video.getTitle(), video.getUrl(), video.getDurationSeconds());
    }
}
