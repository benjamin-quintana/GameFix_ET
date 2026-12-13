module cl.duoc.gamefix {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.controlsfx.controls;
    requires com.dlsc.formsfx;
    requires org.kordamp.bootstrapfx.core;

    opens cl.duoc.gamefix to javafx.fxml;
    exports cl.duoc.gamefix;
}