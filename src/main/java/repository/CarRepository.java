package repository;

import domain.Car;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.EntityGraph;

import java.util.Optional;
import java.util.UUID;

public interface CarRepository extends JpaRepository<Car, UUID> {
    @Override
    @EntityGraph(attributePaths = "owner")
    Optional<Car> findById(UUID id);

    @Query("select c from Car c where c.vinCode = upper(trim(:vin))")
    @EntityGraph(attributePaths = "owner")
    Optional<Car> findByVin(@Param("vin") String vin);

    @Query("select count(c) > 0 from Car c where c.vinCode = upper(trim(:vin))")
    boolean existsByVin(@Param("vin") String vin);
}
