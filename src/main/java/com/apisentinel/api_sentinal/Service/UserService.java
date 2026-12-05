package com.apisentinel.api_sentinal.Service;

import com.apisentinel.api_sentinal.Dto.UserRegistrationDto;
import com.apisentinel.api_sentinal.Entity.User;
import com.apisentinel.api_sentinal.Repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final  PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Optional<User> userRegistration(UserRegistrationDto userRegistrationDto){
        String mail = userRegistrationDto.getEmail();
        if(userRepository.findByEmail(mail).isPresent()){
            return Optional.empty();
        }
        String pass = userRegistrationDto.getPassword();
        String encodedpass = passwordEncoder.encode(pass);

        User user = new User();
        user.setUsername(userRegistrationDto.getUsername());
        user.setPassword(encodedpass);
        user.setEmail(mail);
        
        userRepository.save(user);
        return Optional.of(user);
    }
}
