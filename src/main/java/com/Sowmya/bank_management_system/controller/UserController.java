package com.Sowmya.bank_management_system.controller;

import com.Mallikarjun1.bank_management_system.dto.userDtos.*;
import com.Sowmya.bank_management_system.dto.userDtos.*;
import com.Sowmya.bank_management_system.service.UserService;
import com.Sowmya.bank_management_system.util.ResponseStucture;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping("/signup")
    public ResponseEntity<ResponseStucture<UserResponseDto>> signup(
            @RequestBody @Valid SignupUserRequestDto requestDto) {

        return userService.signup(requestDto);
    }

    @PutMapping
    public ResponseEntity<UserResponseDto> updateUser(
            @RequestBody @Valid UpdateUserRequestDto requestDto) {

        return userService.updateUser(requestDto);
    }

    @PostMapping("/signin")
    public ResponseEntity<UserResponseDto> singin(
            @RequestBody @Valid SigninRequestDto requestDto) {

        return userService.singin(requestDto);
    }

    @PatchMapping
    public ResponseEntity<UserResponseDto> updatePassword(
            @RequestBody @Valid UpdatePasswordDto updatePasswordDto) {

        return userService.updatePassword(updatePasswordDto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<UserResponseDto> deleteById(
            @PathVariable Long id) {

        return userService.deleteById(id);
    }

    @GetMapping("/all")
    public ResponseEntity<List<UserResponseDto>> findAll() {

        return userService.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponseDto> findById(
            @PathVariable long id) {

        return userService.findById(id);
    }

    @GetMapping
    public ResponseEntity<UserResponseDto> findByUsername(
            @RequestHeader String username) {

        return userService.findByUsername(username);
    }
}
