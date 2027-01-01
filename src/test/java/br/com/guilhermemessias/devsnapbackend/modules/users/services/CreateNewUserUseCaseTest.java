package br.com.guilhermemessias.devsnapbackend.modules.users.services;

import br.com.guilhermemessias.devsnapbackend.exceptions.UserAlreadyExistsException;
import br.com.guilhermemessias.devsnapbackend.modules.users.UserEntity;
import br.com.guilhermemessias.devsnapbackend.modules.users.dtos.request.CreateNewUserRequestDTO;
import br.com.guilhermemessias.devsnapbackend.modules.users.dtos.response.CreateNewUserResponseDTO;
import br.com.guilhermemessias.devsnapbackend.modules.users.enums.Role;
import br.com.guilhermemessias.devsnapbackend.modules.users.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class CreateNewUserUseCaseTest {
    private final UserRepository repository = mock(UserRepository.class);
    private final PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
    private final CreateNewUserUseCase create = new CreateNewUserUseCase();
    private final CreateNewUserRequestDTO request =
            new CreateNewUserRequestDTO("User", "user@example.com", "Password1!");

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(create, "userRepository", repository);
        ReflectionTestUtils.setField(create, "passwordEncoder", passwordEncoder);
    }

    @Test
    void createsUserWithEncodedPasswordAndDefaultRole() {
        UUID id = UUID.randomUUID();
        LocalDateTime createdAt = LocalDateTime.of(2026, 1, 1, 12, 0);
        LocalDateTime updatedAt = LocalDateTime.of(2026, 1, 2, 12, 0);
        when(repository.findByEmail(request.email())).thenReturn(List.of());
        when(passwordEncoder.encode(request.password())).thenReturn("encoded-password");
        when(repository.save(any(UserEntity.class))).thenAnswer(invocation -> {
            UserEntity user = invocation.getArgument(0);
            user.setId(id);
            user.setCreatedAt(createdAt);
            user.setUpdatedAt(updatedAt);
            return user;
        });

        assertEquals(new CreateNewUserResponseDTO(id, request.name(), request.email(), Role.ROLE_USER,
                createdAt, updatedAt), create.execute(request));
        verify(repository).findByEmail(request.email());
        verify(passwordEncoder).encode(request.password());
        verify(repository).save(argThat(user -> user.getName().equals(request.name())
                && user.getEmail().equals(request.email())
                && user.getPasswordHash().equals("encoded-password")
                && user.getRole() == Role.ROLE_USER));
    }

    @Test
    void rejectsExistingEmailWithoutEncodingOrSaving() {
        when(repository.findByEmail(request.email())).thenReturn(List.of(new UserEntity()));

        assertThrows(UserAlreadyExistsException.class, () -> create.execute(request));
        verifyNoInteractions(passwordEncoder);
        verify(repository, never()).save(any());
    }

}
