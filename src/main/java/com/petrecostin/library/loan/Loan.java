package com.petrecostin.library.loan;

import com.petrecostin.library.book.Book;
import com.petrecostin.library.common.ConflictException;
import com.petrecostin.library.member.Member;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Entity
@Table(name = "loans")
public class Loan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private Book book;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private Member member;

    @Column(nullable = false)
    private LocalDate loanedOn;

    @Column(nullable = false)
    private LocalDate dueOn;

    private LocalDate returnedOn;

    @Column(precision = 10, scale = 2)
    private BigDecimal lateFee;

    protected Loan() {
        // for JPA
    }

    public Loan(Book book, Member member, LocalDate loanedOn, LocalDate dueOn) {
        this.book = book;
        this.member = member;
        this.loanedOn = loanedOn;
        this.dueOn = dueOn;
    }

    public boolean isActive() {
        return returnedOn == null;
    }

    public boolean isOverdue(LocalDate today) {
        return isActive() && today.isAfter(dueOn);
    }

    /** Closes the loan and charges a fee for every day past the due date. */
    public void markReturned(LocalDate today, BigDecimal feePerDay) {
        if (!isActive()) {
            throw new ConflictException("Loan " + id + " was already returned");
        }
        long daysLate = Math.max(0, ChronoUnit.DAYS.between(dueOn, today));
        this.returnedOn = today;
        this.lateFee = feePerDay.multiply(BigDecimal.valueOf(daysLate));
    }

    public Long getId() { return id; }
    public Book getBook() { return book; }
    public Member getMember() { return member; }
    public LocalDate getLoanedOn() { return loanedOn; }
    public LocalDate getDueOn() { return dueOn; }
    public LocalDate getReturnedOn() { return returnedOn; }
    public BigDecimal getLateFee() { return lateFee; }
}
