package com.hua.greenride.core.port;

import com.hua.greenride.core.port.model.BanResult;

public interface AdminPort {
    BanResult ban(long adminId, long targetUserId);
    BanResult unban(long adminId, long targetUserId);
}