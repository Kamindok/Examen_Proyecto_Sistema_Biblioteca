module com.duoc.biblio_db {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.controlsfx.controls;
    requires org.kordamp.bootstrapfx.core;

    opens com.duoc.biblio_db to javafx.fxml;
    exports com.duoc.biblio_db;
}