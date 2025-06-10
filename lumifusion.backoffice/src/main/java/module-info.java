module lumifusion.backoffice {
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
    requires antlr.runtime;
    requires jdk.compiler;
    requires lumifusion.application;
    requires lumifusion.core;
    requires lumifusion.utilities;
    requires lumifusion.infrastructure;

    opens graphical to javafx.fxml;
    exports graphical;
    opens hello to javafx.fxml, org.hibernate.orm.core;
    exports hello;
    exports graphical.master;
    opens graphical.master to javafx.fxml;
}