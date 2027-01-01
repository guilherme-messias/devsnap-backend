package br.com.guilhermemessias.devsnapbackend.modules.stacks.dtos.request;

import jakarta.validation.constraints.NotBlank;

public record CreateStackRequestDTO(@NotBlank(message = "Name is required") String name) {
}
