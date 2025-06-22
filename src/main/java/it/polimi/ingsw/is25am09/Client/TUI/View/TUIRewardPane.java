package it.polimi.ingsw.is25am09.Client.TUI.View;

import it.polimi.ingsw.is25am09.Client.TUI.GameTUI;
import it.polimi.ingsw.is25am09.Client.TUI.Utils.GlobalInputHandler;
import it.polimi.ingsw.is25am09.Client.TUI.Utils.TUIColors;
import it.polimi.ingsw.is25am09.Client.TUI.Utils.TUIUtils;

import java.util.*;

public class TUIRewardPane extends TUIGameStatePane {
    private boolean hasVoted = false;

    public TUIRewardPane(GameTUI gameTUI, GlobalInputHandler inputHandler) {
        super(gameTUI, inputHandler);
    }

    @Override
    public String renderPane(int width, int height) {
        StringBuilder pane = new StringBuilder();

        // Create celebration header
        pane.append(renderCelebrationHeader(width)).append("\n\n");

        // Final ranking section
        pane.append(renderFinalRanking(width)).append("\n\n");

        // Best ship voting section
        pane.append(renderBestShipVoting(width)).append("\n\n");

        // Voting status section
        pane.append(renderVotingStatus(width)).append("\n\n");

        // Score breakdown section (if available)
        pane.append(renderScoreBreakdown(width)).append("\n\n");

        // Reward system section
        pane.append(renderRewardSystem(width)).append("\n\n");

        // Available actions section
        pane.append(TUIColors.BRIGHT_GREEN).append(TUIColors.BOLD)
                .append("AVAILABLE ACTIONS:").append(TUIColors.RESET).append("\n");
        pane.append(createInfoBox("Current Actions", getActionsText(), width - 4));

        return pane.toString();
    }

    private String renderCelebrationHeader(int width) {
        StringBuilder header = new StringBuilder();

        String[] celebrationLines = {
                "🎉🚀🌌 MISSION COMPLETE - FINAL RESULTS 🌌🚀🎉",
                "",
                "✨ ⭐ ✨ GALAXY TRUCKER HALL OF FAME ✨ ⭐ ✨"
        };

        for (String line : celebrationLines) {
            if (!line.isEmpty()) {
                header.append(TUIColors.STELLAR_YELLOW).append(TUIColors.BOLD)
                        .append(TUIUtils.centerText(line, width))
                        .append(TUIColors.RESET).append("\n");
            } else {
                header.append("\n");
            }
        }

        // Add trophy display
        header.append(renderTrophyDisplay(width));

        return header.toString();
    }

    private String renderTrophyDisplay(int width) {
        StringBuilder trophies = new StringBuilder();

        String[] trophyArt = {
                "   🥈     🥇     🥉   ",
                "  2nd    1st    3rd   ",
                "SILVER  GOLD  BRONZE  "
        };

        for (String line : trophyArt) {
            trophies.append(TUIColors.BRIGHT_YELLOW)
                    .append(TUIUtils.centerText(line, width))
                    .append(TUIColors.RESET).append("\n");
        }

        return trophies.toString();
    }

