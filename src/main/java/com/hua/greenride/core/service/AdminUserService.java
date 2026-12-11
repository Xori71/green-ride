package com.hua.greenride.core.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hua.greenride.core.model.User;
import com.hua.greenride.core.model.UserRole;
import com.hua.greenride.core.model.UserStatus;
import com.hua.greenride.core.port.AdminPort;
import com.hua.greenride.core.port.model.BanResult;
import com.hua.greenride.core.repository.UserRepository;

@Service
public class AdminUserService implements AdminPort {
    private final UserRepository userRepository;

    public AdminUserService(final UserRepository userRepository) {
        if (userRepository == null) throw new NullPointerException();
        this.userRepository = userRepository;
    }

    @Override
    @Transactional
    public BanResult ban(final long adminId, final long targetUserId) {
        return changeStatus(adminId, targetUserId, UserStatus.BANNED);
    }

    @Override
    @Transactional
    public BanResult unban(final long adminId, final long targetUserId) {
        return changeStatus(adminId, targetUserId, UserStatus.ACTIVE);
    }

    private BanResult changeStatus(final long adminId, final long targetUserId, final UserStatus newStatus) {
        // The caller's role is checked here, not only in a controller
        User admin = userRepository.findById(adminId).orElse(null);
        if (admin == null || admin.getRole() != UserRole.ADMIN) return BanResult.fail("Not allowed");

        if (adminId == targetUserId) return BanResult.fail("You cannot change your own status");

        User target = userRepository.findById(targetUserId).orElse(null);
        if (target == null) return BanResult.fail("User not found");
        if (target.getRole() == UserRole.ADMIN) return BanResult.fail("You cannot change an admin");

        target.setStatus(newStatus);
        userRepository.save(target);
        return BanResult.success();
    }
}