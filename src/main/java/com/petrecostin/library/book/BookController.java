package com.petrecostin.library.book;

import com.petrecostin.library.common.PageResponse;
import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/books")
public class BookController {

    private final BookService service;

    public BookController(BookService service) {
        this.service = service;
    }

    @GetMapping
    public PageResponse<BookDtos.Response> search(
            @RequestParam(required = false) String q,
            @PageableDefault(size = 20, sort = "title", direction = Sort.Direction.ASC) Pageable pageable) {
        return PageResponse.of(service.search(q, pageable), BookDtos.Response::from);
    }

    @GetMapping("/{id}")
    public BookDtos.Response get(@PathVariable Long id) {
        return BookDtos.Response.from(service.get(id));
    }

    @PostMapping
    public ResponseEntity<BookDtos.Response> create(@Valid @RequestBody BookDtos.Request req) {
        Book book = service.create(req);
        return ResponseEntity.created(URI.create("/api/books/" + book.getId()))
                .body(BookDtos.Response.from(book));
    }

    @PutMapping("/{id}")
    public BookDtos.Response update(@PathVariable Long id, @Valid @RequestBody BookDtos.Request req) {
        return BookDtos.Response.from(service.update(id, req));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
