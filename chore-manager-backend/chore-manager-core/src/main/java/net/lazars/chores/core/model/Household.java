package net.lazars.chores.core.model;

import java.util.UUID;
import lombok.Builder;

@Builder
public record Household(UUID id, String name) {

}