    private String renderFinalRanking(int width) {
        StringBuilder ranking = new StringBuilder();

        ranking.append(TUIColors.BRIGHT_GOLD).append(TUIColors.BOLD)
                .append("🏆 FINAL RANKING 🏆").append(TUIColors.RESET).append("\n");

        Map<String, Object> localModel = gameTUI.getLocalModel();
        Object finalRankingObj = localModel.get("final_ranking");

        if (!(finalRankingObj instanceof List)) {
            ranking.append(createInfoBox("Ranking", "⏳ Calculating final results... (Vote value is 0, the best ship is calculated automatically!)", width - 4));
            return ranking.toString();
        }

        List<?> rankingList = (List<?>) finalRankingObj;

        if (rankingList.isEmpty()) {
            ranking.append(createInfoBox("Ranking", "⏳ Awaiting final results...", width - 4));
            return ranking.toString();
        }

        StringBuilder rankingContent = new StringBuilder();
        String currentPlayerName = gameTUI.getPlayerName();

        for (Object playerObj : rankingList) {
            if (playerObj instanceof Map) {
                Map<String, Object> playerData = (Map<String, Object>) playerObj;

                int rank = (Integer) playerData.get("rank");
                String name = (String) playerData.get("name");
                int credits = (Integer) playerData.get("credits");
                boolean active = (Boolean) playerData.get("active");

                String rankEmoji = getRankEmoji(rank);
                String playerColor = name.equals(currentPlayerName) ? TUIColors.BRIGHT_GREEN : TUIColors.BRIGHT_WHITE;
                String statusSuffix = name.equals(currentPlayerName) ? " (YOU)" : "";
                String activeStatus = active ? "" : " (Disconnected)";

                rankingContent.append(String.format("%s #%d %s%s%s%s - %s%,d credits%s\n",
                        rankEmoji, rank, playerColor, name, statusSuffix,
                        activeStatus.isEmpty() ? "" : TUIColors.BRIGHT_RED + activeStatus,
                        TUIColors.STELLAR_YELLOW, credits, TUIColors.RESET));
            }
        }

        ranking.append(createInfoBox("Final Standings", rankingContent.toString().trim(), width - 4));
        return ranking.toString();
    }

    private String getRankEmoji(int rank) {
        switch (rank) {
            case 1: return "🥇";
            case 2: return "🥈";
            case 3: return "🥉";
            default: return "🏅";
        }
    }

    private String renderBestShipVoting(int width) {
        StringBuilder voting = new StringBuilder();

        voting.append(TUIColors.BRIGHT_BLUE).append(TUIColors.BOLD)
                .append("🚀 BEST SPACECRAFT AWARD 🚀").append(TUIColors.RESET).append("\n");

        Map<String, Object> localModel = gameTUI.getLocalModel();
        Object currentVotesObj = localModel.get("current_votes");
        Object bestShipVotesObj = localModel.get("best_ship_votes");

        // Use current_votes if available (live updates), otherwise best_ship_votes (final results)
        Map<String, Integer> votesToShow = new HashMap<>();

        if (currentVotesObj instanceof Map && !((Map<?, ?>) currentVotesObj).isEmpty()) {
            votesToShow = (Map<String, Integer>) currentVotesObj;
        } else if (bestShipVotesObj instanceof Map) {
            votesToShow = (Map<String, Integer>) bestShipVotesObj;
        }

        StringBuilder votingContent = new StringBuilder();

        if (votesToShow.isEmpty()) {
            votingContent.append("📭 No votes cast yet\n");
            votingContent.append("Be the first to vote for the best spacecraft design!");
        } else {
            // Sort by votes descending
            List<Map.Entry<String, Integer>> sortedVotes = new ArrayList<>(votesToShow.entrySet());
            sortedVotes.sort(Map.Entry.<String, Integer>comparingByValue().reversed());

            votingContent.append("📊 Current Voting Results:\n\n");

            for (Map.Entry<String, Integer> entry : sortedVotes) {
                if (entry.getValue() > 0) {
                    String playerName = entry.getKey();
                    int votes = entry.getValue();
                    String voteBar = createVoteBar(votes, 5);

                    votingContent.append(String.format("🚀 %s: %s (%d vote%s)\n",
                            playerName, voteBar, votes, votes != 1 ? "s" : ""));
                }
            }
        }

        voting.append(createInfoBox("Voting Results", votingContent.toString().trim(), width - 4));
        return voting.toString();
    }

    private String createVoteBar(int votes, int maxDisplayVotes) {
        StringBuilder bar = new StringBuilder();
        int displayVotes = Math.min(votes, maxDisplayVotes);

        for (int i = 0; i < displayVotes; i++) {
            bar.append(TUIColors.STELLAR_YELLOW).append("⭐").append(TUIColors.RESET);
        }

        if (votes > maxDisplayVotes) {
            bar.append(TUIColors.DIM).append("...").append(TUIColors.RESET);
        }

        return bar.toString();
    }

