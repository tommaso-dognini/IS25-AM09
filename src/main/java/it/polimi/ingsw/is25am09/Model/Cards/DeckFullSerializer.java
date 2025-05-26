package it.polimi.ingsw.is25am09.Model.Cards;

import com.google.gson.*;
import it.polimi.ingsw.is25am09.Model.Game.Game;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.lang.reflect.Type;
import java.util.*;

/**
 * Serializer for Deck objects that serializes all fields, including private ones, using reflection.
 * Handles complex types, lists, maps, enums, and nested objects for full serialization of the deck and its cards.
 */
public class DeckFullSerializer implements JsonSerializer<Deck> {
    /**
     * Serializes a Deck object to a JsonElement, including all fields and nested objects.
     * @param deck the Deck object to serialize
     * @param typeOfSrc the actual type (ignored)
     * @param context the serialization context
     * @return the serialized JsonElement
     */
    @Override
    public JsonElement serialize(Deck deck, Type typeOfSrc, JsonSerializationContext context) {
        JsonObject deckJson = new JsonObject();

        // Capture ALL fields using reflection
        serializeAllFields(deck, deckJson);

        return deckJson;
    }

    /**
     * Serializes all fields of an object, including private and inherited fields, into a JsonObject.
     * @param obj the object to serialize
     * @param jsonObject the JsonObject to populate
     */
    private void serializeAllFields(Object obj, JsonObject jsonObject) {
        Class<?> currentClass = obj.getClass();

        while (currentClass != null) {
            for (Field field : currentClass.getDeclaredFields()) {
                // Make private fields accessible
                field.setAccessible(true);

                // Skip static and synthetic fields
                if (Modifier.isStatic(field.getModifiers()) || field.isSynthetic()) {
                    continue;
                }

                try {
                    Object value = field.get(obj);
                    String fieldName = field.getName();

                    // Special handling for complex types
                    if (value == null) {
                        jsonObject.add(fieldName, JsonNull.INSTANCE);
                    } else if (value instanceof List) {
                        jsonObject.add(fieldName, serializeList((List<?>) value));
                    } else if (value instanceof Map) {
                        jsonObject.add(fieldName, serializeMap((Map<?, ?>) value));
                    } else if (value instanceof Enum) {
                        jsonObject.addProperty(fieldName, value.toString());
                    } else if (value instanceof Number || value instanceof String || value instanceof Boolean) {
                        // Primitive types and their wrappers
                        jsonObject.add(fieldName, new JsonPrimitive(value.toString()));
                    } else if (value instanceof Game) {
                        // Special handling for Game reference
                        jsonObject.addProperty(fieldName, "Game Reference");
                    } else if (value instanceof Card) {
                        // Serialize individual cards
                        JsonObject cardJson = new JsonObject();
                        serializeAllFields(value, cardJson);
                        jsonObject.add(fieldName, cardJson);
                    } else {
                        // For other complex objects, recursively serialize
                        JsonObject nestedJson = new JsonObject();
                        serializeAllFields(value, nestedJson);
                        jsonObject.add(fieldName, nestedJson);
                    }
                } catch (IllegalAccessException e) {
                    // Log or handle exception
                    System.err.println("Could not access field " + field.getName() + ": " + e.getMessage());
                }
            }
            // Move to the parent class
            currentClass = currentClass.getSuperclass();
        }
    }

    /**
     * Serializes a list into a JsonArray, handling complex and primitive types.
     * @param list the list to serialize
     * @return the serialized JsonArray
     */
    private JsonArray serializeList(List<?> list) {
        JsonArray jsonArray = new JsonArray();
        for (Object item : list) {
            if (item == null) {
                jsonArray.add(JsonNull.INSTANCE);
            } else if (item instanceof Enum) {
                jsonArray.add(item.toString());
            } else if (item instanceof Number || item instanceof String || item instanceof Boolean) {
                jsonArray.add(item.toString());
            } else if (item instanceof Card) {
                // Serialize individual cards
                JsonObject cardJson = new JsonObject();
                serializeAllFields(item, cardJson);
                jsonArray.add(cardJson);
            } else {
                // For complex objects, recursively serialize
                JsonObject itemJson = new JsonObject();
                serializeAllFields(item, itemJson);
                jsonArray.add(itemJson);
            }
        }
        return jsonArray;
    }

    /**
     * Serializes a map into a JsonObject, handling complex and primitive types.
     * @param map the map to serialize
     * @return the serialized JsonObject
     */
    private JsonObject serializeMap(Map<?, ?> map) {
        JsonObject jsonObject = new JsonObject();
        for (Map.Entry<?, ?> entry : map.entrySet()) {
            String key = entry.getKey() instanceof Enum
                    ? entry.getKey().toString()
                    : entry.getKey().toString();

            Object value = entry.getValue();

            if (value == null) {
                jsonObject.add(key, JsonNull.INSTANCE);
            } else if (value instanceof Enum) {
                jsonObject.addProperty(key, value.toString());
            } else if (value instanceof Number || value instanceof String || value instanceof Boolean) {
                jsonObject.addProperty(key, value.toString());
            } else if (value instanceof Card) {
                // Serialize individual cards
                JsonObject cardJson = new JsonObject();
                serializeAllFields(value, cardJson);
                jsonObject.add(key, cardJson);
            } else {
                // For complex objects, recursively serialize
                JsonObject valueJson = new JsonObject();
                serializeAllFields(value, valueJson);
                jsonObject.add(key, valueJson);
            }
        }
        return jsonObject;
    }
}