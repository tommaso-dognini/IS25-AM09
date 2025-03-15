package it.polimi.ingsw.is25am09.Game;

import it.polimi.ingsw.is25am09.Cards.Card;
import it.polimi.ingsw.is25am09.Cards.CardsObject.Planet;
import it.polimi.ingsw.is25am09.PhysicalComponents.Dice;
import it.polimi.ingsw.is25am09.Player.Player;
import it.polimi.ingsw.is25am09.ShipComponents.ResourceType;

public interface State {

    //WAITING
    void addPlayer(Player player);

    //ASSEMBLING


    //CHECKING


    //DRAWING
     void getFirstCard();

    //TURN
    void acceptPaymentAnReward(Player player);
    void removeAstro(int x, int y);
    void decline(Player player);
    void accept(Player player);
    void stopEffect(Player player);
    void removeResources(int x, int y, ResourceType resourceType, int quantity);
    void addResources(int x, int y, ResourceType resourceType, int quantity);
    void choosePlanet(Player player, Planet planet);
    void removeBatteryFromComponent(int x, int y, Player player);
    void removeRare(int x, int y, Player player);
    void rollShotDice(Player player, Dice dice);
    void declineShield(Player player);
    void activateShield(Player player, int x, int y);
    void rollMeteorDice(Player player, Dice dice);
    void activateDoubleCannon(Player player, int x, int y);
    void declineDoubleCannon(Player player);
    void acceptReward(Player player);
    void declineReward(Player player);
    void removeAnInhabitant(Player player, int x, int y);
    void removeBattery(Player player, int x, int y); // callable also from ACTIVATE //method of current card

    //ACTIVATE
    void acceptEnginePower(int x, int y);
    void declineEnginePower(int x, int y);
    void declineFirePower(int x, int y);
    void acceptFirePower(int x, int y);

    //CHECK_TURN


    //REWARD


    //END
}
