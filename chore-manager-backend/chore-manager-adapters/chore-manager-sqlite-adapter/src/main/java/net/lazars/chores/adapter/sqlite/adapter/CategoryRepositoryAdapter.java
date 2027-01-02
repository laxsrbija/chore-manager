package net.lazars.chores.adapter.sqlite.adapter;

import jakarta.persistence.EntityManager;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import net.lazars.chores.adapter.sqlite.entity.CategoryEntity;
import net.lazars.chores.adapter.sqlite.entity.HouseholdEntity;
import net.lazars.chores.adapter.sqlite.repository.CategoryJpaRepository;
import net.lazars.chores.core.model.Category;
import net.lazars.chores.core.model.Request.CategoryRequest;
import net.lazars.chores.core.port.CategoryRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@Transactional
@RequiredArgsConstructor
public class CategoryRepositoryAdapter implements CategoryRepository {

  private final CategoryJpaRepository repository;
  private final EntityManager entityManager;

  @Override
  public Optional<Category> find(final UUID id) {
    return repository.findById(id.toString()).map(this::toCategory);
  }

  @Override
  public List<Category> find(final Collection<UUID> ids) {
    return repository.findAllById(ids.stream().map(UUID::toString).toList()).stream()
        .map(this::toCategory).toList();
  }

  @Override
  public Category insert(final CategoryRequest request) {
    final var household = entityManager.getReference(HouseholdEntity.class, request.householdId());

    final var savedEntity = repository.save(CategoryEntity.builder()
        .name(request.name())
        .household(household)
        .build());

    return toCategory(savedEntity);
  }

  @Override
  public Optional<Category> update(final UUID id, final CategoryRequest request) {
    final var existingCategory = repository.findById(id.toString());

    if (existingCategory.isPresent()) {
      final var entity = existingCategory.get();
      final var household = entityManager.getReference(HouseholdEntity.class,
          request.householdId());

      entity.setName(request.name());
      entity.setHousehold(household);

      return Optional.of(toCategory(repository.save(entity)));
    }

    return Optional.empty();
  }

  @Override
  public void delete(final UUID id) {
    repository.deleteById(id.toString());
  }

  private Category toCategory(final CategoryEntity entity) {
    return Category.builder()
        .id(entity.getId())
        .name(entity.getName())
        .householdId(entity.getHousehold().getId())
        .build();
  }
}
