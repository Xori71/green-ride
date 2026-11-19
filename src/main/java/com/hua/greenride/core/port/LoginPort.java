package com.hua.greenride.core.port;

import com.hua.greenride.core.port.model.LoginRequest;
import com.hua.greenride.core.port.model.LoginResult;

public interface LoginPort {
    public LoginResult login(LoginRequest request);
}
