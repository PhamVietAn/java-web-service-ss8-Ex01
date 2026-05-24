package rikkei.edu.ex01.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import rikkei.edu.ex01.model.entity.InventoryLog;

public interface InventoryLogRepository extends JpaRepository<InventoryLog, Long> {
}