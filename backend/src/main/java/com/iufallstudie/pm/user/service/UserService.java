package com.iufallstudie.pm.user.service;

import com.iufallstudie.pm.common.exception.ConflictException;
import com.iufallstudie.pm.common.exception.NotFoundException;
import com.iufallstudie.pm.user.api.dto.CreateUserRequest;
import com.iufallstudie.pm.user.api.dto.UpdateUserRequest;
import com.iufallstudie.pm.user.api.dto.UserResponse;
import com.iufallstudie.pm.user.domain.User;
import com.iufallstudie.pm.user.domain.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, UserMapper userMapper, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<UserResponse> listUsers() {
        return userRepository.findAll().stream()
                .map(userMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public UserResponse getUser(UUID id) {
        return userMapper.toResponse(loadUser(id));
    }

    public UserResponse createUser(CreateUserRequest request) {
        if (userRepository.existsByEmailIgnoreCase(request.email())) {
            throw new ConflictException("E-Mail ist bereits vergeben");
        }
        User user = new User();
        user.setId(UUID.randomUUID());
        user.setEmail(request.email());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setFirstName(request.firstName());
        user.setLastName(request.lastName());
        user.setRole(request.role());
        user.setCreatedAt(Instant.now());
        user.setActive(true);
        return userMapper.toResponse(userRepository.save(user));
    }

    public UserResponse updateUser(UUID id, UpdateUserRequest request) {
        User user = loadUser(id);
        user.setFirstName(request.firstName());
        user.setLastName(request.lastName());
        user.setRole(request.role());
        user.setActive(request.active());
        return userMapper.toResponse(user);
    }

    public void deactivateUser(UUID id) {
        User user = loadUser(id);
        user.setActive(false);
    }

    public User loadUser(UUID id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Nutzer nicht gefunden: " + id));
    }
}
