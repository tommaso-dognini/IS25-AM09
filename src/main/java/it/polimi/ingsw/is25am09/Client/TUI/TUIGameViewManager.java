package it.polimi.ingsw.is25am09.Client.TUI;

import java.util.HashMap;
import java.util.Map;

/**
 * Gestisce le viste TUI per i vari componenti di gioco.
 * Equivalente del GameViewManager della GUI.
 */
public class TUIGameViewManager {
    private final GameTUI gameTUI;
    private final Map<String, TUIComponentView> views;
    private final Map<String, Boolean> viewStates;

    public TUIGameViewManager(GameTUI gameTUI) {
        this.gameTUI = gameTUI;
        this.views = new HashMap<>();
        this.viewStates = new HashMap<>();
        initializeViews();
    }

    private void initializeViews() {
        views.put("assemblingBoard", new TUIAssemblingBoardView(gameTUI));
        views.put("shipBoard", new TUIShipBoardView(gameTUI, null));
        views.put("bookedComponents", new TUIBookedComponentsView(gameTUI));
        views.put("handledComponent", new TUIHandledComponentView(gameTUI));
    }

    public void showView(String viewName) {
        TUIComponentView view = views.get(viewName);
        if (view != null) {
            // Clear screen and show the view
            TUIUtils.clearScreen();
            view.updateView();
            view.display();

            // Mark as shown
            viewStates.put(viewName, true);

            // Wait for user input to continue
            gameTUI.showMessage("Press Enter to continue...", TUIColors.BRIGHT_YELLOW);
            try {
                System.in.read();
            } catch (Exception e) {
                // Ignore
            }
        }
    }

    public void updateAllViews() {
        for (Map.Entry<String, TUIComponentView> entry : views.entrySet()) {
            String viewName = entry.getKey();
            TUIComponentView view = entry.getValue();

            // Update only if the view has been shown before
            if (Boolean.TRUE.equals(viewStates.get(viewName))) {
                view.updateView();
            }
        }
    }

    public void closeAllViews() {
        viewStates.clear();
    }

    /**
     * Interface base per le viste dei componenti TUI
     */
    public abstract static class TUIComponentView {
        protected final GameTUI gameTUI;

        public TUIComponentView(GameTUI gameTUI) {
            this.gameTUI = gameTUI;
        }

        public abstract void updateView();
        public abstract void display();
    }
}