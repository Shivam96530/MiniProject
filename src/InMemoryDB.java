import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryDB<T> {

    private final Map<Integer, Entry<T>> storage =
            new ConcurrentHashMap<>();

    private volatile boolean running = true;

    private final Thread cleanerThread;
    private final CleanupService<T> cleaner;

    public InMemoryDB() {

        cleaner =
                new CleanupService<>(storage);

        cleanerThread =
                new Thread(cleaner);

        cleanerThread.setDaemon(true);
        cleanerThread.start();
    }

    // ================= Lifecycle =================

    public void stop() {
        running = false;
        System.out.println("DB Stopped");
    }

    public void start() {
        running = true;
        System.out.println("DB Started");
    }

    private void checkRunning() {
        if (!running)
            throw new RuntimeException(
                    "DB is stopped");
    }

    // ================= PUT =================

    public void put(Integer key,
                    T value,
                    Long ttl) {

        checkRunning();

        Entry<T> entry =
                (ttl == null)
                        ? new Entry<>(value)
                        : new Entry<>(value, ttl);

        storage.put(key, entry);

        System.out.println(
                "PUT OK → " + key);
    }

    // ================= GET =================

    public void get(Integer key) {

        checkRunning();

        Entry<T> e = storage.get(key);

        if (e == null)
            throw new RuntimeException(
                    "Key not found");

        if (e.isExpired()) {
            storage.remove(key);
            throw new RuntimeException(
                    "Key expired");
        }

        System.out.println(
                "Value = " + e.getValue());
    }

    // ================= DELETE =================

    public void delete(Integer key) {

        checkRunning();

        if (storage.remove(key) == null)
            throw new RuntimeException(
                    "Key not found");

        System.out.println(
                "Deleted " + key);
    }

    // ================= SHOW =================

    public void showAll() {

        System.out.println(
                "\n--- SAVED INPUTS ---");

        for (Map.Entry<Integer,
                Entry<T>> e :
                storage.entrySet()) {

            Entry<T> val = e.getValue();

            if (val.isExpired()) continue;

            if (val.getExpiryTime() == -1) {

                System.out.println(
                        "Key=" + e.getKey()
                                + " Value=" + val.getValue()
                                + " TTL=No Expiry");
            }
            else {

                System.out.println(
                        "Key=" + e.getKey()
                                + " Value=" + val.getValue()
                                + " TTL Left(ms)="
                                + val.ttlLeft());
            }
        }
    }
}
