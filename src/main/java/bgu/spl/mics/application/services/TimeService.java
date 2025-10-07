package bgu.spl.mics.application.services;

import bgu.spl.mics.MicroService;
import bgu.spl.mics.application.messages.CrashedBroadcast;
import bgu.spl.mics.application.messages.TickBroadcast;
import bgu.spl.mics.application.messages.TerminatedBroadcast;
import bgu.spl.mics.application.objects.StatisticalFolder;

/**
 * TimeService acts as the global timer for the system, broadcasting TickBroadcast messages
 * at regular intervals and controlling the simulation's duration.
 */
public class TimeService extends MicroService {

    private int TickTime;
    private int Duration;
    private int currentTime;
    private final StatisticalFolder statisticalFolder;
    private volatile boolean terminatedByBroadcast;

    /**
     * Constructor for TimeService.
     *
     * @param TickTime The duration of each tick in milliseconds.
     * @param Duration The total number of ticks before the service terminates.
     */
    public TimeService(int TickTime, int Duration) {
        super("TimeService");
        this.TickTime = TickTime;
        this.Duration = Duration;
        this.currentTime = 1;
        statisticalFolder=StatisticalFolder.getInstance();
        terminatedByBroadcast = false;
    }

    /**
     * Initializes the TimeService.
     * Starts broadcasting TickBroadcast messages and terminates after the specified duration.
     */
    @Override
    protected void initialize() {

        subscribeBroadcast(TerminatedBroadcast.class, b -> {
            terminatedByBroadcast = true;

            terminate();
        });
        subscribeBroadcast(CrashedBroadcast.class, b -> {
            terminatedByBroadcast = true;
            terminate();
        });

        new Thread(()-> {
            while (currentTime <= Duration && !terminatedByBroadcast && !Thread.currentThread().isInterrupted()) {
                System.out.println("TickService: sending tickBroadcast. time: " + currentTime);
                sendBroadcast(new TickBroadcast(currentTime));
                System.out.println("time service incrementing system runtime");
                statisticalFolder.incrementSystemRuntime(1);
                try{
                    Thread.sleep(TickTime);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }

                currentTime++;
            }
            if (!terminatedByBroadcast) {
                System.out.println("TimeService: sending terminated");
                sendBroadcast(new TerminatedBroadcast());
            }
            terminate();
        }).start();
    }
}
