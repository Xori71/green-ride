package com.hua.greenride.web.api;

import com.hua.greenride.core.port.LoginPort;
import com.hua.greenride.core.port.model.LoginRequest;
import com.hua.greenride.core.port.model.LoginResult;
import com.hua.greenride.web.api.model.ApiError;
import com.hua.greenride.web.api.model.TokenResponse;
import com.hua.greenride.web.security.JwtTokenService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.swing.*;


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

    @Operation(summary = "Log In", description = "Returns the token")
    @ApiResponse(responseCode = "200", description = "Successful log in", content = @Content(schema = @Schema(implementation = TokenResponse.class)))
    @ApiResponse(responseCode = "400", description = "Email or password missing", content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "401", description = "Wrong credentials", content = @Content(schema = @Schema(implementation = ApiError.class)))
    @SecurityRequirements // No requirements to access login page //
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
