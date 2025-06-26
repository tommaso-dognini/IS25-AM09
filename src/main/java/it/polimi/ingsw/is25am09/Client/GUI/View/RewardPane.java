package it.polimi.ingsw.is25am09.Client.GUI.View;

import it.polimi.ingsw.is25am09.Client.GUI.GameGUI;
import javafx.animation.*;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.Glow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import javafx.util.Duration;

import java.util.*;

/**
 * The type Reward pane.
 */
public class RewardPane extends GameStatePane {
    // Existing components
    private final BorderPane mainContainer;
    private final ListView<String> playersListView;
    private final Button chooseBestShipButton;
    private final List<Node> animatedElements = new ArrayList<>();
    private final List<Node> trophyElements = new ArrayList<>();
    private ParallelTransition animation;
    private boolean hasVoted = false;

    // New components for enhanced display
    private final VBox finalRankingBox;
    private final VBox bestShipVotingBox;
    private final VBox scoreBreakdownBox;
    private final VBox rewardSystemBox;
    private final Text votingStatusText;
    private final Text bestShipWinnerText;

    /**
     * Instantiates a new Reward pane.
     *
     * @param gameGUI the game gui
     */
    public RewardPane(GameGUI gameGUI) {
        super(gameGUI);

        // Create main container with space background
        mainContainer = new BorderPane();
        mainContainer.setBackground(createSpaceBackground());

        // Add animated stars and space elements
        Pane spaceElementsPane = new Pane();
        createStarsAndElements(spaceElementsPane);
        mainContainer.getChildren().add(spaceElementsPane);

        // Create title bar
        HBox titleBar = createTitleBar();
        mainContainer.setTop(titleBar);

        // Initialize all components
        finalRankingBox = new VBox(10);
        bestShipVotingBox = new VBox(10);
        scoreBreakdownBox = new VBox(10);
        rewardSystemBox = new VBox(10);

        // Create voting status and winner text
        votingStatusText = new Text("Waiting for all players to vote...");
        votingStatusText.setFont(Font.font("System", FontWeight.NORMAL, 14));
        votingStatusText.setFill(Color.CYAN);
        votingStatusText.setTextAlignment(TextAlignment.CENTER);

        bestShipWinnerText = new Text("");
        bestShipWinnerText.setFont(Font.font("System", FontWeight.BOLD, 16));
        bestShipWinnerText.setFill(Color.GOLD);
        bestShipWinnerText.setTextAlignment(TextAlignment.CENTER);

        // Players list for voting
        playersListView = createStylizedPlayersList();
        chooseBestShipButton = createStylizedButton("Award Best Ship Credits", e -> onChooseBestShip());

        // Create main layout
        createMainLayout();

        // Set the main container as the center
        setCenter(mainContainer);

        // Start animations
        startAnimations();

        // Initial update
        updateState();
    }

    private void createMainLayout() {
        // Create main content area with three columns
        HBox mainContent = new HBox(20);
        mainContent.setAlignment(Pos.TOP_CENTER);
        mainContent.setPadding(new Insets(20));

        // Left Column: Final Ranking + Trophy Display
        VBox leftColumn = createLeftColumn();

        // Center Column: Best Ship Voting + Voting Status
        VBox centerColumn = createCenterColumn();

        // Right Column: Score Breakdown + Reward System
        VBox rightColumn = createRightColumn();

        mainContent.getChildren().addAll(leftColumn, centerColumn, rightColumn);

        // Create scroll pane
        ScrollPane scrollPane = new ScrollPane(mainContent);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

        mainContainer.setCenter(scrollPane);
    }

    private VBox createLeftColumn() {
        VBox leftColumn = new VBox(15);
        leftColumn.setAlignment(Pos.TOP_CENTER);
        leftColumn.setPrefWidth(350);

        // Trophy display
        VBox trophyDisplay = createTrophyDisplay();

        // Final ranking section
        Text rankingTitle = new Text("🏆 FINAL RANKING");
        rankingTitle.setFont(Font.font("System", FontWeight.BOLD, 20));
        rankingTitle.setFill(Color.GOLD);
        rankingTitle.setEffect(new DropShadow(5, Color.ORANGE));

        finalRankingBox.setPadding(new Insets(15));
        finalRankingBox.setAlignment(Pos.TOP_CENTER);
        finalRankingBox.setStyle("-fx-background-color: rgba(20, 30, 60, 0.8); -fx-background-radius: 10; -fx-border-color: #FFD700; -fx-border-width: 2; -fx-border-radius: 10;");
        finalRankingBox.setEffect(new DropShadow(10, Color.rgb(255, 215, 0, 0.6)));

        leftColumn.getChildren().addAll(trophyDisplay, rankingTitle, finalRankingBox);
        return leftColumn;
    }

