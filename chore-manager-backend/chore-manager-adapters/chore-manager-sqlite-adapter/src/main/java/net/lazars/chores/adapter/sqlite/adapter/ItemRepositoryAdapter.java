package net.lazars.chores.adapter.sqlite.adapter;

import jakarta.persistence.EntityManager;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import net.lazars.chores.adapter.sqlite.entity.CategoryEntity;
import net.lazars.chores.adapter.sqlite.entity.ItemEntity;
import net.lazars.chores.adapter.sqlite.repository.ItemJpaRepository;
import net.lazars.chores.core.model.Item;
import net.lazars.chores.core.model.Request;
import net.lazars.chores.core.port.ItemRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@Transactional
@RequiredArgsConstructor
public class ItemRepositoryAdapter implements ItemRepository {

  private final ItemJpaRepository repository;
  private final EntityManager entityManager;

  @Override
  public Optional<Item> find(UUID id) {
    return repository.findById(id).map(this::toItem);
  }

  @Override
  public List<Item> find(Collection<UUID> ids) {
    return repository.findAllById(ids).stream().map(this::toItem).toList();
  }

  @Override
  public Item insert(Request.ItemRequest request) {
    final var category = entityManager.getReference(CategoryEntity.class, request.categoryId());

    final var savedEntity =
        repository.save(ItemEntity.builder().name(request.name()).category(category).build());
    return toItem(savedEntity);
  }

  @Override
  public Optional<Item> update(UUID id, Request.ItemRequest request) {
    final var savedEntity = repository.findById(id);

    if (savedEntity.isPresent()) {
      final var entity = savedEntity.get();
      final var category = entityManager.getReference(CategoryEntity.class, request.categoryId());

      entity.setName(request.name());
      entity.setCategory(category);

      final var updatedEntity = repository.save(entity);
      return Optional.of(toItem(updatedEntity));
    }

    return Optional.empty();
  }

  @Override
  public void delete(UUID id) {
    repository.deleteById(id);
  }

  private Item toItem(final ItemEntity entity) {
    return Item.builder()
        .id(entity.getId())
        .name(entity.getName())
        .categoryId(entity.getCategory().getId())
        .build();
  }
}
