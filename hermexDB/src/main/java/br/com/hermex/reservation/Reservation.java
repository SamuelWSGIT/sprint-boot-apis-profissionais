package br.com.hermex.reservation;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;
import br.com.hermex.user.User;
import br.com.hermex.vehicle.Vehicle;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import org.hibernate.annotations.UuidGenerator;

/** Reserva e snapshot dos preços confirmados para que o total histórico não mude com a frota. */
@Entity @Table(name="reservations")
public class Reservation {
    @Id @GeneratedValue @UuidGenerator private UUID id;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="user_id",nullable=false) private User user;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="vehicle_id",nullable=false) private Vehicle vehicle;
    @Column(name="pickup_location",nullable=false,length=180) private String pickupLocation;
    @Column(name="return_location",nullable=false,length=180) private String returnLocation;
    @Column(name="pickup_date",nullable=false) private LocalDate pickupDate;
    @Column(name="return_date",nullable=false) private LocalDate returnDate;
    @Column(name="pickup_time") private LocalTime pickupTime;
    @Column(name="return_time") private LocalTime returnTime;
    @Column(nullable=false,length=20) private String protection;
    @Column(name="vehicle_price_per_day",nullable=false,precision=10,scale=2) private BigDecimal vehiclePricePerDay;
    @Column(name="protection_price_per_day",nullable=false,precision=10,scale=2) private BigDecimal protectionPricePerDay;
    @Column(nullable=false,precision=12,scale=2) private BigDecimal total;
    @Enumerated(EnumType.STRING) @Column(nullable=false,length=20) private ReservationStatus status;
    @Column(name="created_at",nullable=false,updatable=false) private Instant createdAt;
    protected Reservation(){}
    public Reservation(User user,Vehicle vehicle,String pickupLocation,String returnLocation,LocalDate pickupDate,LocalDate returnDate,LocalTime pickupTime,LocalTime returnTime,String protection,BigDecimal vehiclePrice,BigDecimal protectionPrice,BigDecimal total){
        this.user=user;this.vehicle=vehicle;this.update(vehicle,pickupLocation,returnLocation,pickupDate,returnDate,pickupTime,returnTime,protection,vehiclePrice,protectionPrice,total);this.status=ReservationStatus.CONFIRMED;
    }
    public void update(Vehicle vehicle,String pickupLocation,String returnLocation,LocalDate pickupDate,LocalDate returnDate,LocalTime pickupTime,LocalTime returnTime,String protection,BigDecimal vehiclePrice,BigDecimal protectionPrice,BigDecimal total){
        this.vehicle=vehicle;this.pickupLocation=pickupLocation;this.returnLocation=returnLocation;this.pickupDate=pickupDate;this.returnDate=returnDate;this.pickupTime=pickupTime;this.returnTime=returnTime;this.protection=protection;this.vehiclePricePerDay=vehiclePrice;this.protectionPricePerDay=protectionPrice;this.total=total;
    }
    @PrePersist void stamp(){createdAt=Instant.now();}
    public void cancel(){status=ReservationStatus.CANCELLED;}
    public UUID getId(){return id;}public User getUser(){return user;}public Vehicle getVehicle(){return vehicle;}
    public String getPickupLocation(){return pickupLocation;}public String getReturnLocation(){return returnLocation;}
    public LocalDate getPickupDate(){return pickupDate;}public LocalDate getReturnDate(){return returnDate;}
    public LocalTime getPickupTime(){return pickupTime;}public LocalTime getReturnTime(){return returnTime;}
    public String getProtection(){return protection;}public BigDecimal getVehiclePricePerDay(){return vehiclePricePerDay;}
    public BigDecimal getProtectionPricePerDay(){return protectionPricePerDay;}public BigDecimal getTotal(){return total;}
    public ReservationStatus getStatus(){return status;}public Instant getCreatedAt(){return createdAt;}
}
