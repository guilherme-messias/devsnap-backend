package br.com.guilhermemessias.devsnapbackend.modules.stacks.dtos.response;

import java.time.LocalDateTime;
import java.util.UUID;

public record CreateStackResponseDTO(
        UUID id,
        String name,
        UserSummaryDTO user,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}
