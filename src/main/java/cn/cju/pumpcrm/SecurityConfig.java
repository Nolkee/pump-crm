package cn.cju.pumpcrm;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

import java.util.Map;

@Configuration
class SecurityConfig {
    static final Map<String, String> ACCOUNT_EMPLOYEE = Map.of(
            "manager", "M001", "sales", "S001", "systems", "T001", "export", "E001");

    @Bean
    SecurityFilterChain security(HttpSecurity http) throws Exception {
        return http.authorizeHttpRequests(auth -> auth
                        .requestMatchers("/login.html", "/login.js", "/style.css", "/api/csrf", "/error").permitAll()
                        .anyRequest().authenticated())
                .exceptionHandling(errors -> errors.defaultAuthenticationEntryPointFor(
                        (req, res, cause) -> res.setStatus(HttpServletResponse.SC_UNAUTHORIZED),
                        new AntPathRequestMatcher("/api/**")))
                .csrf(csrf -> csrf.csrfTokenRequestHandler(new CsrfTokenRequestAttributeHandler()))
                .formLogin(form -> form.loginPage("/login.html").loginProcessingUrl("/login")
                        .defaultSuccessUrl("/", true).failureUrl("/login.html?error").permitAll())
                .logout(logout -> logout.logoutSuccessUrl("/login.html").invalidateHttpSession(true))
                .build();
    }

    @Bean
    InMemoryUserDetailsManager users(@Value("${app.demo-password}") String demoPassword) {
        var manager = new InMemoryUserDetailsManager();
        String password = "{bcrypt}" + new BCryptPasswordEncoder().encode(demoPassword);
        ACCOUNT_EMPLOYEE.keySet().forEach(name -> manager.createUser(
                User.withUsername(name).password(password).roles(name.equals("manager") ? "MANAGER" : "STAFF").build()));
        return manager;
    }
}
