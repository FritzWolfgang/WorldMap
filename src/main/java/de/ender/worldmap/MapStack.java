package de.ender.worldmap;

import javafx.geometry.Point2D;
import javafx.scene.Group;
import javafx.scene.input.MouseEvent;
import javafx.scene.input.ScrollEvent;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.SVGPath;
import javafx.scene.text.Text;
import javafx.geometry.Bounds;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import java.awt.*;
import java.io.IOException;
import java.util.ArrayList;

public class MapStack extends StackPane {

    private GameHandler gameHandler;
    private Point2D dragStart;
    private double dragStartTranslateX;
    private double dragStartTranslateY;

    ArrayList<Country> countries = new ArrayList<>();

    public MapStack(GameHandler gameHandler) {
        this.gameHandler = gameHandler;

        NodeList paths;

        //get Document from path
        try {
            DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();

            DocumentBuilder db = dbf.newDocumentBuilder();

            Document document = db.parse(getClass().getResourceAsStream("/world_de.svg"));

            paths = document.getElementsByTagName("path");
        } catch (ParserConfigurationException | IOException | SAXException e) {
            throw new RuntimeException(e);
        }

        int maxValue = 0;

        for(int i  = 0; i < paths.getLength(); i++) {

            //countries
            Element countryElement = (Element) paths.item(i);

            String countryName;
            String countryId;

            countryName = countryElement.getAttribute("title");
            countryId = countryElement.getAttribute("id");


            //convert data to svg
            String svgData = countryElement.getAttribute("d");
            SVGPath shapeSVG = new SVGPath();
            shapeSVG.setContent(svgData);

            int value = gameHandler.getApiHelper().getCountryValue(countryName);

            if(value>maxValue) maxValue = value;

            Country newCountry = new Country(countryName, countryId, shapeSVG, value);
            countries.add(newCountry);


        }

        Pane pane = new Pane();
        Pane textPane = new Pane();
        textPane.setMouseTransparent(true);
        for(Country country : countries) {
            pane.getChildren().addAll(country.getShape(maxValue));
            textPane.getChildren().addAll(country.getText());
            country.setOnClick(new Runnable() {
                @Override
                public void run() {
                    System.out.println("Clicked");
                }
            });
        }

        // After populating pane and textPane:
        Group mapContent = new Group(pane, textPane);
        Pane viewport = new Pane(mapContent);

        javafx.scene.shape.Rectangle clip = new Rectangle();
        clip.widthProperty().bind(viewport.widthProperty());
        clip.heightProperty().bind(viewport.heightProperty());
        viewport.setClip(clip);

        getChildren().setAll(viewport);

        viewport.addEventFilter(ScrollEvent.SCROLL, event -> {
            Point2D cursor = viewport.sceneToLocal(event.getSceneX(), event.getSceneY());
            Point2D anchor = mapContent.sceneToLocal(event.getSceneX(), event.getSceneY());

            double newScale = Math.max(0.5, Math.min(8.0,
                    mapContent.getScaleX() * Math.pow(1.0015, event.getDeltaY())));
            mapContent.setScaleX(newScale);
            mapContent.setScaleY(newScale);

            Point2D zoomedAnchor = viewport.sceneToLocal(mapContent.localToScene(anchor));
            mapContent.setTranslateX(mapContent.getTranslateX() + cursor.getX() - zoomedAnchor.getX());
            mapContent.setTranslateY(mapContent.getTranslateY() + cursor.getY() - zoomedAnchor.getY());

            event.consume();
        });

        viewport.addEventFilter(MouseEvent.MOUSE_PRESSED, event -> {
            if (event.isPrimaryButtonDown()) {
                dragStart = viewport.sceneToLocal(event.getSceneX(), event.getSceneY());
                dragStartTranslateX = mapContent.getTranslateX();
                dragStartTranslateY = mapContent.getTranslateY();
            }
        });

        viewport.addEventFilter(MouseEvent.MOUSE_DRAGGED, event -> {
            if (dragStart != null && event.isPrimaryButtonDown()) {
                Point2D current = viewport.sceneToLocal(event.getSceneX(), event.getSceneY());
                mapContent.setTranslateX(dragStartTranslateX + current.getX() - dragStart.getX());
                mapContent.setTranslateY(dragStartTranslateY + current.getY() - dragStart.getY());
                event.consume();
            }
        });

        viewport.addEventFilter(MouseEvent.MOUSE_RELEASED, event -> {
            dragStart = null;
        });



    }



}
