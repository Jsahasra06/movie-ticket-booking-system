package com.moviebooking.repository;
import com.moviebooking.entity.MovieShow;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface ShowRepository extends JpaRepository<MovieShow,Long> {
    List<MovieShow> findByMovieId(Long movieId);
}
