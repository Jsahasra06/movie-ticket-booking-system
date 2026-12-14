package com.moviebooking.config;

import com.moviebooking.entity.*;
import com.moviebooking.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Configuration
public class DataSeeder {
    @Bean
    CommandLineRunner seed(MovieRepository movies, TheatreRepository theatres,
                           ShowRepository shows, SeatRepository seats) {
        return args -> {
            List<Movie> catalogue = new ArrayList<>();
            catalogue.add(createMovie("The Last Journey", "Adventure", "English", 128,
                "A fearless explorer crosses an unknown world to save the people she loves.",
                "https://images.unsplash.com/photo-1489599849927-2ee91cede3ba?w=700"));
            catalogue.add(createMovie("City Lights", "Drama", "Hindi", 116,
                "An emotional story of hope, friendship and second chances in a bustling city.",
                "https://images.unsplash.com/photo-1440404653325-ab127d49?w=700"));
            catalogue.add(createMovie("Neon Horizon", "Sci-Fi", "English", 142,
                "Humanity discovers a signal beyond the stars, leading to a journey that changes everything.",
                "https://images.unsplash.com/photo-1446776811953-b23d57bd21aa?w=700"));
            catalogue.add(createMovie("The Silent Sea", "Thriller", "Hindi", 109,
                "A family uncovers a dangerous secret on a remote island.",
                "https://images.unsplash.com/photo-1500530855697-b586d89ba3ee?w=700"));
            catalogue.add(createMovie("Midnight in Mumbai", "Romance", "Hindi", 124,
                "Two strangers cross paths during one unforgettable night in Mumbai.",
                "https://images.unsplash.com/photo-1514222134-b57cbb8ce905?w=700"));
            catalogue.add(createMovie("Beyond the Summit", "Adventure", "English", 136,
                "A daring team attempts a legendary mountain climb with a secret at stake.",
                "https://images.unsplash.com/photo-1464822759023-fed622ff2c3b?w=700"));
            catalogue.add(createMovie("Grand Heist", "Action", "Tamil", 132,
                "A brilliant crew plans the most audacious robbery of the decade.",
                "https://images.unsplash.com/photo-1480714378408-67cf0d13bc1b?w=700"));
            catalogue.add(createMovie("Paper Planes", "Family", "English", 98,
                "A shy young dreamer finds courage through a magical paper airplane contest.",
                "https://images.unsplash.com/photo-1503454537195-1dcabb73ffb9?w=700"));
            catalogue.add(createMovie("Monsoon Stories", "Drama", "Malayalam", 121,
                "Four lives intertwine during one extraordinary monsoon season.",
                "https://images.unsplash.com/photo-1519692933481-e162a57d6721?w=700"));
            catalogue.add(createMovie("Velocity", "Action", "English", 118,
                "An elite racing team enters a high-speed international championship.",
                "https://images.unsplash.com/photo-1503376780353-7e6692767b70?w=700"));
            catalogue.add(createMovie("Lost Kingdom", "Fantasy", "Hindi", 147,
                "A young historian discovers a hidden kingdom that exists beyond time.",
                "https://images.unsplash.com/photo-1518709268805-4e9042af9f23?w=700"));
            catalogue.add(createMovie("The Final Note", "Musical", "Tamil", 112,
                "An aspiring singer gets one final chance to reclaim her dream.",
                "https://images.unsplash.com/photo-1507838153414-b4b713384a76?w=700"));
            catalogue.add(createMovie("Orbit Seven", "Sci-Fi", "English", 139,
                "The crew of a remote space station races to prevent an atmospheric disaster.",
                "https://images.unsplash.com/photo-1451187580459-43490279c0fa?w=700"));
            catalogue.add(createMovie("Laugh Out Loud", "Comedy", "Hindi", 126,
                "A chaotic family wedding turns into an unpredictable adventure.",
                "https://images.unsplash.com/photo-1527224857830-43a7acc85260?w=700"));

            for (Movie seeded : catalogue) {
                boolean exists = movies.findAll().stream()
                    .anyMatch(movie -> movie.getTitle().equalsIgnoreCase(seeded.getTitle()));
                if (!exists) movies.save(seeded);
            }

            List<Movie> available = movies.findAll();
            List<Theatre> availableTheatres = new ArrayList<>();
            String[][] theatreData = {
                {"PVR Central", "Hyderabad"},
                {"INOX Galaxy", "Banjara Hills"},
                {"Cinepolis Downtown", "Hitech City"},
                {"Asian Cinemas", "Gachibowli"},
                {"Miraj Cinemas", "Madhapur"},
                {"Prasads IMAX", "NTR Gardens"}
            };

            for (String[] data : theatreData) {
                Theatre theatre = theatres.findAll().stream()
                    .filter(existing -> existing.getName().equalsIgnoreCase(data[0]))
                    .findFirst()
                    .orElseGet(() -> {
                        Theatre created = new Theatre();
                        created.setName(data[0]);
                        created.setLocation(data[1]);
                        return theatres.save(created);
                    });
                availableTheatres.add(theatre);
            }

            for (int movieIndex = 0; movieIndex < available.size(); movieIndex++) {
                Movie movie = available.get(movieIndex);
                List<MovieShow> movieShows = shows.findByMovieId(movie.getId());
                for (int theatreIndex = 0; theatreIndex < availableTheatres.size(); theatreIndex++) {
                    Theatre theatre = availableTheatres.get(theatreIndex);
                    for (int dayOffset = 1; dayOffset <= 3; dayOffset++) {
                        int hour = 10 + ((movieIndex * 2 + theatreIndex * 3 + dayOffset * 2) % 12);
                        int minute = (movieIndex + theatreIndex + dayOffset) % 2 == 0 ? 0 : 30;
                        LocalDateTime showTime = LocalDateTime.now().plusDays(dayOffset)
                            .withHour(hour).withMinute(minute).withSecond(0).withNano(0);
                        boolean showExists = movieShows.stream().anyMatch(existing ->
                            existing.getTheatre().getId().equals(theatre.getId())
                                && existing.getShowTime().equals(showTime));
                        if (showExists) continue;

                        MovieShow show = new MovieShow();
                        show.setMovie(movie);
                        show.setTheatre(theatre);
                        show.setShowTime(showTime);
                        show.setTicketPrice(theatreIndex == 0 ? 180 : theatreIndex == 1 ? 220 : 250);
                        movieShows.add(shows.save(show));

                        for (int row = 0; row < 5; row++) {
                            for (int col = 1; col <= 10; col++) {
                                Seat seat = new Seat();
                                seat.setShow(show);
                                seat.setSeatNumber((char) ('A' + row) + String.valueOf(col));
                                seat.setBooked(false);
                                seats.save(seat);
                            }
                        }
                    }
                }
            }
        };
    }

    private static Movie createMovie(String title, String genre, String language,
                                     int duration, String description, String posterUrl) {
        Movie movie = new Movie();
        movie.setTitle(title);
        movie.setGenre(genre);
        movie.setLanguage(language);
        movie.setDurationMinutes(duration);
        movie.setDescription(description);
        movie.setPosterUrl(posterUrl);
        return movie;
    }
}
