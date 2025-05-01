module shodrone.app1 {
    requires javafx.controls;
    requires javafx.fxml;
    requires jakarta.persistence;
    requires jakarta.transaction;
    requires itextpdf;
    requires jakarta.cdi;
    requires org.hibernate.orm.core; // só funciona se Hibernate for modular (nem sempre é)

    opens gui to javafx.fxml;
    exports gui;
    opens hello to javafx.fxml, org.hibernate.orm.core;
    exports hello;
    opens repository;
    opens utils;
    opens domainDTO;
    opens domain.costumer;
    opens domain.representative;
    opens domain.users;
    opens domain.valueObjects;
    opens controller;
    exports gui.master;
    opens gui.master to javafx.fxml;
}