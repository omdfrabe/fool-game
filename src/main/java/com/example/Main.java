package com.example;

import com.example.view.menu.*;

import javafx.application.Application;

public class Main {
    public static void main(String[] args) {
        if (args.length > 0 && args[0].equalsIgnoreCase("--console")) {
            while (ConsoleView.showMenu());
        }
        else {
            Application.launch(GraphicalView.class, args);
        }
    }
}
