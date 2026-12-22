package com.homework.media_management.repositories;

import com.homework.media_management.entities.Podcast;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;

import java.util.Optional;

import java.util.List;

public interface PodcastRepository extends JpaRepository<Podcast, Long> {
    @EntityGraph(attributePaths = "episodes")
    List<Podcast> findAllByOrderByIdAsc();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Podcast> findForUpdateById(long id);
}
