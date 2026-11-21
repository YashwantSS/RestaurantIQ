package com.restaurantiq.identity;

import com.restaurantiq.shared.CurrentUser;
import io.jsonwebtoken.Claims;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import java.util.List;
import java.util.UUID;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private final JwtService jwt;
    public JwtAuthenticationFilter(JwtService jwt){this.jwt=jwt;}
    @Override protected void doFilterInternal(HttpServletRequest request,HttpServletResponse response,FilterChain chain)throws ServletException,IOException {
        String header=request.getHeader("Authorization");
        if(header!=null&&header.startsWith("Bearer ")) try {
            Claims c=jwt.parse(header.substring(7)); String role=c.get("role",String.class);
            var principal=new CurrentUser(UUID.fromString(c.getSubject()),UUID.fromString(c.get("org",String.class)),UUID.fromString(c.get("branch",String.class)),c.get("email",String.class),role);
            var auth=new UsernamePasswordAuthenticationToken(principal,null,List.of(new SimpleGrantedAuthority("ROLE_"+role)));
            SecurityContextHolder.getContext().setAuthentication(auth);
        } catch(Exception ignored) { SecurityContextHolder.clearContext(); }
        chain.doFilter(request,response);
    }
}
