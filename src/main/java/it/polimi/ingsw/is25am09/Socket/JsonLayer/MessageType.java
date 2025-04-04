package it.polimi.ingsw.is25am09.Socket.JsonLayer;

public enum MessageType {

    ACTION, // Client to Server
    RESPONSE, // Server to Client
    ERROR, // Server to Client (errors)
    UPDATE,// Server to Client (updates)
    CONNECT, // for connection message
    DISCONNECT // for disconnection message
}