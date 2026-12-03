package br.com.hermex.vehicle;

import java.math.BigDecimal;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Veículo de catálogo; o bloqueio pessimista da entidade serializa reservas concorrentes. */
@Entity @Table(name="vehicles")
public class Vehicle {
    @Id @Column(length=64) private String id;
    @Column(nullable=false,length=120) private String name;
    @Column(length=160) private String subtitle;
    @Column(nullable=false,length=60) private String category;
    @Column(nullable=false) private int passengers;
    @Column(nullable=false) private int luggage;
    @Column(nullable=false,length=40) private String transmission;
    @Column(name="price_per_day",nullable=false,precision=10,scale=2) private BigDecimal pricePerDay;
    @Column(nullable=false,length=500) private String image;
    @Column(nullable=false) private boolean active=true;
    protected Vehicle(){}
    public String getId(){return id;}public String getName(){return name;}public String getSubtitle(){return subtitle;}
    public String getCategory(){return category;}public int getPassengers(){return passengers;}public int getLuggage(){return luggage;}
    public String getTransmission(){return transmission;}public BigDecimal getPricePerDay(){return pricePerDay;}
    public String getImage(){return image;}public boolean isActive(){return active;}
}
