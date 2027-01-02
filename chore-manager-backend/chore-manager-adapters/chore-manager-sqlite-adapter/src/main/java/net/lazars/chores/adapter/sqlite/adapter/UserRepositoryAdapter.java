package net.lazars.chores.adapter.sqlite.adapter;

import jakarta.persistence.EntityManager;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import net.lazars.chores.adapter.sqlite.entity.HouseholdEntity;
import net.lazars.chores.adapter.sqlite.entity.UserEntity;
import net.lazars.chores.adapter.sqlite.repository.UserJpaRepository;
import net.lazars.chores.core.model.Household;
import net.lazars.chores.core.model.Request.UserRequest;
import net.lazars.chores.core.model.User;
import net.lazars.chores.core.port.UserRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@Transactional
@RequiredArgsConstructor
public class UserRepositoryAdapter implements UserRepository {

  private final UserJpaRepository repository;
  private final EntityManager entityManager;

  @Override
  public Optional<User> find(final UUID id) {
    return repository.findById(id).map(this::toUser);
  }

  @Override
  public List<User> find(final Collection<UUID> ids) {
    return repository.findAllById(ids).stream().map(this::toUser).toList();
  }

  @Override
  public List<User> findAll() {
    return repository.findAll().stream().map(this::toUser).toList();
  }

  @Override
  public Optional<User> findByEmail(final String email) {
    return repository.findAllByEmail(email).map(this::toUser);
  }

  @Override
  public User insert(final UserRequest request) {
    return toUser(repository.save(toUserEntity(request)));
  }

  @Override
  public Optional<User> update(final UUID id, final UserRequest request) {
    return repository
        .findById(id)
        .map(entity -> {
          entity.setName(request.name());
          entity.setEmail(request.email());
          entity.setEncodedPassword(request.encodedPassword());
          entity.setImage(request.image());
          entity.setPermissions(toSet(request.permissions()));
          entity.setHouseholds(toHouseholds(request.householdIds()));
          entity.setChanifyToken(request.chanifyToken());
          entity.setNotificationChannels(toSet(request.notificationChannels()));
          return repository.save(entity);
        })
        .map(this::toUser);
  }

  @Override
  public void delete(final UUID id) {
    repository.deleteById(id);
  }

  private UserEntity toUserEntity(final UserRequest request) {
    return UserEntity.builder()
        .name(request.name())
        .email(request.email())
        .encodedPassword(request.encodedPassword())
        .image(request.image())
        .permissions(toSet(request.permissions()))
        .households(toHouseholds(request.householdIds()))
        .chanifyToken(request.chanifyToken())
        .notificationChannels(toSet(request.notificationChannels()))
        .build();
  }

  private User toUser(final UserEntity entity) {
    return User.builder()
        .id(entity.getId())
        .name(entity.getName())
        .email(entity.getEmail())
        .encodedPassword(entity.getEncodedPassword())
        .image(entity.getImage())
        .permissions(
            entity.getPermissions() == null ? List.of() : List.copyOf(entity.getPermissions()))
        .households(
            entity.getHouseholds() == null
                ? List.of()
                : entity.getHouseholds().stream()
                    .map(household ->
                        Household.builder().id(household.getId()).name(household.getName()).build())
                    .toList())
        .chanifyToken(entity.getChanifyToken())
        .notificationChannels(
            entity.getNotificationChannels() == null
                ? List.of()
                : List.copyOf(entity.getNotificationChannels()))
        .build();
  }

  private Set<HouseholdEntity> toHouseholds(final List<UUID> householdIds) {
    if (householdIds == null || householdIds.isEmpty()) {
      return Set.of();
    }
    return householdIds.stream()
        .map(id -> entityManager.getReference(HouseholdEntity.class, id))
        .collect(Collectors.toSet());
  }

  private <T> Set<T> toSet(final List<T> values) {
    return values == null || values.isEmpty() ? Set.of() : Set.copyOf(values);
  }
}
