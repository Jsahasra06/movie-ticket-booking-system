package com.moviebooking.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity @Table(name="movie_shows")
public class MovieShow {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional=false) private Movie movie;
    @ManyToOne(optional=false) private Theatre theatre;
    private LocalDateTime showTime;
    private double ticketPrice;
    public Long getId(){return id;} public Movie getMovie(){return movie;}
    public void setMovie(Movie v){movie=v;} public Theatre getTheatre(){return theatre;}
    public void setTheatre(Theatre v){theatre=v;} public LocalDateTime getShowTime(){return showTime;}
    public void setShowTime(LocalDateTime v){showTime=v;} public double getTicketPrice(){return ticketPrice;}
    public void setTicketPrice(double v){ticketPrice=v;}
}
