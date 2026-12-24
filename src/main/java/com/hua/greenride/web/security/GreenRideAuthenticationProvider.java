package com.hua.greenride.web.security;


import com.hua.greenride.core.port.model.LoginRequest;
import com.hua.greenride.core.port.model.LoginResult;
import com.hua.greenride.core.service.UserLoginService;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class GreenRideAuthenticationProvider implements AuthenticationProvider {

    private final UserLoginService userLoginService;

    public GreenRideAuthenticationProvider(UserLoginService userLoginService){
        this.userLoginService = userLoginService;
    }

    @Override
    public Authentication authenticate(Authentication authentication) throws AuthenticationException {
        String username = authentication.getName();
        Object credentials = authentication.getCredentials();

        if(!(credentials instanceof String rawPassword) || rawPassword.isBlank()){
            throw new BadCredentialsException("Wrong credentials");
        }

        LoginResult loginResult = userLoginService.login(new LoginRequest(username, rawPassword));

        if(!loginResult.loggedin()){
            if("Internal server error".equals(loginResult.failureReason())){
                throw new AuthenticationServiceException("Login could not be completed.");
            }
            throw new BadCredentialsException("Wrong credentials");
        }

        if(loginResult.userView() == null || loginResult.userView().role() == null){
            throw new AuthenticationServiceException("Authenticated user role is incomplete");
        }
        SimpleGrantedAuthority authority = new SimpleGrantedAuthority("ROLE_" + loginResult.userView().role().name());

        return UsernamePasswordAuthenticationToken.authenticated(loginResult.userView(), null, List.of(authority));

    }

    @Override
    public boolean supports(Class<?> authenticationType){
        return UsernamePasswordAuthenticationToken.class.isAssignableFrom(authenticationType);
    }
}
