package it.polimi.ingsw.is25am09.ShipComponents;

import java.util.*;

public class ShipComponentFactory {
    public static ShipComponent createShipComponent(
            ShipComponentType type, Map<Side, Integer> connectorsMap,
            boolean flipped, Object... params) throws Exception {
        switch (type) {
            case ShipComponentType.CABIN :
                return new CabinComponent(connectorsMap, flipped,
                        (List<InhabitantsType>) params[0]);
            case ShipComponentType.CANNON :
                    if((boolean) params[0]) {
                        new DoubleCannonComponent(connectorsMap, flipped, (Side) params[1]);
                    }
                    else{
                        new CannonComponent(connectorsMap, flipped, (Side) params[1]);
                    }
            case ShipComponentType.ENERGY_HOLDER : return new EnergyHolderComponent(connectorsMap, flipped,
                    (int) params[0], (int) params[1]);
            case ShipComponentType.ENGINE :
                if((boolean) params[0]) {
                    return new DoubleEngineComponent(connectorsMap, flipped);
                }
                else{
                    return new EngineComponent(connectorsMap, flipped);
                }
            case ShipComponentType.HOLD :
                if((boolean) params[2]) {
                    return new SpecialHoldComponent(connectorsMap, flipped,
                            (int) params[0], (Map<ResourceType, Integer>) params[1]);
                }
                else{
                    return new HoldComponent(connectorsMap, flipped,
                            (int) params[0], (Map<ResourceType, Integer>) params[1]);
                }
            case ShipComponentType.PIPE : return new ShipComponent(connectorsMap, flipped);
            case ShipComponentType.SHIELD : return new ShieldComponent(connectorsMap, flipped, (Side) params[0]);
            case ShipComponentType.VITAL_SUPPORT : return new VitalSupportComponent(connectorsMap,
                    flipped, (AlienType) params[0]);
        }
        throw new Exception("Failed to build");
    }
}
