package com.fmi.myfitnesspal.cli;


public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        MyFitnessPalApp app = new MyFitnessPalApp(true);

        app.run();
    }
}
