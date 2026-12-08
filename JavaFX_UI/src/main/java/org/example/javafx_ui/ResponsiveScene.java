package org.example.javafx_ui;

import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.Pane;
import javafx.scene.transform.Scale;

// Creates scenes that scale their content to fit the window.
public class ResponsiveScene {

    public static Scene createScaledScene(
            Parent content,
            double designWidth,
            double designHeight,
            double sceneWidth,
            double sceneHeight
    ) {
        Pane viewport = new Pane(content);
        Scale scale = new Scale(1, 1, 0, 0);
        content.getTransforms().add(scale);

        Runnable updateLayout = () -> {
            double factor = Math.min(
                    viewport.getWidth() / designWidth,
                    viewport.getHeight() / designHeight
            );

            scale.setX(factor);
            scale.setY(factor);
            content.setLayoutX((viewport.getWidth() - designWidth * factor) / 2);
            content.setLayoutY((viewport.getHeight() - designHeight * factor) / 2);
        };

        viewport.widthProperty().addListener((obs, oldValue, newValue) -> updateLayout.run());
        viewport.heightProperty().addListener((obs, oldValue, newValue) -> updateLayout.run());

        Scene scene = new Scene(viewport, sceneWidth, sceneHeight);
        updateLayout.run();
        return scene;
    }
}
