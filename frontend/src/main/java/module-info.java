module chrisimoni.com.librarymanagementfrontend {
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
    requires java.net.http;
    requires com.fasterxml.jackson.core;
    requires com.fasterxml.jackson.datatype.jsr310;
    requires com.fasterxml.jackson.databind;

    opens chrisimoni.com.librarymanagementfrontend to javafx.fxml;
    exports chrisimoni.com.librarymanagementfrontend;

    exports chrisimoni.com.librarymanagementfrontend.controller;
    opens chrisimoni.com.librarymanagementfrontend.controller to javafx.fxml;

    // Open model package to both Jackson and JavaFX for reflection access
    opens chrisimoni.com.librarymanagementfrontend.model to com.fasterxml.jackson.databind, javafx.base;
}