package com.example.yemekplani.controller;

import com.example.yemekplani.dao.YemekDAO;
import com.example.yemekplani.model.Yemek;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class AddMealController {
    @FXML private TextField foodNameField;
    @FXML private Button foodSave;
    @FXML private Spinner<Integer> calorieSpinner;
    @FXML private ToggleGroup categoryGroup;
    @FXML private TableView<Yemek> mealTable;
    @FXML private TableColumn<Yemek, Integer> colId, colCalorie;
    @FXML private TableColumn<Yemek, String> colName, colCategory;

    // Observer pattern için arayüz
    public interface MealUpdateListener {
        void onMealUpdated();
    }

    private MealUpdateListener listener;

    public void setMealUpdateListener(MealUpdateListener listener) {
        this.listener = listener;
    }

    @FXML
    public void initialize() {
        mealTable.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        calorieSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 5000, 1));
        calorieSpinner.setEditable(true);
        colId.setCellValueFactory(data -> new SimpleIntegerProperty(data.getValue().getYemekID()).asObject());
        colName.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getAd()));
        colCategory.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getKategori()));
        colCalorie.setCellValueFactory(data -> new SimpleIntegerProperty(data.getValue().getKalori()).asObject());
        colId.setPrefWidth(50);
        colName.setPrefWidth(200);
        colCategory.setPrefWidth(120);
        colCalorie.setPrefWidth(100);
        refreshMealTable();
    }

    @FXML
    public void handleSave() {
        String name = foodNameField.getText().trim();
        if (name.isEmpty()) {
            new Alert(Alert.AlertType.WARNING, "Yemek adı boş olamaz").showAndWait();
            return;
        }
        Toggle seciliToggle = categoryGroup.getSelectedToggle();
        if (seciliToggle == null) {
            new Alert(Alert.AlertType.WARNING, "Kategori seçmelisiniz").showAndWait();
            return;
        }
        String category = ((RadioButton) seciliToggle).getText();
        Integer calorie = calorieSpinner.getValue();
        if (calorie == null || calorie < 1) {
            new Alert(Alert.AlertType.WARNING, "Kalori 1 veya daha büyük olmalı").showAndWait();
            return;
        }
        Yemek newFood = new Yemek();
        newFood.setAd(name);
        newFood.setKategori(category);
        newFood.setKalori(calorie);
        newFood.setTarif("");
        YemekDAO yemekDAO = new YemekDAO();
        int generatedId = yemekDAO.insert(newFood);
        if (generatedId != -1) {
            Alert successAlert = new Alert(Alert.AlertType.INFORMATION);
            successAlert.setTitle("Başarılı");
            successAlert.setHeaderText(null);
            successAlert.setContentText(name + " başarıyla eklendi.");
            successAlert.showAndWait();
            foodNameField.clear();
            calorieSpinner.getValueFactory().setValue(1);
            categoryGroup.selectToggle(null);
            refreshMealTable();

            // Ana ekranı güncelle
            if (listener != null) {
                listener.onMealUpdated();
            }
        } else {
            Alert errorAlert = new Alert(Alert.AlertType.ERROR);
            errorAlert.setTitle("Hata");
            errorAlert.setHeaderText("Yemek Eklenemedi");
            errorAlert.setContentText("Yemek eklenirken bir hata oluştu.");
            errorAlert.showAndWait();
        }
    }

    @FXML
    public void handleDelete() {
        List<Yemek> selectedFoods = mealTable.getSelectionModel().getSelectedItems();
        if (selectedFoods.isEmpty()) {
            new Alert(Alert.AlertType.WARNING, "Silinecek yemek seçmelisiniz").showAndWait();
            return;
        }
        Set<Integer> selectedFoodIds = selectedFoods.stream()
                .map(Yemek::getYemekID)
                .collect(Collectors.toSet());
        Alert confirmationAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmationAlert.setTitle("Silme Onayı");
        confirmationAlert.setHeaderText("Yemekleri Sil");
        confirmationAlert.setContentText(selectedFoods.size() + " yemeği silmek istediğinize emin misiniz?");
        if (confirmationAlert.showAndWait().get() == ButtonType.OK) {
            try {
                YemekDAO deleteFood = new YemekDAO();
                deleteFood.delete(selectedFoodIds);
                Alert successAlert = new Alert(Alert.AlertType.INFORMATION);
                successAlert.setTitle("Başarılı");
                successAlert.setHeaderText("Yemekler Silindi");
                successAlert.setContentText(selectedFoodIds.size() + " yemek başarıyla silindi.");
                successAlert.showAndWait();
                refreshMealTable();

                // Ana ekranı güncelle
                if (listener != null) {
                    listener.onMealUpdated();
                }
            } catch (Exception e) {
                Alert errorAlert = new Alert(Alert.AlertType.ERROR);
                errorAlert.setTitle("Hata");
                errorAlert.setHeaderText("Silme İşlemi Başarısız");
                errorAlert.setContentText("Yemekler silinirken bir hata oluştu: " + e.getMessage());
                errorAlert.showAndWait();
            }
        }
    }

    private void refreshMealTable() {
        List<Yemek> allFood = new YemekDAO().findAll();
        mealTable.setItems(FXCollections.observableArrayList(allFood));
    }
}

