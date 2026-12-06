module org.example.javafx_ui {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires javafx.base;
    requires javafx.graphics;

    opens org.example.javafx_ui to javafx.fxml;
    exports org.example.javafx_ui;
}
