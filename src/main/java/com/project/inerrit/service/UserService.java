package com.project.inerrit.service;

import com.project.inerrit.dto.UserDto;
import com.project.inerrit.entity.User;
import com.project.inerrit.response.Response;
import org.springframework.data.domain.Page;

import java.util.List;

public interface UserService {

    UserDto createUser(UserDto userDto);
    UserDto getUserById(Long id);
    UserDto getUserByUsername(String username);
    Page<UserDto> getAllUsers(int page, int size);
    List<UserDto> getActiveUsers();
    UserDto updateUser(Long id, UserDto userDto);
    void deleteUser(Long id);
    UserDto verifyUser(Long id);
    UserDto deactivateUser(Long id);
    UserDto activateUser(Long id);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
    String loginUser(String email, String password);
}
