module it.polimi.ingsw.is25am09 {
    requires javafx.controls;
    requires javafx.fxml;
    requires com.fasterxml.jackson.databind;
    requires jdk.jdi;
    requires java.desktop;
    requires annotations;
    requires java.naming;
    requires java.rmi;
    requires com.fasterxml.jackson.core;
    requires com.fasterxml.jackson.annotation;
    requires com.google.gson;


    opens it.polimi.ingsw.is25am09.CommunicationLayer to java.rmi;
    opens it.polimi.ingsw.is25am09.CommunicationLayer.Rmi.Server to java.rmi;
    opens it.polimi.ingsw.is25am09.CommunicationLayer.Rmi.Client to java.rmi;
    opens it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer to com.fasterxml.jackson.databind;
    opens it.polimi.ingsw.is25am09.Model.Player to com.fasterxml.jackson.databind, javafx.fxml;
    opens it.polimi.ingsw.is25am09.Model.Game to com.fasterxml.jackson.databind;
    opens it.polimi.ingsw.is25am09.Model.ShipComponents to com.fasterxml.jackson.databind;
    opens it.polimi.ingsw.is25am09 to javafx.fxml;
    opens it.polimi.ingsw.is25am09.Model.Boards to com.fasterxml.jackson.databind;
    opens it.polimi.ingsw.is25am09.Model.PhysicalComponents to com.fasterxml.jackson.databind;
    exports it.polimi.ingsw.is25am09;
    exports it.polimi.ingsw.is25am09.Model;
    opens it.polimi.ingsw.is25am09.Model to javafx.fxml;
    exports it.polimi.ingsw.is25am09.Model.Player;
    exports it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer to com.fasterxml.jackson.databind;
    exports it.polimi.ingsw.is25am09.CommunicationLayer;
    exports it.polimi.ingsw.is25am09.CommunicationLayer.Rmi.Server;
    exports it.polimi.ingsw.is25am09.CommunicationLayer.Rmi.Client;

    exports it.polimi.ingsw.is25am09.Client to javafx.graphics;

    // TEST
    // NUOVE ESPORTAZIONI - necessarie per il test di ActivatePane
    exports it.polimi.ingsw.is25am09.Client.Test to javafx.graphics;
    exports it.polimi.ingsw.is25am09.Client.View to javafx.graphics;
    exports it.polimi.ingsw.is25am09.Client.View.Components to javafx.graphics;
}