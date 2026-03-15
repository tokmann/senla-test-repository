package ru.senla.tasks.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.transaction.PlatformTransactionManager;
import ru.senla.tasks.repository.AccountRepository;
import ru.senla.tasks.repository.TransactionRepository;
import ru.senla.tasks.service.ConsumerService;
import ru.senla.tasks.service.ProducerService;

@Configuration
@ComponentScan("ru.senla.tasks")
@EnableScheduling
public class AppConfig {

  @Bean
  public AccountRepository accountRepository(JdbcTemplate jdbcTemplate) {
    return new AccountRepository(jdbcTemplate);
  }

  @Bean
  public TransactionRepository transactionRepository(JdbcTemplate jdbcTemplate) {
    return new TransactionRepository(jdbcTemplate);
  }

  @Profile("producer")
  @Bean
  public ProducerService producerService(
      AccountRepository accountRepository,
      KafkaTemplate<String, String> kafkaTemplate)
  {
    return new ProducerService(accountRepository, kafkaTemplate);
  }

  @Profile("consumer")
  @Bean
  public ConsumerService consumerService(
      AccountRepository accountRepository,
      TransactionRepository transactionRepository,
      PlatformTransactionManager transactionManager) {
    return new ConsumerService(accountRepository, transactionRepository, transactionManager);
  }
}
