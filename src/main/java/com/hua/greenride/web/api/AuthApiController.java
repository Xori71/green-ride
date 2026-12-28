package com.hua.greenride.web.api;

import com.hua.greenride.core.port.LoginPort;
import com.hua.greenride.core.port.model.LoginRequest;
import com.hua.greenride.core.port.model.LoginResult;
import com.hua.greenride.web.api.model.ApiError;
import com.hua.greenride.web.api.model.TokenResponse;
import com.hua.greenride.web.security.JwtTokenService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;



@RestController
@RequestMapping("api/auth")
public class AuthApiController {
    private final LoginPort loginPort;
    private final JwtTokenService jwtTokenService;

    public AuthApiController(final LoginPort loginPort, final JwtTokenService jwtTokenService){
        if(loginPort == null){
            throw new NullPointerException();
        }

        if(jwtTokenService == null){
            throw new NullPointerException();
        }

        this.loginPort = loginPort;
        this.jwtTokenService = jwtTokenService;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody final LoginRequest loginRequest){

        String email = loginRequest.email();
        String rawPassword = loginRequest.rawPassword();

        if(email == null || email.isBlank() || rawPassword == null || rawPassword.isBlank()){
            return ResponseEntity.badRequest()
                    .body(new ApiError(400, "Email and password are required"));
        }

        LoginResult loginResult = loginPort.login(loginRequest);

        if(!loginResult.loggedin()){
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ApiError(401, "Wrong Credentials"));
        }

        String token = jwtTokenService.createToken(loginResult.userView());
        return ResponseEntity.ok(new TokenResponse(token, "Bearer", jwtTokenService.getExpirationSeconds()));
    }
}
