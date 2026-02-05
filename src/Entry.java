import java.time.Instant;

public class Entry<T> {

    private final T value;
    private final long expiryTime; // -1 = no expiry

    public Entry(T value) {
        this.value = value;
        this.expiryTime = -1;
    }

    public Entry(T value, long ttlMillis) {
        this.value = value;
        this.expiryTime =
                Instant.now().toEpochMilli() + ttlMillis;
    }

    public T getValue() {
        return value;
    }

    public long getExpiryTime() {
        return expiryTime;
    }

    public boolean isExpired() {
        return expiryTime != -1 &&
                Instant.now().toEpochMilli() >= expiryTime;
    }

    public long ttlLeft() {
        if (expiryTime == -1) return -1;
        return expiryTime -
                Instant.now().toEpochMilli();
    }
}
