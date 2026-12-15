package com.tracecart.app;

import com.tracecart.db.Schema;
import com.tracecart.ui.MainMenu;
import com.tracecart.learning.LearningShowcase;

public class Main {
    public static void main(String[] args) {
        try {
            Schema.create();
            if (args.length > 0 && args[0].equalsIgnoreCase("--learning-demo")) {
                LearningShowcase.run();
            } else {
                new MainMenu().start();
            }
        } catch (Exception e) {
            System.out.println("Could not start TraceCart: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
