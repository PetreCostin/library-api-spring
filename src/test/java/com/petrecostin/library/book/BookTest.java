package com.petrecostin.library.book;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.petrecostin.library.common.BusinessRuleException;
import org.junit.jupiter.api.Test;

class BookTest {

    private Book book(int copies) {
        return new Book("9789734600001", "Ion", "Liviu Rebreanu", 1920, copies);
    }

    @Test
    void checkOutAndCheckInTrackAvailability() {
        Book book = book(2);
        book.checkOut();
        book.checkOut();
        assertThat(book.getAvailableCopies()).isZero();

        book.checkIn();
        assertThat(book.getAvailableCopies()).isEqualTo(1);
    }

    @Test
    void cannotCheckOutWhenNoneAvailable() {
        Book book = book(1);
        book.checkOut();
        assertThatThrownBy(book::checkOut).isInstanceOf(BusinessRuleException.class);
    }

    @Test
    void cannotCheckInMoreThanOwned() {
        assertThatThrownBy(book(1)::checkIn).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void updatingCopiesKeepsLoanedCopiesAccountedFor() {
        Book book = book(3);
        book.checkOut(); // 1 on loan
        book.update("9789734600001", "Ion", "Liviu Rebreanu", 1920, 5);
        assertThat(book.getAvailableCopies()).isEqualTo(4);
    }
}
