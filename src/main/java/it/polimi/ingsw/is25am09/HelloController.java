package it.polimi.ingsw.is25am09;

import javafx.fxml.FXML;
import javafx.scene.control.Label;

/**
 * Controller class for the hello world view.
 * Handles user interaction events for the basic UI.
 */
public class HelloController {
    
    @FXML
    private Label welcomeText;

    /**
     * Handles the hello button click event.
     * Updates the welcome text when the button is pressed.
     */
    @FXML
    protected void onHelloButtonClick() {
        welcomeText.setText("Welcome to JavaFX Application!");
    }
}
