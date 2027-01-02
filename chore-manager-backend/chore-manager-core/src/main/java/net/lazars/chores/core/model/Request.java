package net.lazars.chores.core.model;

import java.util.UUID;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class Request {

  public record HouseholdRequest(String name) {

  }

  public record CategoryRequest(String name, UUID householdId) {

  }
}
