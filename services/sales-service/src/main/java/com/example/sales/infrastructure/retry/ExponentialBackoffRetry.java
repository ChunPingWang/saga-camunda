package com.example.sales.infrastructure.retry;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.function.Supplier;

/**
 * 指數退避重試機制.
 * 依據專案憲章定義的重試策略：5 次重試，間隔 1s, 2s, 4s, 8s, 16s。
 */
@Component
public class ExponentialBackoffRetry {

    private static final Logger log =
        LoggerFactory.getLogger(ExponentialBackoffRetry.class);

    private static final int MAX_RETRIES = 5;
    private static final long INITIAL_DELAY_MS = 1000;
    private static final double MULTIPLIER = 2.0;

    public <T> T execute(Supplier<T> operation, String operationName) {
        int attempt = 0;
        long delay = INITIAL_DELAY_MS;

        while (true) {
            try {
                attempt++;
                log.debug("Executing {}, attempt {}/{}",
                    operationName, attempt, MAX_RETRIES);
                return operation.get();
            } catch (Exception e) {
                if (attempt >= MAX_RETRIES) {
                    log.error("Operation {} failed after {} attempts",
                        operationName, MAX_RETRIES, e);
                    throw new RetryExhaustedException(
                        String.format("重試耗盡: %s (嘗試 %d 次)",
                            operationName, MAX_RETRIES), e);
                }

                log.warn("Operation {} failed, retrying in {}ms (attempt {}/{})",
                    operationName, delay, attempt, MAX_RETRIES, e);

                sleep(delay);
                delay = (long) (delay * MULTIPLIER);
            }
        }
    }

    public void executeVoid(Runnable operation, String operationName) {
        execute(() -> {
            operation.run();
            return null;
        }, operationName);
    }

    private void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Retry sleep interrupted", e);
        }
    }

    public static class RetryExhaustedException extends RuntimeException {
        public RetryExhaustedException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}
