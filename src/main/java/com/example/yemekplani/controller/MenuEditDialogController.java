package com.example.yemekplani.controller;

import com.example.yemekplani.model.Menu;
import com.example.yemekplani.model.Yemek;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class MenuEditDialogController {
    @FXML private TextField anaYemekField;
    @FXML private TextField corbaField;
    @FXML private TextField yanYemekField;
    @FXML private TextField tatliField;
    @FXML private Spinner<Integer> anaYemekSpinner;
    @FXML private Spinner<Integer> corbaSpinner;
    @FXML private Spinner<Integer> yanYemekSpinner;
    @FXML private Spinner<Integer> tatliSpinner;
    @FXML private Label totalCalorieLabel;
    @FXML private CheckBox tatilCheckBox;
    @FXML private TextField digerField;
    @FXML private Spinner<Integer> digerSpinner;

    private Menu currentMenu;

    @FXML
    public void initialize() {
        // Spinner'ları yapılandır
        setupSpinner(anaYemekSpinner);
        setupSpinner(corbaSpinner);
        setupSpinner(yanYemekSpinner);
        setupSpinner(tatliSpinner);
        setupSpinner(digerSpinner);

        // Tatil checkbox dinleyicisi
        tatilCheckBox.selectedProperty().addListener((obs, oldVal, newVal) -> {
            toggleFoodFields(!newVal);
            updateTotalCalorie();
        });

        // Spinner değerleri değiştiğinde toplam kaloriyi güncelle
        anaYemekSpinner.valueProperty().addListener((obs, oldVal, newVal) -> updateTotalCalorie());
        corbaSpinner.valueProperty().addListener((obs, oldVal, newVal) -> updateTotalCalorie());
        yanYemekSpinner.valueProperty().addListener((obs, oldVal, newVal) -> updateTotalCalorie());
        tatliSpinner.valueProperty().addListener((obs, oldVal, newVal) -> updateTotalCalorie());
        digerSpinner.valueProperty().addListener((obs, oldVal, newVal) -> updateTotalCalorie());

    }

    private void toggleFoodFields(boolean enabled) {
        anaYemekField.setDisable(!enabled);
        corbaField.setDisable(!enabled);
        yanYemekField.setDisable(!enabled);
        tatliField.setDisable(!enabled);
        digerField.setDisable(!enabled);

        anaYemekSpinner.setDisable(!enabled);
        corbaSpinner.setDisable(!enabled);
        yanYemekSpinner.setDisable(!enabled);
        tatliSpinner.setDisable(!enabled);
        digerSpinner.setDisable(!enabled);

        if (!enabled) {
            // Tatil seçildiğinde alanları temizle
            anaYemekField.clear();
            corbaField.clear();
            yanYemekField.clear();
            tatliField.clear();
            digerField.clear();

            anaYemekSpinner.getValueFactory().setValue(0);
            corbaSpinner.getValueFactory().setValue(0);
            yanYemekSpinner.getValueFactory().setValue(0);
            tatliSpinner.getValueFactory().setValue(0);
            digerSpinner.getValueFactory().setValue(0);

        }
    }

    private void setupSpinner(Spinner<Integer> spinner) {
        spinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 5000, 0));
        spinner.setEditable(true);
    }


    public void setMenu(Menu menu) {
        this.currentMenu = menu;
        tatilCheckBox.setSelected(menu.isTatilMi());
        toggleFoodFields(!menu.isTatilMi());

        if (!menu.isTatilMi()) {
            if (menu.getAnaYemek() != null) {
                anaYemekField.setText(menu.getAnaYemekAdi());
                anaYemekSpinner.getValueFactory().setValue(menu.getAnaYemek().getKalori());
            }
            if (menu.getCorba() != null) {
                corbaField.setText(menu.getCorbaAdi());
                corbaSpinner.getValueFactory().setValue(menu.getCorba().getKalori());
            }
            if (menu.getYanYemek() != null) {
                yanYemekField.setText(menu.getYanYemekAdi());
                yanYemekSpinner.getValueFactory().setValue(menu.getYanYemek().getKalori());
            }
            if (menu.getTatli() != null) {
                tatliField.setText(menu.getTatliAdi());
                tatliSpinner.getValueFactory().setValue(menu.getTatli().getKalori());
            }
            if (menu.getDiger() != null) {
                digerField.setText(menu.getDigerAdi());
                digerSpinner.getValueFactory().setValue(menu.getDiger().getKalori());
            }
        }
        updateTotalCalorie();
    }


    private Yemek findDigerYemek(Menu menu) {
        if (menu.getAnaYemek() != null && "Diğer".equals(menu.getAnaYemek().getKategori())) {
            return menu.getAnaYemek();
        }
        if (menu.getCorba() != null && "Diğer".equals(menu.getCorba().getKategori())) {
            return menu.getCorba();
        }
        if (menu.getYanYemek() != null && "Diğer".equals(menu.getYanYemek().getKategori())) {
            return menu.getYanYemek();
        }
        if (menu.getTatli() != null && "Diğer".equals(menu.getTatli().getKategori())) {
            return menu.getTatli();
        }
        return null;
    }



    public Menu getUpdatedMenu() {
        Menu updatedMenu = new Menu();
        updatedMenu.setTarih(currentMenu.getTarih());
        updatedMenu.setTatilMi(tatilCheckBox.isSelected());

        if (!tatilCheckBox.isSelected()) {
            if (!anaYemekField.getText().trim().isEmpty()) {
                Yemek anaYemek = createYemekFromText(anaYemekField.getText().trim(), "Ana Yemek", anaYemekSpinner.getValue());
                updatedMenu.setAnaYemek(anaYemek);
            }
            if (!corbaField.getText().trim().isEmpty()) {
                Yemek corba = createYemekFromText(corbaField.getText().trim(), "Çorba", corbaSpinner.getValue());
                updatedMenu.setCorba(corba);
            }
            if (!yanYemekField.getText().trim().isEmpty()) {
                Yemek yanYemek = createYemekFromText(yanYemekField.getText().trim(), "Yan Yemek", yanYemekSpinner.getValue());
                updatedMenu.setYanYemek(yanYemek);
            }
            if (!tatliField.getText().trim().isEmpty()) {
                Yemek tatli = createYemekFromText(tatliField.getText().trim(), "Tatlı", tatliSpinner.getValue());
                updatedMenu.setTatli(tatli);
            }
            if (!digerField.getText().trim().isEmpty()) {
                Yemek diger = createYemekFromText(digerField.getText().trim(), "Diğer", digerSpinner.getValue());
                updatedMenu.setDiger(diger);
            }
        }

        return updatedMenu;
    }

    private Yemek createYemekFromText(String name, String category, int calorie) {
        Yemek yemek = new Yemek();
        yemek.setAd(name);
        yemek.setKategori(category);
        yemek.setKalori(calorie);
        yemek.setTarif("");
        return yemek;
    }



    private void updateTotalCalorie() {
        if (tatilCheckBox.isSelected()) {
            totalCalorieLabel.setText("0");
            return;
        }
        int total = 0;
        if (!anaYemekField.getText().trim().isEmpty()) {
            total += anaYemekSpinner.getValue();
        }
        if (!corbaField.getText().trim().isEmpty()) {
            total += corbaSpinner.getValue();
        }
        if (!yanYemekField.getText().trim().isEmpty()) {
            total += yanYemekSpinner.getValue();
        }
        if (!tatliField.getText().trim().isEmpty()) {
            total += tatliSpinner.getValue();
        }
        if (!digerField.getText().trim().isEmpty()) {
            total += digerSpinner.getValue();
        }
        totalCalorieLabel.setText(String.valueOf(total));
    }

}


