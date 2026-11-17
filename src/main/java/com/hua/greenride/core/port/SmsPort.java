package com.hua.greenride.core.port;

import com.hua.greenride.core.port.model.SendSmsResult;
import com.hua.greenride.core.port.model.SendSmsRequest;

public interface SmsPort {
    SendSmsResult send(final SendSmsRequest request);
}
