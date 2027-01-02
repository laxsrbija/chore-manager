package net.lazars.chores.core.model;

import java.util.UUID;
import lombok.Builder;

@Builder
public record Item(UUID id, String name, UUID categoryId) {}
