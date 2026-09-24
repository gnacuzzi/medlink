package ar.edu.itba.paw.webapp.config;

import ar.edu.itba.paw.webapp.auth.PawUserDetailsService;
import ar.edu.itba.paw.webapp.auth.ApiBearerTokenFilter;
import ar.edu.itba.paw.webapp.auth.ApiTokenService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import javax.servlet.http.HttpServletResponse;

@EnableWebSecurity
@Configuration
@ComponentScan("ar.edu.itba.paw.webapp.auth")
public class WebAuthConfig extends WebSecurityConfigurerAdapter {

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
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                .and().authorizeRequests()
                .antMatchers("/api/token").permitAll()
                .antMatchers("/api/").permitAll()
                .antMatchers("/api").permitAll()
                .antMatchers(HttpMethod.POST, "/api/patients").permitAll()
                .regexMatchers(HttpMethod.PATCH, "/api/patients/[0-9a-fA-F\\-]{36}").access("@accessChecks.canEditOwnPatientByIdString(authentication, request.getRequestURI().substring(request.getRequestURI().lastIndexOf('/') + 1))")
                .antMatchers(HttpMethod.POST, "/api/medics").permitAll()
                .regexMatchers(HttpMethod.PATCH, "/api/medics/[0-9a-fA-F\\-]{36}").access("@accessChecks.canEditOwnMedicByIdString(authentication, request.getRequestURI().substring(request.getRequestURI().lastIndexOf('/') + 1))")
                .antMatchers(HttpMethod.POST, "/api/appointments").hasAnyRole("PATIENT", "MEDIC")
                .regexMatchers(HttpMethod.PATCH, "/api/appointments/[0-9a-fA-F\\-]{36}").access("@accessChecks.canCancelAppointmentByIdString(authentication, request.getRequestURI().substring(request.getRequestURI().lastIndexOf('/') + 1))")
                .antMatchers(HttpMethod.POST, "/api/prescriptions").hasRole("MEDIC")
                .antMatchers(HttpMethod.POST, "/api/schedules", "/api/schedules/batch").hasRole("MEDIC")
                .antMatchers(HttpMethod.POST, "/api/exams").hasRole("MEDIC")
                .regexMatchers(HttpMethod.PATCH, "/api/exams/[0-9a-fA-F\\-]{36}").access("@accessChecks.canSeeExamByIdString(authentication, request.getRequestURI().substring(request.getRequestURI().lastIndexOf('/') + 1))")
                .antMatchers(HttpMethod.POST, "/api/prescription-requests").hasRole("PATIENT")
                .regexMatchers(HttpMethod.PATCH, "/api/prescription-requests/[0-9a-fA-F\\-]{36}").access("hasRole('MEDIC') and @accessChecks.canAccessRequestPrescriptionByIdString(authentication, request.getRequestURI().substring(request.getRequestURI().lastIndexOf('/') + 1))")
                .antMatchers(HttpMethod.GET, "/api/patients", "/api/patients/").hasRole("MEDIC")
                .regexMatchers(HttpMethod.GET, "/api/patients/[0-9a-fA-F\\-]{36}/stats").access("@accessChecks.canAccessApiPatientStatsByPath(authentication, request.getRequestURI())")
                .regexMatchers(HttpMethod.GET, "/api/patients/[0-9a-fA-F\\-]{36}").access("@accessChecks.canAccessApiPatientResourceByPath(authentication, request.getRequestURI())")
                .antMatchers(HttpMethod.GET, "/api/medics", "/api/medics/").hasAnyRole("PATIENT", "MEDIC")
                .regexMatchers(HttpMethod.GET, "/api/medics/[0-9a-fA-F\\-]{36}/stats").access("@accessChecks.canAccessApiMedicStatsByPath(authentication, request.getRequestURI())")
                .regexMatchers(HttpMethod.GET, "/api/medics/[0-9a-fA-F\\-]{36}").access("@accessChecks.canAccessApiMedicResourceByPath(authentication, request.getRequestURI())")
                .antMatchers(HttpMethod.GET, "/api/appointments", "/api/appointments/",
                        "/api/exams", "/api/exams/",
                        "/api/prescriptions", "/api/prescriptions/",
                        "/api/prescription-requests", "/api/prescription-requests/",
                        "/api/files", "/api/files/").hasAnyRole("PATIENT", "MEDIC")
                .regexMatchers(HttpMethod.GET, "/api/appointments/[0-9a-fA-F\\-]{36}").access("@accessChecks.canSeeAppointmentByIdString(authentication, request.getRequestURI().substring(request.getRequestURI().lastIndexOf('/') + 1))")
                .regexMatchers(HttpMethod.GET, "/api/exams/[0-9a-fA-F\\-]{36}").access("@accessChecks.canSeeExamByIdString(authentication, request.getRequestURI().substring(request.getRequestURI().lastIndexOf('/') + 1))")
                .regexMatchers(HttpMethod.GET, "/api/files/[0-9a-fA-F\\-]{36}").access("@accessChecks.canAccessFileByIdString(authentication, request.getRequestURI().substring(request.getRequestURI().lastIndexOf('/') + 1))")
                .regexMatchers(HttpMethod.GET, "/api/files/[0-9a-fA-F\\-]{36}/content").access("@accessChecks.canAccessFileByIdString(authentication, request.getRequestURI().substring(request.getRequestURI().lastIndexOf('/', request.getRequestURI().lastIndexOf('/') - 1) + 1, request.getRequestURI().lastIndexOf('/')))")
                .antMatchers(HttpMethod.POST, "/api/files").hasAnyRole("PATIENT", "MEDIC")
                .regexMatchers(HttpMethod.GET, "/api/prescriptions/[0-9a-fA-F\\-]{36}").access("@accessChecks.canAccessPrescriptionByIdString(authentication, request.getRequestURI().substring(request.getRequestURI().lastIndexOf('/') + 1))")
                .regexMatchers(HttpMethod.GET, "/api/prescription-requests/[0-9a-fA-F\\-]{36}").access("@accessChecks.canAccessRequestPrescriptionByIdString(authentication, request.getRequestURI().substring(request.getRequestURI().lastIndexOf('/') + 1))")
                .regexMatchers(HttpMethod.GET, "/api/schedules/[0-9a-fA-F\\-]{36}").access("@accessChecks.canAccessScheduleByIdString(authentication, request.getRequestURI().substring(request.getRequestURI().lastIndexOf('/') + 1))")
                .antMatchers("/api/files/**").authenticated()
                .antMatchers("/api/**").authenticated()
                .anyRequest().permitAll()
                .and().exceptionHandling()
                .accessDeniedHandler((request, response, accessDeniedException) -> {
                    response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                    response.setContentType("application/problem+json");
                    response.getWriter().write("{\"type\":\"about:blank\",\"title\":\"Forbidden\",\"status\":403}");
                })
                .authenticationEntryPoint((request, response, authException) -> {
                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    response.setHeader("WWW-Authenticate", "Bearer");
                })
                .and().csrf().disable()
                .headers()
                .frameOptions().sameOrigin()
                .and()
                .headers()
                .contentSecurityPolicy("frame-ancestors 'self'");

    }

}
