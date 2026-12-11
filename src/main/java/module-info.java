module cl.duoc.motorsur {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens cl.duoc.motorsur to javafx.fxml;
    opens cl.duoc.motorsur.controller to javafx.fxml;
    opens cl.duoc.motorsur.model to javafx.base;

    exports cl.duoc.motorsur;
}