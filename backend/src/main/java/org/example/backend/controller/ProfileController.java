package org.example.backend.controller;

import jakarta.transaction.Transactional;
import org.example.backend.dto.ProfileRequest_DTO;
import org.example.backend.dto.ProfileResponse_DTO;
import org.example.backend.model.ExtraInfo;
import org.example.backend.model.Profile;
import org.example.backend.repository.ExtraInfoRepository;
import org.example.backend.repository.LogRepository;
import org.example.backend.repository.ProfileRepository;
import org.example.backend.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
public class ProfileController {
    ProfileRepository profileRepository;
    ExtraInfoRepository extraInfoRepository;
    UserRepository userRepository;
    LogRepository logRepository;

    public ProfileController(ProfileRepository profileRepository, ExtraInfoRepository extraInfoRepository, UserRepository userRepository, LogRepository logRepository){
        this.profileRepository = profileRepository;
        this.extraInfoRepository = extraInfoRepository;
        this.userRepository = userRepository;
        this.logRepository = logRepository;
    }

    @GetMapping("/profiles")
    public List<ProfileResponse_DTO> getProfiles(@RequestAttribute("currentUserId") Long currentUserId){
        return profileRepository.findAllByUserId(currentUserId)
                                .stream()
                                .map(profile -> new ProfileResponse_DTO(profile))
                                .collect(Collectors.toList());
    }

    @PostMapping("/profiles")
    public ResponseEntity<ProfileResponse_DTO> createProfile(@RequestBody ProfileRequest_DTO dto, @RequestAttribute("currentUserId") Long currentUserId){
        Profile profile = new Profile(dto.getLastName(), dto.getFirstName(), dto.getDateOfBirth(), dto.getGender(), dto.getOccupation(), dto.getCity());
        // The owner comes from the session, never from the request body
        profile.setUser(userRepository.getReferenceById(currentUserId));
        Profile newProfile = profileRepository.save(profile);
        ExtraInfo extraInfo = new ExtraInfo(newProfile, "", "", "", "", "", "", "", "", "");
        extraInfoRepository.save(extraInfo);
        return ResponseEntity.status(HttpStatus.CREATED).body(new ProfileResponse_DTO(newProfile));
    }

    @PutMapping("/profiles/{id}")
    public ResponseEntity<ProfileResponse_DTO> updateProfile(@PathVariable long id, @RequestBody ProfileRequest_DTO dto, @RequestAttribute("currentUserId") Long currentUserId){
        Optional<Profile> profileToCheck = profileRepository.findByIdAndUserId(id, currentUserId);
        if (profileToCheck.isPresent()){
            Profile profileToUpdate = profileToCheck.get();
            profileToUpdate.setLastName(dto.getLastName());
            profileToUpdate.setFirstName(dto.getFirstName());
            profileToUpdate.setDateOfBirth(dto.getDateOfBirth());
            profileToUpdate.setGender(dto.getGender());
            profileToUpdate.setOccupation(dto.getOccupation());
            profileToUpdate.setCity(dto.getCity());
            profileRepository.save(profileToUpdate);
            return ResponseEntity.status(HttpStatus.OK).body(new ProfileResponse_DTO(profileToUpdate));
        }
        else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    @Transactional
    @DeleteMapping("/profiles/{id}")
    public ResponseEntity<Void> deleteProfile(@PathVariable long id, @RequestAttribute("currentUserId") Long currentUserId){
        Optional<Profile> profileToCheck = profileRepository.findByIdAndUserId(id, currentUserId);
        if (profileToCheck.isPresent()){
            Profile profileToDelete = profileToCheck.get();
            logRepository.deleteAllByProfileId(profileToDelete.getId());
            extraInfoRepository.deleteByProfileId(profileToDelete.getId());
            profileRepository.delete(profileToDelete);
            return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
        }
        else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }
}
