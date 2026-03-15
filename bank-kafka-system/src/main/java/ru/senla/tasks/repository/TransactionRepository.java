package ru.senla.tasks.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import ru.senla.tasks.domain.Transaction;

@Repository
public class TransactionRepository {

  private final JdbcTemplate jdbcTemplate;

  public TransactionRepository(JdbcTemplate jdbcTemplate) {
    this.jdbcTemplate = jdbcTemplate;
  }

  public void save(Transaction transaction) {
    jdbcTemplate.update(
        "INSERT INTO transactions (id, from_account_id, to_account_id, amount, status) " +
            "VALUES (?, ?, ?, ?, ?::transfer_status)",
        transaction.getId(),
        transaction.getFromAccountId(),
        transaction.getToAccountId(),
        transaction.getAmount(),
        transaction.getStatus().getValue()
    );
  }
}
