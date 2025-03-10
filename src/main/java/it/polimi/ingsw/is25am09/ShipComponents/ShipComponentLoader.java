package it.polimi.ingsw.is25am09.ShipComponents;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import it.polimi.ingsw.is25am09.Boards.*;
import java.io.*;
import java.util.*;

public class ShipComponentLoader {
    public static List<ShipComponent> loadShipComponents(String filePath, ShipBoard shipBoard) throws IOException {
        List<ShipComponent> shipComponents = new ArrayList<>();

        ObjectMapper mapper = new ObjectMapper();
        System.out.println("qui");
        JsonNode root = mapper.readTree(new File(filePath));
        JsonNode shipComponentNode = root.get("components");

        // In the JSON file, the "components" field is an array of objects.
        if (shipComponentNode.isArray()) {
            shipComponentNode = shipComponentNode.get(0);
        }

        if (shipComponentNode == null) {
            throw new IllegalArgumentException("Il file JSON non contiene la sezione 'components'");
        }

        // SINGLE ENGINE
        if (shipComponentNode.has("singleEngine")) {
            for (JsonNode node : shipComponentNode.get("singleEngine")) {
                int num = node.get("num").asInt();
                Map<Side, Integer> cMap = new HashMap<>();
                JsonNode mapNode = node.get("connectors");
                cMap.put(Side.NORTH, mapNode.get("NORTH").asInt());
                cMap.put(Side.SOUTH, mapNode.get("SOUTH").asInt());
                cMap.put(Side.WEST, mapNode.get("WEST").asInt());
                cMap.put(Side.EAST, mapNode.get("EAST").asInt());
                for(int i=0; i<num; i++) {
                    try {
                        ShipComponent shipComponent = ShipComponentFactory.createShipComponent(
                                ShipComponentType.ENGINE, cMap, 0, 0,
                                false, shipBoard, false);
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
                cMap.put(Side.NORTH, mapNode.get("NORTH").asInt());
                cMap.put(Side.SOUTH, mapNode.get("SOUTH").asInt());
                cMap.put(Side.WEST, mapNode.get("WEST").asInt());
                cMap.put(Side.EAST, mapNode.get("EAST").asInt());
                for(int i=0; i<num; i++) {
                    try {
                        ShipComponent shipComponent = ShipComponentFactory.createShipComponent(
                                ShipComponentType.ENGINE, cMap, 0, 0,
                                false, shipBoard, true);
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
                cMap.put(Side.NORTH, mapNode.get("NORTH").asInt());
                cMap.put(Side.SOUTH, mapNode.get("SOUTH").asInt());
                cMap.put(Side.WEST, mapNode.get("WEST").asInt());
                cMap.put(Side.EAST, mapNode.get("EAST").asInt());
                for(int i=0; i<num; i++) {
                    try {
                        ShipComponent shipComponent = ShipComponentFactory.createShipComponent(
                                ShipComponentType.CANNON, cMap, 0, 0,
                                false, shipBoard, false, Side.NORTH);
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
                cMap.put(Side.NORTH, mapNode.get("NORTH").asInt());
                cMap.put(Side.SOUTH, mapNode.get("SOUTH").asInt());
                cMap.put(Side.WEST, mapNode.get("WEST").asInt());
                cMap.put(Side.EAST, mapNode.get("EAST").asInt());
                for(int i=0; i<num; i++) {
                    try {
                        ShipComponent shipComponent = ShipComponentFactory.createShipComponent(
                                ShipComponentType.CANNON, cMap, 0, 0,
                                false, shipBoard, true, Side.NORTH);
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
                cMap.put(Side.NORTH, mapNode.get("NORTH").asInt());
                cMap.put(Side.SOUTH, mapNode.get("SOUTH").asInt());
                cMap.put(Side.WEST, mapNode.get("WEST").asInt());
                cMap.put(Side.EAST, mapNode.get("EAST").asInt());
                for(int i=0; i<num; i++) {
                    try {
                        ShipComponent shipComponent = ShipComponentFactory.createShipComponent(
                                ShipComponentType.ENERGY_HOLDER, cMap, 0, 0,
                                false, shipBoard, 2, 0);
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
                cMap.put(Side.NORTH, mapNode.get("NORTH").asInt());
                cMap.put(Side.SOUTH, mapNode.get("SOUTH").asInt());
                cMap.put(Side.WEST, mapNode.get("WEST").asInt());
                cMap.put(Side.EAST, mapNode.get("EAST").asInt());
                for(int i=0; i<num; i++) {
                    try{
                        ShipComponent shipComponent =  ShipComponentFactory.createShipComponent(
                                ShipComponentType.ENERGY_HOLDER, cMap, 0, 0,
                                false, shipBoard, 3, 0);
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
                cMap.put(Side.NORTH, mapNode.get("NORTH").asInt());
                cMap.put(Side.SOUTH, mapNode.get("SOUTH").asInt());
                cMap.put(Side.WEST, mapNode.get("WEST").asInt());
                cMap.put(Side.EAST, mapNode.get("EAST").asInt());
                for(int i=0; i<num; i++) {
                    try {
                        ShipComponent shipComponent = ShipComponentFactory.createShipComponent(
                                ShipComponentType.PIPE, cMap, 0, 0,
                                false, shipBoard);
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
                                ShipComponentType.SHIELD, cMap, 0, 0,
                                false, shipBoard, pointing);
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
                cMap.put(Side.NORTH, mapNode.get("NORTH").asInt());
                cMap.put(Side.SOUTH, mapNode.get("SOUTH").asInt());
                cMap.put(Side.WEST, mapNode.get("WEST").asInt());
                cMap.put(Side.EAST, mapNode.get("EAST").asInt());
                for(int i=0; i<num; i++) {
                    try {
                        ShipComponent shipComponent = ShipComponentFactory.createShipComponent(
                                ShipComponentType.CABIN, cMap, 0, 0,
                                false, shipBoard, new ArrayList<>());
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
                cMap.put(Side.NORTH, mapNode.get("NORTH").asInt());
                cMap.put(Side.SOUTH, mapNode.get("SOUTH").asInt());
                cMap.put(Side.WEST, mapNode.get("WEST").asInt());
                cMap.put(Side.EAST, mapNode.get("EAST").asInt());
                for(int i=0; i<num; i++) {
                    try {
                        ShipComponent shipComponent = ShipComponentFactory.createShipComponent(
                                ShipComponentType.VITAL_SUPPORT, cMap, 0, 0,
                                false, shipBoard, color);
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
                                ShipComponentType.HOLD, cMap, 0, 0,
                                false, shipBoard, 3, rMap, special);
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
                                ShipComponentType.HOLD, cMap, 0, 0,
                                false, shipBoard, 2, rMap, special);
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
                                ShipComponentType.HOLD, cMap, 0, 0,
                                false, shipBoard, 1, rMap, special);
                        shipComponents.add(shipComponent);
                    } catch (Exception e){
                        System.err.println(e.getMessage());
                    }
                }
            }
        }

        //CENTRAL CABIN COMPONENTS
        Map<Side, Integer> cMap = new HashMap<>();
        cMap.put(Side.NORTH, 3);
        cMap.put(Side.EAST, 3);
        cMap.put(Side.WEST, 3);
        cMap.put(Side.SOUTH, 3);
        shipComponents.add(new CentralCabinComponent(cMap, 0, 0, false,
                                                    shipBoard, new ArrayList<>(), RocketColor.BLUE));
        shipComponents.add(new CentralCabinComponent(cMap, 0, 0, false,
                                                    shipBoard, new ArrayList<>(), RocketColor.RED));
        shipComponents.add(new CentralCabinComponent(cMap, 0, 0, false,
                                                    shipBoard, new ArrayList<>(), RocketColor.YELLOW));
        shipComponents.add(new CentralCabinComponent(cMap, 0, 0, false,
                                                    shipBoard, new ArrayList<>(), RocketColor.GREEN));


        return shipComponents;
    }
}
