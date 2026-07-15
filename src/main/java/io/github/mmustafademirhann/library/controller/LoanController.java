package io.github.mmustafademirhann.library.controller;

import io.github.mmustafademirhann.library.dto.BorrowRequest;
import io.github.mmustafademirhann.library.dto.LoanResponse;
import io.github.mmustafademirhann.library.service.LoanService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/loans")
@RequiredArgsConstructor
public class LoanController {

    private final LoanService loanService;

    @PostMapping
    public ResponseEntity<LoanResponse> borrow(
            @Valid @RequestBody BorrowRequest request) {
        LoanResponse response = loanService.borrow(request);
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(response);
    }

    @PostMapping("/{id}/return")
    public LoanResponse returnLoan(@PathVariable Long id) {
        return loanService.returnLoan(id);
    }

    @GetMapping("/overdue")
    public List<LoanResponse> overdue() {
        return loanService.listOverdue();
    }
}
