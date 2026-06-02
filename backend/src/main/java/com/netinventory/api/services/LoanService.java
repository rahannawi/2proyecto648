package com.netinventory.api.services;

import com.netinventory.api.models.Loan;
import com.netinventory.api.repositories.LoanRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class LoanService {

    @Autowired
    private LoanRepository loanRepository;

    public List<Loan> getAllLoans() {
        return loanRepository.findAll();
    }

    public Loan saveLoan(Loan loan) {
        return loanRepository.save(loan);
    }

    public Optional<Loan> updateLoan(Integer id, Loan loanDetails) {
        return loanRepository.findById(id).map(existingLoan -> {
            existingLoan.setEndDate(loanDetails.getEndDate());
            existingLoan.setStatus(loanDetails.getStatus());
            existingLoan.setEquipment(loanDetails.getEquipment());
            existingLoan.setBorrower(loanDetails.getBorrower());
            existingLoan.setApprover(loanDetails.getApprover());
            return loanRepository.save(existingLoan);
        });
    }
}
