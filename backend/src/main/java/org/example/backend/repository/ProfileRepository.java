package org.example.backend.repository;

import org.example.backend.model.Profile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProfileRepository extends JpaRepository<Profile, Long> {
    List<Profile> findAllByUserId(Long userId);
    Optional<Profile> findByIdAndUserId(Long id, Long userId);
}
