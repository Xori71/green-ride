package com.hua.greenride.core.port.model;

import com.hua.greenride.core.model.UserRole;
/**
 * Common interface implemented by each role viewmodel
 */
public interface UserView {
    long id();
    UserRole role();
    Long id();
}
