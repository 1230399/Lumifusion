module lumifusion.infrastructure {
    requires jakarta.persistence;
    requires jakarta.transaction;
    requires jakarta.cdi;
    requires org.hibernate.orm.core;
    requires java.desktop;
    requires java.compiler;
    requires jdk.compiler;
    requires lumifusion.core;
    requires lumifusion.utilities;

    opens repository;
    opens repository.interfaces;
    opens persistenceFactory;
    exports repository;
    exports persistenceFactory;
}