package support;

public final class ScenarioOutcome {
    private static volatile String blockedReason;

    private ScenarioOutcome() {}

    public static void reset() {
        blockedReason = null;
    }

    public static void markBlocked(String reason) {
        blockedReason = reason;
    }

    public static boolean isBlocked() {
        return blockedReason != null;
    }

    public static String blockedReason() {
        return blockedReason;
    }
}
