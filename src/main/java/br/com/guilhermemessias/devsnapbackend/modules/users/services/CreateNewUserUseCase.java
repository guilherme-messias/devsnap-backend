package br.com.guilhermemessias.devsnapbackend.modules.users.services;

import br.com.guilhermemessias.devsnapbackend.exceptions.UserAlreadyExistsException;
import br.com.guilhermemessias.devsnapbackend.modules.users.UserEntity;
import br.com.guilhermemessias.devsnapbackend.modules.users.dtos.request.CreateNewUserRequestDTO;
import br.com.guilhermemessias.devsnapbackend.modules.users.dtos.response.CreateNewUserResponseDTO;
import br.com.guilhermemessias.devsnapbackend.modules.users.enums.Role;
import br.com.guilhermemessias.devsnapbackend.modules.users.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class CreateNewUserUseCase {
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public CreateNewUserResponseDTO execute(CreateNewUserRequestDTO request) {
        log.debug("Searching for existing user with email: {}", request.email());

        UserEntity existingUser = userRepository.findByEmail(request.email()).stream().findFirst().orElse(null);

        if (existingUser != null) {
            log.debug("User with email {} already exists", request.email());
            throw new UserAlreadyExistsException("User with this email already exists");
        }

        log.debug("Creating new user with email: {}", request.email());

        String encodedPassword = passwordEncoder.encode(request.password());

        UserEntity newUser = new UserEntity();
        newUser.setName(request.name());
        newUser.setEmail(request.email());
        newUser.setPasswordHash(encodedPassword);
        newUser.setRole(Role.ROLE_USER);
        userRepository.save(newUser);

        log.debug("New user with email {} created successfully", request.email());
        return new CreateNewUserResponseDTO(newUser.getId(), newUser.getName(), newUser.getEmail(), newUser.getRole(),
                newUser.getCreatedAt(), newUser.getUpdatedAt());
    }
}
