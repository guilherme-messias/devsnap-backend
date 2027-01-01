package br.com.guilhermemessias.devsnapbackend.modules.stacks.dtos.response;

import java.util.List;

public record ListStacksResponseDTO(List<GetStackResponseDTO> stacks) {}