    private VBox createCenterColumn() {
        VBox centerColumn = new VBox(15);
        centerColumn.setAlignment(Pos.TOP_CENTER);
        centerColumn.setPrefWidth(350);

        // Best ship voting section
        Text votingTitle = new Text("🚀 BEST SPACECRAFT AWARD");
        votingTitle.setFont(Font.font("System", FontWeight.BOLD, 18));
        votingTitle.setFill(Color.LIGHTSKYBLUE);
        votingTitle.setEffect(new DropShadow(5, Color.BLUE));

        // Voting status
        VBox statusBox = new VBox(5);
        statusBox.setAlignment(Pos.CENTER);
        statusBox.setPadding(new Insets(10));
        statusBox.setStyle("-fx-background-color: rgba(20, 30, 60, 0.7); -fx-background-radius: 8;");
        statusBox.getChildren().addAll(votingStatusText, bestShipWinnerText);

        // Voting interface
        VBox votingInterface = new VBox(15);
        votingInterface.setPadding(new Insets(15));
        votingInterface.setAlignment(Pos.TOP_CENTER);
        votingInterface.setStyle("-fx-background-color: rgba(20, 30, 60, 0.7); -fx-background-radius: 10; -fx-border-color: #2196F3; -fx-border-width: 2; -fx-border-radius: 10;");
        votingInterface.getChildren().addAll(playersListView, chooseBestShipButton);

        // Best ship voting results
        Text votingResultsTitle = new Text("📊 VOTING RESULTS");
        votingResultsTitle.setFont(Font.font("System", FontWeight.BOLD, 16));
        votingResultsTitle.setFill(Color.LIGHTGREEN);

        bestShipVotingBox.setPadding(new Insets(15));
        bestShipVotingBox.setAlignment(Pos.TOP_CENTER);
        bestShipVotingBox.setStyle("-fx-background-color: rgba(20, 30, 60, 0.7); -fx-background-radius: 10; -fx-border-color: #4CAF50; -fx-border-width: 1; -fx-border-radius: 10;");

        centerColumn.getChildren().addAll(votingTitle, statusBox, votingInterface, votingResultsTitle, bestShipVotingBox);
        return centerColumn;
    }

    private VBox createRightColumn() {
        VBox rightColumn = new VBox(15);
        rightColumn.setAlignment(Pos.TOP_CENTER);
        rightColumn.setPrefWidth(350);

        // Reward system info
        Text rewardTitle = new Text("💰 REWARD SYSTEM");
        rewardTitle.setFont(Font.font("System", FontWeight.BOLD, 18));
        rewardTitle.setFill(Color.LIGHTGREEN);
        rewardTitle.setEffect(new DropShadow(5, Color.GREEN));

        rewardSystemBox.setPadding(new Insets(15));
        rewardSystemBox.setAlignment(Pos.TOP_CENTER);
        rewardSystemBox.setStyle("-fx-background-color: rgba(20, 30, 60, 0.7); -fx-background-radius: 10; -fx-border-color: #4CAF50; -fx-border-width: 2; -fx-border-radius: 10;");

        // Score breakdown
        Text breakdownTitle = new Text("📈 SCORE BREAKDOWN");
        breakdownTitle.setFont(Font.font("System", FontWeight.BOLD, 16));
        breakdownTitle.setFill(Color.ORANGE);

        scoreBreakdownBox.setPadding(new Insets(15));
        scoreBreakdownBox.setAlignment(Pos.TOP_CENTER);
        scoreBreakdownBox.setStyle("-fx-background-color: rgba(20, 30, 60, 0.7); -fx-background-radius: 10; -fx-border-color: #FF9800; -fx-border-width: 1; -fx-border-radius: 10;");

        rightColumn.getChildren().addAll(rewardTitle, rewardSystemBox, breakdownTitle, scoreBreakdownBox);
        return rightColumn;
    }

    @Override
    public void updateState() {
        updateFinalRanking();
        updateBestShipVoting();
        updateScoreBreakdown();
        updateRewardSystem();
        updateVotingStatus();
        updatePlayerList();

        // Update voting button state
        hasVoted = hasPlayerAlreadyVoted();
        chooseBestShipButton.setDisable(hasVoted);
        chooseBestShipButton.setOpacity(hasVoted ? 0.6 : 1.0);
        chooseBestShipButton.setText(hasVoted ? "Vote Already Cast" : "Award Best Ship Credits");
    }

    private void updateFinalRanking() {
        finalRankingBox.getChildren().clear();

        Map<String, Object> localModel = gameGUI.getLocalModel();
        Object finalRankingObj = localModel.get("final_ranking");

        if (finalRankingObj instanceof List) {
            List<?> ranking = (List<?>) finalRankingObj;

            if (ranking.isEmpty()) {
                Label waitingLabel = new Label("⏳ Calculating final results... (Vote value is 0, the best ship is calculated automatically!)");
                waitingLabel.setTextFill(Color.LIGHTGRAY);
                waitingLabel.setFont(Font.font("System", FontWeight.SEMI_BOLD, 14));
                finalRankingBox.getChildren().add(waitingLabel);
                return;
            }

            for (Object playerObj : ranking) {
                if (playerObj instanceof Map) {
                    Map<String, Object> playerData = (Map<String, Object>) playerObj;
                    HBox playerEntry = createRankingEntry(playerData);
                    finalRankingBox.getChildren().add(playerEntry);
                }
            }
        }
    }

