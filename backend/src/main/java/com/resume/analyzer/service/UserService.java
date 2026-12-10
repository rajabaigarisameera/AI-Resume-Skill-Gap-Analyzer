package com.resume.analyzer.service;

import com.resume.analyzer.dto.AuthResponse;
import com.resume.analyzer.dto.LoginRequest;
import com.resume.analyzer.dto.RegisterRequest;
import com.resume.analyzer.dto.UserProfileDTO;
import com.resume.analyzer.entity.User;
import com.resume.analyzer.entity.UserProfile;
import com.resume.analyzer.exception.ResourceNotFoundException;
import com.resume.analyzer.repository.UserProfileRepository;
import com.resume.analyzer.repository.UserRepository;
import com.resume.analyzer.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final UserProfileRepository userProfileRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already registered");
        }

        User user = new User();
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setPhone(request.getPhone());

        user = userRepository.save(user);

        // Create user profile
        UserProfile profile = new UserProfile();
        profile.setUser(user);
        profile.setYearsOfExperience(0);
        userProfileRepository.save(profile);

        String token = jwtTokenProvider.generateToken(user.getEmail());

        return new AuthResponse(token, "Bearer", user.getId(), user.getEmail(), 
                               user.getFirstName(), user.getLastName());
    }

    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("Invalid email or password"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("Invalid email or password");
        }

        if (!user.getIsActive()) {
            throw new RuntimeException("Account is deactivated");
        }

        String token = jwtTokenProvider.generateToken(user.getEmail());

        return new AuthResponse(token, "Bearer", user.getId(), user.getEmail(),
                               user.getFirstName(), user.getLastName());
    }

    public UserProfileDTO getUserProfile(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        UserProfile profile = userProfileRepository.findByUserId(userId)
                .orElse(new UserProfile());

        UserProfileDTO dto = new UserProfileDTO();
        dto.setUserId(user.getId());
        dto.setEmail(user.getEmail());
        dto.setFirstName(user.getFirstName());
        dto.setLastName(user.getLastName());
        dto.setPhone(user.getPhone());
        dto.setBio(profile.getBio());
        dto.setLinkedinUrl(profile.getLinkedinUrl());
        dto.setGithubUrl(profile.getGithubUrl());
        dto.setPortfolioUrl(profile.getPortfolioUrl());
        dto.setLocation(profile.getLocation());
        dto.setIndustry(profile.getIndustry());
        dto.setYearsOfExperience(profile.getYearsOfExperience());
        return dto;
    }

    @Transactional
    public UserProfileDTO updateUserProfile(Long userId, UserProfileDTO dto) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        UserProfile profile = userProfileRepository.findByUserId(userId)
                .orElse(new UserProfile());

        user.setFirstName(dto.getFirstName());
        user.setLastName(dto.getLastName());
        user.setPhone(dto.getPhone());
        userRepository.save(user);

        profile.setUser(user);
        profile.setBio(dto.getBio());
        profile.setLinkedinUrl(dto.getLinkedinUrl());
        profile.setGithubUrl(dto.getGithubUrl());
        profile.setPortfolioUrl(dto.getPortfolioUrl());
        profile.setLocation(dto.getLocation());
        profile.setIndustry(dto.getIndustry());
        profile.setYearsOfExperience(dto.getYearsOfExperience());
        userProfileRepository.save(profile);

        return getUserProfile(userId);
    }

    public User getUserById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }
}
