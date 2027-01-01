package br.com.guilhermemessias.devsnapbackend.modules.auth.services;

import br.com.guilhermemessias.devsnapbackend.exceptions.UserNotFoundException;
import br.com.guilhermemessias.devsnapbackend.modules.users.UserEntity;
import br.com.guilhermemessias.devsnapbackend.modules.users.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class LogoutUserUseCase {
    @Autowired
    private UserRepository userRepository;

    public void execute(Authentication authentication) {
        log.debug("Logging out user with email: {}", authentication.getName());

        UserEntity user = userRepository.findByEmail(authentication.getName()).stream().findFirst()
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        user.setHashedRefreshToken(null);
        userRepository.save(user);
        log.debug("User with email: {} logged out successfully", authentication.getName());
    }
}
