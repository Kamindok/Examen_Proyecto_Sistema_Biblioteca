module com.duoc.biblio_db {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens com.duoc.biblio_db to javafx.fxml;
    opens com.duoc.biblio_db.controller to javafx.fxml;
    opens com.duoc.biblio_db.model to javafx.base, javafx.fxml;

    exports com.duoc.biblio_db;
    exports com.duoc.biblio_db.model;
    exports com.duoc.biblio_db.controller;
    exports com.duoc.biblio_db.dao;
    exports com.duoc.biblio_db.repository;
    exports com.duoc.biblio_db.exception;
}