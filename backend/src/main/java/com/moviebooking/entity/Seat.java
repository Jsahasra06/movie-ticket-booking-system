package com.moviebooking.entity;

import jakarta.persistence.*;

@Entity
@Table(name="show_seats", uniqueConstraints=@UniqueConstraint(columnNames={"show_id","seatNumber"}))
public class Seat {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional=false) @JoinColumn(name="show_id") private MovieShow show;
    private String seatNumber;
    private boolean booked;
    public Long getId(){return id;} public MovieShow getShow(){return show;}
    public void setShow(MovieShow v){show=v;} public String getSeatNumber(){return seatNumber;}
    public void setSeatNumber(String v){seatNumber=v;} public boolean isBooked(){return booked;}
    public void setBooked(boolean v){booked=v;}
}
