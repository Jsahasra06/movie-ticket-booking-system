package com.moviebooking.controller;

import com.moviebooking.entity.*;
import com.moviebooking.repository.*;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController @RequestMapping("/api")
public class CatalogController {
    private final MovieRepository movies; private final TheatreRepository theatres; private final ShowRepository shows; private final SeatRepository seats;
    public CatalogController(MovieRepository m, TheatreRepository t, ShowRepository s, SeatRepository se){movies=m;theatres=t;shows=s;seats=se;}

    @GetMapping("/movies") public List<Movie> movies(@RequestParam(required=false) String search) {
        if(search==null || search.isBlank()) return movies.findAll();
        String q=search.toLowerCase();
        return movies.findAll().stream().filter(m->m.getTitle().toLowerCase().contains(q) ||
            (m.getGenre()!=null && m.getGenre().toLowerCase().contains(q))).toList();
    }
    @GetMapping("/movies/{id}") public Movie movie(@PathVariable Long id){return movies.findById(id).orElseThrow();}
    @GetMapping("/theatres") public List<Theatre> theatres(){return theatres.findAll();}
    @GetMapping("/shows/{movieId}") public List<MovieShow> shows(@PathVariable Long movieId){return shows.findByMovieId(movieId);}
    @GetMapping("/seats/{showId}") public List<Seat> seats(@PathVariable Long showId){return seats.findByShowIdOrderBySeatNumber(showId);}
}
