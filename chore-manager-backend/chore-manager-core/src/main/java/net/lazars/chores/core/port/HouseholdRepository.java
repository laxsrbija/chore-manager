package net.lazars.chores.core.port;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.lazars.chores.core.model.Household;
import net.lazars.chores.core.model.Request.HouseholdRequest;
import net.lazars.chores.core.port.CrudOperations;

public interface HouseholdRepository {

  Optional<Household> find(UUID id);

  List<Household> find(Collection<UUID> ids);

  Household insert(HouseholdRequest request);

  Optional<Household> update(UUID id, HouseholdRequest request);

  void delete(UUID id);
}
