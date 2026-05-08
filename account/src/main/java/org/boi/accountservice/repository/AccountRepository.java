package org.boi.accountservice.repository;
import org.boi.accountservice.model.Account;
import org.boi.accountservice.model.AccountStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AccountRepository extends JpaRepository<Account, UUID> {

    // 1. Find account by the public account number
    Optional<Account> findByAccountNumber(String accountNumber);

    // 2. Find all accounts belonging to a specific customer
    List<Account> findByCustomerId(UUID customerId);

    // 3. Find active accounts for a customer
    List<Account> findByCustomerIdAndStatus(UUID customerId, AccountStatus status);

    // 4. Critical for Banking: Pessimistic Locking
    // This prevents other transactions from reading/writing this row
    // until the current transaction is finished. Use this during transfers.
    //This is safer than optimistic locking for high-concurrency financial updates.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT a FROM Account a WHERE a.accountNumber = :accountNumber")
    Optional<Account> findByAccountNumberWithLock(@Param("accountNumber") String accountNumber);

    // 5. Check if an account number already exists (useful for generation logic)
    boolean existsByAccountNumber(String accountNumber);
}
