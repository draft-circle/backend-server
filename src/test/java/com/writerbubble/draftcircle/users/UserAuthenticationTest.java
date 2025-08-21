package com.writerbubble.draftcircle.users;


import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


/**
 * <p>Considering the creation of a user, can they come in and come back whenever they want?</p>
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
public class UserAuthenticationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void givenUnauthenticatedUser_userInfoEndpointReturnsUnauthorized() throws Exception
    {
        mockMvc.perform(get("/api/users/me")).andExpect(status().isUnauthorized());
    }
    @Test
    void givenAuthenticatedUser_userInfoEndpointReturnsOk() throws Exception {
        mockMvc.perform(get("/api/users/me")
            .with(jwt())).andExpect(status().isOk()).andExpect(jsonPath("subject").value("user")).andExpect(jsonPath("claims").isMap()).andDo(print());
    }
}
