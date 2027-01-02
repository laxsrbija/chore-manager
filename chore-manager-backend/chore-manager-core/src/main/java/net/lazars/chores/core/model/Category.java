package net.lazars.chores.core.model;

import java.util.UUID;
import lombok.Builder;

@Builder
public record Category(UUID id, String name, UUID householdId) {

}
