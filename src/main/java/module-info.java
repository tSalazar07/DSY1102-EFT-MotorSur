module cl.duoc.motorsur {
    requires javafx.controls;
    requires javafx.fxml;


    opens cl.duoc.motorsur to javafx.fxml;
    exports cl.duoc.motorsur;
}