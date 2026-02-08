package com.saptarshi.cmdguru;

import com.saptarshi.cmdguru.config.ConfigManager;

import java.util.List;
import java.util.Scanner;

public class Configurator {

    public static void run() {

        List<String> models = ConfigManager.getAllModels();

        System.out.println("Available models:\n");
        for (int i = 0; i < models.size(); i++) {
            System.out.printf("%d) %s%n", i + 1, models.get(i));
        }

        System.out.print("\nSelect a model [1-" + models.size() + "]: ");

        Scanner sc = new Scanner(System.in);
        int choice = Integer.parseInt(sc.nextLine());

        if (choice < 1 || choice > models.size()) {
            System.err.println("❌ Invalid choice");
            return;
        }

        ConfigManager.activateModel(models.get(choice - 1));
        System.out.println("\n✅ Activated model: " + models.get(choice - 1));
    }
}

