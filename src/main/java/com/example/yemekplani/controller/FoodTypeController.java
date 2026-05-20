package com.example.yemekplani.controller;

import com.example.yemekplani.dao.KullaniciGunKuraliDAO;
import com.example.yemekplani.dao.KullaniciTercihDAO;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.cell.PropertyValueFactory;
import java.util.*;

public class FoodTypeController {
    @FXML private CheckBox pztEt, pztSebze, pztBakliyat, pztKiyma, pztCorba;
    @FXML private CheckBox saliEt, saliSebze, saliBakliyat, saliKiyma, saliCorba;
    @FXML private CheckBox crsEt, crsSebze, crsBakliyat, crsKiyma, crsCorba;
    @FXML private CheckBox prsEt, prsSebze, prsBakliyat, prsKiyma, prsCorba;
    @FXML private CheckBox cumaEt, cumaSebze, cumaBakliyat, cumaKiyma, cumaCorba;
    @FXML private CheckBox cmrtsEt, cmrtsSebze, cmrtsBakliyat, cmrtsKiyma, cmrtsCorba;
    @FXML private CheckBox pazarEt, pazarSebze, pazarBakliyat, pazarKiyma, pazarCorba;

    @FXML private CheckBox pztYan, pztTatli;
    @FXML private CheckBox saliYan, saliTatli;
    @FXML private CheckBox crsYan, crsTatli;
    @FXML private CheckBox prsYan, prsTatli;
    @FXML private CheckBox cumaYan, cumaTatli;
    @FXML private CheckBox cmrtsYan, cmrtsTatli;
    @FXML private CheckBox pazarYan, pazarTatli;

    @FXML private CheckBox pztDiger, saliDiger, crsDiger, prsDiger, cumaDiger, cmrtsDiger, pazarDiger;

    private final KullaniciGunKuraliDAO ruleDAO = new KullaniciGunKuraliDAO();

    private record DayEntry(String day, CheckBox... boxes) {}
    private final List<DayEntry> days = new ArrayList<>();

    @FXML private TableView<SelectedRow> selectedTable;
    @FXML private TableColumn<SelectedRow, String> colDay;
    @FXML private TableColumn<SelectedRow, String> colFood;


    @FXML
    public void initialize() {
        days.addAll(List.of(
                new DayEntry("Pazartesi", pztEt, pztSebze, pztBakliyat, pztKiyma, pztCorba, pztYan, pztTatli, pztDiger),
                new DayEntry("Salı", saliEt, saliSebze, saliBakliyat, saliKiyma, saliCorba, saliYan, saliTatli, saliDiger),
                new DayEntry("Çarşamba", crsEt, crsSebze, crsBakliyat, crsKiyma, crsCorba, crsYan, crsTatli, crsDiger),
                new DayEntry("Perşembe", prsEt, prsSebze, prsBakliyat, prsKiyma, prsCorba, prsYan, prsTatli, prsDiger),
                new DayEntry("Cuma", cumaEt, cumaSebze, cumaBakliyat, cumaKiyma, cumaCorba, cumaYan, cumaTatli, cumaDiger),
                new DayEntry("Cumartesi", cmrtsEt, cmrtsSebze, cmrtsBakliyat, cmrtsKiyma, cmrtsCorba, cmrtsYan, cmrtsTatli, cmrtsDiger),
                new DayEntry("Pazar", pazarEt, pazarSebze, pazarBakliyat, pazarKiyma, pazarCorba, pazarYan, pazarTatli, pazarDiger)
        ));

        colDay.setCellValueFactory(new PropertyValueFactory<>("day"));
        colFood.setCellValueFactory(new PropertyValueFactory<>("food"));

        refreshSelectedTable();
    }

    @FXML
    private void handleSaveAll() {
        try {
            int preferenceId = KullaniciTercihDAO.getOrCreateTercih();

            // Önce tüm kuralları sil
            ruleDAO.deleteAll(preferenceId);

            // Yeni kuralları ekle
            for (DayEntry d : days) {
                for (CheckBox c : d.boxes()) {
                    if (c.isSelected()) {
                        ruleDAO.insert(preferenceId, d.day(), c.getText());
                    }
                }
            }

            new Alert(Alert.AlertType.INFORMATION, "Tüm kurallar kaydedildi!").showAndWait();
            refreshSelectedTable();
        } catch (Exception e) {
            new Alert(Alert.AlertType.ERROR, "Hata: " + e.getMessage()).showAndWait();
            e.printStackTrace();
        }
    }

    public static class SelectedRow {
        private final String day;
        private final String food;

        public SelectedRow(String day, String food) {
            this.day = day;
            this.food = food;
        }

        public String getDay()  { return day; }
        public String getFood() { return food; }
    }

    private void refreshSelectedTable() {
        int preferenceId = KullaniciTercihDAO.getOrCreateTercih();

        Map<String, Set<String>> rules = ruleDAO.findMapByTercih(preferenceId);

        List<String> orderedDays = List.of(
                "Pazartesi", "Salı", "Çarşamba", "Perşembe", "Cuma", "Cumartesi", "Pazar"
        );

        ObservableList<SelectedRow> rows = FXCollections.observableArrayList();
        orderedDays.forEach(day -> {
            Set<String> categories = rules.getOrDefault(day, Collections.emptySet());
            String food;
            if (categories.isEmpty()) {
                food = "-";
            } else {
                food = String.join(", ", categories);
            }
            rows.add(new SelectedRow(day, food));
        });

        selectedTable.setItems(rows);
    }
}

