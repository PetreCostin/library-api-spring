package com.petrecostin.library.loan;

import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LoanRepository extends JpaRepository<Loan, Long> {

    boolean existsByBookId(Long bookId);

    long countByMemberIdAndReturnedOnIsNull(Long memberId);

    boolean existsByMemberIdAndBookIdAndReturnedOnIsNull(Long memberId, Long bookId);

    boolean existsByMemberIdAndReturnedOnIsNullAndDueOnBefore(Long memberId, LocalDate date);

    // Fetch book and member in the same query to avoid the N+1 problem.
    @EntityGraph(attributePaths = {"book", "member"})
    List<Loan> findByMemberIdOrderByLoanedOnDesc(Long memberId);

    @EntityGraph(attributePaths = {"book", "member"})
    List<Loan> findByMemberIdAndReturnedOnIsNullOrderByLoanedOnDesc(Long memberId);

    @EntityGraph(attributePaths = {"book", "member"})
    List<Loan> findByReturnedOnIsNullAndDueOnBeforeOrderByDueOnAsc(LocalDate date);
}
