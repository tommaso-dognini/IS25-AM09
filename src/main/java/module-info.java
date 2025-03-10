module it.polimi.ingsw.is25am09 {
    requires javafx.controls;
    requires javafx.fxml;
    requires com.fasterxml.jackson.databind;
    requires annotations;
    requires java.desktop;


    opens it.polimi.ingsw.is25am09 to javafx.fxml;
    exports it.polimi.ingsw.is25am09;
}