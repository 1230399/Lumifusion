module shodrone.app1 {
    requires javafx.controls;
    requires javafx.fxml;
    requires jakarta.persistence;
    requires jakarta.transaction;
    requires itextpdf;
    requires jakarta.cdi;
    requires org.hibernate.orm.core;
    requires jbcrypt;
    requires java.desktop;
    requires antlr4;
    requires org.antlr.antlr4.runtime;
    requires java.compiler;

    opens graphical to javafx.fxml;
    exports graphical;
    opens hello to javafx.fxml, org.hibernate.orm.core;
    exports hello;
    opens repository;
    opens utils;
    opens domainDTO;
    opens domain.drone;
    opens domain.droneModel;
    opens domain.droneLanguage;
    opens domain.costumer;
    opens domain.representative;
    opens domain.users;
    opens domain.valueObjects;
    opens controller;
    exports graphical.master;
    opens graphical.master to javafx.fxml;
    opens domain.figureCategory;
    opens domain.showRequest;
    opens repository.interfaces;
    opens domain.catalogue;
    opens services.auditLog;
    opens services.droneLanguageValidator;
    opens factory;
}