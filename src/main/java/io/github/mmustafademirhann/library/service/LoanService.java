package io.github.mmustafademirhann.library.service;

import io.github.mmustafademirhann.library.dto.BorrowRequest;
import io.github.mmustafademirhann.library.dto.LoanResponse;
import io.github.mmustafademirhann.library.exception
    .BusinessRuleException;
import io.github.mmustafademirhann.library.exception
    .NotFoundException;
import io.github.mmustafademirhann.library.model.Book;
import io.github.mmustafademirhann.library.model.Loan;
import io.github.mmustafademirhann.library.model.Member;
import io.github.mmustafademirhann.library.repository
    .LoanRepository;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class LoanService {

    private final LoanRepository loanRepository;
    private final BookService bookService;
    private final MemberService memberService;

    @Value("${library.max-active-loans}")
    private int maxActiveLoans;

    @Value("${library.loan-period-days}")
    private int loanPeriodDays;

    @Transactional
    public LoanResponse borrow(BorrowRequest request) {
        Book book = bookService.findById(request.bookId());
        Member member = memberService.findById(request.memberId());

        if (book.getAvailableCopies() <= 0) {
            throw new BusinessRuleException(
                "No available copies for book: " + book.getTitle());
        }
        long activeLoans = loanRepository
            .countByMemberIdAndReturnDateIsNull(member.getId());
        if (activeLoans >= maxActiveLoans) {
            throw new BusinessRuleException(
                "Member has reached the active loan limit of "
                + maxActiveLoans);
        }

        book.setAvailableCopies(book.getAvailableCopies() - 1);
        LocalDate today = LocalDate.now();
        Loan loan = Loan.builder()
            .book(book)
            .member(member)
            .loanDate(today)
            .dueDate(today.plusDays(loanPeriodDays))
            .build();
        return LoanResponse.from(loanRepository.save(loan));
    }

    @Transactional
    public LoanResponse returnLoan(Long loanId) {
        Loan loan = findById(loanId);
        if (!loan.isActive()) {
            throw new BusinessRuleException(
                "Loan already returned: " + loanId);
        }
        loan.setReturnDate(LocalDate.now());
        Book book = loan.getBook();
        book.setAvailableCopies(book.getAvailableCopies() + 1);
        return LoanResponse.from(loan);
    }

    @Transactional(readOnly = true)
    public List<LoanResponse> listByMember(Long memberId) {
        memberService.findById(memberId);
        return loanRepository.findByMemberId(memberId).stream()
            .map(LoanResponse::from)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<LoanResponse> listOverdue() {
        return loanRepository
            .findByReturnDateIsNullAndDueDateBefore(LocalDate.now())
            .stream()
            .map(LoanResponse::from)
            .toList();
    }

    private Loan findById(Long id) {
        return loanRepository.findById(id)
            .orElseThrow(() -> new NotFoundException(
                "Loan not found: " + id));
    }
}
