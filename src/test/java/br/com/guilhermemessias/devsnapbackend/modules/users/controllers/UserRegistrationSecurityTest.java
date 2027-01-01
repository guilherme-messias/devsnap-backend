package br.com.guilhermemessias.devsnapbackend.modules.users.controllers;

import br.com.guilhermemessias.devsnapbackend.exceptions.ExceptionHandlerController;
import br.com.guilhermemessias.devsnapbackend.infrastructure.security.SecurityConfig;
import br.com.guilhermemessias.devsnapbackend.infrastructure.security.SecurityFilter;
import br.com.guilhermemessias.devsnapbackend.modules.users.UserEntity;
import br.com.guilhermemessias.devsnapbackend.modules.users.enums.Role;
import br.com.guilhermemessias.devsnapbackend.modules.users.repository.UserRepository;
import br.com.guilhermemessias.devsnapbackend.modules.users.services.CreateNewUserUseCase;
import br.com.guilhermemessias.devsnapbackend.modules.users.services.GetCurrentUserUseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.web.SpringJUnitWebConfig;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.webAppContextSetup;

@SpringJUnitWebConfig(UserRegistrationSecurityTest.TestConfig.class)
@TestPropertySource(properties = "api.security.jwt.secret=test-secret")
class UserRegistrationSecurityTest {
    @Autowired
    private WebApplicationContext context;
    @Autowired
    private UserRepository repository;
    @Autowired
    private PasswordEncoder passwordEncoder;
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        reset(repository);
        mvc = webAppContextSetup(context).apply(springSecurity()).build();
    }

    @Test
    void unauthenticatedUserCanRegisterWithEncodedPassword() throws Exception {
        UUID id = UUID.randomUUID();
        when(repository.findByEmail("user@example.com")).thenReturn(List.of());
        when(repository.save(any(UserEntity.class))).thenAnswer(invocation -> {
            UserEntity user = invocation.getArgument(0);
            assertTrue(passwordEncoder.matches("Password1!", user.getPasswordHash()));
            user.setId(id);
            return user;
        });

        mvc.perform(post("/register").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"User\",\"email\":\"user@example.com\",\"password\":\"Password1!\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.email").value("user@example.com"))
                .andExpect(jsonPath("$.role").value("ROLE_USER"))
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(jsonPath("$.passwordHash").doesNotExist());
        verify(repository).save(argThat(user -> user.getRole() == Role.ROLE_USER));
    }

    @Configuration
    @EnableWebMvc
    @EnableWebSecurity
    @Import({SecurityConfig.class, SecurityFilter.class, UserController.class, ExceptionHandlerController.class,
            CreateNewUserUseCase.class, GetCurrentUserUseCase.class})
    static class TestConfig {
        @Bean
        UserRepository userRepository() {
            return mock(UserRepository.class);
        }
    }
}
