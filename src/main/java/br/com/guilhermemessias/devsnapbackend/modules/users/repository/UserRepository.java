package br.com.guilhermemessias.devsnapbackend.modules.users.repository;

import br.com.guilhermemessias.devsnapbackend.modules.users.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface UserRepository extends JpaRepository<UserEntity, UUID> {
    List<UserEntity> findByEmail(String email);
}
