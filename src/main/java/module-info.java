module com.example.yemekplani {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires com.h2database;
    requires org.apache.pdfbox;
    requires java.desktop;
    requires javafx.swing;

    // JavaFX'in HelloApplication sınıfına erişebilmesi için
    exports com.example.yemekplani to javafx.graphics;

    // FXML loader'ın controller sınıflarına erişebilmesi için
    opens com.example.yemekplani.controller to javafx.fxml;

    // Diğer paketlere erişim için
    exports com.example.yemekplani.controller;
}

