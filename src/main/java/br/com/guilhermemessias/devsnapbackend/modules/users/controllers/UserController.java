package br.com.guilhermemessias.devsnapbackend.modules.users.controllers;

import br.com.guilhermemessias.devsnapbackend.modules.users.dtos.request.CreateNewUserRequestDTO;
import br.com.guilhermemessias.devsnapbackend.modules.users.dtos.response.CreateNewUserResponseDTO;
import br.com.guilhermemessias.devsnapbackend.modules.users.services.CreateNewUserUseCase;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping()
public class UserController {
    @Autowired
    private CreateNewUserUseCase createNewUserUseCase;

    @PostMapping("/register")
    public ResponseEntity<CreateNewUserResponseDTO> createNewUser(@Valid @RequestBody CreateNewUserRequestDTO request) {
        CreateNewUserResponseDTO response = createNewUserUseCase.execute(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

}
