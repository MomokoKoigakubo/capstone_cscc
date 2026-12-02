package cscc.edu.feedback;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LoginAttemptServiceTests {

    private final LoginAttemptService service =
            new LoginAttemptService();

    private final String ip = "192.0.2.10";

    @Test
    void newIpIsNotBlocked() {
        assertFalse(service.isBlocked(ip));
    }

    @Test
    void fourFailedAttemptsDoNotBlockLogin() {
        for (int i = 0; i < 4; i++) {
            service.loginFailed(ip);
        }

        assertFalse(service.isBlocked(ip));
    }

    @Test
    void fiveFailedAttemptsBlockLogin() {
        for (int i = 0; i < 5; i++) {
            service.loginFailed(ip);
        }

        assertTrue(service.isBlocked(ip));
    }

    @Test
    void successfulLoginResetsCounter() {
        for (int i = 0; i < 4; i++) {
            service.loginFailed(ip);
        }

        service.loginSucceeded(ip);
        service.loginFailed(ip);

        assertFalse(service.isBlocked(ip));
    }

    @Test
    void blockingOneIpDoesNotBlockAnother() {
        for (int i = 0; i < 5; i++) {
            service.loginFailed(ip);
        }

        assertTrue(service.isBlocked(ip));
        assertFalse(service.isBlocked("192.0.2.20"));
    }
}