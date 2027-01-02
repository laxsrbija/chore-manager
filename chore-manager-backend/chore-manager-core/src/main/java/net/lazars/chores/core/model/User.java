package net.lazars.chores.core.model;

import java.util.List;
import java.util.UUID;
import lombok.Builder;

@Builder
public record User(
    UUID id,
    String name,
    String email,
    String encodedPassword,
    String image,
    List<Permission> permissions,
    List<Household> households,
    String chanifyToken,
    List<NotificationChannel> notificationChannels) {

  public User {
    permissions = permissions == null ? List.of() : List.copyOf(permissions);
    households = households == null ? List.of() : List.copyOf(households);
    notificationChannels =
        notificationChannels == null ? List.of() : List.copyOf(notificationChannels);
  }
}
