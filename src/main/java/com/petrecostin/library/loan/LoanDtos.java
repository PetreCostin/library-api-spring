package com.petrecostin.library.loan;

import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

public final class LoanDtos {

    private LoanDtos() {
    }

    public record Request(@NotNull Long bookId, @NotNull Long memberId) {
    }

    public record Response(
            Long id, Long bookId, String bookTitle, Long memberId, String memberName,
            LocalDate loanedOn, LocalDate dueOn, LocalDate returnedOn,
            boolean overdue, BigDecimal lateFee) {

        public static Response from(Loan loan, LocalDate today) {
            return new Response(
                    loan.getId(),
                    loan.getBook().getId(), loan.getBook().getTitle(),
                    loan.getMember().getId(), loan.getMember().getName(),
                    loan.getLoanedOn(), loan.getDueOn(), loan.getReturnedOn(),
                    loan.isOverdue(today), loan.getLateFee());
        }
    }
}
