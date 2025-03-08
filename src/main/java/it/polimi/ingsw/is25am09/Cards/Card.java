package it.polimi.ingsw.is25am09.Cards;
import it.polimi.ingsw.is25am09.Game.Game;
import it.polimi.ingsw.is25am09.Player.Player;
import java.util.ArrayList;
import java.util.List;

public abstract class Card {
    public String name;
    public int dayToUse;
    public boolean usableOnce;
    public boolean used;
    public List<Player> usedBy;
    public Game game;

    public Card(String name, int dayToUse, boolean usableOnce, Game game) {
        this.name = name;
        this.dayToUse = dayToUse;
        this.usableOnce = usableOnce;
        this.game = game;
        this.used = false;
        this.usedBy = new ArrayList<>();
    }
}