package com.ExpenseTracker.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import com.ExpenseTracker.exceptions.CustomAccessDeniedHandler;
import com.ExpenseTracker.exceptions.CustomAuthenticationEntryPoint;
import com.ExpenseTracker.security.jwt.JwtAuthenticationFilter;

@Configuration
public class SecurityConfig {

	private JwtAuthenticationFilter jwtAuthenticationFilter;
	private CustomAccessDeniedHandler customAccessDeniedHandler;
	private CustomAuthenticationEntryPoint customAuthenticationEntryPoint;
	
	public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter,CustomAccessDeniedHandler customAccessDeniedHandler, CustomAuthenticationEntryPoint customAuthenticationEntryPoint) {
		this.jwtAuthenticationFilter = jwtAuthenticationFilter;
		this.customAccessDeniedHandler = customAccessDeniedHandler;
		this.customAuthenticationEntryPoint = customAuthenticationEntryPoint;
	}

	@Bean
	public PasswordEncoder passwordEncoder() {
		
		return new BCryptPasswordEncoder();
		
	}
	//for front-end connection
	@Bean
	public CorsConfigurationSource corsConfigurationSource() {
	    CorsConfiguration configuration = new CorsConfiguration();

	    configuration.addAllowedOrigin("http://localhost:5173");
	    configuration.addAllowedMethod("*");
	    configuration.addAllowedHeader("*");
	    configuration.setAllowCredentials(true);

	    UrlBasedCorsConfigurationSource source =
	            new UrlBasedCorsConfigurationSource();

	    source.registerCorsConfiguration("/**", configuration);

	    return source;
	} 
	
	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception{
		
		return http
		        .cors(cors -> {}) //added to connect the front end
		        .csrf(csrf -> csrf.disable())
		        .sessionManagement(session -> session
		        	.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
		        .authorizeHttpRequests(auth -> auth 
		    		
		    		.requestMatchers(
		    				HttpMethod.POST, "/users/add-user")
		    		.permitAll()
		    		.requestMatchers(
		    				HttpMethod.POST,"/auth/login")
		    		.permitAll()
		    		.requestMatchers(HttpMethod.POST, "/auth/forgot-password")
		    		.permitAll()
		    		.requestMatchers(HttpMethod.POST, "/auth/reset-password")
		    		.permitAll()
		    		.requestMatchers(
		    		        "/swagger-ui/**",
		    		        "/v3/api-docs/**"
		    		)
		    		.permitAll()
		    		.requestMatchers(HttpMethod.GET,"/users/**")
		    		.hasRole("ADMIN")
		    		.requestMatchers(HttpMethod.PATCH,"/users/change-password")
		    		.hasAnyRole("USER","ADMIN")
		    		.requestMatchers(HttpMethod.DELETE,"/users/delete-user/*")
		    		.hasAnyRole("USER","ADMIN")
		    		.requestMatchers(HttpMethod.POST,"/expense/add-expense")
		    		.hasAnyRole("USER","ADMIN")
		    		.requestMatchers(HttpMethod.GET,"/expense/my-expenses")
		    		.hasAnyRole("USER","ADMIN")
		    		.requestMatchers(HttpMethod.PUT,"/expense/*")
		    		.hasAnyRole("USER","ADMIN")
		    		.requestMatchers(HttpMethod.DELETE,"/expense/*")
		    		.hasAnyRole("USER","ADMIN")
		    		.requestMatchers(HttpMethod.GET, "/expense/all-expenses")
		    		.hasAnyRole("USER","ADMIN")
		    		.requestMatchers(HttpMethod.GET, "/expense/sorted")
		    		.hasAnyRole("USER","ADMIN")
		    		.requestMatchers(HttpMethod.GET, "/expense/sortedDesc")
		    		.hasAnyRole("USER","ADMIN")
		    		.requestMatchers(HttpMethod.GET, "/expense/paginated&sorted")
		    		.hasAnyRole("USER","ADMIN")
		    		.requestMatchers(HttpMethod.GET, "/expense/paginated&sortedDesc")
		    		.hasAnyRole("USER","ADMIN")
		    		.requestMatchers(HttpMethod.GET, "/expense/filter")
		    		.hasAnyRole("USER","ADMIN")
		    		.requestMatchers(HttpMethod.GET, "/expense/search")
		    		.hasAnyRole("USER","ADMIN")
		    		.requestMatchers(HttpMethod.GET, "/expense/amount")
		    		.hasAnyRole("USER","ADMIN")
		    		.requestMatchers(HttpMethod.GET, "/expense/amountRange")
		    		.hasAnyRole("USER","ADMIN")
		    		.requestMatchers(HttpMethod.GET, "/expense/category/keyword")
		    		.hasAnyRole("USER","ADMIN")
		    		.requestMatchers(HttpMethod.GET, "/expense/amount/keyword")
		    		.hasAnyRole("USER","ADMIN")
		    		.requestMatchers(HttpMethod.GET, "/expense/totalAmount/category")
		    		.hasAnyRole("USER","ADMIN")
		    		.requestMatchers(HttpMethod.GET, "/expense/overview")
		    		.hasAnyRole("USER","ADMIN")
		    		.requestMatchers(HttpMethod.GET, "/expense/expense-user")
		    		.hasAnyRole("USER","ADMIN")
		    		.requestMatchers(HttpMethod.GET, "/expense/category-summary")
		    		.hasAnyRole("USER","ADMIN")
		    		.requestMatchers(HttpMethod.GET, "/expense/dynamic-sorting")
		    		.hasAnyRole("USER","ADMIN")
		    		.anyRequest()
		    		.authenticated()
		    		)
		        .exceptionHandling(exception -> exception
		        		.accessDeniedHandler(customAccessDeniedHandler)
		        		.authenticationEntryPoint(customAuthenticationEntryPoint))
		    .addFilterBefore(jwtAuthenticationFilter,  UsernamePasswordAuthenticationFilter.class)
		    .build();
		
	}

	
	@Bean
	public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception{
		
		return config.getAuthenticationManager();
	}
	
}
