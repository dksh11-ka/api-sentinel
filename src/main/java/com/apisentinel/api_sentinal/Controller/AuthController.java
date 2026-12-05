package com.apisentinel.api_sentinal.Controller;

import com.apisentinel.api_sentinal.Dto.LoginResponseDto;
import com.apisentinel.api_sentinal.Dto.UserLoginRequestDto;
import com.apisentinel.api_sentinal.Dto.UserRegistrationDto;
import com.apisentinel.api_sentinal.Dto.UserRegistrationResponseDto;
import com.apisentinel.api_sentinal.Entity.User;
import com.apisentinel.api_sentinal.Service.JwtService;
import com.apisentinel.api_sentinal.Service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final UserService userService;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthController(AuthenticationManager authenticationManager, UserService userService, JwtService jwtService) {
        this.authenticationManager = authenticationManager;
        this.userService = userService;
        this.jwtService = jwtService;
    }

    @PostMapping("/register")
    public ResponseEntity<UserRegistrationResponseDto> registerUser(@Valid
                                                                        @RequestBody UserRegistrationDto
                                                                                userRegistrationDto){
        Optional<User> user = userService.userRegistration(userRegistrationDto);

        if(user.isEmpty()){
            return ResponseEntity.status(409).build();
        }
        UserRegistrationResponseDto userRegistrationResponseDto = new UserRegistrationResponseDto(
                user.get().getId(),
                user.get().getUsername(),
                user.get().getEmail(),
                "User Created Successfully"
        );

        return ResponseEntity.status(201).body(userRegistrationResponseDto);
    }
    @PostMapping("/login")
    public ResponseEntity<LoginResponseDto> loginUser(
            @Valid @RequestBody UserLoginRequestDto userLoginRequestDto) {

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        userLoginRequestDto.getEmail(),
                        userLoginRequestDto.getPassword()
                )
        );

        String token = jwtService.generateToken(authentication.getName());

        LoginResponseDto loginResponseDto = new LoginResponseDto();
        loginResponseDto.setToken(token);
        loginResponseDto.setMessage("User login Successfully");

        return ResponseEntity.ok(loginResponseDto);
    }
}
