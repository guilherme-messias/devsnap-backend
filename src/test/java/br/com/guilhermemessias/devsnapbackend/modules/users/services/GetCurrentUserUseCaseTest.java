package br.com.guilhermemessias.devsnapbackend.modules.users.services;

import br.com.guilhermemessias.devsnapbackend.modules.users.UserEntity;
import br.com.guilhermemessias.devsnapbackend.modules.users.dtos.response.GetCurrentUserResponseDTO;
import br.com.guilhermemessias.devsnapbackend.modules.users.enums.Role;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GetCurrentUserUseCaseTest {
    private final GetCurrentUserUseCase useCase = new GetCurrentUserUseCase();

    @Test
    void returnsProfileFieldsFromAuthenticatedUser() {
        UserEntity user = new UserEntity();
        UUID id = UUID.randomUUID();
        LocalDateTime createdAt = LocalDateTime.of(2026, 1, 1, 12, 0);
        LocalDateTime updatedAt = LocalDateTime.of(2026, 1, 2, 12, 0);
        user.setId(id);
        user.setName("User");
        user.setEmail("user@example.com");
        user.setRole(Role.ROLE_USER);
        user.setPasswordHash("sensitive-password-hash");
        user.setHashedRefreshToken("sensitive-refresh-token-hash");
        user.setCreatedAt(createdAt);
        user.setUpdatedAt(updatedAt);

        assertEquals(new GetCurrentUserResponseDTO(id, "User", "user@example.com", Role.ROLE_USER,
                createdAt, updatedAt), useCase.execute(user));
    }
}
