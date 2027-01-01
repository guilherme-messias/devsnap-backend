package br.com.guilhermemessias.devsnapbackend.modules.stacks.services;

import br.com.guilhermemessias.devsnapbackend.exceptions.StackAlreadyExistsException;
import br.com.guilhermemessias.devsnapbackend.exceptions.StackNotFoundException;
import br.com.guilhermemessias.devsnapbackend.exceptions.UserNotFoundException;
import br.com.guilhermemessias.devsnapbackend.modules.stacks.StackEntity;
import br.com.guilhermemessias.devsnapbackend.modules.stacks.dtos.request.CreateStackRequestDTO;
import br.com.guilhermemessias.devsnapbackend.modules.stacks.dtos.request.DeleteStackRequestDTO;
import br.com.guilhermemessias.devsnapbackend.modules.stacks.dtos.request.GetStackRequestDTO;
import br.com.guilhermemessias.devsnapbackend.modules.stacks.dtos.request.UpdateStackRequestDTO;
import br.com.guilhermemessias.devsnapbackend.modules.stacks.dtos.response.GetStackResponseDTO;
import br.com.guilhermemessias.devsnapbackend.modules.stacks.dtos.response.CreateStackResponseDTO;
import br.com.guilhermemessias.devsnapbackend.modules.stacks.dtos.response.UpdateStackResponseDTO;
import br.com.guilhermemessias.devsnapbackend.modules.stacks.dtos.response.UserSummaryDTO;
import br.com.guilhermemessias.devsnapbackend.modules.stacks.repository.StackRepository;
import br.com.guilhermemessias.devsnapbackend.modules.users.UserEntity;
import br.com.guilhermemessias.devsnapbackend.modules.users.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class StackUseCasesTest {
    private final StackRepository repository = mock(StackRepository.class);
    private final UserRepository userRepository = mock(UserRepository.class);
    private final UserEntity user = new UserEntity();
    private final UUID id = UUID.randomUUID();
    private final StackEntity stack = new StackEntity();
    private final CreateStackUseCase create = new CreateStackUseCase();
    private final GetStackUseCase get = new GetStackUseCase();
    private final ListStacksUseCase list = new ListStacksUseCase();
    private final UpdateStackUseCase update = new UpdateStackUseCase();
    private final DeleteStackUseCase delete = new DeleteStackUseCase();

    @BeforeEach
    void setUp() {
        user.setId(UUID.randomUUID());
        user.setName("User");
        user.setEmail("user@example.com");
        stack.setId(id);
        stack.setName("Java");
        stack.setUser(user);
        stack.setCreatedAt(LocalDateTime.of(2026, 1, 1, 12, 0));
        stack.setUpdatedAt(LocalDateTime.of(2026, 1, 2, 12, 0));
        for (Object useCase : List.of(create, get, list, update, delete)) {
            ReflectionTestUtils.setField(useCase, "stackRepository", repository);
        }
        ReflectionTestUtils.setField(create, "userRepository", userRepository);
    }

    @Test
    void createsStackForExistingUser() {
        when(userRepository.findById(user.getId())).thenReturn(Optional.of(user));
        when(repository.save(any(StackEntity.class))).thenReturn(stack);

        var result = create.execute(user, new CreateStackRequestDTO("Java"));

        assertEquals(new CreateStackResponseDTO(id, "Java",
                new UserSummaryDTO(user.getId(), user.getName(), user.getEmail()),
                stack.getCreatedAt(), stack.getUpdatedAt()), result);
        verify(repository).findByNameAndUser("Java", user);
        verify(repository).save(argThat(created -> created.getId() == null
                && created.getName().equals("Java") && created.getUser() == user));
    }

    @Test
    void createRejectsDuplicateNameForUser() {
        when(userRepository.findById(user.getId())).thenReturn(Optional.of(user));
        when(repository.findByNameAndUser("Java", user)).thenReturn(stack);

        assertThrows(StackAlreadyExistsException.class,
                () -> create.execute(user, new CreateStackRequestDTO("Java")));
        verify(repository, never()).save(any());
    }

    @Test
    void createRejectsMissingUser() {
        when(userRepository.findById(user.getId())).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class,
                () -> create.execute(user, new CreateStackRequestDTO("Java")));
        verifyNoInteractions(repository);
    }

    @Test
    void getsOnlyStackOwnedByUser() {
        when(repository.findByIdAndUserId(id, user.getId())).thenReturn(Optional.of(stack));

        var result = get.execute(user, new GetStackRequestDTO(id));

        assertEquals(new GetStackResponseDTO(id, "Java",
                new UserSummaryDTO(user.getId(), user.getName(), user.getEmail()),
                stack.getCreatedAt(), stack.getUpdatedAt()), result);
        verify(repository).findByIdAndUserId(id, user.getId());
    }

    @Test
    void listsOnlyAuthenticatedUsersStacksIncludingEmptyList() {
        when(repository.findAllByUserId(user.getId())).thenReturn(List.of(stack), List.of());

        assertEquals(new GetStackResponseDTO(id, "Java",
                        new UserSummaryDTO(user.getId(), user.getName(), user.getEmail()),
                        stack.getCreatedAt(), stack.getUpdatedAt()),
                list.execute(user).stacks().get(0));
        assertTrue(list.execute(user).stacks().isEmpty());
        verify(repository, times(2)).findAllByUserId(user.getId());
    }

    @Test
    void updatesOwnedStackAndAllowsKeepingItsName() {
        when(repository.findByIdAndUserId(id, user.getId())).thenReturn(Optional.of(stack));
        when(repository.saveAndFlush(stack)).thenReturn(stack);

        assertEquals(new UpdateStackResponseDTO(id, "Kotlin",
                        new UserSummaryDTO(user.getId(), user.getName(), user.getEmail()),
                        stack.getCreatedAt(), stack.getUpdatedAt()),
                update.execute(user, id, new UpdateStackRequestDTO("Kotlin")));
        assertEquals("Kotlin", update.execute(user, id, new UpdateStackRequestDTO("Kotlin")).name());
        verify(repository, times(2)).existsByNameAndIdNot("Kotlin", id);
    }

    @Test
    void rejectsNameAlreadyUsedByAnotherStack() {
        when(repository.findByIdAndUserId(id, user.getId())).thenReturn(Optional.of(stack));
        when(repository.existsByNameAndIdNot("Kotlin", id)).thenReturn(true);

        assertThrows(StackAlreadyExistsException.class,
                () -> update.execute(user, id, new UpdateStackRequestDTO("Kotlin")));
        assertEquals("Java", stack.getName());
        verify(repository, never()).saveAndFlush(any());
    }

    @Test
    void deletesOwnedStack() {
        when(repository.findByIdAndUserId(id, user.getId())).thenReturn(Optional.of(stack));

        delete.execute(user, new DeleteStackRequestDTO(id));
        verify(repository).delete(stack);
    }

    @Test
    void missingOrOtherUsersStackIsNotAccessibleOrModified() {
        when(repository.findByIdAndUserId(id, user.getId())).thenReturn(Optional.empty());

        assertThrows(StackNotFoundException.class, () -> get.execute(user, new GetStackRequestDTO(id)));
        assertThrows(StackNotFoundException.class,
                () -> update.execute(user, id, new UpdateStackRequestDTO("Kotlin")));
        assertThrows(StackNotFoundException.class, () -> delete.execute(user, new DeleteStackRequestDTO(id)));
        verify(repository, never()).existsByNameAndIdNot(any(), any());
        verify(repository, never()).saveAndFlush(any());
        verify(repository, never()).delete(any());
    }
}
