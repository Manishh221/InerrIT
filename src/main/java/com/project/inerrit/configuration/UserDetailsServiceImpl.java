package com.project.inerrit.configuration;

import com.project.inerrit.dto.CustomUserDetails;
import com.project.inerrit.entity.User;
import com.project.inerrit.globalExceptionHandler.UserNotFoundException;
import com.project.inerrit.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(email).orElseThrow(() ->
                new UserNotFoundException("User does not exist: "));
        return new CustomUserDetails(user);
    }
}
