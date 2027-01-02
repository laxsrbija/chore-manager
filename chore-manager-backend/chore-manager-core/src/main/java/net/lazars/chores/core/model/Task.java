package net.lazars.chores.core.model;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import lombok.Builder;
import net.lazars.chores.core.model.recurrence.Recurrence;

@Builder
public record Task(
    UUID id,
    String name,
    String description,
    LocalDate dateCreated,
    UUID itemId,
    Recurrence recurrence,
    OccurrenceInfo occurrence,
    DeferInfo defer,
    List<CompletionHistoryItem> history,
    ReminderInfo reminder,
    boolean enabled) {}