    private HBox createRankingEntry(Map<String, Object> playerData) {
        HBox entry = new HBox(15);
        entry.setAlignment(Pos.CENTER_LEFT);
        entry.setPadding(new Insets(8));

        int rank = (Integer) playerData.get("rank");
        String name = (String) playerData.get("name");
        int credits = (Integer) playerData.get("credits");
        boolean active = (Boolean) playerData.get("active");

        // Rank medal
        Node rankMedal = createRankMedal(rank);

        // Player info
        VBox playerInfo = new VBox(3);

        Label nameLabel = new Label(name + (name.equals(gameGUI.getPlayerName()) ? " (YOU)" : ""));
        nameLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
        nameLabel.setTextFill(rank <= 3 ? Color.GOLD : Color.WHITE);

        Label creditsLabel = new Label(credits + " cosmic credits");
        creditsLabel.setFont(Font.font("System", FontWeight.NORMAL, 12));
        creditsLabel.setTextFill(Color.LIGHTGRAY);

        playerInfo.getChildren().addAll(nameLabel, creditsLabel);

        // Highlight current player
        if (name.equals(gameGUI.getPlayerName())) {
            entry.setStyle("-fx-background-color: rgba(255, 215, 0, 0.2); -fx-background-radius: 5;");
        }

        entry.getChildren().addAll(rankMedal, playerInfo);
        return entry;
    }

    private void updateBestShipVoting() {
        bestShipVotingBox.getChildren().clear();

        Map<String, Object> localModel = gameGUI.getLocalModel();
        Object bestShipVotesObj = localModel.get("best_ship_votes");
        Object currentVotesObj = localModel.get("current_votes");

        // Use current_votes if available (live updates), otherwise best_ship_votes (final results)
        Map<String, Integer> votesToShow = new HashMap<>();

        if (currentVotesObj instanceof Map && !((Map<?, ?>) currentVotesObj).isEmpty()) {
            votesToShow = (Map<String, Integer>) currentVotesObj;
        } else if (bestShipVotesObj instanceof Map) {
            votesToShow = (Map<String, Integer>) bestShipVotesObj;
        }

        if (votesToShow.isEmpty()) {
            Label noVotesLabel = new Label("No votes cast yet");
            noVotesLabel.setTextFill(Color.LIGHTGRAY);
            bestShipVotingBox.getChildren().add(noVotesLabel);
            return;
        }

        // Sort by votes descending
        List<Map.Entry<String, Integer>> sortedVotes = new ArrayList<>(votesToShow.entrySet());
        sortedVotes.sort(Map.Entry.<String, Integer>comparingByValue().reversed());

        for (Map.Entry<String, Integer> entry : sortedVotes) {
            if (entry.getValue() > 0) {
                HBox voteEntry = createVoteEntry(entry.getKey(), entry.getValue());
                bestShipVotingBox.getChildren().add(voteEntry);
            }
        }
    }

    private HBox createVoteEntry(String playerName, int votes) {
        HBox entry = new HBox(10);
        entry.setAlignment(Pos.CENTER_LEFT);
        entry.setPadding(new Insets(5));

        // Spacecraft icon
        Circle shipIcon = new Circle(8, Color.LIGHTBLUE);
        shipIcon.setEffect(new Glow(0.3));

        // Player name
        Label nameLabel = new Label(playerName);
        nameLabel.setFont(Font.font("System", FontWeight.NORMAL, 13));
        nameLabel.setTextFill(Color.WHITE);

        // Vote count with visual representation
        HBox voteDisplay = new HBox(3);
        voteDisplay.setAlignment(Pos.CENTER_LEFT);

        for (int i = 0; i < votes; i++) {
            Circle voteCircle = new Circle(4, Color.GOLD);
            voteDisplay.getChildren().add(voteCircle);
        }

        Label voteLabel = new Label(" (" + votes + " vote" + (votes != 1 ? "s" : "") + ")");
        voteLabel.setFont(Font.font("System", FontWeight.NORMAL, 11));
        voteLabel.setTextFill(Color.LIGHTGRAY);

        entry.getChildren().addAll(shipIcon, nameLabel, voteDisplay, voteLabel);
        return entry;
    }

