package br.com.guilhermemessias.devsnapbackend.modules.stacks.services;

import br.com.guilhermemessias.devsnapbackend.exceptions.StackNotFoundException;
import br.com.guilhermemessias.devsnapbackend.modules.stacks.StackEntity;
import br.com.guilhermemessias.devsnapbackend.modules.stacks.dtos.request.GetStackRequestDTO;
import br.com.guilhermemessias.devsnapbackend.modules.stacks.dtos.response.GetStackResponseDTO;
import br.com.guilhermemessias.devsnapbackend.modules.stacks.dtos.response.UserSummaryDTO;
import br.com.guilhermemessias.devsnapbackend.modules.stacks.repository.StackRepository;
import br.com.guilhermemessias.devsnapbackend.modules.users.UserEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GetStackUseCase {
    @Autowired
    private StackRepository stackRepository;

    @Transactional(readOnly = true)
    public GetStackResponseDTO execute(UserEntity user, GetStackRequestDTO request) {
        StackEntity stack = stackRepository.findByIdAndUserId(request.id(), user.getId())
                .orElseThrow(() -> new StackNotFoundException("Stack not found with id: " + request.id()));
        UserEntity stackUser = stack.getUser();
        return new GetStackResponseDTO(stack.getId(), stack.getName(),
                new UserSummaryDTO(stackUser.getId(), stackUser.getName(), stackUser.getEmail()),
                stack.getCreatedAt(), stack.getUpdatedAt());
    }
}
