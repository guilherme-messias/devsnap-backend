package br.com.guilhermemessias.devsnapbackend.modules.users.dtos.response;

import br.com.guilhermemessias.devsnapbackend.modules.users.enums.Role;

import java.time.LocalDateTime;
import java.util.UUID;

public record GetCurrentUserResponseDTO(UUID id, String name, String email, Role role, LocalDateTime createdAt,
                                        LocalDateTime updatedAt) {
}
