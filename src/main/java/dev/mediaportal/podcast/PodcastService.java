package dev.mediaportal.podcast;

import dev.mediaportal.web.ContentNotFoundException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
class PodcastService {
    private final PodcastRepository repository;

    PodcastService(PodcastRepository repository) {
        this.repository = repository;
    }

    List<PodcastDto> list() {
        return repository.findAll(Sort.by("id")).stream().map(PodcastDto::from).toList();
    }

    PodcastDto get(long id) {
        return PodcastDto.from(find(id));
    }

    @Transactional
    PodcastDto create(PodcastDto.Request request) {
        Podcast podcast = new Podcast(request.title());
        updateEpisodes(podcast, request.episodes());
        return PodcastDto.from(repository.save(podcast));
    }

    @Transactional
    PodcastDto update(long id, PodcastDto.Request request) {
        Podcast podcast = find(id);
        updateEpisodes(podcast, request.episodes());
        podcast.setTitle(request.title());
        return PodcastDto.from(podcast);
    }

    @Transactional
    void delete(long id) {
        repository.delete(find(id));
    }

    private Podcast find(long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ContentNotFoundException("Подкаст с ID " + id + " не найден"));
    }

    private void updateEpisodes(Podcast podcast, List<PodcastDto.EpisodeRequest> episodes) {
        Map<Integer, PodcastDto.EpisodeRequest> byNumber = new HashMap<>();
        for (PodcastDto.EpisodeRequest episode : episodes) {
            if (byNumber.putIfAbsent(episode.number(), episode) != null) {
                throw new DuplicateEpisodeNumberException(episode.number());
            }
        }

        podcast.getEpisodes().removeIf(episode -> !byNumber.containsKey(episode.getNumber()));
        for (PodcastEpisode episode : podcast.getEpisodes()) {
            PodcastDto.EpisodeRequest request = byNumber.remove(episode.getNumber());
            episode.update(request.title(), request.audioUrl(), request.durationSeconds());
        }
        for (PodcastDto.EpisodeRequest request : byNumber.values()) {
            podcast.addEpisode(request.number(), request.title(), request.audioUrl(), request.durationSeconds());
        }
    }

    static class DuplicateEpisodeNumberException extends RuntimeException {
        DuplicateEpisodeNumberException(int number) {
            super("Повторяется номер эпизода " + number);
        }
    }
}