    private void updateScoreBreakdown() {
        scoreBreakdownBox.getChildren().clear();

        Map<String, Object> localModel = gameGUI.getLocalModel();
        Object scoreBreakdownObj = localModel.get("score_breakdown");

        if (!(scoreBreakdownObj instanceof Map)) {
            Label waitingLabel = new Label("Score details will appear after voting... (The vote value is 0, the best ship is calculated automatically!)");
            waitingLabel.setTextFill(Color.LIGHTGRAY);
            scoreBreakdownBox.getChildren().add(waitingLabel);
            return;
        }

        Map<String, Object> breakdown = (Map<String, Object>) scoreBreakdownObj;
        String currentPlayer = gameGUI.getPlayerName();

        // Show current player's breakdown first
        if (breakdown.containsKey(currentPlayer)) {
            VBox playerBreakdown = createPlayerBreakdown(currentPlayer, (Map<String, Object>) breakdown.get(currentPlayer), true);
            scoreBreakdownBox.getChildren().add(playerBreakdown);

            if (breakdown.size() > 1) {
                Separator separator = new Separator();
                separator.setStyle("-fx-background-color: #444;");
                scoreBreakdownBox.getChildren().add(separator);
            }
        }

        // Show other players' breakdowns
        breakdown.entrySet().stream()
                .filter(entry -> !entry.getKey().equals(currentPlayer))
                .forEach(entry -> {
                    VBox playerBreakdown = createPlayerBreakdown(entry.getKey(), (Map<String, Object>) entry.getValue(), false);
                    scoreBreakdownBox.getChildren().add(playerBreakdown);
                });
    }

    private VBox createPlayerBreakdown(String playerName, Map<String, Object> scores, boolean isCurrentPlayer) {
        VBox breakdown = new VBox(5);
        breakdown.setPadding(new Insets(10));
        breakdown.setStyle(isCurrentPlayer ?
                "-fx-background-color: rgba(255, 215, 0, 0.1); -fx-background-radius: 5;" :
                "-fx-background-color: rgba(255, 255, 255, 0.05); -fx-background-radius: 5;");

        // Player name
        Label nameLabel = new Label(playerName + (isCurrentPlayer ? " (YOU)" : ""));
        nameLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
        nameLabel.setTextFill(isCurrentPlayer ? Color.GOLD : Color.WHITE);

        // Score details
        int positionReward = (Integer) scores.get("position_reward");
        int resourceReward = (Integer) scores.get("resource_reward");
        int bestShipBonus = (Integer) scores.get("best_ship_bonus");
        int penalties = (Integer) scores.get("penalties");
        int finalCredits = (Integer) scores.get("final_credits");
        int positionRank = (Integer) scores.get("position_rank");

        VBox scoreDetails = new VBox(3);
        scoreDetails.getChildren().addAll(
                createScoreRow("🏁 Position #" + positionRank + ":", "+" + positionReward, Color.LIGHTBLUE),
                createScoreRow("📦 Resources:", "+" + resourceReward, Color.LIGHTGREEN),
                createScoreRow("🚀 Best Ship:", "+" + bestShipBonus, Color.GOLD),
                createScoreRow("❌ Penalties:", "-" + penalties, Color.LIGHTCORAL),
                new Separator(),
                createScoreRow("💰 Total Credits:", String.valueOf(finalCredits), Color.CYAN)
        );

        breakdown.getChildren().addAll(nameLabel, scoreDetails);
        return breakdown;
    }

    private HBox createScoreRow(String label, String value, Color valueColor) {
        HBox row = new HBox();
        row.setAlignment(Pos.CENTER_LEFT);

        Label labelText = new Label(label);
        labelText.setFont(Font.font("System", FontWeight.NORMAL, 12));
        labelText.setTextFill(Color.LIGHTGRAY);
        labelText.setPrefWidth(120);

        Label valueText = new Label(value);
        valueText.setFont(Font.font("System", FontWeight.BOLD, 12));
        valueText.setTextFill(valueColor);

        row.getChildren().addAll(labelText, valueText);
        return row;
    }

