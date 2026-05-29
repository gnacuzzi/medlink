package ar.edu.itba.paw.webapp.config;

import ar.edu.itba.paw.webapp.auth.PawUserDetailsService;
import ar.edu.itba.paw.webapp.auth.ApiBearerTokenFilter;
import ar.edu.itba.paw.webapp.auth.ApiTokenService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.builders.WebSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.http.HttpMethod;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import java.io.IOException;
import java.util.concurrent.TimeUnit;
import javax.servlet.http.HttpServletResponse;

@EnableWebSecurity
@Configuration
@ComponentScan("ar.edu.itba.paw.webapp.auth")
public class WebAuthConfig extends WebSecurityConfigurerAdapter {

    @Value("classpath:rememberme.key")
    private Resource rememberMeKey;

    @Autowired
    private PawUserDetailsService userDetailsService;
    @Autowired
    private ApiTokenService apiTokenService;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    @Override
    public AuthenticationManager authenticationManagerBean() throws Exception {
        return super.authenticationManagerBean();
    }

    @Override
    protected void configure(AuthenticationManagerBuilder auth) throws Exception {
        super.configure(auth);
        auth.userDetailsService(userDetailsService).passwordEncoder(passwordEncoder());
    }

    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http.userDetailsService(userDetailsService)
                .addFilterBefore(new ApiBearerTokenFilter(apiTokenService), UsernamePasswordAuthenticationFilter.class)
                .sessionManagement()
                .invalidSessionUrl("/login")
                .maximumSessions(1)
                .maxSessionsPreventsLogin(false)
                .and()
                .and().authorizeRequests()
                .antMatchers("/api/token").permitAll()
                .antMatchers("/api/").permitAll()
                .antMatchers("/api").permitAll()
                .antMatchers(HttpMethod.POST, "/api/patients").permitAll()
                .regexMatchers(HttpMethod.PATCH, "/api/patients/[0-9a-fA-F\\-]{36}").access("@accessChecks.canEditOwnPatientByIdString(authentication, request.getRequestURI().substring(request.getRequestURI().lastIndexOf('/') + 1))")
                .antMatchers(HttpMethod.POST, "/api/medics").permitAll()
                .regexMatchers(HttpMethod.PATCH, "/api/medics/[0-9a-fA-F\\-]{36}").access("@accessChecks.canEditOwnMedicByIdString(authentication, request.getRequestURI().substring(request.getRequestURI().lastIndexOf('/') + 1))")
                .antMatchers(HttpMethod.POST, "/api/appointments").hasAnyRole("PATIENT", "MEDIC")
                .regexMatchers(HttpMethod.DELETE, "/api/appointments/[0-9a-fA-F\\-]{36}").access("@accessChecks.canCancelAppointmentByIdString(authentication, request.getRequestURI().substring(request.getRequestURI().lastIndexOf('/') + 1))")
                .antMatchers(HttpMethod.POST, "/api/prescriptions").hasRole("MEDIC")
                .antMatchers(HttpMethod.POST, "/api/schedules").hasRole("MEDIC")
                .antMatchers(HttpMethod.POST, "/api/exams").hasRole("MEDIC")
                .regexMatchers(HttpMethod.PATCH, "/api/exams/[0-9a-fA-F\\-]{36}").access("@accessChecks.canSeeExamByIdString(authentication, request.getRequestURI().substring(request.getRequestURI().lastIndexOf('/') + 1))")
                .antMatchers(HttpMethod.POST, "/api/prescription-requests").hasRole("PATIENT")
                .regexMatchers(HttpMethod.PATCH, "/api/prescription-requests/[0-9a-fA-F\\-]{36}").access("hasRole('MEDIC') and @accessChecks.canAccessRequestPrescriptionByIdString(authentication, request.getRequestURI().substring(request.getRequestURI().lastIndexOf('/') + 1))")
                .antMatchers(HttpMethod.GET, "/api/patients", "/api/patients/").hasRole("MEDIC")
                .regexMatchers(HttpMethod.GET, "/api/patients/[0-9a-fA-F\\-]{36}/stats").access("@accessChecks.canAccessApiPatientResourceByPath(authentication, request.getRequestURI())")
                .regexMatchers(HttpMethod.GET, "/api/patients/[0-9a-fA-F\\-]{36}").access("@accessChecks.canAccessApiPatientResourceByPath(authentication, request.getRequestURI())")
                .antMatchers(HttpMethod.GET, "/api/medics", "/api/medics/").hasAnyRole("PATIENT", "MEDIC")
                .regexMatchers(HttpMethod.GET, "/api/medics/[0-9a-fA-F\\-]{36}/stats").access("@accessChecks.canAccessApiMedicStatsByPath(authentication, request.getRequestURI())")
                .regexMatchers(HttpMethod.GET, "/api/medics/[0-9a-fA-F\\-]{36}").access("@accessChecks.canAccessApiMedicResourceByPath(authentication, request.getRequestURI())")
                .regexMatchers(HttpMethod.GET, "/api/appointments/[0-9a-fA-F\\-]{36}").access("@accessChecks.canSeeAppointmentByIdString(authentication, request.getRequestURI().substring(request.getRequestURI().lastIndexOf('/') + 1))")
                .regexMatchers(HttpMethod.GET, "/api/exams/[0-9a-fA-F\\-]{36}").access("@accessChecks.canSeeExamByIdString(authentication, request.getRequestURI().substring(request.getRequestURI().lastIndexOf('/') + 1))")
                .regexMatchers(HttpMethod.GET, "/api/files/[0-9a-fA-F\\-]{36}").access("@accessChecks.canAccessFileByIdString(authentication, request.getRequestURI().substring(request.getRequestURI().lastIndexOf('/') + 1))")
                .regexMatchers(HttpMethod.GET, "/api/files/[0-9a-fA-F\\-]{36}/content").access("@accessChecks.canAccessFileByIdString(authentication, request.getRequestURI().substring(request.getRequestURI().lastIndexOf('/', request.getRequestURI().lastIndexOf('/') - 1) + 1, request.getRequestURI().lastIndexOf('/')))")
                .antMatchers(HttpMethod.POST, "/api/files").authenticated()
                .regexMatchers(HttpMethod.GET, "/api/prescriptions/[0-9a-fA-F\\-]{36}").access("@accessChecks.canAccessPrescriptionByIdString(authentication, request.getRequestURI().substring(request.getRequestURI().lastIndexOf('/') + 1))")
                .regexMatchers(HttpMethod.GET, "/api/prescription-requests/[0-9a-fA-F\\-]{36}").access("@accessChecks.canAccessRequestPrescriptionByIdString(authentication, request.getRequestURI().substring(request.getRequestURI().lastIndexOf('/') + 1))")
                .regexMatchers(HttpMethod.GET, "/api/schedules/[0-9a-fA-F\\-]{36}").access("@accessChecks.canAccessScheduleByIdString(authentication, request.getRequestURI().substring(request.getRequestURI().lastIndexOf('/') + 1))")
                .antMatchers("/api/files/**").authenticated()
                .antMatchers("/api/me").authenticated()
                .antMatchers("/api/**").authenticated()
                .antMatchers("/register", "/register/medic", "/register/patient").anonymous()
                .antMatchers("/request-new-password", "/reset-password/**").permitAll()
                .antMatchers("/login").permitAll()
                .antMatchers("/patients", "/patients/").hasRole("MEDIC")
                .regexMatchers("/patients/[0-9a-fA-F\\-]{36}").access("@accessChecks.canAccessPatientDetailsByIdString(authentication, request.getRequestURI().substring(request.getRequestURI().lastIndexOf('/') + 1))")
                .antMatchers("/schedules/**").hasRole("MEDIC")
                .antMatchers("/medics/**").hasRole("PATIENT")
                .antMatchers("/profile/edit-office-info", "/profile/edit-appointment-duration", "/profile/edit-medic-profile", "/profile/edit-medic-personal").hasRole("MEDIC")
                .antMatchers("/profile/edit-patient-profile").hasRole("PATIENT")
                .regexMatchers("/exams/add-comment/[0-9a-fA-F\\-]{36}").access("@accessChecks.canMedicCommentExamByIdString(authentication, request.getRequestURI().substring(request.getRequestURI().lastIndexOf('/') + 1))")
                .regexMatchers("/exams/upload-result/[0-9a-fA-F\\-]{36}").access("@accessChecks.canUploadResultByIdString(authentication, request.getRequestURI().substring(request.getRequestURI().lastIndexOf('/') + 1))")
                .regexMatchers("/exams/create/[0-9a-fA-F\\-]{36}").access("@accessChecks.canAccessPatientDetailsByIdString(authentication, request.getRequestURI().substring(request.getRequestURI().lastIndexOf('/') + 1))")
                .regexMatchers("/exams/[0-9a-fA-F\\-]{36}").access("@accessChecks.canSeeExamByIdString(authentication, request.getRequestURI().substring(request.getRequestURI().lastIndexOf('/') + 1))")
                .regexMatchers("/appointments/[0-9a-fA-F\\-]{36}").access("@accessChecks.canSeeAppointmentByIdString(authentication, request.getRequestURI().substring(request.getRequestURI().lastIndexOf('/') + 1))")
                .regexMatchers("/appointments/[0-9a-fA-F\\-]{36}/cancel").access("@accessChecks.canCancelAppointmentByIdString(authentication, request.getRequestURI().substring(request.getRequestURI().lastIndexOf('/', request.getRequestURI().lastIndexOf('/') - 1) + 1, request.getRequestURI().lastIndexOf('/')))")
                .regexMatchers("/files/[0-9a-fA-F\\-]{36}").access("@accessChecks.canAccessFileByIdString(authentication, request.getRequestURI().substring(request.getRequestURI().lastIndexOf('/') + 1))")
                .regexMatchers("/prescriptions/create/[0-9a-fA-F\\-]{36}").access("@accessChecks.canAccessPatientDetailsByIdString(authentication, request.getRequestURI().substring(request.getRequestURI().lastIndexOf('/') + 1))")
                .regexMatchers("/prescriptions/refill/[0-9a-fA-F\\-]{36}").access("@accessChecks.canAccessPrescriptionByIdString(authentication, request.getRequestURI().substring(request.getRequestURI().lastIndexOf('/') + 1))")
                .regexMatchers("/prescriptions/[0-9a-fA-F\\-]{36}").access("@accessChecks.canAccessPrescriptionByIdString(authentication, request.getRequestURI().substring(request.getRequestURI().lastIndexOf('/') + 1))")
                .regexMatchers("/prescriptions-request/[0-9a-fA-F\\-]{36}").access("@accessChecks.canAccessRequestPrescriptionByIdString(authentication, request.getRequestURI().substring(request.getRequestURI().lastIndexOf('/') + 1))")
                .regexMatchers("/prescriptions-request/approve-request/[0-9a-fA-F\\-]{36}").access("@accessChecks.canAccessRequestPrescriptionByIdString(authentication, request.getRequestURI().substring(request.getRequestURI().lastIndexOf('/') + 1))")
                .regexMatchers("/prescriptions-request/reject-request/[0-9a-fA-F\\-]{36}").access("@accessChecks.canAccessRequestPrescriptionByIdString(authentication, request.getRequestURI().substring(request.getRequestURI().lastIndexOf('/') + 1))")
                .regexMatchers("/prescriptions-request/create/[0-9a-fA-F\\-]{36}").access("@accessChecks.canAccessPrescriptionByIdString(authentication, request.getRequestURI().substring(request.getRequestURI().lastIndexOf('/') + 1))")
                .regexMatchers(HttpMethod.DELETE, "/schedules/[0-9a-fA-F\\-]{36}").access("@accessChecks.canAccessScheduleByIdString(authentication, request.getRequestURI().substring(request.getRequestURI().lastIndexOf('/') + 1))")
                .antMatchers("/prescriptions/create/**").hasRole("MEDIC")
                .anyRequest().authenticated()
                .and().formLogin()
                .defaultSuccessUrl("/", false)
                .usernameParameter("j_username")
                .passwordParameter("j_password")
                .loginPage("/login")
                .failureUrl("/login?error=true")
                .and().rememberMe()
                .rememberMeParameter("j_rememberme")
                .key(readRememberMeKey())
                .userDetailsService(userDetailsService)
                .tokenValiditySeconds((int) TimeUnit.DAYS.toSeconds(30))
                .and().logout()
                .logoutUrl("/logout")
                .logoutSuccessUrl("/")
                .and().exceptionHandling()
                .accessDeniedHandler((request, response, accessDeniedException) -> {
                    if (request.getRequestURI().startsWith(request.getContextPath() + "/api/")) {
                        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                        response.setContentType("application/json");
                        response.getWriter().write("{\"status\":403,\"title\":\"Forbidden\",\"detail\":null}");
                        return;
                    }
                    response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                    request.getRequestDispatcher("/WEB-INF/jsp/error/403.jsp").forward(request, response);
                })
                .authenticationEntryPoint((request, response, authException) -> {
                    if (request.getRequestURI().startsWith(request.getContextPath() + "/api/")) {
                        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                        response.setHeader("WWW-Authenticate", "Bearer");
                        return;
                    }
                    String contextPath = request.getContextPath();
                    response.sendRedirect(contextPath + "/login");
                })
                .and().csrf().disable()
                .headers()
                .frameOptions().sameOrigin()
                .and()
                .headers()
                .contentSecurityPolicy("frame-ancestors 'self'");

    }

    private String readRememberMeKey() {
        try {
            return new String(rememberMeKey.getInputStream().readAllBytes());
        } catch (IOException e) {
            throw new RuntimeException("Could not read remember me key", e);
        }
    }

    @Override
    public void configure(WebSecurity web) throws Exception {
        web.ignoring()
                .antMatchers("/css/**", "/js/**", "/img/**", "/webjars/**", "/favicon.ico", "/403");
    }
}
