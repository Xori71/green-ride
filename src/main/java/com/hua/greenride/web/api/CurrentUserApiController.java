package com.hua.greenride.web.api;

import com.hua.greenride.web.api.model.CurrentUserResponse;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class CurrentUserApiController {
    @GetMapping("api/me")
    public CurrentUserResponse getCurrentUser(@AuthenticationPrincipal Jwt token){
        String subject = token.getSubject();
        assert subject != null;
        return new CurrentUserResponse(Long.valueOf(subject), token.getClaimAsString("role"));
    }
}
