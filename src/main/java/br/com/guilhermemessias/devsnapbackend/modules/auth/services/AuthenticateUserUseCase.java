package br.com.guilhermemessias.devsnapbackend.modules.auth.services;

import br.com.guilhermemessias.devsnapbackend.exceptions.AccessDeniedException;
import br.com.guilhermemessias.devsnapbackend.infrastructure.security.Sha256Service;
import br.com.guilhermemessias.devsnapbackend.infrastructure.security.TokenService;
import br.com.guilhermemessias.devsnapbackend.infrastructure.security.dtos.TokenPair;
import br.com.guilhermemessias.devsnapbackend.modules.auth.dtos.request.AuthenticateUserRequestDTO;
import br.com.guilhermemessias.devsnapbackend.modules.auth.dtos.response.AuthenticateUserResponseDTO;
import br.com.guilhermemessias.devsnapbackend.modules.users.UserEntity;
import br.com.guilhermemessias.devsnapbackend.modules.users.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class AuthenticateUserUseCase {
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private TokenService tokenService;

    @Autowired
    private Sha256Service sha256Service;

    @Value("${api.security.jwt.access-token-expiration}")
    private long acessTokenExpiration;

    public AuthenticateUserResponseDTO execute(AuthenticateUserRequestDTO request) {
        log.debug("Authenticating user with email: {}", request.email());
        UserEntity user = userRepository.findByEmail(request.email()).stream()
                .findFirst()
                .orElseThrow(() -> new AccessDeniedException("User or password is incorrect"));

        boolean isPasswordValid = passwordEncoder.matches(request.password(), user.getPasswordHash());

        if (!isPasswordValid) {
            log.debug("Invalid password for user with email: {}", request.email());
            throw new AccessDeniedException("User or password is incorrect");
        }

        TokenPair token = tokenService.generateTokenPair(user);

        String hashedRefreshToken = sha256Service.hash(token.refreshToken());
        user.setHashedRefreshToken(hashedRefreshToken);
        userRepository.save(user);

        log.debug("Generated token for user with email: {}", request.email());
        return new AuthenticateUserResponseDTO(token.accessToken(), "Bearer", acessTokenExpiration,
                token.refreshToken());
    }
}
