package io.github.mmustafademirhann.library.dto;

import io.github.mmustafademirhann.library.model.Loan;
import java.time.LocalDate;

public record LoanResponse(
    Long id,
    Long bookId,
    String bookTitle,
    Long memberId,
    String memberName,
    LocalDate loanDate,
    LocalDate dueDate,
    LocalDate returnDate,
    boolean overdue
) {

    public static LoanResponse from(Loan loan) {
        return new LoanResponse(
            loan.getId(),
            loan.getBook().getId(),
            loan.getBook().getTitle(),
            loan.getMember().getId(),
            loan.getMember().getName(),
            loan.getLoanDate(),
            loan.getDueDate(),
            loan.getReturnDate(),
            loan.isOverdue());
    }
}
