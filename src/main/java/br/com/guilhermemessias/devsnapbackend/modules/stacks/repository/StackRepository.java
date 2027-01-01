package br.com.guilhermemessias.devsnapbackend.modules.stacks.repository;

import br.com.guilhermemessias.devsnapbackend.modules.stacks.StackEntity;
import br.com.guilhermemessias.devsnapbackend.modules.users.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;
import java.util.List;
import java.util.Optional;

public interface StackRepository extends JpaRepository<StackEntity, UUID> {
    StackEntity findByNameAndUser(String name, UserEntity existingUser);

    Optional<StackEntity> findByIdAndUserId(UUID id, UUID userId);

    List<StackEntity> findAllByUserId(UUID userId);

    boolean existsByNameAndIdNot(String name, UUID id);
}
