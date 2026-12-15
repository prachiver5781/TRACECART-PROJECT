package com.tracecart.learning;

/** Observes JVM-managed thread states for the concurrency syllabus. */
public class ThreadStateReporter {
    public void showStates() throws InterruptedException {
        Thread worker = new Thread(() -> {
            try {
                Thread.sleep(150);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }, "TraceCart-State-Demo");

        System.out.println("Before start: " + worker.getState()); // NEW
        worker.start();
        System.out.println("After start: " + worker.getState());  // usually RUNNABLE
        worker.join();
        System.out.println("After join: " + worker.getState());  // TERMINATED
    }
}
