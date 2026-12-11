package com.petrecostin.library.book;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public final class BookDtos {

    private BookDtos() {
    }

    public record Request(
            @NotBlank @Pattern(regexp = "\\d{10}|\\d{13}", message = "must be 10 or 13 digits") String isbn,
            @NotBlank @Size(max = 255) String title,
            @NotBlank @Size(max = 255) String author,
            @Min(1450) @Max(2100) Integer publishedYear,
            @Min(1) @Max(1000) int totalCopies) {
    }

    public record Response(
            Long id, String isbn, String title, String author,
            Integer publishedYear, int totalCopies, int availableCopies) {

        public static Response from(Book b) {
            return new Response(b.getId(), b.getIsbn(), b.getTitle(), b.getAuthor(),
                    b.getPublishedYear(), b.getTotalCopies(), b.getAvailableCopies());
        }
    }
}
