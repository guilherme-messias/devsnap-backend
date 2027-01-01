package br.com.guilhermemessias.devsnapbackend.modules.stacks.controllers;

import br.com.guilhermemessias.devsnapbackend.exceptions.ExceptionHandlerController;
import br.com.guilhermemessias.devsnapbackend.exceptions.StackAlreadyExistsException;
import br.com.guilhermemessias.devsnapbackend.exceptions.StackNotFoundException;
import br.com.guilhermemessias.devsnapbackend.exceptions.UserNotFoundException;
import br.com.guilhermemessias.devsnapbackend.modules.stacks.dtos.request.CreateStackRequestDTO;
import br.com.guilhermemessias.devsnapbackend.modules.stacks.dtos.request.DeleteStackRequestDTO;
import br.com.guilhermemessias.devsnapbackend.modules.stacks.dtos.request.GetStackRequestDTO;
import br.com.guilhermemessias.devsnapbackend.modules.stacks.dtos.request.UpdateStackRequestDTO;
import br.com.guilhermemessias.devsnapbackend.modules.stacks.dtos.response.GetStackResponseDTO;
import br.com.guilhermemessias.devsnapbackend.modules.stacks.dtos.response.CreateStackResponseDTO;
import br.com.guilhermemessias.devsnapbackend.modules.stacks.dtos.response.ListStacksResponseDTO;
import br.com.guilhermemessias.devsnapbackend.modules.stacks.dtos.response.UpdateStackResponseDTO;
import br.com.guilhermemessias.devsnapbackend.modules.stacks.dtos.response.UserSummaryDTO;
import br.com.guilhermemessias.devsnapbackend.modules.stacks.services.DeleteStackUseCase;
import br.com.guilhermemessias.devsnapbackend.modules.stacks.services.CreateStackUseCase;
import br.com.guilhermemessias.devsnapbackend.modules.stacks.services.GetStackUseCase;
import br.com.guilhermemessias.devsnapbackend.modules.stacks.services.ListStacksUseCase;
import br.com.guilhermemessias.devsnapbackend.modules.stacks.services.UpdateStackUseCase;
import br.com.guilhermemessias.devsnapbackend.modules.users.UserEntity;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.method.annotation.AuthenticationPrincipalArgumentResolver;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.standaloneSetup;

class StackControllerTest {
    private final CreateStackUseCase create = mock(CreateStackUseCase.class);
    private final GetStackUseCase get = mock(GetStackUseCase.class);
    private final ListStacksUseCase list = mock(ListStacksUseCase.class);
    private final UpdateStackUseCase update = mock(UpdateStackUseCase.class);
    private final DeleteStackUseCase delete = mock(DeleteStackUseCase.class);
    private final UserEntity user = new UserEntity();
    private final UUID id = UUID.randomUUID();
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        user.setId(UUID.randomUUID());
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(user, null, List.of()));
        StackController controller = new StackController();
        ReflectionTestUtils.setField(controller, "createStackUseCase", create);
        ReflectionTestUtils.setField(controller, "getStackUseCase", get);
        ReflectionTestUtils.setField(controller, "listStacksUseCase", list);
        ReflectionTestUtils.setField(controller, "updateStackUseCase", update);
        ReflectionTestUtils.setField(controller, "deleteStackUseCase", delete);
        mvc = standaloneSetup(controller).setControllerAdvice(new ExceptionHandlerController())
                .setCustomArgumentResolvers(new AuthenticationPrincipalArgumentResolver()).build();
    }

    @Test
    void createReturnsCreatedStackForPrincipal() throws Exception {
        var request = new CreateStackRequestDTO("Java");
        when(create.execute(user, request)).thenReturn(new CreateStackResponseDTO(id, "Java",
                new UserSummaryDTO(user.getId(), "User", "u@example.com"), null, null));

        mvc.perform(post("/stacks").contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"Java\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.name").value("Java"))
                .andExpect(jsonPath("$.user.id").value(user.getId().toString()));
        verify(create).execute(user, request);
    }

    @Test
    void createReturnsDomainErrors() throws Exception {
        when(create.execute(user, new CreateStackRequestDTO("Java")))
                .thenThrow(new StackAlreadyExistsException("Stack already exists"));
        when(create.execute(user, new CreateStackRequestDTO("Kotlin")))
                .thenThrow(new UserNotFoundException("User not found"));

        mvc.perform(post("/stacks").contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"Java\"}"))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.title").value("Stack Already Exists"));
        mvc.perform(post("/stacks").contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"Kotlin\"}"))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.title").value("User Not Found"));
    }

    @Test
    void invalidCreateIsRejected() throws Exception {
        mvc.perform(post("/stacks").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.name").value("Name is required"));
        mvc.perform(post("/stacks").contentType(MediaType.APPLICATION_JSON).content("{\"name\":\" \"}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.name").value("Name is required"));
        verifyNoInteractions(create);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void getAndListReturnResponsesForPrincipal() throws Exception {
        var response = new GetStackResponseDTO(id, "Java", new UserSummaryDTO(user.getId(), "User", "u@example.com"),
                null, null);
        when(get.execute(user, new GetStackRequestDTO(id))).thenReturn(response);
        when(list.execute(user)).thenReturn(new ListStacksResponseDTO(List.of(response)));

        mvc.perform(get("/stacks/{id}", id)).andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()));
        mvc.perform(get("/stacks")).andExpect(status().isOk())
                .andExpect(jsonPath("$.stacks[0].name").value("Java"));
    }

    @Test
    void patchAndDeleteUsePrincipal() throws Exception {
        var request = new UpdateStackRequestDTO("Kotlin");
        when(update.execute(user, id, request)).thenReturn(new UpdateStackResponseDTO(id, "Kotlin", null, null, null));

        mvc.perform(patch("/stacks/{id}", id).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Kotlin\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.name").value("Kotlin"));
        mvc.perform(delete("/stacks/{id}", id)).andExpect(status().isNoContent())
                .andExpect(content().string(""));
        verify(delete).execute(user, new DeleteStackRequestDTO(id));
    }

    @Test
    void missingStackReturnsNotFound() throws Exception {
        when(get.execute(user, new GetStackRequestDTO(id))).thenThrow(new StackNotFoundException("Stack not found"));
        when(update.execute(user, id, new UpdateStackRequestDTO("Java")))
                .thenThrow(new StackNotFoundException("Stack not found"));
        doThrow(new StackNotFoundException("Stack not found"))
                .when(delete).execute(user, new DeleteStackRequestDTO(id));
        mvc.perform(get("/stacks/{id}", id)).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Stack Not Found"));
        mvc.perform(patch("/stacks/{id}", id).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Java\"}")).andExpect(status().isNotFound());
        mvc.perform(delete("/stacks/{id}", id)).andExpect(status().isNotFound());
    }

    @Test
    void duplicateNameReturnsConflict() throws Exception {
        when(update.execute(user, id, new UpdateStackRequestDTO("Java")))
                .thenThrow(new StackAlreadyExistsException("Stack already exists"));
        mvc.perform(patch("/stacks/{id}", id).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Java\"}"))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.title").value("Stack Already Exists"));
    }

    @Test
    void invalidPatchIsRejected() throws Exception {
        mvc.perform(patch("/stacks/{id}", id).contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
        mvc.perform(patch("/stacks/{id}", id).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\" \"}"))
                .andExpect(status().isBadRequest());
        mvc.perform(patch("/stacks/{id}", id).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"" + "a".repeat(121) + "\"}"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(update);
    }
}
