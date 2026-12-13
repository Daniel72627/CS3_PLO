import java.time.LocalDateTime;
public record Call(String id, LocalDateTime arrival, int severity, int location) { }