    private String renderVotingStatus(int width) {
        StringBuilder status = new StringBuilder();

        Map<String, Object> localModel = gameTUI.getLocalModel();
        Object playersWhoVotedObj = localModel.get("players_who_voted");
        Object bestShipWinnerObj = localModel.get("best_ship_winner");
        Object allPlayersObj = localModel.get("all_players");

        List<String> playersWhoVoted = playersWhoVotedObj instanceof List ?
                (List<String>) playersWhoVotedObj : new ArrayList<>();
        List<String> allPlayers = allPlayersObj instanceof List ?
                (List<String>) allPlayersObj : new ArrayList<>();
        String bestShipWinner = bestShipWinnerObj instanceof String ?
                (String) bestShipWinnerObj : "";

        StringBuilder statusContent = new StringBuilder();

        // Voting status
        if (allPlayers.isEmpty()) {
            statusContent.append("⏳ Waiting for game data...\n");
        } else if (playersWhoVoted.size() == allPlayers.size()) {
            statusContent.append("✅ All players have voted!\n");
        } else {
            statusContent.append(String.format("📊 %d/%d players have voted\n",
                    playersWhoVoted.size(), allPlayers.size()));
        }

        // Best ship winner
        if (!bestShipWinner.isEmpty()) {
            statusContent.append(String.format("\n🏆 Best Ship Award Winner: %s%s%s! 🎉",
                    TUIColors.BRIGHT_GOLD, bestShipWinner, TUIColors.RESET));
        }

        // Personal voting status
        hasVoted = hasPlayerAlreadyVoted();
        if (hasVoted) {
            statusContent.append(String.format("\n✅ You have cast your vote"));
        } else {
            statusContent.append(String.format("\n🗳️  You can still vote for the best spacecraft"));
        }

        status.append(TUIColors.BRIGHT_PURPLE).append(TUIColors.BOLD)
                .append("📊 VOTING STATUS 📊").append(TUIColors.RESET).append("\n");
        status.append(createInfoBox("Current Status", statusContent.toString().trim(), width - 4));

        return status.toString();
    }

    private String renderScoreBreakdown(int width) {
        StringBuilder breakdown = new StringBuilder();

        Map<String, Object> localModel = gameTUI.getLocalModel();
        Object scoreBreakdownObj = localModel.get("score_breakdown");

        if (!(scoreBreakdownObj instanceof Map)) {
            return ""; // Don't show section if no data available
        }

        breakdown.append(TUIColors.BRIGHT_ORANGE).append(TUIColors.BOLD)
                .append("📈 DETAILED SCORE BREAKDOWN 📈").append(TUIColors.RESET).append("\n");

        Map<String, Object> breakdownData = (Map<String, Object>) scoreBreakdownObj;
        String currentPlayer = gameTUI.getPlayerName();

        StringBuilder breakdownContent = new StringBuilder();

        // Show current player's breakdown first
        if (breakdownData.containsKey(currentPlayer)) {
            breakdownContent.append(createPlayerBreakdown(currentPlayer,
                    (Map<String, Object>) breakdownData.get(currentPlayer), true));

            if (breakdownData.size() > 1) {
                breakdownContent.append("\n").append("─".repeat(50)).append("\n\n");
            }
        }

        // Show other players' breakdowns
        breakdownData.entrySet().stream()
                .filter(entry -> !entry.getKey().equals(currentPlayer))
                .forEach(entry -> {
                    breakdownContent.append(createPlayerBreakdown(entry.getKey(),
                            (Map<String, Object>) entry.getValue(), false));
                    breakdownContent.append("\n");
                });

        breakdown.append(createInfoBox("Score Details", breakdownContent.toString().trim(), width - 4));
        return breakdown.toString();
    }

