package cscc.edu.feedback;

import cscc.edu.feedback.config.SecurityConfig;
import cscc.edu.feedback.controller.CustomerController;
import cscc.edu.feedback.repository.FeedbackRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.security.authentication.AuthenticationEventPublisher;
import org.springframework.security.authentication.DefaultAuthenticationEventPublisher;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CustomerController.class)

@Import({
        SecurityConfig.class,
        LoginAttemptService.class,
        LoginAttemptListener.class,
        LoginAttemptIntegrationTests.EventConfig.class
})
class LoginAttemptIntegrationTests {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    LoginAttemptService loginAttemptService;

    @MockitoBean
    FeedbackRepository repository;

    @MockitoBean
    SecurityEventLogger securityEventLogger;

    @BeforeEach
    void resetAttempts() {
        loginAttemptService.loginSucceeded("127.0.0.1");
    }

    @Test
    void repeatedBrowserLoginFailuresAreBlocked()
            throws Exception {

        for (int i = 0; i < 5; i++) {
            mockMvc.perform(post("/login")
                            .servletPath("/login")
                            .param("username", "invalid_user")
                            .param("password", "wrong_password")
                            .with(csrf()))
                    .andExpect(status().isFound());
        }

        mockMvc.perform(post("/login")
                        .servletPath("/login")
                        .param("username", "invalid_user")
                        .param("password", "wrong_password")
                        .with(csrf()))
                .andExpect(status().is(429));
    }

    @Test
    void repeatedBasicAuthenticationFailuresAreBlocked()
            throws Exception {

        for (int i = 0; i < 5; i++) {
            mockMvc.perform(get("/api/customers")
                            .with(httpBasic(
                                    "invalid_user",
                                    "wrong_password")))
                    .andExpect(status().isUnauthorized());
        }

        mockMvc.perform(get("/api/customers")
                        .with(httpBasic(
                                "invalid_user",
                                "wrong_password")))
                .andExpect(status().is(429));
    }

    @TestConfiguration
    static class EventConfig {

        @Bean
        AuthenticationEventPublisher authenticationEventPublisher(
                ApplicationEventPublisher publisher) {

            return new DefaultAuthenticationEventPublisher(publisher);
        }

        @Bean
        UserDetailsService userDetailsService() {

            return new InMemoryUserDetailsManager(
                    User.withUsername("test_admin")
                            .password("{noop}test_password")
                            .roles("ADMIN")
                            .build()
            );
        }
    }
}
