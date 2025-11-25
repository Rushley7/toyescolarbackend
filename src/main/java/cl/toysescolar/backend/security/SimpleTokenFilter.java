package cl.toysescolar.backend.security;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Collections;

@Component
public class SimpleTokenFilter extends OncePerRequestFilter {
    private final ObjectMapper mapper = new ObjectMapper();
    private final cl.toysescolar.backend.repositories.UserRepository userRepository;

    public SimpleTokenFilter(cl.toysescolar.backend.repositories.UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String auth = request.getHeader("Authorization");
        if (auth != null && auth.startsWith("Bearer ")) {
            String token = auth.substring(7);
            String[] parts = token.split("\\.");
            if (parts.length >= 2) {
                try {
                    String payloadJson = new String(Base64.getUrlDecoder().decode(parts[1]), StandardCharsets.UTF_8);
                    JsonNode node = mapper.readTree(payloadJson);
                    String email = node.path("email").asText(node.path("sub").asText(""));
                    String role = node.path("role").asText("");
                    if (!email.isBlank()) {
                        try {
                            cl.toysescolar.backend.models.User user = userRepository.findByEmail(email).orElse(null);
                            if (user != null) {
                                UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                                        user,
                                        null,
                                        user.getAuthorities()
                                );
                                SecurityContextHolder.getContext().setAuthentication(authToken);
                            } else if (!role.isBlank()) {
                                String authority = role.startsWith("ROLE_") ? role : ("ROLE_" + role);
                                UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                                        email,
                                        null,
                                        Collections.singletonList(new SimpleGrantedAuthority(authority))
                                );
                                SecurityContextHolder.getContext().setAuthentication(authToken);
                            }
                        } catch (Exception ignored) {}
                    }
                } catch (Exception ignored) { }
            }
        }
        filterChain.doFilter(request, response);
    }
}