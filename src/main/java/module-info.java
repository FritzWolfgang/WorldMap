module de.ender.worldmap {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;
    requires java.xml;
    requires java.desktop;
    requires java.net.http;
    requires tools.jackson.databind;

    opens de.ender.worldmap to javafx.fxml;
    exports de.ender.worldmap;
}