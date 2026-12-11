package com.petrecostin.library.loan;

import com.petrecostin.library.book.Book;
import com.petrecostin.library.book.BookRepository;
import com.petrecostin.library.common.BusinessRuleException;
import com.petrecostin.library.common.ConflictException;
import com.petrecostin.library.common.NotFoundException;
import com.petrecostin.library.config.LibraryProperties;
import com.petrecostin.library.member.Member;
import com.petrecostin.library.member.MemberRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Lending rules. Returns DTOs so lazy associations are read inside the transaction
 * (open-in-view is disabled).
 */
@Service
@Transactional
public class LoanService {

    private final LoanRepository loans;
    private final BookRepository books;
    private final MemberRepository members;
    private final LibraryProperties props;
    private final Clock clock;

    public LoanService(LoanRepository loans, BookRepository books, MemberRepository members,
                       LibraryProperties props, Clock clock) {
        this.loans = loans;
        this.books = books;
        this.members = members;
        this.props = props;
        this.clock = clock;
    }

    public LoanDtos.Response borrow(Long bookId, Long memberId) {
        Member member = members.findById(memberId)
                .orElseThrow(() -> new NotFoundException("Member", memberId));
        Book book = books.findById(bookId)
                .orElseThrow(() -> new NotFoundException("Book", bookId));
        LocalDate today = today();

        if (loans.existsByMemberIdAndReturnedOnIsNullAndDueOnBefore(memberId, today)) {
            throw new BusinessRuleException("Member has overdue loans and cannot borrow");
        }
        if (loans.countByMemberIdAndReturnedOnIsNull(memberId) >= props.maxActiveLoans()) {
            throw new BusinessRuleException(
                    "Member already has the maximum of " + props.maxActiveLoans() + " active loans");
        }
        if (loans.existsByMemberIdAndBookIdAndReturnedOnIsNull(memberId, bookId)) {
            throw new ConflictException("Member already has this book on loan");
        }

        book.checkOut();
        Loan loan = loans.save(new Loan(book, member, today, today.plusDays(props.loanDays())));
        return LoanDtos.Response.from(loan, today);
    }

    public LoanDtos.Response returnLoan(Long loanId) {
        Loan loan = find(loanId);
        loan.markReturned(today(), props.lateFeePerDay());
        loan.getBook().checkIn();
        return LoanDtos.Response.from(loan, today());
    }

    @Transactional(readOnly = true)
    public LoanDtos.Response get(Long loanId) {
        return LoanDtos.Response.from(find(loanId), today());
    }

    @Transactional(readOnly = true)
    public List<LoanDtos.Response> forMember(Long memberId, boolean activeOnly) {
        if (!members.existsById(memberId)) {
            throw new NotFoundException("Member", memberId);
        }
        List<Loan> result = activeOnly
                ? loans.findByMemberIdAndReturnedOnIsNullOrderByLoanedOnDesc(memberId)
                : loans.findByMemberIdOrderByLoanedOnDesc(memberId);
        return toResponses(result);
    }

    @Transactional(readOnly = true)
    public List<LoanDtos.Response> overdue() {
        return toResponses(loans.findByReturnedOnIsNullAndDueOnBeforeOrderByDueOnAsc(today()));
    }

    private Loan find(Long loanId) {
        return loans.findById(loanId).orElseThrow(() -> new NotFoundException("Loan", loanId));
    }

    private List<LoanDtos.Response> toResponses(List<Loan> list) {
        LocalDate today = today();
        return list.stream().map(l -> LoanDtos.Response.from(l, today)).toList();
    }

    private LocalDate today() {
        return LocalDate.now(clock);
    }
}
