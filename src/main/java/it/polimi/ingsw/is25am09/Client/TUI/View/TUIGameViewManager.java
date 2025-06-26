package it.polimi.ingsw.is25am09.Client.TUI.View;

import it.polimi.ingsw.is25am09.Client.TUI.GameTUI;
import it.polimi.ingsw.is25am09.Client.TUI.View.Components.TUIAssemblingBoardView;
import it.polimi.ingsw.is25am09.Client.TUI.View.Components.TUIBookedComponentsView;
import it.polimi.ingsw.is25am09.Client.TUI.View.Components.TUIHandledComponentView;
import it.polimi.ingsw.is25am09.Client.TUI.View.Components.TUIShipBoardView;
import it.polimi.ingsw.is25am09.Client.TUI.Utils.TUIUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * The type Tui game view manager.
 */
public class TUIGameViewManager {
    private final GameTUI gameTUI;
    private final Map<String, TUIComponentView> views;
    private final Map<String, Boolean> viewStates;

    /**
     * Instantiates a new Tui game view manager.
     *
     * @param gameTUI the game tui
     */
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

    /**
     * Show view.
     *
     * @param viewName the view name
     */
    public void showView(String viewName) {
        TUIComponentView view = views.get(viewName);
        if (view != null) {
            // Clear screen and show the view
            TUIUtils.clearScreen();
            view.updateView();
            view.display();

            // Mark as shown
            viewStates.put(viewName, true);
        }
    }

    /**
     * Update all views.
     */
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

    /**
     * Close all views.
     */
    public void closeAllViews() {
        viewStates.clear();
    }

    /**
     * The type Tui component view.
     */
    public abstract static class TUIComponentView {
        /**
         * The Game tui.
         */
        protected final GameTUI gameTUI;

        /**
         * Instantiates a new Tui component view.
         *
         * @param gameTUI the game tui
         */
        public TUIComponentView(GameTUI gameTUI) {
            this.gameTUI = gameTUI;
        }

        /**
         * Update view.
         */
        public abstract void updateView();

        /**
         * Display.
         */
        public abstract void display();
    }
}