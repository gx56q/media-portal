package dev.mediaportal.podcast;

import dev.mediaportal.web.ContentNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class PodcastServiceTest {
    private PodcastRepository repository;
    private PodcastService service;

    @BeforeEach
    void setUp() {
        repository = mock(PodcastRepository.class);
        service = new PodcastService(repository);
    }

    @Test
    void createsPodcastWithEpisodesInNumberOrder() {
        when(repository.save(any(Podcast.class))).thenAnswer(call -> call.getArgument(0));
        var request = new PodcastDto.Request("Радиорубка", List.of(episode(2, "Второй"), episode(1, "Первый")));

        PodcastDto podcast = service.create(request);

        assertEquals("Радиорубка", podcast.title());
        assertEquals(List.of(1, 2), podcast.episodes().stream().map(PodcastDto.Episode::number).toList());
    }

    @Test
    void rejectsDuplicateEpisodeNumbersBeforeSaving() {
        var request = new PodcastDto.Request("Радиорубка", List.of(episode(1, "Первый"), episode(1, "Повтор")));

        assertThrows(PodcastService.DuplicateEpisodeNumberException.class, () -> service.create(request));
        verifyNoInteractions(repository);
    }

    @Test
    void rejectsMissingPodcast() {
        when(repository.findById(7L)).thenReturn(Optional.empty());

        assertThrows(ContentNotFoundException.class, () -> service.get(7));
    }

    private PodcastDto.EpisodeRequest episode(int number, String title) {
        return new PodcastDto.EpisodeRequest(number, title, "https://example.com/audio.mp3", 60);
    }
}
