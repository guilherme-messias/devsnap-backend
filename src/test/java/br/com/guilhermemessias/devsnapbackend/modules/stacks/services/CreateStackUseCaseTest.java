package br.com.guilhermemessias.devsnapbackend.modules.stacks.services;

import br.com.guilhermemessias.devsnapbackend.exceptions.StackAlreadyExistsException;
import br.com.guilhermemessias.devsnapbackend.exceptions.UserNotFoundException;
import br.com.guilhermemessias.devsnapbackend.modules.stacks.StackEntity;
import br.com.guilhermemessias.devsnapbackend.modules.stacks.dtos.request.CreateStackRequestDTO;
import br.com.guilhermemessias.devsnapbackend.modules.stacks.dtos.response.CreateStackResponseDTO;
import br.com.guilhermemessias.devsnapbackend.modules.stacks.dtos.response.UserSummaryDTO;
import br.com.guilhermemessias.devsnapbackend.modules.stacks.repository.StackRepository;
import br.com.guilhermemessias.devsnapbackend.modules.users.UserEntity;
import br.com.guilhermemessias.devsnapbackend.modules.users.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class CreateStackUseCaseTest {
    private final StackRepository repository = mock(StackRepository.class);
    private final UserRepository userRepository = mock(UserRepository.class);
    private final UserEntity user = new UserEntity();
    private final UUID id = UUID.randomUUID();
    private final StackEntity stack = new StackEntity();
    private final CreateStackUseCase create = new CreateStackUseCase();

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
        ReflectionTestUtils.setField(create, "stackRepository", repository);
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

}
