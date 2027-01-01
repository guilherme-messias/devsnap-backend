package br.com.guilhermemessias.devsnapbackend.infrastructure.security;

import br.com.guilhermemessias.devsnapbackend.exceptions.InvalidRefreshTokenException;
import br.com.guilhermemessias.devsnapbackend.exceptions.RefreshTokenExpiredException;
import br.com.guilhermemessias.devsnapbackend.modules.users.UserEntity;
import br.com.guilhermemessias.devsnapbackend.modules.users.enums.Role;
import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Date;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TokenServiceTest {
    private TokenService tokenService() {
        TokenService service = new TokenService();
        ReflectionTestUtils.setField(service, "rsaPublicKey", "test-secret");
        ReflectionTestUtils.setField(service, "acessTokenExpiration", 900L);
        ReflectionTestUtils.setField(service, "refreshTokenExpiration", 3600L);
        return service;
    }

    @Test
    void validatesGeneratedRefreshTokenAndRejectsAccessToken() {
        TokenService service = tokenService();
        UserEntity user = new UserEntity();
        user.setId(UUID.randomUUID());
        user.setRole(Role.ROLE_USER);
        var tokens = service.generateTokenPair(user);

        assertEquals(user.getId().toString(), service.validateRefreshToken(tokens.refreshToken()).getSubject());
        assertThrows(InvalidRefreshTokenException.class, () -> service.validateRefreshToken(tokens.accessToken()));
    }

    @Test
    void distinguishesExpiredTokensFromInvalidSignatures() {
        TokenService service = tokenService();
        String expired = JWT.create().withIssuer("devsnap").withClaim("tokenType", "refresh")
                .withExpiresAt(new Date(System.currentTimeMillis() - 60000))
                .sign(Algorithm.HMAC256("test-secret"));
        String wrongSignature = JWT.create().withIssuer("devsnap").withClaim("tokenType", "refresh")
                .sign(Algorithm.HMAC256("another-secret"));

        assertThrows(RefreshTokenExpiredException.class, () -> service.validateRefreshToken(expired));
        assertThrows(InvalidRefreshTokenException.class, () -> service.validateRefreshToken(wrongSignature));
        assertThrows(InvalidRefreshTokenException.class, () -> service.validateRefreshToken("invalid"));
    }
}
