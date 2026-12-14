package com.moviebooking.entity;

import jakarta.persistence.*;

@Entity
public class Theatre {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    private String name;
    private String location;
    public Long getId(){return id;} public String getName(){return name;}
    public void setName(String v){name=v;} public String getLocation(){return location;}
    public void setLocation(String v){location=v;}
}
