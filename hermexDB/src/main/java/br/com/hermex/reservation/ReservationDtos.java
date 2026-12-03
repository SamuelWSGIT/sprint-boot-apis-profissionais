package br.com.hermex.reservation;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Campos aceitos e devolvidos na API; usuário, status e valores nunca vêm do navegador. */
public final class ReservationDtos {
    private ReservationDtos(){}
    public record Request(@NotBlank @Size(max=64) String vehicleId,
            @NotBlank @Size(max=180) String pickupLocation,@NotBlank @Size(max=180) String returnLocation,
            @NotNull @FutureOrPresent LocalDate pickupDate,@NotNull LocalDate returnDate,
            LocalTime pickupTime,LocalTime returnTime,
            @NotBlank @Pattern(regexp="none|basic|standard|advanced") String protection){}
    public record Response(UUID id,String vehicleId,String vehicleName,String pickupLocation,String returnLocation,
            LocalDate pickupDate,LocalDate returnDate,LocalTime pickupTime,LocalTime returnTime,int days,
            String protection,BigDecimal vehiclePricePerDay,BigDecimal protectionPricePerDay,
            BigDecimal total,String status,Instant createdAt){
        static Response from(Reservation r){return new Response(r.getId(),r.getVehicle().getId(),r.getVehicle().getName(),r.getPickupLocation(),r.getReturnLocation(),r.getPickupDate(),r.getReturnDate(),r.getPickupTime(),r.getReturnTime(),(int)java.time.temporal.ChronoUnit.DAYS.between(r.getPickupDate(),r.getReturnDate()),r.getProtection(),r.getVehiclePricePerDay(),r.getProtectionPricePerDay(),r.getTotal(),r.getStatus().name().toLowerCase(java.util.Locale.ROOT),r.getCreatedAt());}
    }
}
