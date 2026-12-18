package de.ender.worldmap;

import javafx.geometry.Bounds;
import javafx.scene.paint.Color;
import javafx.scene.shape.SVGPath;
import javafx.scene.shape.StrokeType;
import javafx.scene.text.Text;

public class Country {

    String name;
    String id;
    private SVGPath shape;
    Text label;
    Runnable onClick;
    int value;

    private static final Color ZERO_COLOR = Color.web("#FFFFFF");
    private static final Color MIN_COLOR = Color.web("#D1FCFF");
    private static final Color MAX_COLOR = Color.web("#1E3A8A");

    Color theme = MIN_COLOR;

    public Country(String name, String id, SVGPath shape, int value) {
        this.name = name;
        this.shape = shape;
        shape.setStroke(Color.BLACK);
        shape.setStrokeWidth(0.5);
        //shape.setStrokeType(StrokeType.INSIDE);
        this.id = id;
        this.value = value;

        label = new Text(name +", "+ value);
        label.setFill(Color.TRANSPARENT);
        label.setMouseTransparent(true);

        Bounds b = shape.getBoundsInLocal();
        label.setLayoutX(b.getMinX() + b.getWidth() / 2);
        label.setLayoutY(b.getMinY() + b.getHeight() / 2);

        shape.setOnMouseEntered(event -> {
            label.setFill(Color.RED);
            shape.setFill(Color.GRAY);
        });
        shape.setOnMouseExited(event -> {
            label.setFill(Color.TRANSPARENT);
            shape.setFill(theme);
        });
        shape.setOnMouseClicked(event -> {
            onClick.run();
        });
    }


    public SVGPath getShape(int maxValue){
        if(value == 0){
            theme = ZERO_COLOR;
        }else{
            double ratio = (maxValue <= 0)
                    ? 0
                    : Math.max(0, Math.min(1, (double) value / maxValue));
            theme = MIN_COLOR.interpolate(MAX_COLOR, ratio);
        }


        shape.setFill(theme);
        return shape;
    }

    /*Color factorizeColor(Color color, double factor){
        factor = 1.0 - Math.min(1.0, factor) * 0.5;
        double newRed = color.getRed() * factor;
        double newGreen = color.getGreen() * factor;
        double newBlue = color.getBlue() * factor;
        return new Color(newRed, newGreen, newBlue, 1.0);
    }*/

    public String getName() { return name; }

    public void setName(String name) { this.name = name; }

    public Text getText() {
        return label;
    }

    public void setOnClick(Runnable onClick) {
        this.onClick = onClick;
    }
}
