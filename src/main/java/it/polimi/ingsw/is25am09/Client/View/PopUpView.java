package it.polimi.ingsw.is25am09.Client.View;

import it.polimi.ingsw.is25am09.Client.GameGUI;
import it.polimi.ingsw.is25am09.Client.View.Components.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.io.InputStream;
import java.util.*;

/**
 * Classe base per i popup delle view di gioco
 */
public abstract class PopUpView {
    protected final GameGUI gameGUI;
    protected final Stage popupStage;
    protected final BorderPane root;

    public PopUpView(GameGUI gameGUI, String title) {
        this.gameGUI = gameGUI;

        // Creazione dello stage per il popup
        popupStage = new Stage();
        popupStage.initModality(Modality.NONE); // Non bloccante
        popupStage.initStyle(StageStyle.UNDECORATED);
        popupStage.setTitle(title);

        // Pannello root con sfondo spaziale
        root = new BorderPane();
        root.setBackground(createSpaceBackground());

        // Aggiunta della barra del titolo con pulsante di chiusura
        HBox titleBar = createTitleBar(title);
        root.setTop(titleBar);

        // Creazione della scena
        Scene scene = new Scene(root, 800, 600);
        popupStage.setScene(scene);

        // Aggiunta dell'effetto ombra al popup
        root.setEffect(new DropShadow(20, Color.BLACK));

        // Impostazione dello stile del bordo
        root.setStyle(
                "-fx-background-radius: 15;" +
                        "-fx-border-color: #29B6F6;" +
                        "-fx-border-width: 2;" +
                        "-fx-border-radius: 15;"
        );
    }

    /**
     * Crea lo sfondo spaziale per il popup
     */
    protected Background createSpaceBackground() {
        // Sfondo con gradiente spaziale
        Stop[] stops = new Stop[] {
                new Stop(0, Color.rgb(10, 10, 40, 0.9)),
                new Stop(0.5, Color.rgb(20, 20, 70, 0.9)),
                new Stop(1, Color.rgb(5, 5, 20, 0.9))
        };

        LinearGradient gradient = new LinearGradient(0, 0, 1, 1, true, null, stops);
        return new Background(new BackgroundFill(gradient, new CornerRadii(15), Insets.EMPTY));
    }

    /**
     * Crea la barra del titolo con il pulsante di chiusura
     */
    protected HBox createTitleBar(String title) {
        HBox titleBar = new HBox();
        titleBar.setAlignment(Pos.CENTER_LEFT);
        titleBar.setPadding(new Insets(10));
        titleBar.setStyle(
                "-fx-background-color: rgba(20, 30, 60, 0.9);" +
                        "-fx-background-radius: 15 15 0 0;"
        );

        // Aggiunta del titolo
        Text titleText = new Text(title);
        titleText.setFont(Font.font("System", FontWeight.BOLD, 16));
        titleText.setFill(Color.LIGHTSKYBLUE);
        titleText.setEffect(new DropShadow(5, Color.BLUE));

        // Aggiunta dello spacer per spingere il pulsante di chiusura a destra
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // Creazione del pulsante di chiusura
        Button closeButton = new Button("X");
        closeButton.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-weight: bold;" +
                        "-fx-font-size: 14px;"
        );

        // Aggiunta dell'effetto hover
        closeButton.setOnMouseEntered(e ->
                closeButton.setStyle(
                        "-fx-background-color: rgba(255, 0, 0, 0.7);" +
                                "-fx-text-fill: white;" +
                                "-fx-font-weight: bold;" +
                                "-fx-font-size: 14px;"
                )
        );

        closeButton.setOnMouseExited(e ->
                closeButton.setStyle(
                        "-fx-background-color: transparent;" +
                                "-fx-text-fill: white;" +
                                "-fx-font-weight: bold;" +
                                "-fx-font-size: 14px;"
                )
        );

        // Impostazione dell'azione di chiusura
        closeButton.setOnAction(e -> close());

        // Creazione di un box per il pulsante di chiusura
        StackPane closeBox = new StackPane(closeButton);
        closeBox.setAlignment(Pos.CENTER);

        // Aggiunta degli elementi alla barra del titolo
        titleBar.getChildren().addAll(titleText, spacer, closeBox);

