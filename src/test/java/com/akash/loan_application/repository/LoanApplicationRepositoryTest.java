package com.akash.loan_application.repository;

import com.akash.loan_application.entity.LoanApplication;
import com.akash.loan_application.entity.LoanStatus;
import com.akash.loan_application.entity.LoanType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** JPA slice: only entities + repositories are loaded, against in-memory H2. */
@DataJpaTest
class LoanApplicationRepositoryTest {

    @Autowired
    private LoanApplicationRepository repository;

    @Test
    void savedLoanGetsIdPendingStatusAndDate() {
        LoanApplication saved = repository.saveAndFlush(new LoanApplication(1L, new BigDecimal("1000.50"), LoanType.PERSONAL));

        assertNotNull(saved.getId());
        assertEquals(LoanStatus.PENDING, saved.getStatus());
        assertNotNull(saved.getApplicationDate());
    }

    @Test
    void findByUserId_returnsOnlyThatUsersLoansNewestFirst() {
        repository.save(new LoanApplication(1L, new BigDecimal("1000"), LoanType.PERSONAL));
        repository.save(new LoanApplication(1L, new BigDecimal("2000"), LoanType.HOME));
        repository.save(new LoanApplication(2L, new BigDecimal("3000"), LoanType.EDUCATION));
        repository.flush();

        List<LoanApplication> loans = repository.findByUserIdOrderByApplicationDateDesc(1L);

        assertEquals(2, loans.size());
        assertTrue(loans.stream().allMatch(l -> l.getUserId().equals(1L)));
        assertFalse(loans.get(0).getApplicationDate().isBefore(loans.get(1).getApplicationDate()));
    }

    @Test
    void findByUserId_unknownUserGivesEmptyList() {
        assertTrue(repository.findByUserIdOrderByApplicationDateDesc(404L).isEmpty());
    }

    @Test
    void statusChangeIsPersisted() {
        LoanApplication loan = repository.saveAndFlush(new LoanApplication(1L, new BigDecimal("1000"), LoanType.HOME));

        loan.setStatus(LoanStatus.REJECTED);
        repository.saveAndFlush(loan);

        assertEquals(LoanStatus.REJECTED, repository.findById(loan.getId()).orElseThrow().getStatus());
    }
}
