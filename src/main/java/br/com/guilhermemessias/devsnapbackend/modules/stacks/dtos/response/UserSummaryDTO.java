package br.com.guilhermemessias.devsnapbackend.modules.stacks.dtos.response;

import java.util.UUID;

public record UserSummaryDTO(UUID id, String name, String email) {
}
