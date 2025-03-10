package it.polimi.ingsw.is25am09.ShipComponents;

import it.polimi.ingsw.is25am09.Boards.*;
import java.util.*;

public class ShipComponentFactory {
    public static ShipComponent createShipComponent(ShipComponentType type, Map<Side, Integer> connectorsMap,
                          int x, int y, boolean flipped,
                          ShipBoard ownerShip, Object... params) throws Exception {
        switch (type) {
            case ShipComponentType.CABIN :
                return new CabinComponent(connectorsMap, x, y, flipped, ownerShip,
                        (List<InhabitantsType>) params[0]);
            case ShipComponentType.CANNON :
                    if((boolean) params[0]) {
                        new DoubleCannonComponent(connectorsMap, x, y, flipped, ownerShip, (Side) params[1]);
                    }
                    else{
                        new CannonComponent(connectorsMap, x, y, flipped, ownerShip, (Side) params[1]);
                    }
            case ShipComponentType.ENERGY_HOLDER : return new EnergyHolderComponent(connectorsMap, x, y, flipped, ownerShip,
                    (int) params[0], (int) params[1]);
            case ShipComponentType.ENGINE :
                if((boolean) params[0]) {
                    return new DoubleEngineComponent(connectorsMap, x, y, flipped, ownerShip);
                }
                else{
                    return new EngineComponent(connectorsMap, x, y, flipped, ownerShip);
                }
            case ShipComponentType.HOLD : return new HoldComponent(connectorsMap, x, y, flipped, ownerShip,
                    (int) params[0], (Map<ResourceType, Integer>) params[1], (boolean) params[2]);
            case ShipComponentType.PIPE : return new ShipComponent(connectorsMap, x, y, flipped, ownerShip);
            case ShipComponentType.SHIELD : return new ShieldComponent(connectorsMap, x, y, flipped, ownerShip,
                    (Side) params[0]);
            case ShipComponentType.VITAL_SUPPORT : return new VitalSupportComponent(connectorsMap, x, y, flipped, ownerShip,
                    (AlienType) params[0]);
        };
        throw new Exception("Failed to build");
    }
}
