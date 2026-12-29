package br.com.guilhermemessias.devsnapbackend.modules.auth.services;

import br.com.guilhermemessias.devsnapbackend.exceptions.InvalidRefreshTokenException;
import br.com.guilhermemessias.devsnapbackend.infrastructure.security.Sha256Service;
import br.com.guilhermemessias.devsnapbackend.infrastructure.security.TokenService;
import br.com.guilhermemessias.devsnapbackend.infrastructure.security.dtos.TokenPair;
import br.com.guilhermemessias.devsnapbackend.modules.auth.dtos.request.RefreshUserTokenRequestDTO;
import br.com.guilhermemessias.devsnapbackend.modules.auth.dtos.response.RefreshUserTokenResponseDTO;
import br.com.guilhermemessias.devsnapbackend.modules.users.UserEntity;
import br.com.guilhermemessias.devsnapbackend.modules.users.repository.UserRepository;
import com.auth0.jwt.interfaces.DecodedJWT;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Slf4j
@Service
public class RefreshUserTokenUseCase {
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TokenService tokenService;

    @Autowired
    private Sha256Service sha256Service;

    @Value("${api.security.jwt.access-token-expiration}")
    private long accessTokenExpiration;

    public RefreshUserTokenResponseDTO execute(RefreshUserTokenRequestDTO request) {
        log.debug("Refreshing token");

        DecodedJWT decodedJWT = tokenService.validateRefreshToken(request.refreshToken());
        String subject = decodedJWT.getSubject();

        if (subject == null) {
            throw new InvalidRefreshTokenException("Invalid refresh token");
        }

        UUID userId;
        try {
            userId = UUID.fromString(subject);
        } catch (IllegalArgumentException exception) {
            throw new InvalidRefreshTokenException("Invalid refresh token", exception);
        }

        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new InvalidRefreshTokenException("Invalid refresh token"));

        String hashedRefreshToken = sha256Service.hash(request.refreshToken());
        if (!hashedRefreshToken.equals(user.getHashedRefreshToken())) {
            log.debug("Invalid refresh token for user with ID: {}", userId);
            throw new InvalidRefreshTokenException("Invalid refresh token");
        }

        TokenPair token = tokenService.generateTokenPair(user);

        String newHashedRefreshToken = sha256Service.hash(token.refreshToken());
        user.setHashedRefreshToken(newHashedRefreshToken);
        userRepository.save(user);

        log.debug("Generated new token for user with ID: {}", userId);
        return new RefreshUserTokenResponseDTO(token.accessToken(), "Bearer", accessTokenExpiration,
                token.refreshToken());
    }
}
