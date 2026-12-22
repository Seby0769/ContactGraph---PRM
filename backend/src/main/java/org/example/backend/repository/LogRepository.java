package org.example.backend.repository;

import org.example.backend.model.Log;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LogRepository extends JpaRepository<Log, Long> {
    List<Log> findAllByProfileId(Long profileId);
    Optional<Log> findByIdAndProfileUserId(Long id, Long userId);
    void deleteAllByProfileId(Long profileId);
}
