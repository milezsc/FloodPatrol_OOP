package com.floodpatrol.game;

public final class ActionResult {
    private final boolean success;
    private final String message;
    private final boolean turnConsumed;

    private ActionResult(boolean success, String message, boolean turnConsumed) {
        this.success = success;
        this.message = message;
        this.turnConsumed = turnConsumed;
    }

    public static ActionResult success(String message) {
        return new ActionResult(true, message, true);
    }

    public static ActionResult failure(String message) {
        return new ActionResult(false, message, false);
    }

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public boolean isTurnConsumed() {
        return turnConsumed;
    }
}
