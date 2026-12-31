package com.hua.greenride.web.api;

import com.hua.greenride.core.model.User;
import com.hua.greenride.core.model.UserRole;
import com.hua.greenride.core.model.UserStatus;
import com.hua.greenride.core.repository.UserRepository;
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

import java.time.Duration;
import java.time.Instant;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
public class RideApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private JwtTokenService jwtTokenService;

    private final String VALID_RIDE = """
            {
            "departure": "Piraeus",
            "destination": "Harokopio University",
            "departureTime": "%s",
            "price": 7.50,
            "totalSeats": 4
            }
            """.formatted(Instant.now().plus(Duration.ofDays(1)));

    private User createUser(String email, String phoneNumber, UserRole role){
        User user = new User();
        user.setFirstName("Ioannis");
        user.setLastName("Papadopoulos");
        user.setEmail(email);
        user.setPhoneNumber(phoneNumber);
        user.setPasswordHashed("forgot-about-this");
        user.setRole(role);
        user.setStatus(UserStatus.ACTIVE);
        return userRepository.saveAndFlush(user);
    }

    private String bearerToken(User user){
        return "Bearer " + jwtTokenService.createToken(userMapper.userToUserView(user));
    }

    @Test
    void createRide_givenDriver_shouldReturn201() throws Exception{
        User driver = createUser("ipapadopoulos@gmail.com", "+306912345678", UserRole.DRIVER);

        mockMvc.perform(post("/api/rides")
                .header("Authorization", bearerToken(driver))
                .contentType(MediaType.APPLICATION_JSON)
                .content(VALID_RIDE))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.driverId").value(driver.getId()))
                .andExpect(jsonPath("$.availableSeats").value(4))
                .andExpect(jsonPath("$.status").value("OPEN"));
    }

    @Test
    void createRode_givenNoToken_shouldReturn401() throws Exception{
        mockMvc.perform(post("/api/rides")
                .contentType(MediaType.APPLICATION_JSON)
                .content(VALID_RIDE))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void createRide_givenPassenger_shouldReturn403() throws Exception{
        User passenger = createUser("ipapadopoulos@gmail.com", "+306912345678", UserRole.PASSENGER);

        mockMvc.perform(post("/api/rides")
                .header("Authorization", bearerToken(passenger))
                .contentType(MediaType.APPLICATION_JSON)
                .content(VALID_RIDE))
                .andExpect(status().isForbidden());
    }

    @Test
    void createRide_givenBannedDriver_shouldReturn403() throws Exception{
        User driver = createUser("ipapadopoulos@gmail.com", "+306912345678", UserRole.DRIVER);
        driver.setStatus(UserStatus.BANNED);
        userRepository.saveAndFlush(driver);

        mockMvc.perform(post("/api/rides")
                .header("Authorization", bearerToken(driver))
                .contentType(MediaType.APPLICATION_JSON)
                .content(VALID_RIDE))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("Account is not active"));
    }

    @Test
    void createRide_givenMissingFields_shouldReturn400() throws Exception{
        User driver = createUser("ipapadopoulos@gmail.com", "+306912345678", UserRole.DRIVER);

        mockMvc.perform(post("/api/rides")
                .header("Authorization", bearerToken(driver))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Departure cannot be blank"));
    }

    @Test
    void createRide_givenThreeActiveRidesAlready_shouldReturnRides() throws Exception{
        User driver = createUser("ipapadopoulos@gmail.com", "+306912345678", UserRole.DRIVER);

        for(int i = 0; i < 3; i++){
            mockMvc.perform(post("/api/rides")
                    .header("Authorization", bearerToken(driver))
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(VALID_RIDE))
                    .andExpect(status().isCreated());
        }

        mockMvc.perform(post("/api/rides")
                .header("Authorization", bearerToken(driver))
                .contentType(MediaType.APPLICATION_JSON)
                .content(VALID_RIDE))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Maximum active rides limit reached"));
    }

    @Test
    void getAvailableRides_givenPassenger_shouldReturnRides() throws Exception{
        User driver = createUser("ipapadopoulos@gmail.com", "+306912345678", UserRole.DRIVER);
        User passenger = createUser("ipapadopoulos1@gmail.com", "+306912345670", UserRole.PASSENGER);

        mockMvc.perform(post("/api/rides")
                .header("Authorization", bearerToken(driver))
                .contentType(MediaType.APPLICATION_JSON)
                .content(VALID_RIDE))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/rides")
                .header("Authorization", bearerToken(passenger)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalRides").value(1))
                .andExpect(jsonPath("$.rides[0].destination").value("Harokopio University"));
    }

    @Test
    void getAvailableRides_givenInvalidPage_shouldReturn400() throws Exception{
        User passenger = createUser("ipapadopoulos@gmail.com", "+306912345678", UserRole.PASSENGER);

        mockMvc.perform(get("/api/rides?page=-94")
                .header("Authorization", bearerToken(passenger)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getDriverRides_givenTwoDrivers_shouldReturnOwnRides() throws Exception{
        User driver = createUser("ipapadopoulos@gmail.com", "+306912345678", UserRole.DRIVER);
        User driver2 = createUser("ipapadopoulos1@gmail.com", "+306912345670", UserRole.DRIVER);

        mockMvc.perform(post("/api/rides")
                .header("Authorization", bearerToken(driver))
                .contentType(MediaType.APPLICATION_JSON)
                .content(VALID_RIDE))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/rides/mine")
                .header("Authorization", bearerToken(driver)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalRides").value(1));

        mockMvc.perform(get("/api/rides/mine")
                .header("Authorization", bearerToken(driver2)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalRides").value(0));
    }

    @Test
    void getDriverRides_givenPassenger_shouldReturn403() throws Exception{
        User passenger = createUser("ipapadopoulos@gmail.com", "+306912345678", UserRole.PASSENGER);

        mockMvc.perform(get("/api/rides/mine")
                .header("Authorization", bearerToken(passenger)))
                .andExpect(status().isForbidden());
    }
}
