package it.polimi.ingsw.is25am09.ShipComponents;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class ShipComponentLoaderTest {

    @Test
    void shouldLoadComponentsCorrectly(){
        List<ShipComponent> sComponents;
        try {
            sComponents= ShipComponentLoader.loadShipComponents("D:/Utente/Documents/Java/IS25-AM09/src/data.json", null);
            for(ShipComponent sComponent : sComponents){
                assertNotNull(sComponent);
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

}