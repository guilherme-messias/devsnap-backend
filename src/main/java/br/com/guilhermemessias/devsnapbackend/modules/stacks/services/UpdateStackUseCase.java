package br.com.guilhermemessias.devsnapbackend.modules.stacks.services;

import br.com.guilhermemessias.devsnapbackend.exceptions.StackAlreadyExistsException;
import br.com.guilhermemessias.devsnapbackend.exceptions.StackNotFoundException;
import br.com.guilhermemessias.devsnapbackend.modules.stacks.StackEntity;
import br.com.guilhermemessias.devsnapbackend.modules.stacks.dtos.request.UpdateStackRequestDTO;
import br.com.guilhermemessias.devsnapbackend.modules.stacks.dtos.response.UpdateStackResponseDTO;
import br.com.guilhermemessias.devsnapbackend.modules.stacks.dtos.response.UserSummaryDTO;
import br.com.guilhermemessias.devsnapbackend.modules.stacks.repository.StackRepository;
import br.com.guilhermemessias.devsnapbackend.modules.users.UserEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class UpdateStackUseCase {
    @Autowired
    private StackRepository stackRepository;

    @Transactional
    public UpdateStackResponseDTO execute(UserEntity user, UUID id, UpdateStackRequestDTO request) {
        StackEntity stack = stackRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new StackNotFoundException("Stack not found with id: " + id));
        if (stackRepository.existsByNameAndIdNot(request.name(), id)) {
            throw new StackAlreadyExistsException("Stack with name: " + request.name() + " already exists");
        }
        stack.setName(request.name());
        StackEntity updatedStack = stackRepository.saveAndFlush(stack);
        UserEntity stackUser = updatedStack.getUser();
        return new UpdateStackResponseDTO(updatedStack.getId(), updatedStack.getName(),
                new UserSummaryDTO(stackUser.getId(), stackUser.getName(), stackUser.getEmail()),
                updatedStack.getCreatedAt(), updatedStack.getUpdatedAt());
    }
}
