package com.netinventory.api.controllers;

import com.netinventory.api.models.Loan;
import com.netinventory.api.services.LoanService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/Loans")
@CrossOrigin(origins = "*")
public class LoanController {

    @Autowired
    private LoanService loanService;

    @GetMapping
    public List<Loan> getLoans() {
        return loanService.getAllLoans();
    }

    @PostMapping
    public ResponseEntity<Loan> postLoan(@RequestBody Loan loan) {
        Loan created = loanService.saveLoan(loan);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> putLoan(@PathVariable Integer id, @RequestBody Loan loan) {
        if (!id.equals(loan.getId())) {
            return ResponseEntity.badRequest().body("El ID de la ruta no coincide con el cuerpo de la petición");
        }

        Optional<Loan> updated = loanService.updateLoan(id, loan);
        if (updated.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.noContent().build();
    }
}
