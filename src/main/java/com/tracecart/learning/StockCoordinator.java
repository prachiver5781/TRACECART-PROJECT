package com.tracecart.learning;

/** Small guarded-block producer/consumer example using wait and notifyAll. */
public class StockCoordinator {
    private int availableUnits = 0;

    public synchronized void addStock(int units) {
        availableUnits += units;
        System.out.println("Producer added stock. Available = " + availableUnits);
        notifyAll();
    }

    public synchronized void takeStock(int units) throws InterruptedException {
        while (availableUnits < units) {
            System.out.println("Consumer waiting for stock...");
            wait(); // releases this object's intrinsic lock while waiting
        }
        availableUnits -= units;
        System.out.println("Consumer processed order. Remaining = " + availableUnits);
    }

    public void runDemo() {
        StockCoordinator monitor = this;
        Thread consumer = new Thread(() -> {
            try { monitor.takeStock(2); }
            catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.out.println("Consumer interrupted safely.");
            }
        }, "TraceCart-Consumer");

        Thread producer = new Thread(() -> {
            try {
                Thread.sleep(300);
                monitor.addStock(5);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }, "TraceCart-Producer");

        consumer.setPriority(Thread.NORM_PRIORITY);
        producer.setPriority(Thread.NORM_PRIORITY);
        consumer.start(); // start() creates a new execution thread; run() does not
        producer.start();
        try {
            consumer.join();
            producer.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("Main thread interrupted while joining.");
        }
    }
}
