package br.com.guilhermemessias.devsnapbackend.modules.stacks.services;

import br.com.guilhermemessias.devsnapbackend.exceptions.StackAlreadyExistsException;
import br.com.guilhermemessias.devsnapbackend.exceptions.StackNotFoundException;
import br.com.guilhermemessias.devsnapbackend.modules.stacks.StackEntity;
import br.com.guilhermemessias.devsnapbackend.modules.stacks.dtos.request.UpdateStackRequestDTO;
import br.com.guilhermemessias.devsnapbackend.modules.stacks.dtos.response.UpdateStackResponseDTO;
import br.com.guilhermemessias.devsnapbackend.modules.stacks.dtos.response.UserSummaryDTO;
import br.com.guilhermemessias.devsnapbackend.modules.stacks.repository.StackRepository;
import br.com.guilhermemessias.devsnapbackend.modules.users.UserEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class UpdateStackUseCaseTest {
    private final StackRepository repository = mock(StackRepository.class);
    private final UpdateStackUseCase useCase = new UpdateStackUseCase();
    private final UserEntity user = new UserEntity();
    private final UUID id = UUID.randomUUID();
    private final StackEntity stack = new StackEntity();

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
        ReflectionTestUtils.setField(useCase, "stackRepository", repository);
    }

    @Test
    void updatesOwnedStackAndAllowsKeepingItsName() {
        when(repository.findByIdAndUserId(id, user.getId())).thenReturn(Optional.of(stack));
        when(repository.saveAndFlush(stack)).thenReturn(stack);

        assertEquals(new UpdateStackResponseDTO(id, "Kotlin",
                        new UserSummaryDTO(user.getId(), user.getName(), user.getEmail()),
                        stack.getCreatedAt(), stack.getUpdatedAt()),
                useCase.execute(user, id, new UpdateStackRequestDTO("Kotlin")));
        assertEquals("Kotlin", useCase.execute(user, id, new UpdateStackRequestDTO("Kotlin")).name());
        verify(repository, times(2)).existsByNameAndIdNot("Kotlin", id);
    }

    @Test
    void rejectsNameAlreadyUsedByAnotherStack() {
        when(repository.findByIdAndUserId(id, user.getId())).thenReturn(Optional.of(stack));
        when(repository.existsByNameAndIdNot("Kotlin", id)).thenReturn(true);

        assertThrows(StackAlreadyExistsException.class,
                () -> useCase.execute(user, id, new UpdateStackRequestDTO("Kotlin")));
        assertEquals("Java", stack.getName());
        verify(repository, never()).saveAndFlush(any());
    }

    @Test
    void missingOrOtherUsersStackIsNotModified() {
        when(repository.findByIdAndUserId(id, user.getId())).thenReturn(Optional.empty());

        assertThrows(StackNotFoundException.class,
                () -> useCase.execute(user, id, new UpdateStackRequestDTO("Kotlin")));
        verify(repository, never()).existsByNameAndIdNot(any(), any());
        verify(repository, never()).saveAndFlush(any());
    }
}
