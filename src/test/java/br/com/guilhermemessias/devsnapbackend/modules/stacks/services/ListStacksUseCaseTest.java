package br.com.guilhermemessias.devsnapbackend.modules.stacks.services;

import br.com.guilhermemessias.devsnapbackend.modules.stacks.StackEntity;
import br.com.guilhermemessias.devsnapbackend.modules.stacks.dtos.response.GetStackResponseDTO;
import br.com.guilhermemessias.devsnapbackend.modules.stacks.dtos.response.UserSummaryDTO;
import br.com.guilhermemessias.devsnapbackend.modules.stacks.repository.StackRepository;
import br.com.guilhermemessias.devsnapbackend.modules.users.UserEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ListStacksUseCaseTest {
    private final StackRepository repository = mock(StackRepository.class);
    private final ListStacksUseCase useCase = new ListStacksUseCase();

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(useCase, "stackRepository", repository);
    }

    @Test
    void listsOnlyAuthenticatedUsersStacksIncludingEmptyList() {
        UserEntity user = new UserEntity();
        user.setId(UUID.randomUUID());
        user.setName("User");
        user.setEmail("user@example.com");
        StackEntity stack = new StackEntity();
        UUID id = UUID.randomUUID();
        stack.setId(id);
        stack.setName("Java");
        stack.setUser(user);
        stack.setCreatedAt(LocalDateTime.of(2026, 1, 1, 12, 0));
        stack.setUpdatedAt(LocalDateTime.of(2026, 1, 2, 12, 0));
        when(repository.findAllByUserId(user.getId())).thenReturn(List.of(stack), List.of());

        assertEquals(new GetStackResponseDTO(id, "Java",
                        new UserSummaryDTO(user.getId(), user.getName(), user.getEmail()),
                        stack.getCreatedAt(), stack.getUpdatedAt()),
                useCase.execute(user).stacks().get(0));
        assertTrue(useCase.execute(user).stacks().isEmpty());
        verify(repository, times(2)).findAllByUserId(user.getId());
    }
}
