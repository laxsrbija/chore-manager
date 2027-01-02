package net.lazars.chores.core.port;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import net.lazars.chores.core.model.CompletionHistoryItem;
import net.lazars.chores.core.model.DeferInfo;
import net.lazars.chores.core.model.Task;
import net.lazars.chores.core.model.Request.TaskRequest;

public interface TaskRepository {

  Optional<Task> find(UUID id);

  List<Task> find(Collection<UUID> ids);

  Task insert(TaskRequest request);

  Optional<Task> update(UUID id, TaskRequest request);

  Task markComplete(UUID id, CompletionHistoryItem completionHistoryItem);

  Task defer(UUID id, DeferInfo deferInfo);

  void delete(UUID id);

  List<Task> getAllInFocus();
}
