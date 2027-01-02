package net.lazars.chores.adapter.sqlite.repository;

import java.util.List;
import java.util.UUID;
import net.lazars.chores.adapter.sqlite.entity.TaskEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaskJpaRepository extends JpaRepository<TaskEntity, UUID> {

  List<TaskEntity> findAllByEnabledTrue();
}
