package net.lazars.chores.adapter.sqlite.adapter;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import net.lazars.chores.adapter.sqlite.entity.HouseholdEntity;
import net.lazars.chores.adapter.sqlite.repository.HouseholdJpaRepository;
import net.lazars.chores.core.model.Household;
import net.lazars.chores.core.model.Request.HouseholdRequest;
import net.lazars.chores.core.port.HouseholdRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@Transactional
@RequiredArgsConstructor
public class HouseholdRepositoryAdapter implements HouseholdRepository {

  private final HouseholdJpaRepository repository;

  @Override
  public Optional<Household> find(final UUID id) {
    return repository.findById(id.toString()).map(this::toHousehold);
  }

  @Override
  public List<Household> find(final Collection<UUID> ids) {
    return repository.findAllById(ids.stream().map(UUID::toString).toList()).stream()
        .map(this::toHousehold).toList();
  }

  @Override
  public Household insert(final HouseholdRequest request) {
    final var savedEntity = repository.save(HouseholdEntity.builder()
        .name(request.name())
        .build());
    return toHousehold(savedEntity);
  }

  @Override
  public Optional<Household> update(final UUID id, final HouseholdRequest request) {
    final var existingHousehold = repository.findById(id.toString());

    if (existingHousehold.isPresent()) {
      final var entity = existingHousehold.get();
      entity.setName(request.name());
      return Optional.of(toHousehold(repository.save(entity)));
    }

    return Optional.empty();
  }

  @Override
  public void delete(final UUID id) {
    repository.deleteById(id.toString());
  }

  private Household toHousehold(final HouseholdEntity entity) {
    return Household.builder()
        .id(entity.getId())
        .name(entity.getName())
        .build();
  }
}
