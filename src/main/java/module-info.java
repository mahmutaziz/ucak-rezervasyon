module com.example.ucakrezervasyon {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.kordamp.bootstrapfx.core;

    opens com.example.ucakrezervasyon to javafx.fxml;
    exports com.example.ucakrezervasyon;
}