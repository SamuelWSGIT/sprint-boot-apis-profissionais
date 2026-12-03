package br.com.hermex.reservation;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;
import br.com.hermex.common.BadRequestException;
import br.com.hermex.common.ConflictException;
import br.com.hermex.common.NotFoundException;
import br.com.hermex.user.UserRepository;
import br.com.hermex.vehicle.Vehicle;
import br.com.hermex.vehicle.VehicleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Reserva segura: bloqueia a linha da frota antes de verificar e gravar intervalos concorrentes. */
@Service
public class ReservationService {
    private final ReservationRepository reservations;private final VehicleRepository vehicles;private final UserRepository users;
    public ReservationService(ReservationRepository reservations,VehicleRepository vehicles,UserRepository users){this.reservations=reservations;this.vehicles=vehicles;this.users=users;}

    @Transactional(readOnly=true)
    public List<ReservationDtos.Response> list(UUID userId){return reservations.findAllByUserIdOrderByCreatedAtDesc(userId).stream().map(ReservationDtos.Response::from).toList();}
    @Transactional(readOnly=true)
    public ReservationDtos.Response get(UUID userId,UUID id){return ReservationDtos.Response.from(owned(userId,id));}
    @Transactional
    public ReservationDtos.Response create(UUID userId,ReservationDtos.Request request){
        Vehicle vehicle=lockVehicle(request.vehicleId());validateDates(request.pickupDate(),request.returnDate());ensureAvailable(vehicle,request,null);
        var prices=prices(vehicle,request);var user=users.findById(userId).orElseThrow(()->new NotFoundException("Usuário não encontrado."));
        return ReservationDtos.Response.from(reservations.save(new Reservation(user,vehicle,request.pickupLocation().trim(),request.returnLocation().trim(),request.pickupDate(),request.returnDate(),request.pickupTime(),request.returnTime(),request.protection(),prices.vehicle(),prices.protection(),prices.total())));
    }
    @Transactional
    public ReservationDtos.Response update(UUID userId,UUID id,ReservationDtos.Request request){
        Reservation reservation=owned(userId,id);if(reservation.getStatus()==ReservationStatus.CANCELLED)throw new BadRequestException("Uma reserva cancelada não pode ser editada.");
        Vehicle vehicle=lockVehicle(request.vehicleId());validateDates(request.pickupDate(),request.returnDate());ensureAvailable(vehicle,request,id);
        var prices=prices(vehicle,request);reservation.update(vehicle,request.pickupLocation().trim(),request.returnLocation().trim(),request.pickupDate(),request.returnDate(),request.pickupTime(),request.returnTime(),request.protection(),prices.vehicle(),prices.protection(),prices.total());
        return ReservationDtos.Response.from(reservation);
    }
    @Transactional
    public void cancel(UUID userId,UUID id){Reservation r=owned(userId,id);if(r.getStatus()==ReservationStatus.CANCELLED)throw new BadRequestException("Esta reserva já está cancelada.");r.cancel();}
    private Reservation owned(UUID userId,UUID id){return reservations.findByIdAndUserId(id,userId).orElseThrow(()->new NotFoundException("Reserva não encontrada."));}
    private Vehicle lockVehicle(String id){return vehicles.lockActiveById(id).orElseThrow(()->new NotFoundException("Veículo não encontrado."));}
    private void validateDates(LocalDate pickup,LocalDate returned){if(!returned.isAfter(pickup))throw new BadRequestException("A devolução deve acontecer depois da retirada.");}
    private void ensureAvailable(Vehicle v,ReservationDtos.Request req,UUID exclude){if(reservations.hasOverlap(v.getId(),req.pickupDate(),req.returnDate(),ReservationStatus.CONFIRMED,exclude))throw new ConflictException("O veículo já está reservado para esse período.");}
    private PriceBreakdown prices(Vehicle v,ReservationDtos.Request req){
        BigDecimal protection=switch(req.protection()){case "none"->BigDecimal.ZERO;case "basic"->new BigDecimal("45.00");case "standard"->new BigDecimal("80.00");case "advanced"->new BigDecimal("120.00");default->throw new BadRequestException("Proteção inválida.");};
        int days=Math.toIntExact(ChronoUnit.DAYS.between(req.pickupDate(),req.returnDate()));
        BigDecimal total=v.getPricePerDay().add(protection).multiply(BigDecimal.valueOf(days)).setScale(2,RoundingMode.HALF_UP);
        return new PriceBreakdown(v.getPricePerDay(),protection,total);
    }
    private record PriceBreakdown(BigDecimal vehicle,BigDecimal protection,BigDecimal total){}
}
