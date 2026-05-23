module com.example.practica5 {
    requires javafx.controls;
    requires javafx.fxml;
    requires org.apache.commons.csv;


    opens com.example.practica5 to javafx.fxml;
    exports com.example.practica5;
}