        // Aggiunta della funzionalità di trascinamento (drag) al popup
        makeViewDraggable(titleBar);

        return titleBar;
    }

    /**
     * Rende il popup trascinabile usando la barra del titolo
     */
    protected void makeViewDraggable(Node node) {
        final Delta dragDelta = new Delta();

        node.setOnMousePressed(mouseEvent -> {
            // Salva la posizione iniziale del mouse
            dragDelta.x = popupStage.getX() - mouseEvent.getScreenX();
            dragDelta.y = popupStage.getY() - mouseEvent.getScreenY();
        });

        node.setOnMouseDragged(mouseEvent -> {
            // Aggiorna la posizione del popup in base al trascinamento
            popupStage.setX(mouseEvent.getScreenX() + dragDelta.x);
            popupStage.setY(mouseEvent.getScreenY() + dragDelta.y);
        });
    }

    /**
     * Aggiorna il contenuto della view
     */
    public abstract void updateView();

    /**
     * Mostra il popup
     */
    public void show() {
        updateView();
        popupStage.show();
    }

    /**
     * Chiude il popup
     */
    public void close() {
        popupStage.close();
    }

    /**
     * Classe per gestire il trascinamento
     */
    private static class Delta {
        double x, y;
    }
}

/**
 * PopUp per AssemblingBoardView
 */
class AssemblingBoardPopUp extends PopUpView {
    private final AssemblingBoardView assemblingBoardView;

    public AssemblingBoardPopUp(GameGUI gameGUI) {
        super(gameGUI, "COMPONENTS DEPOT");

        // Creazione della view
        assemblingBoardView = new AssemblingBoardView(gameGUI);

        // Contenitore con padding
        StackPane container = new StackPane(assemblingBoardView);
        container.setPadding(new Insets(15));

        // Aggiunta al layout principale
        root.setCenter(container);

        // Dimensione del popup
        popupStage.setWidth(870);
        popupStage.setHeight(870);
    }

    @Override
    public void updateView() {
        assemblingBoardView.updateView();
    }
}

/**
 * PopUp per ShipBoardView
 */
class ShipBoardPopUp extends PopUpView {
    private final ShipBoardView shipBoardView;

    public ShipBoardPopUp(GameGUI gameGUI, String playerName) {
        super(gameGUI, playerName==null ? "YOUR SPACECRAFT" : playerName + "'S SPACECRAFT");

        // Creazione della view
        shipBoardView = new ShipBoardView(gameGUI, playerName);

        // Contenitore con padding
        StackPane container = new StackPane(shipBoardView);
        container.setPadding(new Insets(15));

        // Aggiunta al layout principale
        root.setCenter(container);

        // Dimensione del popup
        popupStage.setWidth(820);
        popupStage.setHeight(600);
    }

    @Override
    public void updateView() {
        shipBoardView.updateView();
    }
}

/**
 * PopUp per BookedComponentsView
 */
class BookedComponentsPopUp extends PopUpView {
    private final BookedComponentsView bookedComponentsView;

    public BookedComponentsPopUp(GameGUI gameGUI) {
        super(gameGUI, "BOOKED COMPONENTS");

        // Creazione della view
        bookedComponentsView = new BookedComponentsView(gameGUI);

        // Contenitore con padding
        StackPane container = new StackPane(bookedComponentsView);
        container.setPadding(new Insets(15));

        // Aggiunta al layout principale
        root.setCenter(container);

        // Dimensione del popup
        popupStage.setWidth(300);
        popupStage.setHeight(500);
    }

    @Override
    public void updateView() {
        bookedComponentsView.updateView();
    }
}

/**
 * PopUp per HandledComponentView
 */
class HandledComponentPopUp extends PopUpView {
    private final HandledComponentView handledComponentView;

    public HandledComponentPopUp(GameGUI gameGUI) {
        super(gameGUI, "HANDLED COMPONENT");

        // Creazione della view
        handledComponentView = new HandledComponentView(gameGUI);

        // Contenitore con padding
        StackPane container = new StackPane(handledComponentView);
        container.setPadding(new Insets(15));

        // Aggiunta al layout principale
        root.setCenter(container);

        // Dimensione del popup
        popupStage.setWidth(400);
        popupStage.setHeight(600);
    }

    @Override
    public void updateView() {
        handledComponentView.updateView();
    }
}

