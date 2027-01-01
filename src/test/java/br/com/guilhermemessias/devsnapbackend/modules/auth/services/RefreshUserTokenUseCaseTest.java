package br.com.guilhermemessias.devsnapbackend.modules.auth.services;

import br.com.guilhermemessias.devsnapbackend.exceptions.InvalidRefreshTokenException;
import br.com.guilhermemessias.devsnapbackend.infrastructure.security.Sha256Service;
import br.com.guilhermemessias.devsnapbackend.infrastructure.security.TokenService;
import br.com.guilhermemessias.devsnapbackend.infrastructure.security.dtos.TokenPair;
import br.com.guilhermemessias.devsnapbackend.modules.auth.dtos.request.RefreshUserTokenRequestDTO;
import br.com.guilhermemessias.devsnapbackend.modules.users.UserEntity;
import br.com.guilhermemessias.devsnapbackend.modules.users.repository.UserRepository;
import com.auth0.jwt.interfaces.DecodedJWT;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class RefreshUserTokenUseCaseTest {
    @Test
    void refreshesTokenForValidatedSubject() {
        UserRepository repository = mock(UserRepository.class);
        TokenService tokenService = mock(TokenService.class);
        Sha256Service sha256Service = mock(Sha256Service.class);
        RefreshUserTokenUseCase useCase = new RefreshUserTokenUseCase();
        ReflectionTestUtils.setField(useCase, "userRepository", repository);
        ReflectionTestUtils.setField(useCase, "tokenService", tokenService);
        ReflectionTestUtils.setField(useCase, "sha256Service", sha256Service);
        ReflectionTestUtils.setField(useCase, "accessTokenExpiration", 900L);
        UUID userId = UUID.randomUUID();
        DecodedJWT decoded = mock(DecodedJWT.class);
        when(decoded.getSubject()).thenReturn(userId.toString());
        when(tokenService.validateRefreshToken("old")).thenReturn(decoded);
        UserEntity user = new UserEntity();
        user.setHashedRefreshToken("old-hash");
        when(repository.findById(userId)).thenReturn(Optional.of(user));
        when(sha256Service.hash("old")).thenReturn("old-hash");
        when(tokenService.generateTokenPair(user)).thenReturn(new TokenPair("access", "new"));
        when(sha256Service.hash("new")).thenReturn("new-hash");

        var response = useCase.execute(new RefreshUserTokenRequestDTO("old"));

        assertEquals("access", response.accessToken());
        assertEquals("new", response.refreshToken());
        assertEquals("new-hash", user.getHashedRefreshToken());
        verify(repository).save(user);
    }

    @Test
    void rejectsInvalidSubjectBeforeLookingUpUser() {
        UserRepository repository = mock(UserRepository.class);
        TokenService tokenService = mock(TokenService.class);
        RefreshUserTokenUseCase useCase = new RefreshUserTokenUseCase();
        ReflectionTestUtils.setField(useCase, "userRepository", repository);
        ReflectionTestUtils.setField(useCase, "tokenService", tokenService);
        DecodedJWT decoded = mock(DecodedJWT.class);
        when(tokenService.validateRefreshToken("token")).thenReturn(decoded);

        assertThrows(InvalidRefreshTokenException.class, () -> useCase.execute(new RefreshUserTokenRequestDTO("token")));
        when(decoded.getSubject()).thenReturn("not-a-uuid");
        assertThrows(InvalidRefreshTokenException.class, () -> useCase.execute(new RefreshUserTokenRequestDTO("token")));
        verifyNoInteractions(repository);
    }
}
