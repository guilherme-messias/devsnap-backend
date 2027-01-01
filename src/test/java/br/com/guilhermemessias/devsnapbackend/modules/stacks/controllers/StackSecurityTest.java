package br.com.guilhermemessias.devsnapbackend.modules.stacks.controllers;

import br.com.guilhermemessias.devsnapbackend.exceptions.ExceptionHandlerController;
import br.com.guilhermemessias.devsnapbackend.infrastructure.security.SecurityConfig;
import br.com.guilhermemessias.devsnapbackend.infrastructure.security.SecurityFilter;
import br.com.guilhermemessias.devsnapbackend.modules.stacks.StackEntity;
import br.com.guilhermemessias.devsnapbackend.modules.stacks.repository.StackRepository;
import br.com.guilhermemessias.devsnapbackend.modules.stacks.services.CreateStackUseCase;
import br.com.guilhermemessias.devsnapbackend.modules.stacks.services.DeleteStackUseCase;
import br.com.guilhermemessias.devsnapbackend.modules.stacks.services.GetStackUseCase;
import br.com.guilhermemessias.devsnapbackend.modules.stacks.services.ListStacksUseCase;
import br.com.guilhermemessias.devsnapbackend.modules.stacks.services.UpdateStackUseCase;
import br.com.guilhermemessias.devsnapbackend.modules.users.UserEntity;
import br.com.guilhermemessias.devsnapbackend.modules.users.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.web.SpringJUnitWebConfig;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.webAppContextSetup;

@SpringJUnitWebConfig(StackSecurityTest.TestConfig.class)
@TestPropertySource(properties = "api.security.jwt.secret=test-secret")
class StackSecurityTest {
    @Autowired
    private WebApplicationContext context;
    @Autowired
    private StackRepository repository;
    @Autowired
    private UserRepository userRepository;
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        reset(repository, userRepository);
        mvc = webAppContextSetup(context).apply(springSecurity()).build();
    }

    @Test
    void allOperationsRequireAuthentication() throws Exception {
        UUID id = UUID.randomUUID();
        mvc.perform(post("/stacks").contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Java\"}")).andExpect(status().isForbidden());
        mvc.perform(get("/stacks")).andExpect(status().isForbidden());
        mvc.perform(get("/stacks/{id}", id)).andExpect(status().isForbidden());
        mvc.perform(patch("/stacks/{id}", id).contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Java\"}")).andExpect(status().isForbidden());
        mvc.perform(delete("/stacks/{id}", id)).andExpect(status().isForbidden());
        verifyNoInteractions(repository);
        verifyNoInteractions(userRepository);
    }

    @Test
    void authenticatedUserCanCreateOwnStack() throws Exception {
        UserEntity user = new UserEntity();
        user.setId(UUID.randomUUID());
        var auth = new UsernamePasswordAuthenticationToken(user, null, List.of());
        UUID stackId = UUID.randomUUID();
        when(userRepository.findById(user.getId())).thenReturn(Optional.of(user));
        when(repository.save(any(StackEntity.class))).thenAnswer(invocation -> {
            StackEntity saved = invocation.getArgument(0);
            saved.setId(stackId);
            return saved;
        });

        mvc.perform(post("/stacks").with(authentication(auth)).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Java\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(stackId.toString()))
                .andExpect(jsonPath("$.name").value("Java"))
                .andExpect(jsonPath("$.user.id").value(user.getId().toString()));
        verify(repository).findByNameAndUser("Java", user);
        verify(repository).save(argThat(saved -> saved.getUser() == user && saved.getName().equals("Java")));
    }

    @Test
    void otherUsersStackCannotBeReadChangedOrDeleted() throws Exception {
        UserEntity user = new UserEntity();
        user.setId(UUID.randomUUID());
        UUID otherStackId = UUID.randomUUID();
        var auth = new UsernamePasswordAuthenticationToken(user, null, List.of());
        when(repository.findByIdAndUserId(otherStackId, user.getId())).thenReturn(Optional.empty());

        mvc.perform(get("/stacks/{id}", otherStackId).with(authentication(auth)))
                .andExpect(status().isNotFound());
        mvc.perform(patch("/stacks/{id}", otherStackId).with(authentication(auth))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"Java\"}"))
                .andExpect(status().isNotFound());
        mvc.perform(delete("/stacks/{id}", otherStackId).with(authentication(auth)))
                .andExpect(status().isNotFound());
        verify(repository, times(3)).findByIdAndUserId(otherStackId, user.getId());
        verify(repository, never()).saveAndFlush(any());
        verify(repository, never()).delete(any());
    }

    @Configuration
    @EnableWebMvc
    @EnableWebSecurity
    @Import({SecurityConfig.class, SecurityFilter.class, StackController.class, ExceptionHandlerController.class,
            CreateStackUseCase.class, GetStackUseCase.class, ListStacksUseCase.class,
            UpdateStackUseCase.class, DeleteStackUseCase.class})
    static class TestConfig {
        @Bean
        StackRepository stackRepository() {
            return mock(StackRepository.class);
        }

        @Bean
        UserRepository userRepository() {
            return mock(UserRepository.class);
        }
    }
}
