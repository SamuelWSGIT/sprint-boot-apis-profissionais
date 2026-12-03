package br.com.hermex.vehicle;

import java.util.List;
import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/** Consultas de catálogo e bloqueio transacional do veículo antes de reservar. */
public interface VehicleRepository extends JpaRepository<Vehicle,String> {
    List<Vehicle> findAllByActiveTrueOrderByNameAsc();
    Optional<Vehicle> findByIdAndActiveTrue(String id);
    @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select v from Vehicle v where v.id=:id and v.active=true")
    Optional<Vehicle> lockActiveById(@Param("id") String id);
}
