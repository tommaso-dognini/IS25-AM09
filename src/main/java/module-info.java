/**
 * Module definition for the Galaxy Trucker game implementation.
 * Defines required modules and exports for the JavaFX-based board game application.
 */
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

    // RMI communication layer packages
    opens it.polimi.ingsw.is25am09.CommunicationLayer to java.rmi;
    opens it.polimi.ingsw.is25am09.CommunicationLayer.Rmi.Server to java.rmi;
    opens it.polimi.ingsw.is25am09.CommunicationLayer.Rmi.Client to java.rmi;
    
    // JSON serialization packages
    opens it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer to com.fasterxml.jackson.databind;
    opens it.polimi.ingsw.is25am09.Model.Player to com.fasterxml.jackson.databind, javafx.fxml;
    opens it.polimi.ingsw.is25am09.Model.Game to com.fasterxml.jackson.databind;
    opens it.polimi.ingsw.is25am09.Model.ShipComponents to com.fasterxml.jackson.databind;
    opens it.polimi.ingsw.is25am09.Model.Boards to com.fasterxml.jackson.databind;
    opens it.polimi.ingsw.is25am09.Model.PhysicalComponents to com.fasterxml.jackson.databind;
    
    // JavaFX FXML access
    opens it.polimi.ingsw.is25am09 to javafx.fxml;
    opens it.polimi.ingsw.is25am09.Model to javafx.fxml;
    
    // Core exports
    exports it.polimi.ingsw.is25am09;
    exports it.polimi.ingsw.is25am09.Model;
    exports it.polimi.ingsw.is25am09.Model.Player;
    exports it.polimi.ingsw.is25am09.CommunicationLayer;
    exports it.polimi.ingsw.is25am09.CommunicationLayer.Rmi.Server;
    exports it.polimi.ingsw.is25am09.CommunicationLayer.Rmi.Client;
    exports it.polimi.ingsw.is25am09.CommunicationLayer.Socket.JsonLayer to com.fasterxml.jackson.databind;

    // Client UI exports
    exports it.polimi.ingsw.is25am09.Client to javafx.graphics;

    // Test and view component exports - required for UI testing
    exports it.polimi.ingsw.is25am09.Client.Test to javafx.graphics;
    exports it.polimi.ingsw.is25am09.Client.GUI.View to javafx.graphics;
    exports it.polimi.ingsw.is25am09.Client.GUI.View.Components to javafx.graphics;
    exports it.polimi.ingsw.is25am09.Client.GUI to javafx.graphics;
    exports it.polimi.ingsw.is25am09.Client.TUI to javafx.graphics;
    exports it.polimi.ingsw.is25am09.Client.TUI.View to javafx.graphics;
    exports it.polimi.ingsw.is25am09.Client.GUI.Utils to javafx.graphics;
}
