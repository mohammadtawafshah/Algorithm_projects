module com.example.project2_algo {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.example.project2_algo to javafx.fxml;
    exports com.example.project2_algo;
}