package it.polimi.ingsw.is25am09.ShipComponents;

import it.polimi.ingsw.is25am09.Boards.*;
import java.util.*;

public class ShipComponentFactory {
    public static ShipComponent createShipComponent(ShipComponentType type, Map<Side, Integer> connectorsMap,
                          int x, int y, boolean flipped,
                          ShipBoard ownerShip, Object... params){
        return switch (type) {
            case ShipComponentType.CABIN -> new CabinComponent(connectorsMap, x, y, flipped, ownerShip,
                    (List<InhabitantsType>) params[0]);
            case ShipComponentType.CANNON -> new CannonComponent(connectorsMap, x, y, flipped, ownerShip,
                    (boolean) params[0], (Side) params[1]);
            case ShipComponentType.ENERGY_HOLDER -> new EnergyHolderComponent(connectorsMap, x, y, flipped, ownerShip,
                    (int) params[0], (int) params[1]);
            case ShipComponentType.ENGINE -> new EngineComponent(connectorsMap, x, y, flipped, ownerShip,
                    (boolean) params[0]);
            case ShipComponentType.HOLD -> new HoldComponent(connectorsMap, x, y, flipped, ownerShip,
                    (int) params[0], (Map<ResourceType, Integer>) params[1], (boolean) params[2]);
            case ShipComponentType.PIPE -> new PipeComponent(connectorsMap, x, y, flipped, ownerShip);
            case ShipComponentType.SHIELD -> new ShieldComponent(connectorsMap, x, y, flipped, ownerShip,
                    (Side) params[0]);
            case ShipComponentType.VITAL_SUPPORT -> new VitalSupportComponent(connectorsMap, x, y, flipped, ownerShip,
                    (AlienType) params[0]);
        };
    }
}