    private void updateRewardSystem() {
        rewardSystemBox.getChildren().clear();

        Map<String, Object> localModel = gameGUI.getLocalModel();
        Object rewardForWinnersObj = localModel.get("reward_for_winners");
        Object rewardForBestShipObj = localModel.get("reward_for_best_ship");
        Object rewardForResourcesObj = localModel.get("reward_for_resources");

        // Position rewards
        if (rewardForWinnersObj instanceof List) {
            List<?> positionRewards = (List<?>) rewardForWinnersObj;

            Text positionTitle = new Text("🏁 Position Rewards");
            positionTitle.setFont(Font.font("System", FontWeight.BOLD, 14));
            positionTitle.setFill(Color.LIGHTBLUE);

            VBox positionBox = new VBox(3);
            for (int i = 0; i < positionRewards.size(); i++) {
                Object reward = positionRewards.get(i);
                Label positionLabel = new Label("#" + (i + 1) + ": " + reward + " credits");
                positionLabel.setTextFill(Color.WHITE);
                positionLabel.setFont(Font.font("System", FontWeight.NORMAL, 12));
                positionBox.getChildren().add(positionLabel);
            }

            rewardSystemBox.getChildren().addAll(positionTitle, positionBox);
        }

        // Best ship reward
        if (rewardForBestShipObj instanceof Integer) {
            int bestShipReward = (Integer) rewardForBestShipObj;

            Separator separator1 = new Separator();
            Text bestShipTitle = new Text("🚀 Best Ship Award");
            bestShipTitle.setFont(Font.font("System", FontWeight.BOLD, 14));
            bestShipTitle.setFill(Color.GOLD);

            Label bestShipLabel = new Label(bestShipReward + " credits");
            bestShipLabel.setTextFill(Color.WHITE);
            bestShipLabel.setFont(Font.font("System", FontWeight.NORMAL, 12));

            rewardSystemBox.getChildren().addAll(separator1, bestShipTitle, bestShipLabel);
        }

        // Resource rewards
        if (rewardForResourcesObj instanceof Map) {
            Map<String, Object> resourceRewards = (Map<String, Object>) rewardForResourcesObj;

            Separator separator2 = new Separator();
            Text resourceTitle = new Text("📦 Resource Values");
            resourceTitle.setFont(Font.font("System", FontWeight.BOLD, 14));
            resourceTitle.setFill(Color.LIGHTGREEN);

            VBox resourceBox = new VBox(3);
            resourceRewards.entrySet().forEach(entry -> {
                Label resourceLabel = new Label(entry.getKey() + ": " + entry.getValue() + " credits each");
                resourceLabel.setTextFill(Color.WHITE);
                resourceLabel.setFont(Font.font("System", FontWeight.NORMAL, 12));
                resourceBox.getChildren().add(resourceLabel);
            });

            rewardSystemBox.getChildren().addAll(separator2, resourceTitle, resourceBox);
        }
    }

    private void updateVotingStatus() {
        Map<String, Object> localModel = gameGUI.getLocalModel();
        Object playersWhoVotedObj = localModel.get("players_who_voted");
        Object bestShipWinnerObj = localModel.get("best_ship_winner");
        Object allPlayersObj = localModel.get("all_players");

        List<String> playersWhoVoted = playersWhoVotedObj instanceof List ?
                (List<String>) playersWhoVotedObj : new ArrayList<>();
        List<String> allPlayers = allPlayersObj instanceof List ?
                (List<String>) allPlayersObj : new ArrayList<>();
        List<String> bestShipWinner = playersWhoVotedObj instanceof List ?
                (List<String>) playersWhoVotedObj : new ArrayList<>();

        // Update voting status
        if (allPlayers.isEmpty()) {
            votingStatusText.setText("⏳ Waiting for game data...");
        } else if (playersWhoVoted.size() == allPlayers.size()) {
            votingStatusText.setText("✅ All players have voted!");
            votingStatusText.setFill(Color.LIGHTGREEN);
        } else {
            votingStatusText.setText("📊 " + playersWhoVoted.size() + "/" + allPlayers.size() + " players have voted");
            votingStatusText.setFill(Color.CYAN);
        }

        String bestShipWinnerTextContent = "🏆 Best Ships: ";
        for (String playerName : bestShipWinner) {
            bestShipWinnerTextContent += playerName + " ";
        }

        // Update best ship winner
        if (!bestShipWinner.isEmpty()) {
            bestShipWinnerText.setText(bestShipWinnerTextContent);
            bestShipWinnerText.setVisible(true);
        } else {
            bestShipWinnerText.setVisible(false);
        }
    }

    private void updatePlayerList() {
        Map<String, Object> localModel = gameGUI.getLocalModel();
        Object allPlayersObj = localModel.get("all_players");

        playersListView.getItems().clear();

        if (allPlayersObj instanceof List) {
            List<?> players = (List<?>) allPlayersObj;
            for (Object player : players) {
                if (player instanceof String) {
                    playersListView.getItems().add((String) player);
                }
            }
        }
    }

    private boolean hasPlayerAlreadyVoted() {
        Map<String, Object> localModel = gameGUI.getLocalModel();
        Object playersWhoVotedObj = localModel.get("players_who_voted");

        if (playersWhoVotedObj instanceof List) {
            List<?> voted = (List<?>) playersWhoVotedObj;
            return voted.contains(gameGUI.getPlayerName());
        }

        return false;
    }

    @Override
    public void handleModelUpdate(String key, Object value) {
        if ("players".equals(key) || "all_players".equals(key) ||
                "final_ranking".equals(key) || "best_ship_votes".equals(key) ||
                "current_votes".equals(key) || "players_who_voted".equals(key) ||
                "best_ship_winner".equals(key) || "score_breakdown".equals(key) ||
                "reward_for_winners".equals(key) || "reward_for_best_ship".equals(key) ||
                "reward_for_resources".equals(key)) {
            updateState();
        }
    }

