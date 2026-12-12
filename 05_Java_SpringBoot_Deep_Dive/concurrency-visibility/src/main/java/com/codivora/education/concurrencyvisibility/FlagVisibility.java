package com.codivora.education.concurrencyvisibility;

public class FlagVisibility {

  private boolean plainStop;
  private volatile boolean volatileStop;
  private volatile long plainSpins;
  private volatile long volatileSpins;

  public SpinOutcome spinOnPlainFlag(long runMillis, long joinMillis) throws InterruptedException {
    Thread spinner =
        new Thread(
            () -> {
              long local = 0;
              while (!plainStop) {
                local++;
              }
              plainSpins = local;
            });
    spinner.setDaemon(true);
    spinner.start();
    Thread.sleep(runMillis);
    long startedWaiting = System.currentTimeMillis();
    plainStop = true;
    spinner.join(joinMillis);
    boolean stopped = !spinner.isAlive();
    return new SpinOutcome(
        stopped, System.currentTimeMillis() - startedWaiting, stopped ? plainSpins : 0);
  }

  public SpinOutcome spinOnVolatileFlag(long runMillis, long joinMillis)
      throws InterruptedException {
    Thread spinner =
        new Thread(
            () -> {
              long local = 0;
              while (!volatileStop) {
                local++;
              }
              volatileSpins = local;
            });
    spinner.setDaemon(true);
    spinner.start();
    Thread.sleep(runMillis);
    long startedWaiting = System.currentTimeMillis();
    volatileStop = true;
    spinner.join(joinMillis);
    boolean stopped = !spinner.isAlive();
    return new SpinOutcome(
        stopped, System.currentTimeMillis() - startedWaiting, stopped ? volatileSpins : 0);
  }
}
