package service;

public class AutoSaveTask implements Runnable {
    private final PeerTutorService service;
    private final long intervalMillis;

    public AutoSaveTask(PeerTutorService service, long intervalMillis) {
        this.service = service;
        this.intervalMillis = intervalMillis;
    }

    @Override
    public void run() {
        while (!Thread.currentThread().isInterrupted()) {
            try {
                Thread.sleep(intervalMillis);
                synchronized (service) {
                    service.saveData();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }
}