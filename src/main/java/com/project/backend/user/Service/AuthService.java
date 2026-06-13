package com.project.backend.user.Service;

import com.project.backend.user.dtos.LoginDto;
import com.project.backend.user.dtos.RegisterDto;
import com.project.backend.user.entity.User;
import com.project.backend.user.jwt.JwtUtil;
import com.project.backend.user.repository.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    @Autowired
    private UserRepo userRepo;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public String registerUser(RegisterDto request) {

        User user = new User();

        user.setEmail(request.getEmail());

        user.setPassword(
                passwordEncoder.encode(
                        request.getPassword()));

        userRepo.save(user);

        return "User Registered";
    }

    public String loginUser(LoginDto request) {

        User user;
        user = userRepo.findByEmail(request.getEmail());
        if (user == null){
            throw new RuntimeException("User not found");
        }

        boolean match = passwordEncoder.matches(
                        request.getPassword(),
                        user.getPassword());

        if (match) {
            return jwtUtil.generateToken(
                    user.getEmail());
        }

        throw new RuntimeException(
                "Invalid Credentials");
    }


    public User getUserByEmail(String email) {
        return userRepo.findByEmail(email);
    }
}