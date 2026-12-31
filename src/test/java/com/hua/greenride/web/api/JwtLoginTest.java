package com.hua.greenride.web.api;

import com.hua.greenride.core.model.User;
import com.hua.greenride.core.model.UserRole;
import com.hua.greenride.core.model.UserStatus;
import com.hua.greenride.core.repository.UserRepository;
import com.hua.greenride.core.service.PasswordHasher;
import com.hua.greenride.core.service.UserMapper;
import com.hua.greenride.web.security.JwtTokenService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional // we do not want to save the tested user after the test to the database //
public class JwtLoginTest {
    private static final String email = "ipapadopoulos@gmail.com";
    private static final String rawPassword = "ipapadopoulos1234";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordHasher passwordHasher;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private JwtTokenService jwtTokenService;

    private User createUserWithStatus(UserStatus status){
        User user = new User();
        user.setFirstName("Ioannis");
        user.setLastName("Papadopoulos");
        user.setEmail(email);
        user.setPasswordHashed(passwordHasher.hash(rawPassword));
        user.setPhoneNumber("+306912345678");
        user.setRole(UserRole.PASSENGER);
        user.setStatus(status);
        return userRepository.saveAndFlush(user);
    }

    @Test
    void login_givenCorrectCredentials_shouldReturnAccessToken() throws Exception{
        createUserWithStatus(UserStatus.ACTIVE);
        String json = "{\"email\": \"" + email + "\", \"rawPassword\": \"" + rawPassword + "\"}";

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.tokenType").value("Bearer"));
    }

    @Test
    void login_givenWrongPassword_shouldReturnError401() throws Exception{
        createUserWithStatus(UserStatus.ACTIVE);
        String json = "{\"email\": \"" + email + "\", \"rawPassword\": \"wrong-password\"}";

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.accessToken").doesNotExist());
    }

    @Test
    void login_givenBannedUser_shouldNotReturnToken() throws Exception{
        createUserWithStatus(UserStatus.BANNED);
        String json = "{\"email\": \"" + email + "\", \"rawPassword\": \"" + rawPassword + "\"}";

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.accessToken").doesNotExist());
    }

    @Test
    void login_givenBlankEmail_shouldReturnError400() throws Exception{
        String json = "{\"email\": \"\", \"rawPassword\": \"wrong-password\"}";

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isBadRequest());
    }

    @Test
    void apiAccess_givenNoToken_shouldReturnError401() throws Exception{
        mockMvc.perform(get("/api/me")).andExpect(status().isUnauthorized());
    }

    @Test
    void apiAccess_givenInvalidToken_shouldReturnError401() throws Exception{
        mockMvc.perform(get("/api/me").header("Authorization", "Bearer fake-token")).andExpect(status().isUnauthorized());
    }

    @Test
    void apiAccess_givenValidToken_shouldReturnUser() throws Exception{
        User user = createUserWithStatus(UserStatus.ACTIVE);
        String token = jwtTokenService.createToken(userMapper.userToUserView(user));

        mockMvc.perform(get("/api/me").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(user.getId()))
                .andExpect(jsonPath("$.role").value("PASSENGER"));
    }
}
