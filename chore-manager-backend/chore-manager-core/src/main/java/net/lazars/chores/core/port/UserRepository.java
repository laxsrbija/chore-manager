package net.lazars.chores.core.port;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.lazars.chores.core.model.User;
import net.lazars.chores.core.model.Request.UserRequest;

public interface UserRepository {

  Optional<User> find(UUID id);

  List<User> find(Collection<UUID> ids);

  List<User> findAll();

  Optional<User> findByEmail(String email);

  User insert(UserRequest request);

  Optional<User> update(UUID id, UserRequest request);

  void delete(UUID id);
}
