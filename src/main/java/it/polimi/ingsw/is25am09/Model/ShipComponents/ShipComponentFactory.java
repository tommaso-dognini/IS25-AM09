package it.polimi.ingsw.is25am09.Model.ShipComponents;

import java.util.*;

/**
 * Factory class for creating ship components based on type and parameters.
 * Provides a centralized way to instantiate different types of ship components
 * with their specific configurations and properties.
 */
public class ShipComponentFactory {
    /**
     * Creates a ship component of the specified type with the given parameters.
     * @param type the type of component to create
     * @param connectorsMap map of connectors for each side of the component
     * @param path path to the component's image
     * @param params variable arguments specific to each component type:
     *               - CABIN: List&lt;InhabitantsType&gt; inhabitants
     *               - CANNON: boolean isDouble
     *               - ENERGY_HOLDER: int size, int numOfBatteries
     *               - ENGINE: boolean isDouble
     *               - HOLD: int size, Map&lt;ResourceType, Integer&gt; resourceMap, boolean isSpecial
     *               - SHIELD: Side pointing
     *               - VITAL_SUPPORT: AlienType color
     * @return the created ship component
     * @throws Exception if component creation fails
     */
    public static ShipComponent createShipComponent(
            ShipComponentType type, Map<Side, Integer> connectorsMap, String path, Object... params) throws Exception {
        switch (type) {
            case ShipComponentType.CABIN :
                return new CabinComponent(connectorsMap, path,
                        (List<InhabitantsType>) params[0]);
            case ShipComponentType.CANNON :
                    if((boolean) params[0]) {
                        return new DoubleCannonComponent(connectorsMap, path);
                    }
                    else{
                        return new CannonComponent(connectorsMap, path);
                    }
            case ShipComponentType.ENERGY_HOLDER :
                return new EnergyHolderComponent(connectorsMap, path,
                    (int) params[0], (int) params[1]);
            case ShipComponentType.ENGINE :
                if((boolean) params[0]) {
                    return new DoubleEngineComponent(connectorsMap, path);
                }
                else{
                    return new EngineComponent(connectorsMap, path);
                }
            case ShipComponentType.HOLD :
                if((boolean) params[2]) {
                    return new SpecialHoldComponent(connectorsMap, path,
                            (int) params[0], (Map<ResourceType, Integer>) params[1]);
                }
                else{
                    return new HoldComponent(connectorsMap, path,
                            (int) params[0], (Map<ResourceType, Integer>) params[1]);
                }
            case ShipComponentType.PIPE : return new ShipComponent(connectorsMap, path);
            case ShipComponentType.SHIELD : return new ShieldComponent(connectorsMap, path, (Side) params[0]);
            case ShipComponentType.VITAL_SUPPORT : return new VitalSupportComponent(connectorsMap, path,
                    (AlienType) params[0]);
        }
        throw new Exception("Failed to build");
    }
}
