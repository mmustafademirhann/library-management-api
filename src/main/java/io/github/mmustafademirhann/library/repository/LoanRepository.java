package io.github.mmustafademirhann.library.repository;

import io.github.mmustafademirhann.library.model.Loan;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LoanRepository extends JpaRepository<Loan, Long> {

    long countByMemberIdAndReturnDateIsNull(Long memberId);

    List<Loan> findByMemberId(Long memberId);

    List<Loan> findByReturnDateIsNullAndDueDateBefore(
        LocalDate date);
}
