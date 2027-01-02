package net.lazars.chores.core.port;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.lazars.chores.core.model.Item;
import net.lazars.chores.core.model.Request;

public interface ItemRepository {

  Optional<Item> find(UUID id);

  List<Item> find(Collection<UUID> ids);

  Item insert(Request.ItemRequest request);

  Optional<Item> update(UUID id, Request.ItemRequest request);

  void delete(UUID id);
}
