module com.example.project1_algo {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;
    requires java.desktop;

    opens com.example.project1_algo to javafx.fxml;
    exports com.example.project1_algo;
}
