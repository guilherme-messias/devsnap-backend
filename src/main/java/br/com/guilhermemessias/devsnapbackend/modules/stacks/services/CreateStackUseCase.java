package br.com.guilhermemessias.devsnapbackend.modules.stacks.services;

import br.com.guilhermemessias.devsnapbackend.exceptions.StackAlreadyExistsException;
import br.com.guilhermemessias.devsnapbackend.exceptions.UserNotFoundException;
import br.com.guilhermemessias.devsnapbackend.modules.stacks.StackEntity;
import br.com.guilhermemessias.devsnapbackend.modules.stacks.dtos.request.CreateStackRequestDTO;
import br.com.guilhermemessias.devsnapbackend.modules.stacks.dtos.response.CreateStackResponseDTO;
import br.com.guilhermemessias.devsnapbackend.modules.stacks.dtos.response.UserSummaryDTO;
import br.com.guilhermemessias.devsnapbackend.modules.stacks.repository.StackRepository;
import br.com.guilhermemessias.devsnapbackend.modules.users.UserEntity;
import br.com.guilhermemessias.devsnapbackend.modules.users.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class CreateStackUseCase {
    @Autowired
    private StackRepository stackRepository;

    @Autowired
    private UserRepository userRepository;

    public CreateStackResponseDTO execute(UserEntity user, CreateStackRequestDTO request) {
        log.info("Creating stack with name: {}", request.name());

        log.info("Searching for user with id: {}", user.getId());

        UserEntity existingUser = userRepository.findById(user.getId()).orElseThrow(
                () -> new UserNotFoundException("User not found with id: " + user.getId())
        );

        log.info("User found: {}, searching for existing stack with name: {}", existingUser.getId(), request.name());

        StackEntity existingStack = stackRepository.findByNameAndUser(request.name(), existingUser);

        if (existingStack != null) {
            log.warn("Stack with name: {} already exists for user: {}", request.name(), existingUser.getId());
            throw new StackAlreadyExistsException("Stack with name: " + request.name() + " already exists for user: "
                    + existingUser.getId());
        }

        log.info("No existing stack found with name: {}, creating new stack", request.name());

        StackEntity newStack = new StackEntity();
        newStack.setName(request.name());
        newStack.setUser(existingUser);
        StackEntity stack = stackRepository.save(newStack);
        log.info("Stack created with id: {}", stack.getId());

        return new CreateStackResponseDTO(stack.getId(), stack.getName(), new UserSummaryDTO(existingUser.getId(),
                existingUser.getName(), existingUser.getEmail()), stack.getCreatedAt(), stack.getUpdatedAt());
    }
}
