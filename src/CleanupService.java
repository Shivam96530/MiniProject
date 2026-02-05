import java.util.Map;

public class CleanupService<T> implements Runnable {

    private final Map<Integer, Entry<T>> storage;
    private volatile boolean running = true;

    public CleanupService(
            Map<Integer, Entry<T>> storage) {
        this.storage = storage;
    }

    public void stopCleaner() {
        running = false;
    }

    @Override
    public void run() {

        System.out.println(
                "[Cleanup] Service Started");

        while (running) {

            try {

                int removed = 0;

                for (Integer key : storage.keySet()) {

                    Entry<T> entry =
                            storage.get(key);

                    if (entry != null &&
                            entry.isExpired()) {

                        storage.remove(key);
                        removed++;
                    }
                }

                if (removed > 0) {
                    System.out.println(
                            "[Cleanup] Removed "
                                    + removed + " expired keys");
                }

                Thread.sleep(1000);

            } catch (Exception e) {
                System.out.println(
                        "[Cleanup Error] "
                                + e.getMessage());
            }
        }

        System.out.println(
                "[Cleanup] Stopped");
    }
}
