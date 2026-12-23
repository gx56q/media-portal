package dev.mediaportal.podcast;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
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
@RequestMapping("/api/podcasts")
class PodcastController {
    private final PodcastService service;

    PodcastController(PodcastService service) {
        this.service = service;
    }

    @GetMapping
    List<PodcastDto> list() {
        return service.list();
    }

    @GetMapping("/{id}")
    PodcastDto get(@PathVariable long id) {
        return service.get(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    PodcastDto create(@Valid @RequestBody PodcastDto.Request request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    PodcastDto update(@PathVariable long id, @Valid @RequestBody PodcastDto.Request request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable long id) {
        service.delete(id);
    }

    @ExceptionHandler(PodcastService.DuplicateEpisodeNumberException.class)
    ProblemDetail handleDuplicateEpisode(PodcastService.DuplicateEpisodeNumberException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, exception.getMessage());
    }
}
