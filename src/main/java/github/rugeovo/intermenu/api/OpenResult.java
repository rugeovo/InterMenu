package github.rugeovo.intermenu.api;

import java.util.Objects;
import java.util.Optional;

/** 打开请求的终态。只有 OPENED 携带会话。 */
public final class OpenResult {
    public enum Status {
        OPENED, MENU_NOT_FOUND, PLAYER_OFFLINE, CANCELLED, SUPERSEDED, DISABLED, FAILED
    }

    private final Status status;
    private final MenuSession session;

    private OpenResult(Status status, MenuSession session) {
        this.status = status;
        this.session = session;
    }

    public static OpenResult opened(MenuSession session) {
        return new OpenResult(Status.OPENED, Objects.requireNonNull(session));
    }

    public static OpenResult rejected(Status status) {
        if (status == Status.OPENED) throw new IllegalArgumentException("OPENED requires a session");
        return new OpenResult(Objects.requireNonNull(status), null);
    }

    public Status getStatus() { return status; }
    public boolean isOpened() { return status == Status.OPENED; }
    public Optional<MenuSession> getSession() { return Optional.ofNullable(session); }
}
