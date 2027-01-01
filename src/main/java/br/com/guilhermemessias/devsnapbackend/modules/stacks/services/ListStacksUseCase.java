package br.com.guilhermemessias.devsnapbackend.modules.stacks.services;

import br.com.guilhermemessias.devsnapbackend.modules.stacks.dtos.response.GetStackResponseDTO;
import br.com.guilhermemessias.devsnapbackend.modules.stacks.dtos.response.ListStacksResponseDTO;
import br.com.guilhermemessias.devsnapbackend.modules.stacks.dtos.response.UserSummaryDTO;
import br.com.guilhermemessias.devsnapbackend.modules.stacks.repository.StackRepository;
import br.com.guilhermemessias.devsnapbackend.modules.users.UserEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ListStacksUseCase {
    @Autowired
    private StackRepository stackRepository;

    @Transactional(readOnly = true)
    public ListStacksResponseDTO execute(UserEntity user) {
        return new ListStacksResponseDTO(stackRepository.findAllByUserId(user.getId()).stream()
                .map(stack -> {
                    UserEntity stackUser = stack.getUser();
                    return new GetStackResponseDTO(stack.getId(), stack.getName(),
                            new UserSummaryDTO(stackUser.getId(), stackUser.getName(), stackUser.getEmail()),
                            stack.getCreatedAt(), stack.getUpdatedAt());
                }).toList());
    }
}
