package br.com.guilhermemessias.devsnapbackend.modules.auth.services;

import br.com.guilhermemessias.devsnapbackend.infrastructure.security.Sha256Service;
import br.com.guilhermemessias.devsnapbackend.infrastructure.security.TokenService;
import br.com.guilhermemessias.devsnapbackend.infrastructure.security.dtos.TokenPair;
import br.com.guilhermemessias.devsnapbackend.modules.auth.dtos.request.AuthenticateUserRequestDTO;
import br.com.guilhermemessias.devsnapbackend.modules.users.UserEntity;
import br.com.guilhermemessias.devsnapbackend.modules.users.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AuthenticateUserUseCaseTest {
    @Test
    void returnsAccessTokenExpirationInSeconds() {
        UserRepository userRepository = mock(UserRepository.class);
        PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
        TokenService tokenService = mock(TokenService.class);
        Sha256Service sha256Service = mock(Sha256Service.class);
        AuthenticateUserUseCase useCase = new AuthenticateUserUseCase();
        ReflectionTestUtils.setField(useCase, "userRepository", userRepository);
        ReflectionTestUtils.setField(useCase, "passwordEncoder", passwordEncoder);
        ReflectionTestUtils.setField(useCase, "tokenService", tokenService);
        ReflectionTestUtils.setField(useCase, "sha256Service", sha256Service);
        ReflectionTestUtils.setField(useCase, "acessTokenExpiration", 900L);

        UserEntity user = new UserEntity();
        user.setPasswordHash("hash");
        when(userRepository.findByEmail("user@example.com")).thenReturn(List.of(user));
        when(passwordEncoder.matches("password", "hash")).thenReturn(true);
        when(tokenService.generateTokenPair(user)).thenReturn(new TokenPair("access", "refresh"));
        when(sha256Service.hash("refresh")).thenReturn("refresh-hash");

        var response = useCase.execute(new AuthenticateUserRequestDTO("user@example.com", "password"));

        assertEquals(900L, response.expiresIn());
    }
}
