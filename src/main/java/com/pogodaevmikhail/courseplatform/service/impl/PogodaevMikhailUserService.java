package com.pogodaevmikhail.courseplatform.service.impl;

import com.pogodaevmikhail.courseplatform.dto.response.PogodaevMikhailUserResponse;
import com.pogodaevmikhail.courseplatform.entity.PogodaevMikhailUser;
import com.pogodaevmikhail.courseplatform.exception.PogodaevMikhailResourceNotFoundException;
import com.pogodaevmikhail.courseplatform.repository.PogodaevMikhailUserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class PogodaevMikhailUserService {

    private final PogodaevMikhailUserRepository userRepository;

    public List<PogodaevMikhailUserResponse> getAll() {
        return userRepository.findAll().stream().map(this::toResponse).collect(Collectors.toList());
    }

    public PogodaevMikhailUserResponse getById(Long id) {
        return toResponse(userRepository.findById(id)
                .orElseThrow(() -> new PogodaevMikhailResourceNotFoundException("User not found: " + id)));
    }

    public PogodaevMikhailUserResponse getByUsername(String username) {
        return toResponse(userRepository.findByUsername(username)
                .orElseThrow(() -> new PogodaevMikhailResourceNotFoundException("User not found: " + username)));
    }

    @Transactional
    public PogodaevMikhailUserResponse update(Long id, PogodaevMikhailUser updates, String currentUsername) {
        PogodaevMikhailUser user = userRepository.findById(id)
                .orElseThrow(() -> new PogodaevMikhailResourceNotFoundException("User not found: " + id));

        if (updates.getFirstName() != null) user.setFirstName(updates.getFirstName());
        if (updates.getLastName() != null) user.setLastName(updates.getLastName());
        if (updates.getAvatarUrl() != null) user.setAvatarUrl(updates.getAvatarUrl());

        return toResponse(userRepository.save(user));
    }

    @Transactional
    public void delete(Long id) {
        userRepository.findById(id)
                .orElseThrow(() -> new PogodaevMikhailResourceNotFoundException("User not found: " + id));
        userRepository.deleteById(id);
        log.info("User deleted: {}", id);
    }

    private PogodaevMikhailUserResponse toResponse(PogodaevMikhailUser u) {
        return PogodaevMikhailUserResponse.builder()
                .id(u.getId())
                .username(u.getUsername())
                .email(u.getEmail())
                .firstName(u.getFirstName())
                .lastName(u.getLastName())
                .role(u.getRole().name())
                .avatarUrl(u.getAvatarUrl())
                .createdAt(u.getCreatedAt())
                .build();
    }
}
