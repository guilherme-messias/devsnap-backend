package br.com.guilhermemessias.devsnapbackend.modules.users.controllers;

import br.com.guilhermemessias.devsnapbackend.exceptions.ExceptionHandlerController;
import br.com.guilhermemessias.devsnapbackend.exceptions.UserAlreadyExistsException;
import br.com.guilhermemessias.devsnapbackend.modules.users.UserEntity;
import br.com.guilhermemessias.devsnapbackend.modules.users.dtos.request.CreateNewUserRequestDTO;
import br.com.guilhermemessias.devsnapbackend.modules.users.dtos.response.CreateNewUserResponseDTO;
import br.com.guilhermemessias.devsnapbackend.modules.users.dtos.response.GetCurrentUserResponseDTO;
import br.com.guilhermemessias.devsnapbackend.modules.users.enums.Role;
import br.com.guilhermemessias.devsnapbackend.modules.users.services.CreateNewUserUseCase;
import br.com.guilhermemessias.devsnapbackend.modules.users.services.GetCurrentUserUseCase;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.method.annotation.AuthenticationPrincipalArgumentResolver;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.standaloneSetup;

class UserControllerTest {
    private final GetCurrentUserUseCase getCurrentUserUseCase = mock(GetCurrentUserUseCase.class);
    private final CreateNewUserUseCase createNewUserUseCase = mock(CreateNewUserUseCase.class);
    private final UserEntity user = new UserEntity();
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        user.setId(UUID.randomUUID());
        user.setName("User");
        user.setEmail("user@example.com");
        user.setRole(Role.ROLE_USER);
        user.setPasswordHash("must-not-be-returned");
        user.setHashedRefreshToken("must-not-be-returned");
        user.setCreatedAt(LocalDateTime.of(2026, 1, 1, 12, 0));
        user.setUpdatedAt(LocalDateTime.of(2026, 1, 2, 12, 0));
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(user, null, List.of()));

        UserController controller = new UserController();
        ReflectionTestUtils.setField(controller, "createNewUserUseCase", createNewUserUseCase);
        ReflectionTestUtils.setField(controller, "getCurrentUserUseCase", getCurrentUserUseCase);
        mvc = standaloneSetup(controller)
                .setControllerAdvice(new ExceptionHandlerController())
                .setCustomArgumentResolvers(new AuthenticationPrincipalArgumentResolver())
                .build();
    }

    @Test
    void createsUserAndReturnsPublicFields() throws Exception {
        var request = new CreateNewUserRequestDTO("User", "user@example.com", "Password1!");
        when(createNewUserUseCase.execute(request)).thenReturn(new CreateNewUserResponseDTO(
                user.getId(), user.getName(), user.getEmail(), user.getRole(), user.getCreatedAt(), user.getUpdatedAt()));

        mvc.perform(post("/register").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"User\",\"email\":\"user@example.com\",\"password\":\"Password1!\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(user.getId().toString()))
                .andExpect(jsonPath("$.name").value("User"))
                .andExpect(jsonPath("$.email").value("user@example.com"))
                .andExpect(jsonPath("$.role").value("ROLE_USER"))
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(jsonPath("$.passwordHash").doesNotExist())
                .andExpect(jsonPath("$.hashedRefreshToken").doesNotExist());
        verify(createNewUserUseCase).execute(request);
    }

    @Test
    void duplicateEmailReturnsConflict() throws Exception {
        var request = new CreateNewUserRequestDTO("User", "user@example.com", "Password1!");
        when(createNewUserUseCase.execute(request)).thenThrow(new UserAlreadyExistsException("User already exists"));

        mvc.perform(post("/register").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"User\",\"email\":\"user@example.com\",\"password\":\"Password1!\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("User Already Exists"));
    }

    @Test
    void rejectsInvalidRegistrationFields() throws Exception {
        mvc.perform(post("/register").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.name").value("Name is required"))
                .andExpect(jsonPath("$.email").value("Email is required"))
                .andExpect(jsonPath("$.password").exists());
        mvc.perform(post("/register").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\" \",\"email\":\"not-an-email\",\"password\":\"Password1!\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.name").value("Name is required"))
                .andExpect(jsonPath("$.email").value("Email should be valid"));

        for (String password : List.of("Aa1!aaa", "Aa1!" + "a".repeat(61),
                "password1!", "PASSWORD1!", "Password!!", "Password11")) {
            mvc.perform(post("/register").contentType(MediaType.APPLICATION_JSON)
                            .content("{\"name\":\"User\",\"email\":\"user@example.com\",\"password\":\""
                                    + password + "\"}"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.password").exists());
        }
        verifyNoInteractions(createNewUserUseCase);
    }

    @Test
    void acceptsPasswordLengthBoundaries() throws Exception {
        when(createNewUserUseCase.execute(any())).thenReturn(new CreateNewUserResponseDTO(
                user.getId(), user.getName(), user.getEmail(), user.getRole(), user.getCreatedAt(), user.getUpdatedAt()));

        for (String password : List.of("Aa1!aaaa", "Aa1!" + "a".repeat(60))) {
            mvc.perform(post("/register").contentType(MediaType.APPLICATION_JSON)
                            .content("{\"name\":\"User\",\"email\":\"user@example.com\",\"password\":\""
                                    + password + "\"}"))
                    .andExpect(status().isCreated());
            verify(createNewUserUseCase).execute(new CreateNewUserRequestDTO("User", "user@example.com", password));
        }
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void returnsAuthenticatedUsersProfileWithoutSensitiveFields() throws Exception {
        when(getCurrentUserUseCase.execute(user)).thenReturn(new GetCurrentUserResponseDTO(
                user.getId(), user.getName(), user.getEmail(), user.getRole(), user.getCreatedAt(), user.getUpdatedAt()));

        mvc.perform(get("/users/me"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(user.getId().toString()))
                .andExpect(jsonPath("$.name").value("User"))
                .andExpect(jsonPath("$.email").value("user@example.com"))
                .andExpect(jsonPath("$.role").value("ROLE_USER"))
                .andExpect(jsonPath("$.passwordHash").doesNotExist())
                .andExpect(jsonPath("$.hashedRefreshToken").doesNotExist());

        verify(getCurrentUserUseCase).execute(user);
    }
}
