package com.project.inerrit.restController;

import com.project.inerrit.dto.UserDto;
import com.project.inerrit.entity.User;
import com.project.inerrit.repository.UserRepository;
import com.project.inerrit.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("api/auth")
public class AuthController {

    private final UserService userService;
    private final UserRepository userRepository;

    @PostMapping("/login")
    public ResponseEntity<String> LoginUser(@RequestParam String email,
                                            @RequestParam String password) {
        return ResponseEntity.ok(userService.loginUser(email, password));
    }

    @PostMapping("/register")
    public ResponseEntity<UserDto> createUser(@RequestBody UserDto userDto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.createUser(userDto));
    }

    @GetMapping("/me")
    public ResponseEntity<UserDto> getCurrentUser(Authentication authentication) {

        // JWT se username/email milta hai
        String email = authentication.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // DTO mapping (manual simple)
        UserDto dto = UserDto.builder()
                .id(user.getId())
                .email(user.getEmail())
                .username(user.getUsername())
                .fullName(user.getFullName())
                .location(user.getLocation())
                .bio(user.getBio())
                .active(user.getActive())
                .build();

        return ResponseEntity.ok(dto);
    }
}
