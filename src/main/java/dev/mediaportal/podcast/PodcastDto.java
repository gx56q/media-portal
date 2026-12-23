package dev.mediaportal.podcast;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

import java.util.Comparator;
import java.util.List;

public record PodcastDto(Long id, String title, List<Episode> episodes) {
    public record Request(
            @NotBlank @Size(max = 200) String title,
            @NotNull List<@NotNull @Valid EpisodeRequest> episodes
    ) {
    }

    public record EpisodeRequest(
            @NotNull @Positive Integer number,
            @NotBlank @Size(max = 200) String title,
            @NotBlank @Size(max = 2048) @URL(regexp = "https?://[^/\\s?#]+[^\\s]*") String audioUrl,
            @NotNull @Positive Integer durationSeconds
    ) {
    }

    public record Episode(int number, String title, String audioUrl, int durationSeconds) {
    }

    static PodcastDto from(Podcast podcast) {
        List<Episode> episodes = podcast.getEpisodes().stream()
                .sorted(Comparator.comparingInt(PodcastEpisode::getNumber))
                .map(episode -> new Episode(episode.getNumber(), episode.getTitle(),
                        episode.getAudioUrl(), episode.getDurationSeconds()))
                .toList();
        return new PodcastDto(podcast.getId(), podcast.getTitle(), episodes);
    }
}