/**
 * PopUp generico per visualizzare informazioni di stato
 */
class StatusInfoPopUp extends PopUpView {
    private final VBox contentBox;

    public StatusInfoPopUp(GameGUI gameGUI, String title) {
        super(gameGUI, title);

        // Contenitore principale
        contentBox = new VBox(10);
        contentBox.setPadding(new Insets(15));
        contentBox.setAlignment(Pos.TOP_CENTER);

        // Aggiunta di uno scroll pane per gestire contenuti lunghi
        ScrollPane scrollPane = new ScrollPane(contentBox);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");

        // Contenitore con padding
        StackPane container = new StackPane(scrollPane);
        container.setPadding(new Insets(15));

        // Aggiunta al layout principale
        root.setCenter(container);

        // Dimensione del popup
        popupStage.setWidth(400);
        popupStage.setHeight(350);
    }

    public void setContent(Node content) {
        contentBox.getChildren().clear();
        contentBox.getChildren().add(content);
    }

    public void setContent(String message) {
        Text text = new Text(message);
        text.setFill(Color.WHITE);
        text.setFont(Font.font("System", 14));
        text.setWrappingWidth(350);
        setContent(text);
    }

    @Override
    public void updateView() {
        // Nessuna implementazione di default, il contenuto viene aggiornato manualmente
    }
}

class CardInfoPopUp extends PopUpView {
    private final VBox cardsContainer;

    public CardInfoPopUp(GameGUI gameGUI, String title) {
        super(gameGUI, title);

        // Container principale per le carte
        cardsContainer = new VBox(20);
        cardsContainer.setAlignment(Pos.TOP_CENTER);
        cardsContainer.setPadding(new Insets(20));

        // ScrollPane per gestire contenuti lunghi
        ScrollPane scrollPane = new ScrollPane(cardsContainer);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");

        // Imposta il contenuto del popup
        root.setCenter(scrollPane);

        // Dimensione del popup
        popupStage.setWidth(600);
        popupStage.setHeight(700);
    }

    /**
     * Aggiunge una carta al popup
     */
    public void addCard(Map<String, Object> cardInfo) {
        // Container per la singola carta
        VBox cardBox = new VBox(10);
        cardBox.setAlignment(Pos.TOP_CENTER);
        cardBox.setPadding(new Insets(15));
        cardBox.setStyle("-fx-background-color: rgba(20, 30, 60, 0.8); " +
                "-fx-background-radius: 10; " +
                "-fx-border-color: #FFA000; " +
                "-fx-border-width: 1; " +
                "-fx-border-radius: 10;");

        // Titolo della carta
        String cardName = cardInfo.containsKey("name") ? (String)cardInfo.get("name") : "Unknown Card";
        Text cardTitle = new Text(cardName);
        cardTitle.setFont(Font.font("System", FontWeight.BOLD, 18));
        cardTitle.setFill(Color.LIGHTYELLOW);
        cardTitle.setEffect(new DropShadow(5, Color.ORANGE));

        // Aggiungi immagine se disponibile
        if (cardInfo.containsKey("imageurl")) {
            String imagePath = (String)cardInfo.get("imageurl");

            try {
                // Utilizza getResourceAsStream per un caricamento più affidabile
                InputStream stream = getClass().getResourceAsStream(imagePath);

                if (stream != null) {
                    Image cardImage = new Image(stream);

                    if (!cardImage.isError()) {
                        ImageView imageView = new ImageView(cardImage);
                        imageView.setFitWidth(350);
                        imageView.setPreserveRatio(true);
                        imageView.setSmooth(true);

                        // Effetto di evidenziazione
                        imageView.setEffect(new DropShadow(15, Color.GOLD));

                        cardBox.getChildren().add(imageView);
                    } else {
                        System.out.println("Errore caricamento immagine: " + imagePath);
                        addCardDetails(cardBox, cardInfo);
                    }
                } else {
                    System.out.println("Risorsa immagine non trovata: " + imagePath);
                    addCardDetails(cardBox, cardInfo);
                }
            } catch (Exception e) {
                System.out.println("Eccezione caricamento immagine: " + e.getMessage());
                // Se c'è un errore nel caricamento dell'immagine, mostra i dettagli testuali
                addCardDetails(cardBox, cardInfo);
            }
        } else {
            // Se non c'è path dell'immagine, mostra i dettagli testuali
            addCardDetails(cardBox, cardInfo);
        }
        // Aggiungi il titolo in cima
        cardBox.getChildren().add(0, cardTitle);

        // Aggiungi la carta al container
        cardsContainer.getChildren().add(cardBox);
    }

