package br.com.guilhermemessias.devsnapbackend.modules.users.services;

import br.com.guilhermemessias.devsnapbackend.modules.users.UserEntity;
import br.com.guilhermemessias.devsnapbackend.modules.users.dtos.response.GetCurrentUserResponseDTO;
import org.springframework.stereotype.Service;

@Service
public class GetCurrentUserUseCase {
    public GetCurrentUserResponseDTO execute(UserEntity user) {
        return new GetCurrentUserResponseDTO(user.getId(), user.getName(), user.getEmail(), user.getRole(),
                user.getCreatedAt(), user.getUpdatedAt());
    }
}
