package br.com.codeborges.todolist.filter;

import java.io.IOException;
import java.util.Base64;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import br.com.codeborges.todolist.user.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class FilterTaskAuth extends OncePerRequestFilter {

    @Autowired
    private UserRepository userRepository;

    @Override
    @SuppressWarnings("null")
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        //Get path
        var servletPath = request.getServletPath();

        //Verify path
        if (servletPath.contains("/tasks")) {
            //get credentials
            var authorization = request.getHeader("Authorization");
            var tokenEncoded = authorization.substring("Bearer".length()).trim();

            byte[] authDecode;

            try {
                authDecode = Base64.getDecoder().decode(tokenEncoded);
            } catch (IllegalArgumentException e) {
                response.sendError(400, "Unset Token");
                return;
            }

            var authToken = new String(authDecode);
            var credentions = authToken.split(":");
            var username = credentions[0];
            var password = credentions[1];

            //find user by credentials 
            var user = this.userRepository.findByUsername(username);

            if (user == null) {
                response.sendError(401, "Unset Token");
            } else {

                //Compare password
                var passwordVerify = password.equals(user.getPassword());

                if (passwordVerify) {
                    request.setAttribute("userId", user.getId());

                    filterChain.doFilter(request, response);
                } else {
                    response.sendError(401, "Unset Token");
                }
            }

        } else {
            filterChain.doFilter(request, response);
        }
    }
}
