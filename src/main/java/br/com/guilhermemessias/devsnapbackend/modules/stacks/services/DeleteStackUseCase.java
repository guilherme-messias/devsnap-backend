package br.com.guilhermemessias.devsnapbackend.modules.stacks.services;

import br.com.guilhermemessias.devsnapbackend.exceptions.StackNotFoundException;
import br.com.guilhermemessias.devsnapbackend.modules.stacks.StackEntity;
import br.com.guilhermemessias.devsnapbackend.modules.stacks.dtos.request.DeleteStackRequestDTO;
import br.com.guilhermemessias.devsnapbackend.modules.stacks.repository.StackRepository;
import br.com.guilhermemessias.devsnapbackend.modules.users.UserEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DeleteStackUseCase {
    @Autowired
    private StackRepository stackRepository;

    @Transactional
    public void execute(UserEntity user, DeleteStackRequestDTO request) {
        StackEntity stack = stackRepository.findByIdAndUserId(request.id(), user.getId())
                .orElseThrow(() -> new StackNotFoundException("Stack not found with id: " + request.id()));
        stackRepository.delete(stack);
    }
}
