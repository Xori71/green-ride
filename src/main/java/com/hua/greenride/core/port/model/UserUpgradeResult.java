package com.hua.greenride.core.port.model;

public record UserUpgradeResult(
    boolean success
) {
    public static UserUpgradeResult ok() {
        return new UserUpgradeResult(true);
    }

    public static UserUpgradeResult fail() {
        return new UserUpgradeResult(false);
    }
}
