package de.ender.worldmap;

import javafx.scene.Scene;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class GameHandler {

    private final StackPane root;

    ApiHelper apiHelper;

    public GameHandler(Stage stage) {

        root = new StackPane();

        Scene scene = new Scene(root);

        stage.setScene(scene);

        // Fullscreen settings
        stage.setFullScreenExitKeyCombination(KeyCombination.NO_MATCH);
        stage.setFullScreenExitHint("");
        stage.minWidthProperty().bind(scene.heightProperty().multiply(2));
        stage.minHeightProperty().bind(scene.widthProperty().divide(2));

        startGame();
    }

    public void startGame() {
        apiHelper = new ApiHelper();

        MapStack map = new MapStack(this);
        root.getChildren().setAll(map);

    }

    public ApiHelper getApiHelper() {
        return apiHelper;
    }

}
