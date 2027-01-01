package br.com.guilhermemessias.devsnapbackend.modules.stacks.services;

import br.com.guilhermemessias.devsnapbackend.exceptions.StackNotFoundException;
import br.com.guilhermemessias.devsnapbackend.modules.stacks.StackEntity;
import br.com.guilhermemessias.devsnapbackend.modules.stacks.dtos.request.GetStackRequestDTO;
import br.com.guilhermemessias.devsnapbackend.modules.stacks.dtos.response.GetStackResponseDTO;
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
import static org.mockito.Mockito.*;

class GetStackUseCaseTest {
    private final StackRepository repository = mock(StackRepository.class);
    private final GetStackUseCase useCase = new GetStackUseCase();
    private final UserEntity user = new UserEntity();
    private final UUID id = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        user.setId(UUID.randomUUID());
        user.setName("User");
        user.setEmail("user@example.com");
        ReflectionTestUtils.setField(useCase, "stackRepository", repository);
    }

    @Test
    void getsOnlyStackOwnedByUser() {
        StackEntity stack = new StackEntity();
        stack.setId(id);
        stack.setName("Java");
        stack.setUser(user);
        stack.setCreatedAt(LocalDateTime.of(2026, 1, 1, 12, 0));
        stack.setUpdatedAt(LocalDateTime.of(2026, 1, 2, 12, 0));
        when(repository.findByIdAndUserId(id, user.getId())).thenReturn(Optional.of(stack));

        assertEquals(new GetStackResponseDTO(id, "Java",
                        new UserSummaryDTO(user.getId(), user.getName(), user.getEmail()),
                        stack.getCreatedAt(), stack.getUpdatedAt()),
                useCase.execute(user, new GetStackRequestDTO(id)));
        verify(repository).findByIdAndUserId(id, user.getId());
    }

    @Test
    void missingOrOtherUsersStackIsNotAccessible() {
        when(repository.findByIdAndUserId(id, user.getId())).thenReturn(Optional.empty());

        assertThrows(StackNotFoundException.class, () -> useCase.execute(user, new GetStackRequestDTO(id)));
        verify(repository).findByIdAndUserId(id, user.getId());
    }
}
