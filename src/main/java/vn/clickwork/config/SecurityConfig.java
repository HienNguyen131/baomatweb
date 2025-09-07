package vn.clickwork.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import org.springframework.web.cors.CorsConfigurationSource;
import vn.clickwork.filter.JwtFilter;
import vn.clickwork.service.impl.CustomAccountDetailsService;
import vn.clickwork.util.JwtUtils;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.configuration.WebSecurityCustomizer;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

	private final CustomAccountDetailsService accDetailServ;
	private final JwtUtils jwtUtils;
	private final CorsConfigurationSource corsConfigurationSource;

	public SecurityConfig(CustomAccountDetailsService accDetailServ, JwtUtils jwtUtils,
			CorsConfigurationSource corsConfigurationSource) {
		this.accDetailServ = accDetailServ;
		this.jwtUtils = jwtUtils;
		this.corsConfigurationSource = corsConfigurationSource;
	}

	@Bean
	public JwtFilter jwtFilter() {
		return new JwtFilter(jwtUtils, accDetailServ);
	}

	@Bean
	public DaoAuthenticationProvider authenticationProvider() {
		DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
		authProvider.setUserDetailsService(accDetailServ);
		authProvider.setPasswordEncoder(passwordEncoder());
		return authProvider;
	}

	@Bean
	public AuthenticationManager authManager(AuthenticationConfiguration configuration) throws Exception {
		return configuration.getAuthenticationManager();
	}

	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}
	@Bean
	public WebSecurityCustomizer webSecurityCustomizer() {
		return (web) -> web.ignoring()
				.requestMatchers(HttpMethod.OPTIONS, "/**")
				.requestMatchers("/_mail_test", "/api/auth/**");  // OTP, login, register...
	}
	@Bean
	public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
		http
				.csrf(csrf -> csrf.disable())
				.cors(c -> c.configurationSource(corsConfigurationSource))
				.sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
				.authorizeHttpRequests(auth -> auth
						.requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
						.requestMatchers("/api/auth/**", "/_mail_test").permitAll()
						.requestMatchers("/", "/uploads/**", "/api/jobs/**", "/api/employer-detail/**", "/api/search/**").permitAll()
						.requestMatchers("/api/saved-jobs/**").hasRole("APPLICANT")
						.requestMatchers("/api/applications/**", "/api/applicant/**").hasRole("APPLICANT")
						.requestMatchers("/employer/**").hasRole("EMPLOYER")
						.requestMatchers("/api/admin/**").hasRole("ADMIN")
						.anyRequest().authenticated()
				)
				.authenticationProvider(authenticationProvider())
				.addFilterBefore(jwtFilter(), UsernamePasswordAuthenticationFilter.class);

		return http.build();
	}

}