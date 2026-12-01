module org.example.javafx_ui {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens org.example.javafx_ui to javafx.fxml;
    exports org.example.javafx_ui;
}
