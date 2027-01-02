package net.lazars.chores.adapter.sqlite.adapter;

import jakarta.persistence.EntityManager;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import net.lazars.chores.adapter.sqlite.entity.CompletionHistoryItemEntity;
import net.lazars.chores.adapter.sqlite.entity.DeferInfoEntity;
import net.lazars.chores.adapter.sqlite.entity.UserEntity;
import net.lazars.chores.adapter.sqlite.mapper.TaskMapper;
import net.lazars.chores.adapter.sqlite.repository.TaskJpaRepository;
import net.lazars.chores.core.helper.FocusHelper;
import net.lazars.chores.core.model.CompletionHistoryItem;
import net.lazars.chores.core.model.DeferInfo;
import net.lazars.chores.core.model.Request.TaskRequest;
import net.lazars.chores.core.model.Task;
import net.lazars.chores.core.port.TaskRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@Transactional
@RequiredArgsConstructor
public class TaskRepositoryAdapter implements TaskRepository {

  private static final int COMPLETION_HISTORY_SIZE = 5;

  private final TaskJpaRepository repository;
  private final EntityManager entityManager;
  private final TaskMapper mapper;

  @Override
  public Optional<Task> find(final UUID id) {
    return repository.findById(id).map(mapper::toTask);
  }

  @Override
  public List<Task> find(final Collection<UUID> ids) {
    return repository.findAllById(ids).stream().map(mapper::toTask).toList();
  }

  @Override
  public Task insert(final TaskRequest request) {
    final var task = mapper.toTask(request, null);
    return mapper.toTask(repository.save(mapper.toTaskEntity(task)));
  }

  @Override
  public Optional<Task> update(final UUID id, final TaskRequest request) {
    return repository
        .findById(id)
        .map(entity -> mapper.toTask(request, mapper.toTask(entity)))
        .map(mapper::toTaskEntity)
        .map(repository::save)
        .map(mapper::toTask);
  }

  @Override
  public Task markComplete(UUID id, CompletionHistoryItem completionHistoryItem) {
    final var entity = repository.findById(id).orElseThrow();
    final var history = entity.getHistory();
    history.add(
        CompletionHistoryItemEntity.builder()
            .user(entityManager.getReference(UserEntity.class, completionHistoryItem.getUserId()))
            .dateCompleted(completionHistoryItem.getDateCompleted())
            .build());

    if (history.size() > COMPLETION_HISTORY_SIZE) {
      final var oldest =
          history.stream()
              .min(Comparator.comparing(CompletionHistoryItemEntity::getDateCompleted))
              .orElseThrow();
      history.remove(oldest);
    }

    return mapper.toTask(repository.save(entity));
  }

  @Override
  public Task defer(UUID id, DeferInfo deferInfo) {
    final var entity = repository.findById(id).orElseThrow();
    final var user = entityManager.getReference(UserEntity.class, deferInfo.getUserId());

    final var deferEntity =
        DeferInfoEntity.builder().user(user).deferDate(deferInfo.getDeferDate()).build();
    entity.setDefer(deferEntity);

    return mapper.toTask(repository.save(entity));
  }

  @Override
  public void delete(final UUID id) {
    repository.deleteById(id);
  }

  @Override
  public List<Task> getAllInFocus() {
    return repository.findAllByEnabledTrue().stream()
        .map(mapper::toTask)
        .filter(FocusHelper::isInFocus)
        .toList();
  }
}
