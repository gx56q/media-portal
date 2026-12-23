package dev.mediaportal.article;

import dev.mediaportal.web.ContentNotFoundException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
class ArticleService {
    private final ArticleRepository repository;

    ArticleService(ArticleRepository repository) {
        this.repository = repository;
    }

    List<ArticleDto> list() {
        return repository.findAll(Sort.by("id")).stream().map(ArticleDto::from).toList();
    }

    ArticleDto get(long id) {
        return ArticleDto.from(find(id));
    }

    @Transactional
    ArticleDto create(ArticleDto.Request request) {
        Article article = new Article(request.title(), request.text(), request.author(), request.publishedOn());
        return ArticleDto.from(repository.save(article));
    }

    @Transactional
    ArticleDto update(long id, ArticleDto.Request request) {
        Article article = find(id);
        article.update(request.title(), request.text(), request.author(), request.publishedOn());
        return ArticleDto.from(article);
    }

    @Transactional
    void delete(long id) {
        repository.delete(find(id));
    }

    private Article find(long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ContentNotFoundException("Статья с ID " + id + " не найдена"));
    }
}
