package dev.mediaportal.video;

import dev.mediaportal.web.ContentNotFoundException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
class VideoService {
    private final VideoRepository repository;

    VideoService(VideoRepository repository) {
        this.repository = repository;
    }

    List<VideoDto> list() {
        return repository.findAll(Sort.by("id")).stream().map(VideoDto::from).toList();
    }

    VideoDto get(long id) {
        return VideoDto.from(find(id));
    }

    @Transactional
    VideoDto create(VideoDto.Request request) {
        Video video = new Video(request.title(), request.url(), request.durationSeconds());
        return VideoDto.from(repository.save(video));
    }

    @Transactional
    VideoDto update(long id, VideoDto.Request request) {
        Video video = find(id);
        video.update(request.title(), request.url(), request.durationSeconds());
        return VideoDto.from(video);
    }

    @Transactional
    void delete(long id) {
        repository.delete(find(id));
    }

    private Video find(long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ContentNotFoundException("Видео с ID " + id + " не найдено"));
    }
}
