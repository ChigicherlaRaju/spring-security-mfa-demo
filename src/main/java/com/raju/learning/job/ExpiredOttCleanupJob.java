package com.raju.learning.job;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.jdbc.core.JdbcOperations;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class ExpiredOttCleanupJob {

  private final JdbcOperations jdbcOperations;

  @Scheduled(fixedRate = 300_000) // Runs every 5 minutes
  public void deleteExpiredTokens() {
    int deleted = jdbcOperations.update(
        "DELETE FROM one_time_tokens WHERE expires_at < ?",
        java.sql.Timestamp.from(java.time.Instant.now())
    );
    if (deleted > 0) {
      log.info("Cleaned up {} expired one-time token(s) from H2.", deleted);
    }
  }

}
