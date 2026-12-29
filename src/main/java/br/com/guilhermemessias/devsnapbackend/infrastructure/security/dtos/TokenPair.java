package br.com.guilhermemessias.devsnapbackend.infrastructure.security.dtos;

public record TokenPair(String accessToken, String refreshToken) {
}
