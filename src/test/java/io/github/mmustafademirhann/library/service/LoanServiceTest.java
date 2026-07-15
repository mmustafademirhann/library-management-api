package io.github.mmustafademirhann.library.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions
    .assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import io.github.mmustafademirhann.library.dto.BorrowRequest;
import io.github.mmustafademirhann.library.dto.LoanResponse;
import io.github.mmustafademirhann.library.exception
    .BusinessRuleException;
import io.github.mmustafademirhann.library.model.Book;
import io.github.mmustafademirhann.library.model.Loan;
import io.github.mmustafademirhann.library.model.Member;
import io.github.mmustafademirhann.library.repository
    .LoanRepository;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class LoanServiceTest {

    @Mock
    private LoanRepository loanRepository;

    @Mock
    private BookService bookService;

    @Mock
    private MemberService memberService;

    @InjectMocks
    private LoanService loanService;

    private Book book;
    private Member member;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(
            loanService, "maxActiveLoans", 3);
        ReflectionTestUtils.setField(
            loanService, "loanPeriodDays", 14);
        book = Book.builder()
            .id(1L).title("Clean Code").author("Robert C. Martin")
            .isbn("9780132350884")
            .totalCopies(2).availableCopies(2)
            .build();
        member = Member.builder()
            .id(1L).name("Jane Doe").email("jane@example.com")
            .memberSince(LocalDate.now())
            .build();
    }

    @Test
    void borrowRejectsWhenNoCopiesAvailable() {
        book.setAvailableCopies(0);
        when(bookService.findById(1L)).thenReturn(book);
        when(memberService.findById(1L)).thenReturn(member);

        assertThatThrownBy(
            () -> loanService.borrow(new BorrowRequest(1L, 1L)))
            .isInstanceOf(BusinessRuleException.class)
            .hasMessageContaining("No available copies");
    }

    @Test
    void borrowRejectsWhenMemberReachedLoanLimit() {
        when(bookService.findById(1L)).thenReturn(book);
        when(memberService.findById(1L)).thenReturn(member);
        when(loanRepository
            .countByMemberIdAndReturnDateIsNull(1L))
            .thenReturn(3L);

        assertThatThrownBy(
            () -> loanService.borrow(new BorrowRequest(1L, 1L)))
            .isInstanceOf(BusinessRuleException.class)
            .hasMessageContaining("loan limit");
    }

    @Test
    void borrowDecrementsAvailableCopies() {
        when(bookService.findById(1L)).thenReturn(book);
        when(memberService.findById(1L)).thenReturn(member);
        when(loanRepository
            .countByMemberIdAndReturnDateIsNull(1L))
            .thenReturn(0L);
        when(loanRepository.save(any(Loan.class)))
            .thenAnswer(inv -> inv.getArgument(0));

        LoanResponse response =
            loanService.borrow(new BorrowRequest(1L, 1L));

        assertThat(book.getAvailableCopies()).isEqualTo(1);
        assertThat(response.dueDate())
            .isEqualTo(LocalDate.now().plusDays(14));
        assertThat(response.returnDate()).isNull();
    }

    @Test
    void returnLoanRestoresCopyAndSetsReturnDate() {
        book.setAvailableCopies(1);
        Loan loan = Loan.builder()
            .id(5L).book(book).member(member)
            .loanDate(LocalDate.now().minusDays(3))
            .dueDate(LocalDate.now().plusDays(11))
            .build();
        when(loanRepository.findById(5L))
            .thenReturn(Optional.of(loan));

        LoanResponse response = loanService.returnLoan(5L);

        assertThat(book.getAvailableCopies()).isEqualTo(2);
        assertThat(response.returnDate())
            .isEqualTo(LocalDate.now());
    }

    @Test
    void returnLoanRejectsAlreadyReturnedLoan() {
        Loan loan = Loan.builder()
            .id(5L).book(book).member(member)
            .loanDate(LocalDate.now().minusDays(20))
            .dueDate(LocalDate.now().minusDays(6))
            .returnDate(LocalDate.now().minusDays(5))
            .build();
        when(loanRepository.findById(5L))
            .thenReturn(Optional.of(loan));

        assertThatThrownBy(() -> loanService.returnLoan(5L))
            .isInstanceOf(BusinessRuleException.class)
            .hasMessageContaining("already returned");
    }
}
