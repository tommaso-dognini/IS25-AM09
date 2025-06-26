package it.polimi.ingsw.is25am09.Model.ShipComponents;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The type Ship component loader.
 */
public class ShipComponentLoader {
    /**
     * Load ship components list.
     *
     * @param filePath      the file path
     * @param dumbComponent the dumb component
     * @return the list
     * @throws IOException the io exception
     */
    public static List<ShipComponent> loadShipComponents(String filePath, boolean dumbComponent) throws IOException {
        List<ShipComponent> shipComponents = new ArrayList<>();

        ObjectMapper mapper = new ObjectMapper();
        JsonNode root = mapper.readTree(ShipComponentLoader.class.getResourceAsStream(filePath));
        JsonNode shipComponentNode = root.get("components");

        // In the JSON file, the "components" field is an array of objects.
        if (shipComponentNode.isArray()) {
            shipComponentNode = shipComponentNode.get(0);
        }

        if (shipComponentNode == null) {
            throw new IllegalArgumentException("JSON file does not contain the 'components' section");
        }

        // SINGLE ENGINE
        if (shipComponentNode.has("singleEngine")) {
            for (JsonNode node : shipComponentNode.get("singleEngine")) {
                int num = node.get("num").asInt();
                Map<Side, Integer> cMap = new HashMap<>();
                JsonNode mapNode = node.get("connectors");
                String path = node.get("img").asText();
                cMap.put(Side.NORTH, mapNode.get("NORTH").asInt());
                cMap.put(Side.SOUTH, mapNode.get("SOUTH").asInt());
                cMap.put(Side.WEST, mapNode.get("WEST").asInt());
                cMap.put(Side.EAST, mapNode.get("EAST").asInt());
                for(int i=0; i<num; i++) {
                    try {
                        ShipComponent shipComponent = ShipComponentFactory.createShipComponent(
                                ShipComponentType.ENGINE, cMap, path, dumbComponent, false);
                        shipComponents.add(shipComponent);
                    } catch (Exception e){
                        System.err.println(e.getMessage());
                    }
                }
            }
        }

        //DOUBLE ENGINE
        if (shipComponentNode.has("doubleEngine")) {
            for (JsonNode node : shipComponentNode.get("doubleEngine")) {
                int num = node.get("num").asInt();
                Map<Side, Integer> cMap = new HashMap<>();
                JsonNode mapNode = node.get("connectors");
                String path = node.get("img").asText();
                cMap.put(Side.NORTH, mapNode.get("NORTH").asInt());
                cMap.put(Side.SOUTH, mapNode.get("SOUTH").asInt());
                cMap.put(Side.WEST, mapNode.get("WEST").asInt());
                cMap.put(Side.EAST, mapNode.get("EAST").asInt());
                for(int i=0; i<num; i++) {
                    try {
                        ShipComponent shipComponent = ShipComponentFactory.createShipComponent(
                                ShipComponentType.ENGINE, cMap, path, dumbComponent, true);
                        shipComponents.add(shipComponent);
                    } catch (Exception e){
                        System.err.println(e.getMessage());
                    }
                }
            }
        }

        //SINGLE CANNON
        if (shipComponentNode.has("singleCannon")) {
            for (JsonNode node : shipComponentNode.get("singleCannon")) {
                int num = node.get("num").asInt();
                Map<Side, Integer> cMap = new HashMap<>();
                JsonNode mapNode = node.get("connectors");
                String path = node.get("img").asText();
                cMap.put(Side.NORTH, mapNode.get("NORTH").asInt());
                cMap.put(Side.SOUTH, mapNode.get("SOUTH").asInt());
                cMap.put(Side.WEST, mapNode.get("WEST").asInt());
                cMap.put(Side.EAST, mapNode.get("EAST").asInt());
                for(int i=0; i<num; i++) {
                    try {
                        ShipComponent shipComponent = ShipComponentFactory.createShipComponent(
                                ShipComponentType.CANNON, cMap, path, dumbComponent, false);
                        shipComponents.add(shipComponent);
                    } catch (Exception e){
                        System.err.println(e.getMessage());
                    }
                }
            }
        }

        //DOUBLE CANNON
        if (shipComponentNode.has("doubleCannon")) {
            for (JsonNode node : shipComponentNode.get("doubleCannon")) {
                int num = node.get("num").asInt();
                Map<Side, Integer> cMap = new HashMap<>();
                JsonNode mapNode = node.get("connectors");
                String path = node.get("img").asText();
                cMap.put(Side.NORTH, mapNode.get("NORTH").asInt());
                cMap.put(Side.SOUTH, mapNode.get("SOUTH").asInt());
                cMap.put(Side.WEST, mapNode.get("WEST").asInt());
                cMap.put(Side.EAST, mapNode.get("EAST").asInt());
                for(int i=0; i<num; i++) {
                    try {
                        ShipComponent shipComponent = ShipComponentFactory.createShipComponent(
                                ShipComponentType.CANNON, cMap, path, dumbComponent, true);
                        shipComponents.add(shipComponent);
                    } catch (Exception e){
                        System.err.println(e.getMessage());
                    }
                }
            }
        }

        //DOUBLE ENERGY HOLDER
        if (shipComponentNode.has("doubleEnergyHolder")) {
            for (JsonNode node : shipComponentNode.get("doubleEnergyHolder")) {
                int num = node.get("num").asInt();
                Map<Side, Integer> cMap = new HashMap<>();
                JsonNode mapNode = node.get("connectors");
                String path = node.get("img").asText();
                cMap.put(Side.NORTH, mapNode.get("NORTH").asInt());
                cMap.put(Side.SOUTH, mapNode.get("SOUTH").asInt());
                cMap.put(Side.WEST, mapNode.get("WEST").asInt());
                cMap.put(Side.EAST, mapNode.get("EAST").asInt());
                for(int i=0; i<num; i++) {
                    try {
                        ShipComponent shipComponent = ShipComponentFactory.createShipComponent(
                                ShipComponentType.ENERGY_HOLDER, cMap, path, dumbComponent, 2, 2);
                        shipComponents.add(shipComponent);
                    } catch (Exception e){
                        System.err.println(e.getMessage());
                    }
                }
            }
        }

        //TRIPLE ENERGY HOLDER
        if (shipComponentNode.has("tripleEnergyHolder")) {
            for (JsonNode node : shipComponentNode.get("tripleEnergyHolder")) {
                int num = node.get("num").asInt();
                Map<Side, Integer> cMap = new HashMap<>();
                JsonNode mapNode = node.get("connectors");
                String path = node.get("img").asText();
                cMap.put(Side.NORTH, mapNode.get("NORTH").asInt());
                cMap.put(Side.SOUTH, mapNode.get("SOUTH").asInt());
                cMap.put(Side.WEST, mapNode.get("WEST").asInt());
                cMap.put(Side.EAST, mapNode.get("EAST").asInt());
                for(int i=0; i<num; i++) {
                    try{
                        ShipComponent shipComponent = ShipComponentFactory.createShipComponent(
                                ShipComponentType.ENERGY_HOLDER, cMap, path, dumbComponent, 3, 3);
                        shipComponents.add(shipComponent);
                    } catch (Exception e){
                        System.err.println(e.getMessage());
                    }
                }
            }
        }

        //PIPES
        if (shipComponentNode.has("component")) {
            for (JsonNode node : shipComponentNode.get("component")) {
                int num = node.get("num").asInt();
                Map<Side, Integer> cMap = new HashMap<>();
                JsonNode mapNode = node.get("connectors");
                String path = node.get("img").asText();
                cMap.put(Side.NORTH, mapNode.get("NORTH").asInt());
                cMap.put(Side.SOUTH, mapNode.get("SOUTH").asInt());
                cMap.put(Side.WEST, mapNode.get("WEST").asInt());
                cMap.put(Side.EAST, mapNode.get("EAST").asInt());
                for(int i=0; i<num; i++) {
                    try {
                        ShipComponent shipComponent = ShipComponentFactory.createShipComponent(
                                ShipComponentType.PIPE, cMap, path, dumbComponent);
                        shipComponents.add(shipComponent);
                    } catch (Exception e){
                        System.err.println(e.getMessage());
                    }
                }
            }
        }

        //SHIELDS
        if (shipComponentNode.has("shield")) {
            for (JsonNode node : shipComponentNode.get("shield")) {
                int num = node.get("num").asInt();
                Map<Side, Integer> cMap = new HashMap<>();
                JsonNode mapNode = node.get("connectors");
                String path = node.get("img").asText();
                cMap.put(Side.NORTH, mapNode.get("NORTH").asInt());
                cMap.put(Side.SOUTH, mapNode.get("SOUTH").asInt());
                cMap.put(Side.WEST, mapNode.get("WEST").asInt());
                cMap.put(Side.EAST, mapNode.get("EAST").asInt());
                Side pointing= Side.NORTH;
                mapNode = node.get("shieldSides");
                if (mapNode.get("NORTH").booleanValue()){
                    if(mapNode.get("EAST").booleanValue()) pointing=Side.EAST;
                }
                else if (mapNode.get("SOUTH").booleanValue()){
                    if(mapNode.get("WEST").booleanValue()) pointing=Side.WEST;
                    else pointing=Side.SOUTH;
                }
                for(int i=0; i<num; i++) {
                    try {
                        ShipComponent shipComponent = ShipComponentFactory.createShipComponent(
                                ShipComponentType.SHIELD, cMap, path, dumbComponent, pointing);
                        shipComponents.add(shipComponent);
                    } catch (Exception e){
                        System.err.println(e.getMessage());
                    }
                }
            }
        }

        //STANDARD CABINS
        if (shipComponentNode.has("cabinComponent")) {
            for (JsonNode node : shipComponentNode.get("cabinComponent")) {
                int num = node.get("num").asInt();
                Map<Side, Integer> cMap = new HashMap<>();
                JsonNode mapNode = node.get("connectors");
                String path = node.get("img").asText();
                cMap.put(Side.NORTH, mapNode.get("NORTH").asInt());
                cMap.put(Side.SOUTH, mapNode.get("SOUTH").asInt());
                cMap.put(Side.WEST, mapNode.get("WEST").asInt());
                cMap.put(Side.EAST, mapNode.get("EAST").asInt());
                for(int i=0; i<num; i++) {
                    try {
                        ShipComponent shipComponent = ShipComponentFactory.createShipComponent(
                                ShipComponentType.CABIN, cMap, path, dumbComponent, new ArrayList<>());
                        shipComponents.add(shipComponent);
                    } catch (Exception e){
                        System.err.println(e.getMessage());
                    }
                }
            }
        }

        //VITAL SUPPORTS
        if (shipComponentNode.has("vitalSupportComponent")) {
            for (JsonNode node : shipComponentNode.get("vitalSupportComponent")) {
                int num = node.get("num").asInt();
                AlienType color;
                if(node.get("color").toString().equals("violet")) color=AlienType.PURPLE;
                else color=AlienType.BROWN;
                Map<Side, Integer> cMap = new HashMap<>();
                JsonNode mapNode = node.get("connectors");
                String path = node.get("img").asText();
                cMap.put(Side.NORTH, mapNode.get("NORTH").asInt());
                cMap.put(Side.SOUTH, mapNode.get("SOUTH").asInt());
                cMap.put(Side.WEST, mapNode.get("WEST").asInt());
                cMap.put(Side.EAST, mapNode.get("EAST").asInt());
                for(int i=0; i<num; i++) {
                    try {
                        ShipComponent shipComponent = ShipComponentFactory.createShipComponent(
                                ShipComponentType.VITAL_SUPPORT, cMap, path, dumbComponent, color);
                        shipComponents.add(shipComponent);
                    } catch (Exception e){
                        System.err.println(e.getMessage());
                    }
                }
            }
        }

        //TRIPLE HOLD COMPONENTS
        if (shipComponentNode.has("tripleHoldComponent")) {
            for (JsonNode node : shipComponentNode.get("tripleHoldComponent")) {
                int num = node.get("num").asInt();
                boolean special = node.get("special").asBoolean();
                Map<Side, Integer> cMap = new HashMap<>();
                Map<ResourceType, Integer> rMap = new HashMap<>();
                JsonNode mapNode = node.get("connectors");
                String path = node.get("img").asText();
                cMap.put(Side.NORTH, mapNode.get("NORTH").asInt());
                cMap.put(Side.SOUTH, mapNode.get("SOUTH").asInt());
                cMap.put(Side.WEST, mapNode.get("WEST").asInt());
                cMap.put(Side.EAST, mapNode.get("EAST").asInt());
                rMap.put(ResourceType.RED, 0);
                rMap.put(ResourceType.BLUE, 0);
                rMap.put(ResourceType.GREEN, 0);
                rMap.put(ResourceType.YELLOW, 0);
                for(int i=0; i<num; i++) {
                    try {
                        ShipComponent shipComponent = ShipComponentFactory.createShipComponent(
                                ShipComponentType.HOLD, cMap, path, dumbComponent, 3, rMap, special);
                        shipComponents.add(shipComponent);
                    } catch (Exception e){
                        System.err.println(e.getMessage());
                    }
                }
            }
        }

        //DOUBLE HOLD COMPONENTS
        if (shipComponentNode.has("doubleHoldComponent")) {
            for (JsonNode node : shipComponentNode.get("doubleHoldComponent")) {
                int num = node.get("num").asInt();
                boolean special = node.get("special").asBoolean();
                Map<Side, Integer> cMap = new HashMap<>();
                Map<ResourceType, Integer> rMap = new HashMap<>();
                JsonNode mapNode = node.get("connectors");
                String path = node.get("img").asText();
                cMap.put(Side.NORTH, mapNode.get("NORTH").asInt());
                cMap.put(Side.SOUTH, mapNode.get("SOUTH").asInt());
                cMap.put(Side.WEST, mapNode.get("WEST").asInt());
                cMap.put(Side.EAST, mapNode.get("EAST").asInt());
                rMap.put(ResourceType.RED, 0);
                rMap.put(ResourceType.BLUE, 0);
                rMap.put(ResourceType.GREEN, 0);
                rMap.put(ResourceType.YELLOW, 0);
                for(int i=0; i<num; i++) {
                    try {
                        ShipComponent shipComponent = ShipComponentFactory.createShipComponent(
                                ShipComponentType.HOLD, cMap, path, dumbComponent, 2, rMap, special);
                        shipComponents.add(shipComponent);
                    } catch (Exception e){
                        System.err.println(e.getMessage());
                    }
                }
            }
        }

        //SINGLE HOLD COMPONENTS
        if (shipComponentNode.has("singleHoldComponent")) {
            for (JsonNode node : shipComponentNode.get("singleHoldComponent")) {
                int num = node.get("num").asInt();
                boolean special = node.get("special").asBoolean();
                Map<Side, Integer> cMap = new HashMap<>();
                Map<ResourceType, Integer> rMap = new HashMap<>();
                JsonNode mapNode = node.get("connectors");
                String path = node.get("img").asText();
                cMap.put(Side.NORTH, mapNode.get("NORTH").asInt());
                cMap.put(Side.SOUTH, mapNode.get("SOUTH").asInt());
                cMap.put(Side.WEST, mapNode.get("WEST").asInt());
                cMap.put(Side.EAST, mapNode.get("EAST").asInt());
                rMap.put(ResourceType.RED, 0);
                rMap.put(ResourceType.BLUE, 0);
                rMap.put(ResourceType.GREEN, 0);
                rMap.put(ResourceType.YELLOW, 0);
                for(int i=0; i<num; i++) {
                    try {
                        ShipComponent shipComponent = ShipComponentFactory.createShipComponent(
                                ShipComponentType.HOLD, cMap, path, dumbComponent, 1, rMap, special);
                        shipComponents.add(shipComponent);
                    } catch (Exception e){
                        System.err.println(e.getMessage());
                    }
                }
            }
        }


        return shipComponents;
    }
}
