package com.Sowmya.bank_management_system.service;

import com.Mallikarjun1.bank_management_system.dto.userDtos.*;
import com.Sowmya.bank_management_system.dto.userDtos.*;
import com.Sowmya.bank_management_system.util.ResponseStucture;
import org.springframework.http.ResponseEntity;

import java.util.List;


public interface UserService {

    ResponseEntity<ResponseStucture<UserResponseDto>> signup(SignupUserRequestDto requestDto);
    ResponseEntity<UserResponseDto> updateUser(UpdateUserRequestDto requestDto);
    ResponseEntity<UserResponseDto> singin(SigninRequestDto requestDto);
    ResponseEntity<UserResponseDto> updatePassword(UpdatePasswordDto updatePasswordDto);
    ResponseEntity<UserResponseDto> deleteById(Long id);
    ResponseEntity<UserResponseDto> findById(long id);
    ResponseEntity<UserResponseDto> findByUsername(String username);
    ResponseEntity<List<UserResponseDto>> findAll();
}
