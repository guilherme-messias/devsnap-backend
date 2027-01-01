package br.com.guilhermemessias.devsnapbackend.modules.stacks.services;

import br.com.guilhermemessias.devsnapbackend.exceptions.StackNotFoundException;
import br.com.guilhermemessias.devsnapbackend.modules.stacks.StackEntity;
import br.com.guilhermemessias.devsnapbackend.modules.stacks.dtos.request.DeleteStackRequestDTO;
import br.com.guilhermemessias.devsnapbackend.modules.stacks.repository.StackRepository;
import br.com.guilhermemessias.devsnapbackend.modules.users.UserEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class DeleteStackUseCaseTest {
    private final StackRepository repository = mock(StackRepository.class);
    private final DeleteStackUseCase useCase = new DeleteStackUseCase();
    private final UserEntity user = new UserEntity();
    private final UUID id = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        user.setId(UUID.randomUUID());
        ReflectionTestUtils.setField(useCase, "stackRepository", repository);
    }

    @Test
    void deletesOwnedStack() {
        StackEntity stack = new StackEntity();
        stack.setId(id);
        stack.setUser(user);
        when(repository.findByIdAndUserId(id, user.getId())).thenReturn(Optional.of(stack));

        useCase.execute(user, new DeleteStackRequestDTO(id));
        verify(repository).delete(stack);
    }

    @Test
    void missingOrOtherUsersStackIsNotDeleted() {
        when(repository.findByIdAndUserId(id, user.getId())).thenReturn(Optional.empty());

        assertThrows(StackNotFoundException.class, () -> useCase.execute(user, new DeleteStackRequestDTO(id)));
        verify(repository, never()).delete(any());
    }
}
