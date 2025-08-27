package com.writerbubble.draftcircle.services.users;

import com.writerbubble.draftcircle.dtos.auth.LoginRequestDto;
import com.writerbubble.draftcircle.dtos.auth.JwtTokenInfoDto;
import com.writerbubble.draftcircle.dtos.auth.LogoutRequestDto;
import com.writerbubble.draftcircle.exceptions.users.AuthenticationException;

public interface AuthenticationService {
    JwtTokenInfoDto login(LoginRequestDto loginRequest);
    JwtTokenInfoDto refresh(String refreshToken) throws AuthenticationException;
    void revokeToken(LogoutRequestDto request) throws AuthenticationException;
}
