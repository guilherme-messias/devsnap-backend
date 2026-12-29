package br.com.guilhermemessias.devsnapbackend.modules.auth.dtos.response;

public record RefreshUserTokenResponseDTO(String accessToken, String tokenType, Long expiresIn, String refreshToken) {
}
