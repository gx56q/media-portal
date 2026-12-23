package dev.mediaportal.video;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/videos")
class VideoController {
    private final VideoService service;

    VideoController(VideoService service) {
        this.service = service;
    }

    @GetMapping
    List<VideoDto> list() {
        return service.list();
    }

    @GetMapping("/{id}")
    VideoDto get(@PathVariable long id) {
        return service.get(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    VideoDto create(@Valid @RequestBody VideoDto.Request request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    VideoDto update(@PathVariable long id, @Valid @RequestBody VideoDto.Request request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable long id) {
        service.delete(id);
    }
}