    // Keep existing helper methods (createSpaceBackground, createTitleBar, etc.)
    private Background createSpaceBackground() {
        Stop[] stops = new Stop[] {
                new Stop(0, Color.rgb(10, 10, 40)),
                new Stop(0.5, Color.rgb(20, 20, 70)),
                new Stop(1, Color.rgb(5, 5, 20))
        };
        LinearGradient gradient = new LinearGradient(0, 0, 1, 1, true, null, stops);
        return new Background(new BackgroundFill(gradient, CornerRadii.EMPTY, Insets.EMPTY));
    }

    private HBox createTitleBar() {
        HBox titleBar = new HBox();
        titleBar.setAlignment(Pos.CENTER);
        titleBar.setPadding(new Insets(15));
        titleBar.setStyle("-fx-background-color: rgba(20, 30, 60, 0.8);");

        Text title = new Text("🎉 MISSION COMPLETE - FINAL RESULTS 🎉");
        title.setFont(Font.font("System", FontWeight.BOLD, 28));
        title.setFill(Color.YELLOW);
        title.setStroke(Color.ORANGE);
        title.setStrokeWidth(1.5);
        title.setEffect(new DropShadow(10, Color.rgb(255, 150, 0)));

        titleBar.getChildren().add(title);
        return titleBar;
    }

    private VBox createTrophyDisplay() {
        VBox trophyBox = new VBox(10);
        trophyBox.setAlignment(Pos.CENTER);
        trophyBox.setPadding(new Insets(15));

        Text trophyTitle = new Text("🏆 GALAXY TRUCKER HALL OF FAME 🏆");
        trophyTitle.setFont(Font.font("System", FontWeight.BOLD, 20));
        trophyTitle.setFill(Color.GOLD);
        trophyTitle.setStroke(Color.ORANGERED);
        trophyTitle.setStrokeWidth(0.5);
        trophyTitle.setEffect(new DropShadow(5, Color.ORANGE));

        HBox trophies = new HBox(30);
        trophies.setAlignment(Pos.CENTER);
        trophies.setPadding(new Insets(10));

        Node goldTrophy = createTrophy(Color.GOLD, 1);
        Node silverTrophy = createTrophy(Color.SILVER, 2);
        Node bronzeTrophy = createTrophy(Color.SANDYBROWN, 3);

        trophies.getChildren().addAll(silverTrophy, goldTrophy, bronzeTrophy);
        trophyBox.getChildren().addAll(trophyTitle, trophies);

        return trophyBox;
    }

    private Node createTrophy(Color color, int place) {
        VBox trophyBox = new VBox(5);
        trophyBox.setAlignment(Pos.CENTER);

        Rectangle base = new Rectangle(30, 10);
        base.setFill(color);

        Rectangle stem = new Rectangle(10, 20);
        stem.setFill(color);
        stem.setTranslateX(10);

        Rectangle cup = new Rectangle(40, 30);
        cup.setFill(color);
        cup.setTranslateY(-20);
        cup.setArcWidth(20);
        cup.setArcHeight(20);

        StackPane trophy = new StackPane();
        trophy.getChildren().addAll(base, stem, cup);

        Label placeLabel = new Label("" + place);
        placeLabel.setFont(Font.font("System", FontWeight.BOLD, 16));
        placeLabel.setTextFill(Color.WHITE);

        trophyBox.getChildren().addAll(trophy, placeLabel);
        trophy.setEffect(new Glow(0.6));
        trophyElements.add(trophy);

        return trophyBox;
    }

    private Node createRankMedal(int rank) {
        Circle medal = new Circle(15);

        if (rank == 1) {
            medal.setFill(Color.GOLD);
            medal.setStroke(Color.ORANGE);
        } else if (rank == 2) {
            medal.setFill(Color.SILVER);
            medal.setStroke(Color.GRAY);
        } else if (rank == 3) {
            medal.setFill(Color.SANDYBROWN);
            medal.setStroke(Color.SADDLEBROWN);
        } else {
            medal.setFill(Color.LIGHTSLATEGRAY);
            medal.setStroke(Color.DARKGRAY);
        }

        medal.setStrokeWidth(2);

        Label rankLabel = new Label(String.valueOf(rank));
        rankLabel.setFont(Font.font("System", FontWeight.BOLD, 12));
        rankLabel.setTextFill(Color.WHITE);

        StackPane medalStack = new StackPane(medal, rankLabel);

        if (rank <= 3) {
            medal.setEffect(new Glow(0.5));
        }

        return medalStack;
    }

