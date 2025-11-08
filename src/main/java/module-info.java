module com.tyrebilling.tyre_billing_system_m {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.web;

    requires org.controlsfx.controls;
    requires com.dlsc.formsfx;
    requires net.synedra.validatorfx;
    requires org.kordamp.ikonli.javafx;
    requires org.kordamp.bootstrapfx.core;
    requires eu.hansolo.tilesfx;
    requires com.almasb.fxgl.all;
    requires java.sql;
    requires io;
    requires kernel;
    requires layout;
    requires java.desktop;
    requires org.apache.pdfbox;

    opens com.tyrebilling.tyre_billing_system_m to javafx.fxml;
    exports com.tyrebilling.tyre_billing_system_m;
}