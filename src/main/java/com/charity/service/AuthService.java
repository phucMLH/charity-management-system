package com.charity.service;

import com.charity.dto.request.LoginRequest;
import com.charity.dto.request.SignupRequest;
import com.charity.dto.response.JwtResponse;
import com.charity.dto.response.MessageResponse;

public interface AuthService {
    JwtResponse authenticateUser(LoginRequest loginRequest);
    MessageResponse registerUser(SignupRequest signupRequest);
}
