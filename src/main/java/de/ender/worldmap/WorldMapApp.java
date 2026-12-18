package de.ender.worldmap;

import javafx.application.Application;
import javafx.scene.input.KeyCombination;
import javafx.stage.Stage;

public class WorldMapApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Worldmap");
        primaryStage.setFullScreenExitHint("");
        primaryStage.setResizable(false);
        //primaryStage.rende
        primaryStage.setFullScreenExitKeyCombination(KeyCombination.NO_MATCH);

        primaryStage.setOnCloseRequest(_ -> System.exit(0));


        new GameHandler(primaryStage);

        primaryStage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}