    private String createPlayerBreakdown(String playerName, Map<String, Object> scores, boolean isCurrentPlayer) {
        StringBuilder player = new StringBuilder();

        String playerColor = isCurrentPlayer ? TUIColors.BRIGHT_GREEN : TUIColors.BRIGHT_WHITE;
        String nameSuffix = isCurrentPlayer ? " (YOU)" : "";

        player.append(playerColor).append(TUIColors.BOLD)
                .append(playerName).append(nameSuffix).append(TUIColors.RESET).append("\n");

        int positionReward = (Integer) scores.get("position_reward");
        int resourceReward = (Integer) scores.get("resource_reward");
        int bestShipBonus = (Integer) scores.get("best_ship_bonus");
        int penalties = (Integer) scores.get("penalties");
        int finalCredits = (Integer) scores.get("final_credits");
        int positionRank = (Integer) scores.get("position_rank");

        player.append(String.format("🏁 Position #%d: %s+%d credits%s\n",
                positionRank, TUIColors.BRIGHT_BLUE, positionReward, TUIColors.RESET));
        player.append(String.format("📦 Resources: %s+%d credits%s\n",
                TUIColors.BRIGHT_GREEN, resourceReward, TUIColors.RESET));
        player.append(String.format("🚀 Best Ship: %s+%d credits%s\n",
                TUIColors.STELLAR_YELLOW, bestShipBonus, TUIColors.RESET));
        player.append(String.format("❌ Penalties: %s-%d credits%s\n",
                TUIColors.BRIGHT_RED, penalties, TUIColors.RESET));
        player.append(String.format("💰 Total: %s%s%,d credits%s",
                TUIColors.COSMIC_CYAN, TUIColors.BOLD, finalCredits, TUIColors.RESET));

        return player.toString();
    }

    private String renderRewardSystem(int width) {
        StringBuilder rewards = new StringBuilder();

        rewards.append(TUIColors.BRIGHT_GREEN).append(TUIColors.BOLD)
                .append("💰 REWARD SYSTEM 💰").append(TUIColors.RESET).append("\n");

        Map<String, Object> localModel = gameTUI.getLocalModel();
        StringBuilder rewardContent = new StringBuilder();

        // Position rewards
        Object rewardForWinnersObj = localModel.get("reward_for_winners");
        if (rewardForWinnersObj instanceof List) {
            List<?> positionRewards = (List<?>) rewardForWinnersObj;
            rewardContent.append("🏁 POSITION REWARDS:\n");
            for (int i = 0; i < positionRewards.size(); i++) {
                Object reward = positionRewards.get(i);
                String rankEmoji = getRankEmoji(i + 1);
                rewardContent.append(String.format("   %s #%d: %s credits\n",
                        rankEmoji, i + 1, reward));
            }
            rewardContent.append("\n");
        }

        // Best ship reward
        Object rewardForBestShipObj = localModel.get("reward_for_best_ship");
        if (rewardForBestShipObj instanceof Integer) {
            int bestShipReward = (Integer) rewardForBestShipObj;
            rewardContent.append("🚀 BEST SHIP AWARD:\n");
            rewardContent.append(String.format("   Winner receives: %d credits\n\n", bestShipReward));
        }

        // Resource rewards
        Object rewardForResourcesObj = localModel.get("reward_for_resources");
        if (rewardForResourcesObj instanceof Map) {
            Map<String, Object> resourceRewards = (Map<String, Object>) rewardForResourcesObj;
            rewardContent.append("📦 RESOURCE VALUES:\n");
            resourceRewards.entrySet().forEach(entry -> {
                rewardContent.append(String.format("   %s: %s credits each\n",
                        entry.getKey(), entry.getValue()));
            });
        }

        rewards.append(createInfoBox("Credit System", rewardContent.toString().trim(), width - 4));
        return rewards.toString();
    }

    private String getActionsText() {
        StringBuilder actions = new StringBuilder();

        if (!hasVoted) {
            actions.append("• 'vote <player>' - Vote for the best spacecraft design\n");
            actions.append("   Example: 'vote Alice' - Vote for Alice's ship\n");
            actions.append("• 'players' - List all players available for voting\n");
        } else {
            actions.append("• ✅ You have already voted\n");
            actions.append("• 'players' - View all players\n");
        }

        actions.append("• 'ranking' - Show detailed final ranking\n");
        actions.append("• 'breakdown' - Show your personal score breakdown\n");
        actions.append("• 'help' - Show detailed help information");

        return actions.toString();
    }

