package repository;

import domain.Mechanic;
import domain.OrderStatus;
import domain.RepairOrder;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RepairOrderRepository extends JpaRepository<RepairOrder, UUID> {

    @Override
    @EntityGraph(attributePaths = {"jobs", "car", "car.owner", "mechanic"})
    List<RepairOrder> findAll();

    @Override
    @EntityGraph(attributePaths = {"jobs", "car", "car.owner", "mechanic"})
    Optional<RepairOrder> findById(UUID id);

    @EntityGraph(attributePaths = {"jobs", "car", "car.owner", "mechanic"})
    List<RepairOrder> findAllByStatus(OrderStatus status);

    @Query("select o from RepairOrder o where o.mechanic = :mechanic " +
            "and o.status not in (domain.OrderStatus.COMPLETED, domain.OrderStatus.CANCELLED)")
    List<RepairOrder> findActiveByMechanic(@Param("mechanic") Mechanic mechanic);
}