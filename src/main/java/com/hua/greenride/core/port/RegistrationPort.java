package com.hua.greenride.core.port;

import com.hua.greenride.core.port.model.RegistrationRequest;
import com.hua.greenride.core.port.model.RegistrationResult;

public interface RegistrationPort {
    RegistrationResult register(final RegistrationRequest request);
}