    @Override
    public void handleInput(String input) {
        if (input == null || input.trim().isEmpty()) return;

        String[] parts = input.trim().split("\\s+", 2);
        String command = parts[0].toLowerCase();

        try {
            switch (command) {
                case "vote":
                    if (parts.length >= 2) {
                        String playerName = parts[1].trim();
                        onVoteForBestShip(playerName);
                    } else {
                        gameTUI.showMessage("Usage: vote <player>\nExample: vote Alice",
                                TUIColors.BRIGHT_YELLOW);
                    }
                    break;

                case "players":
                case "list":
                    showAvailablePlayers();
                    break;

                case "ranking":
                case "ranks":
                    showDetailedRanking();
                    break;

                case "breakdown":
                case "score":
                    showPersonalBreakdown();
                    break;

                case "help":
                    showHelp();
                    break;

                default:
                    gameTUI.showMessage("❌ Unknown command. Type 'help' for available commands.",
                            TUIColors.BRIGHT_YELLOW);
                    break;
            }
        } catch (Exception e) {
            gameTUI.showMessage("❌ Error executing command: " + e.getMessage(), TUIColors.BRIGHT_RED);
        }
    }

    private void onVoteForBestShip(String playerName) {
        if (hasVoted) {
            gameTUI.showMessage("❌ You have already cast your vote!", TUIColors.BRIGHT_RED);
            return;
        }

        // Validate player name
        Map<String, Object> localModel = gameTUI.getLocalModel();
        Object allPlayersObj = localModel.get("all_players");

        if (!(allPlayersObj instanceof List)) {
            gameTUI.showMessage("❌ Player list not available", TUIColors.BRIGHT_RED);
            return;
        }

        List<String> allPlayers = (List<String>) allPlayersObj;
        String actualPlayerName = null;

        // Find matching player name (case-insensitive)
        for (String player : allPlayers) {
            if (player.equalsIgnoreCase(playerName)) {
                actualPlayerName = player;
                break;
            }
        }

        if (actualPlayerName == null) {
            gameTUI.showMessage("❌ Player '" + playerName + "' not found!", TUIColors.BRIGHT_RED);
            showAvailablePlayers();
            return;
        }

        // Send vote command
        gameTUI.processCommand("chooseBestShip", actualPlayerName);
        hasVoted = true;

        gameTUI.showMessage("🎉 Vote cast for " + actualPlayerName + "'s spacecraft! ⭐",
                TUIColors.BRIGHT_GREEN);
    }

    private void showAvailablePlayers() {
        Map<String, Object> localModel = gameTUI.getLocalModel();
        Object allPlayersObj = localModel.get("all_players");

        if (!(allPlayersObj instanceof List)) {
            gameTUI.showMessage("❌ Player list not available", TUIColors.BRIGHT_RED);
            return;
        }

        List<String> allPlayers = (List<String>) allPlayersObj;
        StringBuilder playerList = new StringBuilder();
        playerList.append("🚀 AVAILABLE SPACECRAFT DESIGNERS:\n\n");

        for (String player : allPlayers) {
            String currentPlayerMarker = player.equals(gameTUI.getPlayerName()) ? " (YOU)" : "";
            playerList.append("• ").append(player).append(currentPlayerMarker).append("\n");
        }

        playerList.append("\nUse: vote <player> to cast your vote");

        gameTUI.showMessage(playerList.toString(), TUIColors.BRIGHT_CYAN);
    }

    private void showDetailedRanking() {
        Map<String, Object> localModel = gameTUI.getLocalModel();
        Object finalRankingObj = localModel.get("final_ranking");

        if (!(finalRankingObj instanceof List)) {
            gameTUI.showMessage("❌ Final ranking not yet available", TUIColors.BRIGHT_RED);
            return;
        }

        List<?> rankingList = (List<?>) finalRankingObj;
        StringBuilder ranking = new StringBuilder();
        ranking.append("🏆 DETAILED FINAL RANKING 🏆\n\n");

        for (Object playerObj : rankingList) {
            if (playerObj instanceof Map) {
                Map<String, Object> playerData = (Map<String, Object>) playerObj;

                int rank = (Integer) playerData.get("rank");
                String name = (String) playerData.get("name");
                int credits = (Integer) playerData.get("credits");
                boolean active = (Boolean) playerData.get("active");

                String rankEmoji = getRankEmoji(rank);
                String statusSuffix = name.equals(gameTUI.getPlayerName()) ? " (YOU)" : "";
                String activeStatus = active ? "" : " [DISCONNECTED]";

                ranking.append(String.format("%s #%d - %s%s%s\n",
                        rankEmoji, rank, name, statusSuffix, activeStatus));
                ranking.append(String.format("    💰 %,d cosmic credits\n\n", credits));
            }
        }

        gameTUI.showMessage(ranking.toString(), TUIColors.BRIGHT_YELLOW);
    }

