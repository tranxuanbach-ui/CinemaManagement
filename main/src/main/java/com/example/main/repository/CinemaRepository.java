package com.example.main.repository;

import com.example.main.entity.Cinema;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CinemaRepository extends JpaRepository<Cinema, Long> {
    @Query("SELECT c FROM Cinema c JOIN FETCH c.system ORDER BY c.system.name ASC, c.name ASC")
    List<Cinema> findAllWithSystem();

    List<Cinema> findBySystemId(Long systemId);

    boolean existsByNameIgnoreCaseAndSystemId(String name, Long systemId);

    Optional<Cinema> findByNameIgnoreCaseAndSystemId(String name, Long systemId);
}