    /**
     * Aggiunge i dettagli testuali della carta
     */
    private void addCardDetails(VBox cardBox, Map<String, Object> cardInfo) {
        // Container per i dettagli
        VBox detailsBox = new VBox(5);
        detailsBox.setAlignment(Pos.CENTER_LEFT);

        // Aggiungi ogni coppia chiave-valore come testo
        for (Map.Entry<String, Object> entry : cardInfo.entrySet()) {
            // Salta l'imageurl, visto che è già stata gestita
            if (entry.getKey().equals("imageurl")) continue;

            String key = entry.getKey();
            Object value = entry.getValue();

            // Formatta la chiave per la visualizzazione
            String formattedKey = key.substring(0, 1).toUpperCase() + key.substring(1).toLowerCase().replace("_", " ");

            Text detailText = new Text(formattedKey + ": " + formatValue(value));
            detailText.setFont(Font.font("System", 14));
            detailText.setFill(Color.WHITE);

            detailsBox.getChildren().add(detailText);
        }

        cardBox.getChildren().add(detailsBox);
    }

    /**
     * Formatta il valore per la visualizzazione
     */
    private String formatValue(Object value) {
        if (value instanceof Map) {
            // Formatta una mappa come una serie di coppie chiave-valore
            Map<?, ?> map = (Map<?, ?>)value;
            StringBuilder sb = new StringBuilder();
            for (Map.Entry<?, ?> entry : map.entrySet()) {
                if (sb.length() > 0) sb.append(", ");
                sb.append(entry.getKey()).append("=").append(entry.getValue());
            }
            return sb.toString();
        } else if (value instanceof List) {
            // Formatta una lista come una serie di valori separati da virgole
            List<?> list = (List<?>)value;
            StringBuilder sb = new StringBuilder();
            for (Object item : list) {
                if (sb.length() > 0) sb.append(", ");
                sb.append(item);
            }
            return sb.toString();
        } else {
            // Per altri tipi, usa il toString standard
            return value.toString();
        }
    }

    @Override
    public void updateView() {
        // Non c'è bisogno di logica di aggiornamento specifica
    }

    /**
     * Pulisce tutte le carte dal popup
     */
    public void clearCards() {
        cardsContainer.getChildren().clear();
    }
}


/**
 * Classe per gestire tutti i popup relativi al gioco
 */
class GameViewManager {
    private final Map<String, PopUpView> viewPopups = new HashMap<>();
    private final GameGUI gameGUI;

    public GameViewManager(GameGUI gameGUI) {
        this.gameGUI = gameGUI;

        // Inizializzazione delle view popup
        viewPopups.put("assemblingBoard", new AssemblingBoardPopUp(gameGUI));
        viewPopups.put("shipBoard", new ShipBoardPopUp(gameGUI, null));
        Map<String, Map<String, Object>> otherships = (Map<String, Map<String, Object>>)gameGUI.getLocalModel().get("other_ship_board");
        otherships.forEach((player, shipData) -> {
            viewPopups.put("shipBoard_" + player, new ShipBoardPopUp(gameGUI, player));
        });
        viewPopups.put("bookedComponents", new BookedComponentsPopUp(gameGUI));
        viewPopups.put("handledComponent", new HandledComponentPopUp(gameGUI));
        viewPopups.put("statusInfo", new StatusInfoPopUp(gameGUI, "Game Status"));
    }

    public void showView(String viewName) {
        if (viewPopups.containsKey(viewName)) {
            PopUpView view = viewPopups.get(viewName);
            view.updateView();
            view.show();
        }
    }

    public void closeAllViews() {
        for (PopUpView view : viewPopups.values()) {
            view.close();
        }
    }


    // Modify the existing updateAllViews() method in GameViewManager
    public void updateAllViews() {
        for (PopUpView view : viewPopups.values()) {
            if (view.popupStage.isShowing()) {
                view.updateView();
            }
        }
    }
}