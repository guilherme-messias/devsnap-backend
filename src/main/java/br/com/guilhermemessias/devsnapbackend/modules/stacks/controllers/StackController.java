package br.com.guilhermemessias.devsnapbackend.modules.stacks.controllers;

import br.com.guilhermemessias.devsnapbackend.modules.stacks.dtos.request.CreateStackRequestDTO;
import br.com.guilhermemessias.devsnapbackend.modules.stacks.dtos.request.DeleteStackRequestDTO;
import br.com.guilhermemessias.devsnapbackend.modules.stacks.dtos.request.GetStackRequestDTO;
import br.com.guilhermemessias.devsnapbackend.modules.stacks.dtos.request.ListStacksRequestDTO;
import br.com.guilhermemessias.devsnapbackend.modules.stacks.dtos.request.UpdateStackRequestDTO;
import br.com.guilhermemessias.devsnapbackend.modules.stacks.dtos.response.CreateStackResponseDTO;
import br.com.guilhermemessias.devsnapbackend.modules.stacks.dtos.response.DeleteStackResponseDTO;
import br.com.guilhermemessias.devsnapbackend.modules.stacks.dtos.response.GetStackResponseDTO;
import br.com.guilhermemessias.devsnapbackend.modules.stacks.dtos.response.ListStacksResponseDTO;
import br.com.guilhermemessias.devsnapbackend.modules.stacks.dtos.response.UpdateStackResponseDTO;
import br.com.guilhermemessias.devsnapbackend.modules.stacks.services.CreateStackUseCase;
import br.com.guilhermemessias.devsnapbackend.modules.stacks.services.DeleteStackUseCase;
import br.com.guilhermemessias.devsnapbackend.modules.stacks.services.GetStackUseCase;
import br.com.guilhermemessias.devsnapbackend.modules.stacks.services.ListStacksUseCase;
import br.com.guilhermemessias.devsnapbackend.modules.stacks.services.UpdateStackUseCase;
import br.com.guilhermemessias.devsnapbackend.modules.users.UserEntity;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/stacks")
public class StackController {
    @Autowired
    private CreateStackUseCase createStackUseCase;

    @Autowired
    private GetStackUseCase getStackUseCase;

    @Autowired
    private ListStacksUseCase listStacksUseCase;

    @Autowired
    private UpdateStackUseCase updateStackUseCase;

    @Autowired
    private DeleteStackUseCase deleteStackUseCase;

    @PostMapping
    public ResponseEntity<CreateStackResponseDTO> createStack(
            @AuthenticationPrincipal UserEntity user,
            @Valid @RequestBody CreateStackRequestDTO request) {

        CreateStackResponseDTO response = createStackUseCase.execute(user, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    @GetMapping("/{id}")
    public ResponseEntity<GetStackResponseDTO> getStack(@AuthenticationPrincipal UserEntity user,
                                                        @PathVariable UUID id) {
        return ResponseEntity.ok(getStackUseCase.execute(user, new GetStackRequestDTO(id)));
    }

    @GetMapping
    public ResponseEntity<ListStacksResponseDTO> listStacks(@AuthenticationPrincipal UserEntity user) {
        return ResponseEntity.ok(listStacksUseCase.execute(user, new ListStacksRequestDTO()));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<UpdateStackResponseDTO> updateStack(@AuthenticationPrincipal UserEntity user,
            @PathVariable UUID id, @Valid @RequestBody UpdateStackRequestDTO request) {
        return ResponseEntity.ok(updateStackUseCase.execute(user, id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<DeleteStackResponseDTO> deleteStack(@AuthenticationPrincipal UserEntity user,
                                                               @PathVariable UUID id) {
        return ResponseEntity.ok(deleteStackUseCase.execute(user, new DeleteStackRequestDTO(id)));
    }
}