    private void showPersonalBreakdown() {
        Map<String, Object> localModel = gameTUI.getLocalModel();
        Object scoreBreakdownObj = localModel.get("score_breakdown");

        if (!(scoreBreakdownObj instanceof Map)) {
            gameTUI.showMessage("❌ Score breakdown not yet available", TUIColors.BRIGHT_RED);
            return;
        }

        Map<String, Object> breakdownData = (Map<String, Object>) scoreBreakdownObj;
        String currentPlayer = gameTUI.getPlayerName();

        if (!breakdownData.containsKey(currentPlayer)) {
            gameTUI.showMessage("❌ Your score breakdown not found", TUIColors.BRIGHT_RED);
            return;
        }

        Map<String, Object> playerScores = (Map<String, Object>) breakdownData.get(currentPlayer);
        StringBuilder breakdown = new StringBuilder();
        breakdown.append("📊 YOUR DETAILED SCORE BREAKDOWN 📊\n\n");
        breakdown.append(createPlayerBreakdown(currentPlayer, playerScores, true));

        gameTUI.showMessage(breakdown.toString(), TUIColors.BRIGHT_GREEN);
    }

    private boolean hasPlayerAlreadyVoted() {
        Map<String, Object> localModel = gameTUI.getLocalModel();
        Object playersWhoVotedObj = localModel.get("players_who_voted");

        if (playersWhoVotedObj instanceof List) {
            List<?> voted = (List<?>) playersWhoVotedObj;
            return voted.contains(gameTUI.getPlayerName());
        }

        return false;
    }

    private void showHelp() {
        StringBuilder help = new StringBuilder();
        help.append(TUIColors.BRIGHT_CYAN).append("REWARD PHASE HELP:\n").append(TUIColors.RESET);
        help.append("\nOBJECTIVE:\n");
        help.append("Review final results and vote for the best spacecraft design.\n\n");

        if (!hasVoted) {
            help.append("VOTING COMMANDS:\n");
            help.append("• 'vote <player>' - Vote for the best spacecraft design\n");
            help.append("• 'players' - List all available players to vote for\n");
            help.append("• You can only vote once, so choose carefully!\n\n");
        } else {
            help.append("VOTING STATUS:\n");
            help.append("• ✅ You have already cast your vote\n");
            help.append("• Wait for other players to complete their votes\n\n");
        }

        help.append("INFORMATION COMMANDS:\n");
        help.append("• 'ranking' - Show detailed final ranking\n");
        help.append("• 'breakdown' - Show your personal score breakdown\n");
        help.append("• 'players' - List all players\n");

        help.append("\nSCORING SYSTEM:\n");
        help.append("• Position rewards based on final ranking\n");
        help.append("• Resource value bonuses\n");
        help.append("• Best ship award (voted by players)\n");
        help.append("• Penalty deductions for rule violations\n");

        help.append("\nCONGRATULATIONS ON COMPLETING YOUR SPACE MISSION! 🚀");

        gameTUI.showMessage(help.toString(), TUIColors.BRIGHT_YELLOW);
    }

    @Override
    public void updateState() {
        // Update voting status
        hasVoted = hasPlayerAlreadyVoted();
    }

    @Override
    public void updateAllPopupViews() {
        // No popup views in this pane
    }

    @Override
    public void handleModelUpdate(String key, Object value) {
        if ("players_who_voted".equals(key) || "current_votes".equals(key) ||
                "best_ship_votes".equals(key) || "final_ranking".equals(key) ||
                "score_breakdown".equals(key) || "best_ship_winner".equals(key)) {
            updateState();
        }
    }
}