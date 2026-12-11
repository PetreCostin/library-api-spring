package com.petrecostin.library.book;

import com.petrecostin.library.common.ConflictException;
import com.petrecostin.library.common.NotFoundException;
import com.petrecostin.library.loan.LoanRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class BookService {

    private final BookRepository books;
    private final LoanRepository loans;

    public BookService(BookRepository books, LoanRepository loans) {
        this.books = books;
        this.loans = loans;
    }

    @Transactional(readOnly = true)
    public Page<Book> search(String query, Pageable pageable) {
        if (query == null || query.isBlank()) {
            return books.findAll(pageable);
        }
        String q = query.trim();
        return books.findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCase(q, q, pageable);
    }

    @Transactional(readOnly = true)
    public Book get(Long id) {
        return books.findById(id).orElseThrow(() -> new NotFoundException("Book", id));
    }

    public Book create(BookDtos.Request req) {
        if (books.existsByIsbn(req.isbn())) {
            throw new ConflictException("A book with ISBN " + req.isbn() + " already exists");
        }
        return books.save(new Book(req.isbn(), req.title(), req.author(),
                req.publishedYear(), req.totalCopies()));
    }

    public Book update(Long id, BookDtos.Request req) {
        Book book = get(id);
        if (!book.getIsbn().equals(req.isbn()) && books.existsByIsbn(req.isbn())) {
            throw new ConflictException("A book with ISBN " + req.isbn() + " already exists");
        }
        book.update(req.isbn(), req.title(), req.author(), req.publishedYear(), req.totalCopies());
        return book;
    }

    public void delete(Long id) {
        Book book = get(id);
        if (loans.existsByBookId(id)) {
            throw new ConflictException("Book has loan history and cannot be deleted");
        }
        books.delete(book);
    }
}
