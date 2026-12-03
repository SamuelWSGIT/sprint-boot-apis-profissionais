package br.com.hermex.reservation;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/** Consultas limitadas ao dono e verificação de intervalos de aluguel semiabertos [retirada, devolução). */
public interface ReservationRepository extends JpaRepository<Reservation,UUID> {
    List<Reservation> findAllByUserIdOrderByCreatedAtDesc(UUID userId);
    Optional<Reservation> findByIdAndUserId(UUID id,UUID userId);
    @Query("select count(r)>0 from Reservation r where r.vehicle.id=:vehicleId and r.status=:status and r.pickupDate<:returnDate and r.returnDate>:pickupDate and (:excludeId is null or r.id<>:excludeId)")
    boolean hasOverlap(@Param("vehicleId") String vehicleId,@Param("pickupDate") LocalDate pickupDate,
            @Param("returnDate") LocalDate returnDate,@Param("status") ReservationStatus status,@Param("excludeId") UUID excludeId);
}
