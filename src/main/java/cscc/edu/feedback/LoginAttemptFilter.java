package cscc.edu.feedback;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

public class LoginAttemptFilter extends OncePerRequestFilter {

    private static final Logger log =
            LoggerFactory.getLogger(LoginAttemptFilter.class);

    private final LoginAttemptService loginAttemptService;

    public LoginAttemptFilter(LoginAttemptService loginAttemptService) {
        this.loginAttemptService = loginAttemptService;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        String ip = request.getRemoteAddr();

        boolean formLogin =
                "POST".equals(request.getMethod())
                        && "/login".equals(request.getServletPath());

        String authorization = request.getHeader("Authorization");

        boolean basicLogin = authorization != null
                && authorization.regionMatches(
                true, 0, "Basic ", 0, 6);

        if ((formLogin || basicLogin)
                && loginAttemptService.isBlocked(ip)) {

            log.warn(
                    "SECURITY EVENT: Login temporarily blocked; sourceIp={}",
                    ip
            );

            response.setStatus(429);
            response.setContentType("text/plain");
            response.getWriter().write(
                    "Too many failed login attempts. Try again later."
            );
            return;
        }

        filterChain.doFilter(request, response);
    }
}
