package it.polimi.ingsw.is25am09.Client.GUI.View;

import it.polimi.ingsw.is25am09.Client.GUI.GameGUI;
import it.polimi.ingsw.is25am09.Client.GUI.View.Components.AssemblingBoardView;
import it.polimi.ingsw.is25am09.Client.GUI.View.Components.BookedComponentsView;
import it.polimi.ingsw.is25am09.Client.GUI.View.Components.HandledComponentView;
import it.polimi.ingsw.is25am09.Client.GUI.View.Components.ShipBoardView;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ScrollPane;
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
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The type Pop up view.
 */
public abstract class PopUpView {
    /**
     * The Game gui.
     */
    protected final GameGUI gameGUI;
    /**
     * The Popup stage.
     */
    protected final Stage popupStage;
    /**
     * The Root.
     */
    protected final BorderPane root;

    /**
     * Instantiates a new Pop up view.
     *
     * @param gameGUI the game gui
     * @param title   the title
     */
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
     * Create space background background.
     *
     * @return the background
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
     * Create title bar h box.
     *
     * @param title the title
     * @return the h box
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
     * Make view draggable.
     *
     * @param node the node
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
     * Update view.
     */
    public abstract void updateView();

    /**
     * Show.
     */
    public void show() {
        updateView();
        popupStage.show();
    }

    /**
     * Close.
     */
    public void close() {
        popupStage.close();
    }

    private static class Delta {
        /**
         * The X.
         */
        double x, /**
         * The Y.
         */
        y;
    }
}

/**
 * The type Assembling board pop up.
 */
class AssemblingBoardPopUp extends PopUpView {
    private final AssemblingBoardView assemblingBoardView;

    /**
     * Instantiates a new Assembling board pop up.
     *
     * @param gameGUI the game gui
     */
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
 * The type Ship board pop up.
 */
class ShipBoardPopUp extends PopUpView {
    private final ShipBoardView shipBoardView;

    /**
     * Instantiates a new Ship board pop up.
     *
     * @param gameGUI the game gui
     */
    public ShipBoardPopUp(GameGUI gameGUI) {
        super(gameGUI, "YOUR SPACECRAFT");

        // Creazione della view
        shipBoardView = new ShipBoardView(gameGUI, gameGUI.getPlayerName());

        // Contenitore con padding
        StackPane container = new StackPane(shipBoardView);
        container.setPadding(new Insets(15));

        // Aggiunta al layout principale
        root.setCenter(container);

        // Dimensione del popup
        popupStage.setWidth(1100);
        popupStage.setHeight(650);
    }

    @Override
    public void updateView() {
        shipBoardView.updateView();
    }
}

/**
 * The type Booked components pop up.
 */
class BookedComponentsPopUp extends PopUpView {
    private final BookedComponentsView bookedComponentsView;

    /**
     * Instantiates a new Booked components pop up.
     *
     * @param gameGUI the game gui
     */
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
 * The type Handled component pop up.
 */
class HandledComponentPopUp extends PopUpView {
    private final HandledComponentView handledComponentView;

    /**
     * Instantiates a new Handled component pop up.
     *
     * @param gameGUI the game gui
     */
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
 * The type Status info pop up.
 */
class StatusInfoPopUp extends PopUpView {
    private final VBox contentBox;

    /**
     * Instantiates a new Status info pop up.
     *
     * @param gameGUI the game gui
     * @param title   the title
     */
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

    /**
     * Sets content.
     *
     * @param content the content
     */
    public void setContent(Node content) {
        contentBox.getChildren().clear();
        contentBox.getChildren().add(content);
    }

    /**
     * Sets content.
     *
     * @param message the message
     */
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

/**
 * The type Card info pop up.
 */
class CardInfoPopUp extends PopUpView {
    private final VBox cardsContainer;

    /**
     * Instantiates a new Card info pop up.
     *
     * @param gameGUI the game gui
     * @param title   the title
     */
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
     * Add card.
     *
     * @param cardInfo the card info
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

