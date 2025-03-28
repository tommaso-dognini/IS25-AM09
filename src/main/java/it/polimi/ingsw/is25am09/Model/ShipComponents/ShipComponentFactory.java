package it.polimi.ingsw.is25am09.Model.ShipComponents;

import java.util.*;

public class ShipComponentFactory {
    public static ShipComponent createShipComponent(
            ShipComponentType type, Map<Side, Integer> connectorsMap, Object... params) throws Exception {
        switch (type) {
            case ShipComponentType.CABIN :
                return new CabinComponent(connectorsMap,
                        (List<InhabitantsType>) params[0]);
            case ShipComponentType.CANNON :
                    if((boolean) params[0]) {
                        return new DoubleCannonComponent(connectorsMap);
                    }
                    else{
                        return new CannonComponent(connectorsMap);
                    }
            case ShipComponentType.ENERGY_HOLDER :
                return new EnergyHolderComponent(connectorsMap,
                    (int) params[0], (int) params[1]);
            case ShipComponentType.ENGINE :
                if((boolean) params[0]) {
                    return new DoubleEngineComponent(connectorsMap);
                }
                else{
                    return new EngineComponent(connectorsMap);
                }
            case ShipComponentType.HOLD :
                if((boolean) params[2]) {
                    return new SpecialHoldComponent(connectorsMap,
                            (int) params[0], (Map<ResourceType, Integer>) params[1]);
                }
                else{
                    return new HoldComponent(connectorsMap,
                            (int) params[0], (Map<ResourceType, Integer>) params[1]);
                }
            case ShipComponentType.PIPE : return new ShipComponent(connectorsMap);
            case ShipComponentType.SHIELD : return new ShieldComponent(connectorsMap, (Side) params[0]);
            case ShipComponentType.VITAL_SUPPORT : return new VitalSupportComponent(connectorsMap,
                    (AlienType) params[0]);
        }
        throw new Exception("Failed to build");
    }
}
