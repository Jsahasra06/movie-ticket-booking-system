package com.moviebooking.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
public class Booking {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional=false) private User user;
    @ManyToOne(optional=false) private MovieShow show;
    @ManyToMany @JoinTable(name="booking_seats",
        joinColumns=@JoinColumn(name="booking_id"), inverseJoinColumns=@JoinColumn(name="seat_id"))
    private List<Seat> seats = new ArrayList<>();
    private double totalAmount;
    private Double refundAmount;
    private String status = "CONFIRMED";
    private String paymentStatus = "PAID";
    private LocalDateTime bookedAt = LocalDateTime.now();
    private LocalDateTime refundedAt;
    public Long getId(){return id;} public User getUser(){return user;}
    public void setUser(User v){user=v;} public MovieShow getShow(){return show;}
    public void setShow(MovieShow v){show=v;} public List<Seat> getSeats(){return seats;}
    public void setSeats(List<Seat> v){seats=v;} public double getTotalAmount(){return totalAmount;}
    public void setTotalAmount(double v){totalAmount=v;} public String getStatus(){return status;}
    public String getPaymentStatus(){return paymentStatus;} public LocalDateTime getBookedAt(){return bookedAt;}
    public Double getRefundAmount(){return refundAmount;}
    public LocalDateTime getRefundedAt(){return refundedAt;}
    public void cancel(){
        status="CANCELLED";
        paymentStatus="REFUNDED";
        refundAmount=totalAmount;
        refundedAt=LocalDateTime.now();
    }
}
