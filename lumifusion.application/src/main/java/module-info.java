module lumifusion.application {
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
    requires lumifusion.infrastructure;
    requires lumifusion.core;
    requires lumifusion.utilities;

    opens domainDTO;
    opens controller;
    opens services.auditLog;
    exports controller;
    exports domainDTO;
    exports services.auditLog;
    exports domainDTO.mapper;
}