        // Titolo della car
                if (cardInfo.containsKey("imageUrl")) {
            String imagePath = (String)cardInfo.get("imageUrl");

            System.out.println("Trying to load image: " + imagePath);
            InputStream stream = getImageStream(imagePath);
            System.out.println("Stream result: " + (stream != null ? "SUCCESS" : "FAILED"));

            if (stream != null) {
                try {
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
                        System.out.println("Errore nell'immagine caricata: " + imagePath);
                        addCardDetails(cardBox, cardInfo);
                    }
                } catch (Exception e) {
                    System.out.println("Eccezione durante il caricamento dell'immagine: " + e.getMessage());
                    addCardDetails(cardBox, cardInfo);
                }
            } else {
                System.out.println("Impossibile caricare l'immagine: " + imagePath);
                addCardDetails(cardBox, cardInfo);
            }
        } else {
            // Se non c'è path dell'immagine, mostra i dettagli testuali
            addCardDetails(cardBox, cardInfo);
            System.out.println("❌ imageUrl key not found!");
        }

        // Aggiungi la carta al container
        cardsContainer.getChildren().add(cardBox);
    }

        private InputStream getImageStream(String imagePath) {


        // Prova diversi formati del path
        String[] pathVariations = {
                imagePath,                                                    // Path originale
                imagePath.startsWith("/") ? imagePath : "/" + imagePath,     // Con slash iniziale
                imagePath.startsWith("/") ? imagePath.substring(1) : imagePath // Senza slash iniziale
        };

        for (String path : pathVariations) {
            try {
                System.out.println("Trying path: " + path);
                InputStream stream = getClass().getResourceAsStream(path);
                if (stream != null) {
                    return stream;
                } else {
                    System.out.println("❌ FAILED with path: " + path);
                }
            } catch (Exception e) {
                System.out.println("⚠️ EXCEPTION with path: " + path + " - " + e.getMessage());
            }
        }

        System.out.println("❌ Impossibile caricare immagine con nessuna variante del path: " + imagePath);
        return null;
    }

    private void addCardDetails(VBox cardBox, Map<String, Object> cardInfo) {
        // Container per i dettagli
        VBox detailsBox = new VBox(5);
        detailsBox.setAlignment(Pos.CENTER_LEFT);

        // Aggiungi ogni coppia chiave-valore come testo
        for (Map.Entry<String, Object> entry : cardInfo.entrySet()) {
            // Salta l'imageUrl, visto che è già stata gestita
            if (entry.getKey().equals("imageUrl")) continue;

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
     * Clear cards.
     */
    public void clearCards() {
        cardsContainer.getChildren().clear();
    }
}

/**
 * The type Game view manager.
 */
class GameViewManager {
    private final Map<String, PopUpView> viewPopups = new HashMap<>();
    private final GameGUI gameGUI;

    /**
     * Instantiates a new Game view manager.
     *
     * @param gameGUI the game gui
     */
    public GameViewManager(GameGUI gameGUI) {
        this.gameGUI = gameGUI;

        // Inizializzazione delle view popup
        viewPopups.put("assemblingBoard", new AssemblingBoardPopUp(gameGUI));
        viewPopups.put("shipBoard", new ShipBoardPopUp(gameGUI));
        viewPopups.put("bookedComponents", new BookedComponentsPopUp(gameGUI));
        viewPopups.put("handledComponent", new HandledComponentPopUp(gameGUI));
        viewPopups.put("statusInfo", new StatusInfoPopUp(gameGUI, "Game Status"));
    }

    /**
     * Show view.
     *
     * @param viewName the view name
     */
    public void showView(String viewName) {
        if (viewPopups.containsKey(viewName)) {
            PopUpView view = viewPopups.get(viewName);
            view.updateView();
            view.show();
        }
    }

    /**
     * Close all views.
     */
    public void closeAllViews() {
        for (PopUpView view : viewPopups.values()) {
            view.close();
        }
    }

    /**
     * Update all views.
     */
    public void updateAllViews() {
        for (PopUpView view : viewPopups.values()) {
            if (view.popupStage.isShowing()) {
                view.updateView();
            }
        }
    }
}