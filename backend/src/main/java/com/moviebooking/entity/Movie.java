package com.moviebooking.entity;

import jakarta.persistence.*;

@Entity
public class Movie {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false) private String title;
    private String genre;
    private String language;
    private Integer durationMinutes;
    @Column(length=1000) private String description;
    private String posterUrl;
    public Long getId(){return id;} public String getTitle(){return title;}
    public void setTitle(String v){title=v;} public String getGenre(){return genre;}
    public void setGenre(String v){genre=v;} public String getLanguage(){return language;}
    public void setLanguage(String v){language=v;} public Integer getDurationMinutes(){return durationMinutes;}
    public void setDurationMinutes(Integer v){durationMinutes=v;} public String getDescription(){return description;}
    public void setDescription(String v){description=v;} public String getPosterUrl(){return posterUrl;}
    public void setPosterUrl(String v){posterUrl=v;}
}
