package net.lazars.chores.core.port;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.lazars.chores.core.model.Category;
import net.lazars.chores.core.model.Household;
import net.lazars.chores.core.model.Request.CategoryRequest;
import net.lazars.chores.core.model.Request.HouseholdRequest;

public interface CategoryRepository {

  Optional<Category> find(UUID id);

  List<Category> find(Collection<UUID> ids);

  Category insert(CategoryRequest request);

  Optional<Category> update(UUID id, CategoryRequest request);

  void delete(UUID id);
}
