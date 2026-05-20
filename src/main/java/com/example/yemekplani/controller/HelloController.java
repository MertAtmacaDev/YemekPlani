package com.example.yemekplani.controller;

import com.example.yemekplani.dao.EngellenenYemekDAO;
import com.example.yemekplani.dao.KullaniciTercihDAO;
import com.example.yemekplani.dao.YemekDAO;
import com.example.yemekplani.model.Yemek;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import java.io.IOException;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class HelloController {
    @FXML private TableView<Yemek> yemekTable;
    @FXML private TableColumn<Yemek, Integer> colId;
    @FXML private TableColumn<Yemek, String> colAd;
    @FXML private TableColumn<Yemek, String> colKat;
    @FXML private TableColumn<Yemek, Integer> colKal;
    @FXML private Button blockSelectedFoodsButton;
    @FXML private TableView<Yemek> blockedFoodTable;
    @FXML private TableColumn<Yemek, Integer> colBlockedId;
    @FXML private TableColumn<Yemek, String> colBlockedName;
    @FXML private Button addMealBtn;
    @FXML private Button foodTypeBtn;
    @FXML private Button monthViewBtn;

    @FXML
    public void initialize() {
        yemekTable.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        blockedFoodTable.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        colId.setCellValueFactory(data -> new SimpleIntegerProperty(data.getValue().getYemekID()).asObject());
        colAd.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getAd()));
        colKat.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getKategori()));
        colKal.setCellValueFactory(data -> new SimpleIntegerProperty(data.getValue().getKalori()).asObject());
        colBlockedId.setCellValueFactory(data -> new SimpleIntegerProperty(data.getValue().getYemekID()).asObject());
        colBlockedName.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getAd()));
        colAd.setPrefWidth(200);
        colKal.setPrefWidth(120);
        refreshFoodTable();
        loadBlockedFoods();
    }

    private void refreshFoodTable() {
        Set<Integer> blockedFoodsIds = new EngellenenYemekDAO()
                .findByTercih(KullaniciTercihDAO.getOrCreateTercih());
        List<Yemek> visibleFoods = new YemekDAO()
                .findAll()
                .stream()
                .filter(food -> !blockedFoodsIds.contains(food.getYemekID()))
                .toList();
        yemekTable.setItems(FXCollections.observableArrayList(visibleFoods));
    }

    @FXML
    private void blockSelectedFoods() {
        int currentPreferenceId = KullaniciTercihDAO.getOrCreateTercih();
        Set<Integer> selectedFoodIds = yemekTable
                .getSelectionModel()
                .getSelectedItems()
                .stream()
                .map(Yemek::getYemekID)
                .collect(Collectors.toSet());
        if (selectedFoodIds.isEmpty()) {
            new Alert(Alert.AlertType.WARNING, "Lütfen engellemek istediğiniz yemekleri seçin.").showAndWait();
            return;
        }
        new EngellenenYemekDAO().batchInsert(currentPreferenceId, selectedFoodIds);
        Alert successAlert = new Alert(Alert.AlertType.INFORMATION);
        successAlert.setTitle("Başarılı");
        successAlert.setHeaderText("Yemekler Engellendi");
        successAlert.setContentText(selectedFoodIds.size() + " yemek başarıyla engellendi.");
        successAlert.showAndWait();
        refreshFoodTable();
        loadBlockedFoods();
    }

    private void loadBlockedFoods() {
        int currentPreferenceId = KullaniciTercihDAO.getOrCreateTercih();
        Set<Integer> blockedIds = new EngellenenYemekDAO().findByTercih(currentPreferenceId);
        List<Yemek> blockedList = new YemekDAO()
                .findAll()
                .stream()
                .filter(food -> blockedIds.contains(food.getYemekID()))
                .toList();
        blockedFoodTable.setItems(FXCollections.observableArrayList(blockedList));
    }

    @FXML
    private void unblockSelectedFoods() {
        int currentPreferenceId = KullaniciTercihDAO.getOrCreateTercih();
        Set<Integer> selectedFoodIds = blockedFoodTable
                .getSelectionModel()
                .getSelectedItems()
                .stream()
                .map(Yemek::getYemekID)
                .collect(Collectors.toSet());
        if (selectedFoodIds.isEmpty()) {
            new Alert(Alert.AlertType.WARNING, "Lütfen engelini kaldırmak istediğiniz yemekleri seçin.").showAndWait();
            return;
        }
        EngellenenYemekDAO dao = new EngellenenYemekDAO();
        selectedFoodIds.forEach(id -> dao.delete(currentPreferenceId, id));
        Alert successAlert = new Alert(Alert.AlertType.INFORMATION);
        successAlert.setTitle("Başarılı");
        successAlert.setHeaderText("Engel Kaldırıldı");
        successAlert.setContentText(selectedFoodIds.size() + " yemeğin engeli başarıyla kaldırıldı.");
        successAlert.showAndWait();
        refreshFoodTable();
        loadBlockedFoods();
    }

    @FXML
    private void openFoodTypeWindow() throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/yemekplani/FoodTypeView.fxml"));
        Scene scene = new Scene(loader.load(), 900,600);
        Stage stage = new Stage();
        stage.setTitle("Yemek Tür Seçimi");
        stage.setScene(scene);
        stage.show();
    }

    @FXML
    private void openMonthView() throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/yemekplani/MonthView.fxml"));
        Scene scene = new Scene(loader.load());
        Stage stage = new Stage();
        stage.setTitle("Aylık Yemek Takvimi");
        stage.setScene(scene);
        stage.setWidth(1200);
        stage.setHeight(600);
        stage.setMinWidth(1000);
        stage.setMinHeight(550);
        stage.show();
    }

    @FXML
    private void openAddMealView() throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/yemekplani/AddMealView.fxml"));
        Scene scene = new Scene(loader.load(), 800, 700);
        Stage stage = new Stage();
        stage.setTitle("Yeni Yemek Ekle");
        stage.setScene(scene);

        // AddMealController'ı al ve listener ayarla
        AddMealController controller = loader.getController();
        controller.setMealUpdateListener(() -> {
            refreshFoodTable();
            loadBlockedFoods();
        });

        stage.show();
    }
}

