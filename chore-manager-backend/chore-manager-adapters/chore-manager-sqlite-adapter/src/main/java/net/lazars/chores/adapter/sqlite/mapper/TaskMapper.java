package net.lazars.chores.adapter.sqlite.mapper;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import net.lazars.chores.adapter.sqlite.entity.*;
import net.lazars.chores.adapter.sqlite.repository.ItemJpaRepository;
import net.lazars.chores.adapter.sqlite.repository.UserJpaRepository;
import net.lazars.chores.core.helper.OccurrenceHelper;
import net.lazars.chores.core.model.*;
import net.lazars.chores.core.model.date.DatePeriod;
import net.lazars.chores.core.model.recurrence.DynamicRecurrence;
import net.lazars.chores.core.model.recurrence.FixedRecurrence;
import net.lazars.chores.core.model.recurrence.Recurrence;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TaskMapper {

  private final ItemJpaRepository itemRepository;
  private final UserJpaRepository userRepository;

  public TaskEntity toTaskEntity(final Task task) {
    final Recurrence recurrence = task.recurrence();
    final TaskEntity.TaskEntityBuilder builder =
        TaskEntity.builder()
            .id(task.id())
            .name(task.name())
            .description(task.description())
            .dateCreated(task.dateCreated() == null ? LocalDate.now() : task.dateCreated())
            .item(task.itemId() == null ? null : itemRepository.getReferenceById(task.itemId()))
            .history(
                listOrEmpty(task.history()).stream()
                    .map(this::toCompletionHistoryItemEntity)
                    .collect(Collectors.toSet()))
            .usersToNotify(
                task.reminder() == null || task.reminder().getUsersToNotify() == null
                    ? Set.of()
                    : task.reminder().getUsersToNotify().stream()
                        .map(userRepository::getReferenceById)
                        .collect(Collectors.toSet()))
            .reminderDate(
                task.reminder() == null
                    ? null
                    : toDatePeriodEntity(task.reminder().getReminderDate()))
            .defer(toDeferInfoEntity(task.defer()))
            .enabled(task.enabled());

    if (recurrence instanceof FixedRecurrence fixedRecurrence) {
      builder
          .recurrenceType(RecurrenceType.FIXED)
          .fixedRecurrenceDay(fixedRecurrence.getDay())
          .fixedRecurrenceMonth(fixedRecurrence.getMonth());
    } else if (recurrence instanceof DynamicRecurrence dynamicRecurrence) {
      builder
          .recurrenceType(RecurrenceType.DYNAMIC)
          .dynamicRecurrencePeriod(toDatePeriodEntity(dynamicRecurrence));
    }

    return builder.build();
  }

  public Task toTask(final TaskEntity entity) {
    final Recurrence recurrence = toRecurrence(entity);
    final List<CompletionHistoryItem> history =
        listOrEmpty(entity.getHistory()).stream().map(this::toCompletionHistoryItem).toList();
    final ReminderInfo reminder =
        entity.getReminderDate() == null && listOrEmpty(entity.getUsersToNotify()).isEmpty()
            ? null
            : ReminderInfo.builder()
                .usersToNotify(
                    listOrEmpty(entity.getUsersToNotify()).stream().map(UserEntity::getId).toList())
                .reminderDate(toDatePeriod(entity.getReminderDate()))
                .build();
    final Task task =
        Task.builder()
            .id(entity.getId())
            .name(entity.getName())
            .description(entity.getDescription())
            .dateCreated(entity.getDateCreated())
            .itemId(entity.getItem() == null ? null : entity.getItem().getId())
            .recurrence(recurrence)
            .defer(toDeferInfo(entity.getDefer()))
            .history(history)
            .reminder(reminder)
            .enabled(entity.isEnabled())
            .build();

    if (recurrence == null) {
      return task;
    }

    return Task.builder()
        .id(task.id())
        .name(task.name())
        .description(task.description())
        .dateCreated(task.dateCreated())
        .itemId(task.itemId())
        .recurrence(task.recurrence())
        .occurrence(
            OccurrenceInfo.builder()
                .daysUntilNextOccurrence(OccurrenceHelper.getDaysUntilNextOccurrence(task))
                .nextOccurrence(OccurrenceHelper.getNextOccurrence(task))
                .build())
        .defer(task.defer())
        .history(task.history())
        .reminder(task.reminder())
        .enabled(task.enabled())
        .build();
  }

  public Task toTask(final Request.TaskRequest request, final Task existingTask) {
    return Task.builder()
        .id(existingTask == null ? null : existingTask.id())
        .name(request.name())
        .description(request.description())
        .dateCreated(existingTask == null ? LocalDate.now() : existingTask.dateCreated())
        .itemId(request.itemId())
        .recurrence(request.recurrence())
        .defer(existingTask == null ? null : existingTask.defer())
        .history(existingTask == null ? List.of() : existingTask.history())
        .reminder(request.reminder())
        .enabled(request.enabled())
        .build();
  }

  private CompletionHistoryItemEntity toCompletionHistoryItemEntity(
      final CompletionHistoryItem item) {
    return CompletionHistoryItemEntity.builder()
        .user(userRepository.getReferenceById(item.getUserId()))
        .dateCompleted(item.getDateCompleted())
        .build();
  }

  private CompletionHistoryItem toCompletionHistoryItem(final CompletionHistoryItemEntity entity) {
    return CompletionHistoryItem.builder()
        .userId(entity.getUser().getId())
        .dateCompleted(entity.getDateCompleted())
        .build();
  }

  private DeferInfoEntity toDeferInfoEntity(final DeferInfo deferInfo) {
    if (deferInfo == null) {
      return null;
    }
    return DeferInfoEntity.builder()
        .deferDate(deferInfo.getDeferDate())
        .user(
            deferInfo.getUserId() == null
                ? null
                : userRepository.getReferenceById(deferInfo.getUserId()))
        .build();
  }

  private DeferInfo toDeferInfo(final DeferInfoEntity entity) {
    if (entity == null) {
      return null;
    }
    return DeferInfo.builder()
        .deferDate(entity.getDeferDate())
        .userId(entity.getUser() == null ? null : entity.getUser().getId())
        .build();
  }

  private DatePeriodEntity toDatePeriodEntity(final DatePeriod datePeriod) {
    if (datePeriod == null) {
      return null;
    }
    return DatePeriodEntity.builder()
        .frequency(datePeriod.getFrequency())
        .dateUnit(datePeriod.getDateUnit())
        .build();
  }

  private DatePeriod toDatePeriod(final DatePeriodEntity entity) {
    if (entity == null) {
      return null;
    }
    return DatePeriod.builder()
        .frequency(entity.getFrequency())
        .dateUnit(entity.getDateUnit())
        .build();
  }

  private Recurrence toRecurrence(final TaskEntity entity) {
    if (entity.getRecurrenceType() == RecurrenceType.FIXED) {
      return FixedRecurrence.builder()
          .day(entity.getFixedRecurrenceDay())
          .month(entity.getFixedRecurrenceMonth())
          .build();
    }
    if (entity.getRecurrenceType() == RecurrenceType.DYNAMIC) {
      final DatePeriodEntity period = entity.getDynamicRecurrencePeriod();
      return period == null
          ? null
          : DynamicRecurrence.builder()
              .frequency(period.getFrequency())
              .dateUnit(period.getDateUnit())
              .build();
    }
    return null;
  }

  private <T> List<T> listOrEmpty(final List<T> values) {
    return values == null ? List.of() : values;
  }

  private <T> List<T> listOrEmpty(final Set<T> values) {
    return values == null ? List.of() : List.copyOf(values);
  }
}
