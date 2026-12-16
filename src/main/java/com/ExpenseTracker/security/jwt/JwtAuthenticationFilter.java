package com.ExpenseTracker.security.jwt;

import java.io.IOException;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.ExpenseTracker.dto.ApiResponse;
import com.ExpenseTracker.service.CustomUserDetailsService;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter{
//run JWT authentication filter exactly once per request
	
	private JwtService jwtService;
	private CustomUserDetailsService userDetailsService;
	
	public JwtAuthenticationFilter(JwtService jwtService, CustomUserDetailsService userDetailsService) {
		this.jwtService = jwtService;
		this.userDetailsService = userDetailsService;
	}
	

@Override
protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
        throws ServletException, IOException {

    String authHeader = request.getHeader("Authorization");
    // Get the Authorization header from the incoming HTTP request.
    // This header contains the JWT sent by the client.

    if (authHeader == null || !authHeader.startsWith("Bearer ")) {
        // If the header is missing or doesn't start with "Bearer ",
        // there is no JWT to validate.

        filterChain.doFilter(request, response);
        // Continue to the next filter in the security chain.
        // Spring Security will decide whether the endpoint requires authentication.

        return;
        // Stop executing this filter because there is no token to process.
    }

    try {
        String jwtToken = authHeader.substring(7);
        // Remove the "Bearer " prefix and extract only the JWT.
        // "Bearer " contains 7 characters, so the token starts at index 7.

        String username = jwtService.extractUsername(jwtToken);
        // Extract the username stored in the JWT's subject claim.
        // The JWT service also verifies the token's signature while parsing it.

        UserDetails userDetails = userDetailsService.loadUserByUsername(username);
        // Load the user's details from the database using the extracted username.
        // This gives us the user's current account details and authorities (roles).

        if (jwtService.validateToken(jwtToken, userDetails)) {
            // Validate the JWT by checking the username and token expiration.

            UsernamePasswordAuthenticationToken authToken =
                    new UsernamePasswordAuthenticationToken(
                            userDetails,
                            null,
                            userDetails.getAuthorities()
                    );
            // Create an Authentication object containing the user details and roles.
            // The password is null because the user has already authenticated using the JWT.

            SecurityContextHolder.getContext().setAuthentication(authToken);
            // Store the authenticated user in the SecurityContext.
            // Spring Security can now identify the current user and their roles.
        }

    } catch (io.jsonwebtoken.JwtException |
             IllegalArgumentException |
             org.springframework.security.core.userdetails.UsernameNotFoundException ex) {
        // Handle invalid, expired or malformed JWTs.
        // Also handle cases where the user associated with the token no longer exists.

        SecurityContextHolder.clearContext();
        // Clear any authentication information so the request cannot be treated as authenticated.

        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        // Return HTTP 401 because the supplied token cannot authenticate the user.

        response.setContentType("application/json");
        // Tell the client that the response body contains JSON.

        ApiResponse<Object> apiResponse =
                new ApiResponse<>(false, "Invalid or expired JWT token", null);
        // Create a standard API error response without exposing internal exception details.

        new tools.jackson.databind.ObjectMapper()
                .writeValue(response.getOutputStream(), apiResponse);
        // Convert the ApiResponse object into JSON and write it to the HTTP response.

        return;
        // Stop processing the request because authentication failed.
    }

    filterChain.doFilter(request, response);
    // Continue to the next filter or eventually the controller.
    // If authentication was successful, Spring Security can now use the authenticated user.
}

}
