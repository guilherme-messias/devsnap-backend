package br.com.guilhermemessias.devsnapbackend.modules.auth.dtos.response;

public record AuthenticateUserResponseDTO(String accessToken, String tokenType, Long expiresIn, String refreshToken) {
}
