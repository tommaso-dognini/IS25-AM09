package it.polimi.ingsw.is25am09.Model.ShipComponents;

import java.util.List;
import java.util.Map;

/**
 * The type Ship component factory.
 */
public class ShipComponentFactory {
    /**
     * Create ship component ship component.
     *
     * @param type          the type
     * @param connectorsMap the connectors map
     * @param path          the path
     * @param dumbComponent the dumb component
     * @param params        the params
     * @return the ship component
     * @throws Exception the exception
     */
    public static ShipComponent createShipComponent(
            ShipComponentType type, Map<Side, Integer> connectorsMap, String path, boolean dumbComponent, Object... params) throws Exception {
        switch (type) {
            case ShipComponentType.CABIN :
                return new CabinComponent(connectorsMap, path, dumbComponent,
                        (List<InhabitantsType>) params[0]);
            case ShipComponentType.CANNON :
                    if((boolean) params[0]) {
                        return new DoubleCannonComponent(connectorsMap, path, dumbComponent);
                    }
                    else{
                        return new CannonComponent(connectorsMap, path, dumbComponent);
                    }
            case ShipComponentType.ENERGY_HOLDER :
                return new EnergyHolderComponent(connectorsMap, path, dumbComponent,
                    (int) params[0], (int) params[1]);
            case ShipComponentType.ENGINE :
                if((boolean) params[0]) {
                    return new DoubleEngineComponent(connectorsMap, path, dumbComponent);
                }
                else{
                    return new EngineComponent(connectorsMap, path, dumbComponent);
                }
            case ShipComponentType.HOLD :
                if((boolean) params[2]) {
                    return new SpecialHoldComponent(connectorsMap, path, dumbComponent,
                            (int) params[0], (Map<ResourceType, Integer>) params[1]);
                }
                else{
                    return new HoldComponent(connectorsMap, path, dumbComponent,
                            (int) params[0], (Map<ResourceType, Integer>) params[1]);
                }
            case ShipComponentType.PIPE : return new ShipComponent(connectorsMap, path, dumbComponent);
            case ShipComponentType.SHIELD : return new ShieldComponent(connectorsMap, path, dumbComponent, (Side) params[0]);
            case ShipComponentType.VITAL_SUPPORT : return new VitalSupportComponent(connectorsMap, path, dumbComponent,
                    (AlienType) params[0]);
        }
        throw new Exception("Failed to build");
    }
}
