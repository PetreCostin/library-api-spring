package com.petrecostin.library.book;

import com.petrecostin.library.common.BusinessRuleException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

@Entity
@Table(name = "books")
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 13)
    private String isbn;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String author;

    private Integer publishedYear;

    @Column(nullable = false)
    private int totalCopies;

    @Column(nullable = false)
    private int availableCopies;

    /** Optimistic locking: two concurrent checkouts of the last copy cannot both succeed. */
    @Version
    private long version;

    protected Book() {
        // for JPA
    }

    public Book(String isbn, String title, String author, Integer publishedYear, int totalCopies) {
        this.isbn = isbn;
        this.title = title;
        this.author = author;
        this.publishedYear = publishedYear;
        this.totalCopies = totalCopies;
        this.availableCopies = totalCopies;
    }

    public void checkOut() {
        if (availableCopies == 0) {
            throw new BusinessRuleException("No copies of '" + title + "' are available");
        }
        availableCopies--;
    }

    public void checkIn() {
        if (availableCopies >= totalCopies) {
            throw new IllegalStateException("All copies of '" + title + "' are already in the library");
        }
        availableCopies++;
    }

    public void update(String isbn, String title, String author, Integer publishedYear, int totalCopies) {
        int onLoan = this.totalCopies - this.availableCopies;
        if (totalCopies < onLoan) {
            throw new BusinessRuleException(
                    "Cannot reduce copies to " + totalCopies + " while " + onLoan + " are on loan");
        }
        this.isbn = isbn;
        this.title = title;
        this.author = author;
        this.publishedYear = publishedYear;
        this.totalCopies = totalCopies;
        this.availableCopies = totalCopies - onLoan;
    }

    public Long getId() { return id; }
    public String getIsbn() { return isbn; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public Integer getPublishedYear() { return publishedYear; }
    public int getTotalCopies() { return totalCopies; }
    public int getAvailableCopies() { return availableCopies; }
}
