package net.lazars.chores.adapter.sqlite.repository;

import java.util.Optional;
import java.util.UUID;
import net.lazars.chores.adapter.sqlite.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserJpaRepository extends JpaRepository<UserEntity, UUID> {

  Optional<UserEntity> findAllByEmail(String email);
}
