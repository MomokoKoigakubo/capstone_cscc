package cscc.edu.feedback;

import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.Map;

@Service
public class LoginAttemptService {

    private static final int MAX_ATTEMPTS = 5;
    private static final long BLOCK_TIME = 15 * 60 * 1000L;

    private final Map<String, Integer> attempts = new HashMap<>();
    private final Map<String, Long> blockedUntil = new HashMap<>();

    public synchronized void loginFailed(String key) {
        if (isBlocked(key)) {
            return;
        }

        int count = attempts.getOrDefault(key, 0) + 1;
        attempts.put(key, count);

        if (count >= MAX_ATTEMPTS) {
            blockedUntil.put(
                    key,
                    System.currentTimeMillis() + BLOCK_TIME
            );
        }
    }

    public synchronized void loginSucceeded(String key) {
        attempts.remove(key);
        blockedUntil.remove(key);
    }

    public synchronized boolean isBlocked(String key) {
        Long expiration = blockedUntil.get(key);

        if (expiration == null) {
            return false;
        }

        if (System.currentTimeMillis() >= expiration) {
            blockedUntil.remove(key);
            attempts.remove(key);
            return false;
        }

        return true;
    }
}
