package br.com.hermex.reservation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.mock;

import java.time.LocalDate;
import java.util.Optional;
import br.com.hermex.common.ConflictException;
import br.com.hermex.user.UserRepository;
import br.com.hermex.user.User;
import br.com.hermex.vehicle.Vehicle;
import br.com.hermex.vehicle.VehicleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Verifica que toda criação consulta a disponibilidade após obter o bloqueio do veículo. */
class ReservationServiceTest {
    private ReservationRepository reservations;
    private VehicleRepository vehicles;
    private UserRepository users;
    private ReservationService service;

    @BeforeEach void setUp(){
        reservations=mock(ReservationRepository.class);vehicles=mock(VehicleRepository.class);users=mock(UserRepository.class);
        service=new ReservationService(reservations,vehicles,users);
    }

    @Test void rejectsConflictingIntervalAfterLockingVehicle(){
        Vehicle vehicle=mock(Vehicle.class);
        when(vehicles.lockActiveById("hb20")).thenReturn(Optional.of(vehicle));
        when(vehicle.getId()).thenReturn("hb20");
        when(reservations.hasOverlap(eq("hb20"),any(),any(),eq(ReservationStatus.CONFIRMED),isNull())).thenReturn(true);
        var request=new ReservationDtos.Request("hb20","Centro","Centro",LocalDate.now().plusDays(1),LocalDate.now().plusDays(3),null,null,"basic");

        ConflictException error=assertThrows(ConflictException.class,()->service.create(java.util.UUID.randomUUID(),request));

        assertEquals("O veículo já está reservado para esse período.",error.getMessage());
        verify(vehicles).lockActiveById("hb20");
        verify(reservations).hasOverlap(eq("hb20"),eq(request.pickupDate()),eq(request.returnDate()),eq(ReservationStatus.CONFIRMED),isNull());
    }

    @Test void savesAnIntervalWhenTheRepositoryReportsNoOverlap(){
        Vehicle vehicle=mock(Vehicle.class);
        when(vehicles.lockActiveById("hb20")).thenReturn(Optional.of(vehicle));
        when(reservations.hasOverlap(eq("hb20"),any(),any(),eq(ReservationStatus.CONFIRMED),isNull())).thenReturn(false);
        when(vehicle.getId()).thenReturn("hb20");when(vehicle.getName()).thenReturn("Hyundai HB20");
        when(vehicle.getPricePerDay()).thenReturn(new java.math.BigDecimal("150.00"));
        User user=mock(User.class);when(user.getId()).thenReturn(java.util.UUID.randomUUID());when(user.getCreatedAt()).thenReturn(java.time.Instant.now());
        when(users.findById(any())).thenReturn(Optional.of(user));
        when(reservations.save(any(Reservation.class))).thenAnswer(inv->inv.getArgument(0));
        // A data de devolução integra o intervalo aberto: o dia seguinte fica disponível para outra locação.
        var request=new ReservationDtos.Request("hb20","Centro","Centro",LocalDate.now().plusDays(1),LocalDate.now().plusDays(3),null,null,"none");

        var result=service.create(java.util.UUID.randomUUID(),request);

        assertEquals("confirmed",result.status());assertEquals(2,result.days());assertEquals(new java.math.BigDecimal("300.00"),result.total());
        verify(reservations).hasOverlap("hb20",request.pickupDate(),request.returnDate(),ReservationStatus.CONFIRMED,null);
    }
}
