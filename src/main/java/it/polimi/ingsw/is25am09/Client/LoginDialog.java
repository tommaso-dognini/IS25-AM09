package it.polimi.ingsw.is25am09.Client;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.util.Pair;

import java.util.Optional;

public class LoginDialog {
    private final Dialog<String> dialog;
    private final TextField nameField;

    public LoginDialog() {
        dialog = new Dialog<>();
        dialog.setTitle("Galaxy Trucker - Login");
        dialog.setHeaderText("Welcome to Galaxy Trucker!");

        // Set the button types
        ButtonType loginButtonType = new ButtonType("Login", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(loginButtonType, ButtonType.CANCEL);

        // Create the name field and add it to grid
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        nameField = new TextField();
        nameField.setPromptText("Enter your player name");

        grid.add(new Label("Player Name:"), 0, 0);
        grid.add(nameField, 1, 0);

        // Add logo or title
        Text title = new Text("GALAXY TRUCKER");
        title.setFont(Font.font("System", FontWeight.BOLD, 20));
        HBox titleBox = new HBox();
        titleBox.setAlignment(Pos.CENTER);
        titleBox.getChildren().add(title);
        grid.add(titleBox, 0, 1, 2, 1);

        // Enable/Disable login button depending on whether a name was entered
        Button loginButton = (Button) dialog.getDialogPane().lookupButton(loginButtonType);
        loginButton.setDisable(true);

        // Do validation
        nameField.textProperty().addListener((observable, oldValue, newValue) ->
                loginButton.setDisable(newValue.trim().isEmpty()));

        dialog.getDialogPane().setContent(grid);

        // Request focus on the name field by default
        Platform.runLater(() -> nameField.requestFocus());

        // Convert the result to a name when the login button is clicked
        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == loginButtonType) {
                return nameField.getText().trim();
            }
            return null; // Cancel was clicked
        });
    }

    public Optional<String> showAndWait() {
        return dialog.showAndWait();
    }
}