package net.lazars.chores.core.model;

import java.util.List;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.lazars.chores.core.model.recurrence.Recurrence;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class Request {

  public record HouseholdRequest(String name) {}

  public record CategoryRequest(String name, UUID householdId) {}

  public record ItemRequest(String name, UUID categoryId) {}

  public record TaskRequest(
      String name,
      String description,
      UUID itemId,
      Recurrence recurrence,
      ReminderInfo reminder,
      boolean enabled) {}

  public record UserRequest(
      String name,
      String email,
      String encodedPassword,
      String image,
      List<Permission> permissions,
      List<UUID> householdIds,
      String chanifyToken,
      List<NotificationChannel> notificationChannels) {}
}