    private ListView<String> createStylizedPlayersList() {
        ListView<String> listView = new ListView<>();
        listView.setPrefHeight(150);
        listView.setPrefWidth(300);

        listView.setStyle(
                "-fx-background-color: rgba(0, 20, 50, 0.7);" +
                        "-fx-background-radius: 10;" +
                        "-fx-border-color: #2196F3;" +
                        "-fx-border-width: 1;" +
                        "-fx-border-radius: 10;" +
                        "-fx-control-inner-background: transparent;"
        );

        listView.setCellFactory(lv -> new ListCell<String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                    setStyle("");
                } else {
                    setText(null);

                    HBox cellBox = new HBox(10);
                    cellBox.setAlignment(Pos.CENTER_LEFT);
                    cellBox.setPadding(new Insets(5));

                    Circle shipIcon = new Circle(10, Color.LIGHTBLUE);
                    Label nameLabel = new Label(item);
                    nameLabel.setTextFill(Color.WHITE);
                    nameLabel.setFont(Font.font("System", FontWeight.NORMAL, 12));

                    cellBox.getChildren().addAll(shipIcon, nameLabel);
                    setGraphic(cellBox);

                    cellBox.setOnMouseEntered(e -> {
                        cellBox.setStyle("-fx-background-color: rgba(33, 150, 243, 0.3);");
                        shipIcon.setFill(Color.LIGHTCYAN);
                    });

                    cellBox.setOnMouseExited(e -> {
                        cellBox.setStyle("");
                        shipIcon.setFill(Color.LIGHTBLUE);
                    });

                    selectedProperty().addListener((obs, wasSelected, isNowSelected) -> {
                        if (isNowSelected) {
                            cellBox.setStyle("-fx-background-color: rgba(33, 150, 243, 0.5);");
                            nameLabel.setFont(Font.font("System", FontWeight.BOLD, 12));
                            shipIcon.setFill(Color.CYAN);
                            shipIcon.setEffect(new Glow(0.5));
                        } else {
                            cellBox.setStyle("");
                            nameLabel.setFont(Font.font("System", FontWeight.NORMAL, 12));
                            shipIcon.setFill(Color.LIGHTBLUE);
                            shipIcon.setEffect(null);
                        }
                    });
                }
            }
        });

        return listView;
    }

    private Button createStylizedButton(String text, javafx.event.EventHandler<javafx.event.ActionEvent> action) {
        Button button = new Button(text);
        button.setOnAction(action);
        button.setPrefWidth(250);
        button.setPrefHeight(40);

        button.setStyle(
                "-fx-background-color: linear-gradient(#4CAF50, #2E7D32); " +
                        "-fx-background-radius: 15; " +
                        "-fx-border-color: #81C784; " +
                        "-fx-border-width: 1; " +
                        "-fx-border-radius: 15; " +
                        "-fx-text-fill: white; " +
                        "-fx-font-weight: bold;");

        DropShadow shadow = new DropShadow(5, Color.rgb(0, 100, 0));
        button.setEffect(shadow);

        button.setOnMouseEntered(e -> {
            button.setStyle("-fx-background-color: linear-gradient(#66BB6A, #388E3C); " +
                    "-fx-background-radius: 15; " +
                    "-fx-border-color: #A5D6A7; " +
                    "-fx-border-width: 1; " +
                    "-fx-border-radius: 15; " +
                    "-fx-text-fill: white; " +
                    "-fx-font-weight: bold;");
            shadow.setRadius(8);
        });

        button.setOnMouseExited(e -> {
            button.setStyle("-fx-background-color: linear-gradient(#4CAF50, #2E7D32); " +
                    "-fx-background-radius: 15; " +
                    "-fx-border-color: #81C784; " +
                    "-fx-border-width: 1; " +
                    "-fx-border-radius: 15; " +
                    "-fx-text-fill: white; " +
                    "-fx-font-weight: bold;");
            shadow.setRadius(5);
        });

        return button;
    }

    private void createStarsAndElements(Pane container) {
        Random random = new Random();

        for (int i = 0; i < 80; i++) {
            Circle star = new Circle(
                    random.nextDouble() * 1200,
                    random.nextDouble() * 800,
                    random.nextDouble() * 1.5 + 0.5
            );
            star.setFill(Color.WHITE);
            star.setOpacity(random.nextDouble() * 0.7 + 0.3);
            container.getChildren().add(star);

            if (star.getRadius() > 1.0) {
                animatedElements.add(star);
            }
        }

        for (int i = 0; i < 15; i++) {
            Node element;
            if (random.nextBoolean()) {
                Circle coin = new Circle(
                        random.nextDouble() * 1000 + 50,
                        random.nextDouble() * 600 + 50,
                        random.nextDouble() * 8 + 5
                );
                coin.setFill(Color.GOLD);
                coin.setStroke(Color.ORANGE);
                coin.setStrokeWidth(1.2);
                coin.setOpacity(0.7);
                element = coin;
            } else {
                Rectangle chest = new Rectangle(
                        random.nextDouble() * 1000 + 50,
                        random.nextDouble() * 600 + 50,
                        random.nextDouble() * 15 + 10,
                        random.nextDouble() * 10 + 8
                );
                chest.setFill(Color.rgb(139, 69, 19, 0.7));
                chest.setStroke(Color.GOLD);
                chest.setStrokeWidth(1);
                chest.setArcWidth(5);
                chest.setArcHeight(5);
                element = chest;
            }

            container.getChildren().add(element);
            animatedElements.add(element);
        }
    }

    private void startAnimations() {
        animation = new ParallelTransition();
        Random random = new Random();

        for (Node element : animatedElements) {
            TranslateTransition translate = new TranslateTransition(
                    Duration.seconds(random.nextDouble() * 15 + 10),
                    element
            );
            translate.setByX(random.nextDouble() * 70 - 35);
            translate.setByY(random.nextDouble() * 70 - 35);
            translate.setCycleCount(TranslateTransition.INDEFINITE);
            translate.setAutoReverse(true);

            if (!(element instanceof Circle)) {
                RotateTransition rotate = new RotateTransition(
                        Duration.seconds(random.nextDouble() * 20 + 15),
                        element
                );
                rotate.setByAngle(random.nextDouble() * 720 - 360);
                rotate.setCycleCount(RotateTransition.INDEFINITE);
                rotate.setAutoReverse(true);
                animation.getChildren().add(rotate);
            }

            if (random.nextBoolean()) {
                FadeTransition fade = new FadeTransition(
                        Duration.seconds(random.nextDouble() * 8 + 4),
                        element
                );
                fade.setFromValue(element.getOpacity());
                fade.setToValue(element.getOpacity() * 0.5);
                fade.setCycleCount(FadeTransition.INDEFINITE);
                fade.setAutoReverse(true);
                animation.getChildren().add(fade);
            }

            animation.getChildren().add(translate);
        }

        for (Node element : trophyElements) {
            ScaleTransition scale = new ScaleTransition(
                    Duration.seconds(random.nextDouble() * 2 + 1),
                    element
            );
            scale.setFromX(1.0);
            scale.setFromY(1.0);
            scale.setToX(1.1);
            scale.setToY(1.1);
            scale.setCycleCount(ScaleTransition.INDEFINITE);
            scale.setAutoReverse(true);

            Glow glow = new Glow(0.5);
            element.setEffect(glow);

            Timeline glowTimeline = new Timeline(
                    new KeyFrame(Duration.ZERO, new KeyValue(glow.levelProperty(), 0.3)),
                    new KeyFrame(Duration.seconds(random.nextDouble() * 2 + 1), new KeyValue(glow.levelProperty(), 0.8))
            );
            glowTimeline.setCycleCount(Timeline.INDEFINITE);
            glowTimeline.setAutoReverse(true);

            animation.getChildren().add(scale);
            glowTimeline.play();
        }

        animation.play();
    }

    private void onChooseBestShip() {
        String selectedPlayer = playersListView.getSelectionModel().getSelectedItem();

        if (selectedPlayer == null || selectedPlayer.isEmpty()) {
            Platform.runLater(() -> gameGUI.showError("Please select a player's spacecraft to award the best design prize"));
            return;
        }

        if (hasVoted) {
            Platform.runLater(() -> gameGUI.showError("You have already cast your vote!"));
            return;
        }

        hasVoted = true;
        chooseBestShipButton.setDisable(true);
        chooseBestShipButton.setText("Voting...");

        createCelebrationEffect();

        new Thread(() -> {
            try {
                Thread.sleep(800);
                Platform.runLater(() -> {
                    gameGUI.processCommand("chooseBestShip", selectedPlayer);
                    chooseBestShipButton.setText("Vote Cast!");
                });
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }).start();
    }

    private void createCelebrationEffect() {
        Pane celebrationPane = new Pane();
        celebrationPane.setPrefSize(mainContainer.getWidth(), mainContainer.getHeight());
        celebrationPane.setMouseTransparent(true);
        mainContainer.getChildren().add(celebrationPane);

        Random random = new Random();
        for (int i = 0; i < 100; i++) {
            Rectangle confetti = new Rectangle(
                    random.nextDouble() * mainContainer.getWidth(),
                    -20,
                    random.nextDouble() * 10 + 5,
                    random.nextDouble() * 10 + 5
            );

            confetti.setFill(Color.rgb(
                    random.nextInt(255),
                    random.nextInt(255),
                    random.nextInt(255)
            ));

            celebrationPane.getChildren().add(confetti);

            TranslateTransition fall = new TranslateTransition(
                    Duration.seconds(random.nextDouble() * 3 + 2),
                    confetti
            );
            fall.setByY(mainContainer.getHeight() + 50);
            fall.setByX(random.nextDouble() * 200 - 100);

            RotateTransition spin = new RotateTransition(
                    Duration.seconds(random.nextDouble() * 2 + 1),
                    confetti
            );
            spin.setByAngle(random.nextDouble() * 720 - 360);
            spin.setCycleCount(2);

            ParallelTransition confettiAnim = new ParallelTransition(fall, spin);
            confettiAnim.play();
        }

        PauseTransition cleanup = new PauseTransition(Duration.seconds(5));
        cleanup.setOnFinished(e -> mainContainer.getChildren().remove(celebrationPane));
        cleanup.play();
    }

    /**
     * Cleanup.
     */
    public void cleanup() {
        if (animation != null) {
            animation.stop();
        }
    }
}