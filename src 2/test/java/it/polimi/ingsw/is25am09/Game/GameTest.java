package it.polimi.ingsw.is25am09.Game;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
class GameTest {

    @Test
    void gameShouldNotBeNull() {
        Game game = new Game();
        assertNotNull(game);
    }

}