package br.com.guilhermemessias.devsnapbackend.modules.auth.services;

import br.com.guilhermemessias.devsnapbackend.exceptions.UserNotFoundException;
import br.com.guilhermemessias.devsnapbackend.modules.users.UserEntity;
import br.com.guilhermemessias.devsnapbackend.modules.users.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.Authentication;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;

class LogoutUserUseCaseTest {
    @Test
    void clearsRefreshTokenForExistingUser() {
        UserRepository userRepository = mock(UserRepository.class);
        Authentication authentication = mock(Authentication.class);
        LogoutUserUseCase useCase = new LogoutUserUseCase();
        ReflectionTestUtils.setField(useCase, "userRepository", userRepository);
        UserEntity user = new UserEntity();
        user.setHashedRefreshToken("refresh-hash");
        when(authentication.getName()).thenReturn("user@example.com");
        when(userRepository.findByEmail("user@example.com")).thenReturn(List.of(user));

        useCase.execute(authentication);

        assertNull(user.getHashedRefreshToken());
        verify(userRepository).save(user);
    }

    @Test
    void throwsUserNotFoundWhenUserDoesNotExist() {
        UserRepository userRepository = mock(UserRepository.class);
        Authentication authentication = mock(Authentication.class);
        LogoutUserUseCase useCase = new LogoutUserUseCase();
        ReflectionTestUtils.setField(useCase, "userRepository", userRepository);
        when(authentication.getName()).thenReturn("user@example.com");
        when(userRepository.findByEmail("user@example.com")).thenReturn(List.of());

        assertThrows(UserNotFoundException.class, () -> useCase.execute(authentication));
        verify(userRepository, never()).save(any());
    }
}
