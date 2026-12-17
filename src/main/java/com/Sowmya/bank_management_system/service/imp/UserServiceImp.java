package com.Sowmya.bank_management_system.service.imp;

import com.Mallikarjun1.bank_management_system.dto.userDtos.*;
import com.Sowmya.bank_management_system.dto.userDtos.*;
import com.Sowmya.bank_management_system.entity.User;
import com.Sowmya.bank_management_system.exception.InvalidEmailException;
import com.Sowmya.bank_management_system.exception.InvalidPasswordException;
import com.Sowmya.bank_management_system.exception.UserNotfound;
import com.Sowmya.bank_management_system.exception.UserWithUsernameAlreadyExists;
import com.Sowmya.bank_management_system.repository.UserRepository;
import com.Sowmya.bank_management_system.security.JwtService;
import com.Sowmya.bank_management_system.service.UserService;
import com.Sowmya.bank_management_system.util.ResponseStucture;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserServiceImp implements UserService {

    private final UserRepository userRepository;
    private final ObjectMapper objectMapper;
    private final JwtService jwtService;

    @Override
    public ResponseEntity<ResponseStucture<UserResponseDto>> signup(SignupUserRequestDto requestDto) {

        if (userRepository.existsByUsername(requestDto.getUsername())) {
            throw new UserWithUsernameAlreadyExists(requestDto.getUsername());
        }

        User user = userRepository.save(
                objectMapper.convertValue(requestDto, User.class)
        );

        UserResponseDto userResponseDto =
                objectMapper.convertValue(user, UserResponseDto.class);

        ResponseStucture<UserResponseDto> response = new ResponseStucture<>();

        response.setLocalDateTime(LocalDateTime.now());
        response.setMessage("User registered successfully");
        response.setStatuscode(HttpStatus.CREATED.value());
        response.setData(userResponseDto);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(response);
    }

    @Override
    public ResponseEntity<UserResponseDto> updateUser(UpdateUserRequestDto requestDto) {

        User user = userRepository.findById(requestDto.getId())
                .orElseThrow(
                        () -> new UserNotfound("User not found")
                );

        user.setUsername(requestDto.getUsername());
        user.setRole(requestDto.getRole());

        User updatedUser = userRepository.save(user);

        return ResponseEntity.ok(
                objectMapper.convertValue(updatedUser, UserResponseDto.class)
        );
    }

    @Override
    public ResponseEntity<UserResponseDto> singin(SigninRequestDto requestDto) {

        User user = userRepository
                .findByUsername(requestDto.getUsername())
                .orElseThrow(
                        () -> new InvalidEmailException("Invalid username")
                );

        if (!user.getPassword().equals(requestDto.getPassword())) {
            throw new InvalidPasswordException("Invalid password");
        }

        String token = jwtService.generateToken(user.getUsername());

        UserResponseDto response =
                objectMapper.convertValue(user, UserResponseDto.class);

        response.setToken(token);

        return ResponseEntity.ok(response);
    }

    @Override
    public ResponseEntity<UserResponseDto> updatePassword(
            UpdatePasswordDto updatePasswordDto) {

        User user = userRepository
                .findByUsername(updatePasswordDto.getUsername())
                .orElseThrow(
                        () -> new UserNotfound("Username not found")
                );

        if (!updatePasswordDto.getOldPassword().equals(user.getPassword())) {
            throw new InvalidPasswordException("Invalid old password");
        }

        if (updatePasswordDto.getNewPassword().equals(user.getPassword())) {
            throw new InvalidPasswordException(
                    "New password should not be the same as old password"
            );
        }

        user.setPassword(updatePasswordDto.getNewPassword());

        User updatedUser = userRepository.save(user);

        return ResponseEntity.ok(
                objectMapper.convertValue(updatedUser, UserResponseDto.class)
        );
    }

    @Override
    public ResponseEntity<UserResponseDto> deleteById(Long id) {

        User user = userRepository.findById(id)
                .orElseThrow(
                        () -> new UserNotfound("User not found")
                );

        userRepository.delete(user);

        return ResponseEntity.ok(
                objectMapper.convertValue(
                        user,
                        UserResponseDto.class
                )
        );
    }

    @Override
    public ResponseEntity<UserResponseDto> findById(long id) {

        User user = userRepository.findById(id)
                .orElseThrow(
                        () -> new UserNotfound("User not found")
                );

        return ResponseEntity.status(HttpStatus.FOUND)
                .body(objectMapper.convertValue(user, UserResponseDto.class));
    }

    @Override
    public ResponseEntity<UserResponseDto> findByUsername(String username) {

        User user = userRepository.findByUsername(username)
                .orElseThrow(
                        () -> new UserNotfound("Username not found")
                );

        return ResponseEntity.status(HttpStatus.FOUND)
                .body(objectMapper.convertValue(user, UserResponseDto.class));
    }

    @Override
    public ResponseEntity<List<UserResponseDto>> findAll() {

        List<UserResponseDto> users = new ArrayList<>();

        for (User user : userRepository.findAll()) {
            users.add(
                    objectMapper.convertValue(user, UserResponseDto.class)
            );
        }

        return ResponseEntity.status(HttpStatus.FOUND).body(users);
    }
}
