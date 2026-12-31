package br.com.guilhermemessias.devsnapbackend.modules.auth.controllers;

import br.com.guilhermemessias.devsnapbackend.modules.auth.dtos.request.AuthenticateUserRequestDTO;
import br.com.guilhermemessias.devsnapbackend.modules.auth.dtos.request.RefreshUserTokenRequestDTO;
import br.com.guilhermemessias.devsnapbackend.modules.auth.dtos.response.AuthenticateUserResponseDTO;
import br.com.guilhermemessias.devsnapbackend.modules.auth.dtos.response.RefreshUserTokenResponseDTO;
import br.com.guilhermemessias.devsnapbackend.modules.auth.services.AuthenticateUserUseCase;
import br.com.guilhermemessias.devsnapbackend.modules.auth.services.LogoutUserUseCase;
import br.com.guilhermemessias.devsnapbackend.modules.auth.services.RefreshUserTokenUseCase;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthController {
    @Autowired
    private AuthenticateUserUseCase authenticateUserUseCase;

    @Autowired
    private RefreshUserTokenUseCase refreshUserTokenUseCase;

    @Autowired
    private LogoutUserUseCase logoutUserUseCase;

    @PostMapping("/login")
    public ResponseEntity<AuthenticateUserResponseDTO> login(@Valid @RequestBody AuthenticateUserRequestDTO request) {
        AuthenticateUserResponseDTO response = authenticateUserUseCase.execute(request);

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PostMapping("/refresh-token")
    public ResponseEntity<RefreshUserTokenResponseDTO> refreshToken(@Valid @RequestBody RefreshUserTokenRequestDTO request) {
        RefreshUserTokenResponseDTO response = refreshUserTokenUseCase.execute(request);

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(Authentication authentication) {
        logoutUserUseCase.execute(authentication);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}
