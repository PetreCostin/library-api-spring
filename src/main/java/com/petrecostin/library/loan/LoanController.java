package com.petrecostin.library.loan;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/loans")
public class LoanController {

    private final LoanService service;

    public LoanController(LoanService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<LoanDtos.Response> borrow(@Valid @RequestBody LoanDtos.Request req) {
        LoanDtos.Response loan = service.borrow(req.bookId(), req.memberId());
        return ResponseEntity.created(URI.create("/api/loans/" + loan.id())).body(loan);
    }

    @PostMapping("/{id}/return")
    public LoanDtos.Response returnLoan(@PathVariable Long id) {
        return service.returnLoan(id);
    }

    @GetMapping("/{id}")
    public LoanDtos.Response get(@PathVariable Long id) {
        return service.get(id);
    }

    @GetMapping("/overdue")
    public List<LoanDtos.Response> overdue() {
        return service.overdue();
    }
}
