package br.com.guilhermemessias.devsnapbackend.infrastructure.security;

import br.com.guilhermemessias.devsnapbackend.exceptions.InvalidRefreshTokenException;
import br.com.guilhermemessias.devsnapbackend.exceptions.RefreshTokenExpiredException;
import br.com.guilhermemessias.devsnapbackend.exceptions.TokenGenerationException;
import br.com.guilhermemessias.devsnapbackend.infrastructure.security.dtos.TokenPair;
import br.com.guilhermemessias.devsnapbackend.modules.users.UserEntity;
import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTCreationException;
import com.auth0.jwt.exceptions.TokenExpiredException;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
public class TokenService {
    @Value("${api.security.jwt.secret}")
    private String rsaPublicKey;

    @Value("${api.security.jwt.access-token-expiration}")
    private long acessTokenExpiration;

    @Value("${api.security.jwt.refresh-token-expiration}")
    private long refreshTokenExpiration;

    public TokenPair generateTokenPair(UserEntity user) {
        String accessToken = generateToken(user, acessTokenExpiration, "access");
        String refreshToken = generateToken(user, refreshTokenExpiration, "refresh");
        return new TokenPair(accessToken, refreshToken);
    }

    public DecodedJWT validateRefreshToken(String refreshToken) {
        try {
            return JWT.require(Algorithm.HMAC256(rsaPublicKey))
                    .withIssuer("devsnap")
                    .withClaim("tokenType", "refresh")
                    .build()
                    .verify(refreshToken);
        } catch (TokenExpiredException exception) {
            throw new RefreshTokenExpiredException("Refresh token has expired. Please log in again.", exception);
        } catch (JWTVerificationException exception) {
            throw new InvalidRefreshTokenException("Invalid refresh token", exception);
        }
    }


    private String generateToken(UserEntity user, long expirationSeconds, String tokenType) {
        try {
            Algorithm algorithm = Algorithm.HMAC256(rsaPublicKey);

            return JWT.create()
                    .withIssuer("devsnap")
                    .withSubject(user.getId().toString())
                    .withClaim("role", user.getRole().name())
                    .withClaim("tokenType", tokenType)
                    .withExpiresAt(new Date(System.currentTimeMillis() + expirationSeconds * 1000)) // expiration based on parameter
                    .sign(algorithm);
        } catch (JWTCreationException exception) {
            throw new TokenGenerationException("Error generating JWT token");

        }
    }
}
