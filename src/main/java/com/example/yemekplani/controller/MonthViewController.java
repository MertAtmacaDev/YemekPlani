package com.example.yemekplani.controller;

import com.example.yemekplani.dao.MenuDAO;
import com.example.yemekplani.model.Menu;
import com.example.yemekplani.service.MenuService;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.SnapshotParameters;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.RowConstraints;
import javafx.scene.layout.Priority;
import javafx.stage.FileChooser;
import java.io.File;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser.ExtensionFilter;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import javafx.embed.swing.SwingFXUtils;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;
import javafx.scene.transform.Transform;
import javax.imageio.ImageIO;
import org.apache.pdfbox.pdmodel.font.PDType0Font;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

public class MonthViewController {
    @FXML private DatePicker startDatePicker;
    @FXML private DatePicker endDatePicker;
    @FXML private GridPane calendarGrid;
    @FXML private StackPane loadingPane;

    private final MenuService menuService = new MenuService();
    private List<Menu> plan = new ArrayList<>();
    private LocalDate gridStartDate;

    @FXML
    private void initialize() {
        startDatePicker.setValue(LocalDate.now());
        endDatePicker.setValue(LocalDate.now().plusWeeks(1));

        try {
            var cssUrl = getClass().getResource("/com/example/yemekplani/modern-theme.css");
            if (cssUrl != null) {
                calendarGrid.getStylesheets().add(cssUrl.toExternalForm());
                System.out.println("CSS başarıyla yüklendi");
            } else {
                System.out.println("CSS dosyası bulunamadı: /com/example/yemekplani/styles/modern-theme.css");
            }
        } catch (Exception e) {
            System.out.println("CSS yüklenirken hata: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void generateMenu() {
        if (startDatePicker.getValue() == null || endDatePicker.getValue() == null) {
            showAlert(Alert.AlertType.WARNING, "Lütfen başlangıç ve bitiş tarihlerini seçin");
            return;
        }

        LocalDate startDate = startDatePicker.getValue();
        LocalDate endDate = endDatePicker.getValue();

        if (startDate.isAfter(endDate)) {
            showAlert(Alert.AlertType.WARNING, "Başlangıç tarihi bitiş tarihinden sonra olamaz");
            return;
        }

        if (ChronoUnit.DAYS.between(startDate, endDate) > 365) {
            showAlert(Alert.AlertType.WARNING, "En fazla 1 yıl için menü oluşturabilirsiniz");
            return;
        }

        showLoading(true);
        System.out.println("Menü oluşturma başlatıldı...");

        Task<List<Menu>> task = new Task<>() {
            @Override
            protected List<Menu> call() throws Exception {
                System.out.println("Başlangıç: " + startDate + ", Bitiş: " + endDate);
                List<Menu> plan = menuService.GeneratePlan(startDate, endDate);
                System.out.println("Oluşturulan menü boyutu: " + (plan != null ? plan.size() : "null"));
                return plan;
            }
        };

        task.setOnSucceeded(e -> {
            List<Menu> generatedPlan = task.getValue();
            System.out.println("Task başarılı, menü boyutu: " + (generatedPlan != null ? generatedPlan.size() : "null"));

            if (generatedPlan != null && !generatedPlan.isEmpty()) {
                this.plan = generatedPlan;
                fillCalendar(generatedPlan);
            } else {
                showAlert(Alert.AlertType.WARNING, "Seçilen tarih aralığında menü oluşturulamadı. Lütfen yemek türü seçimlerinizi kontrol edin.");
            }

            showLoading(false);
        });

        task.setOnFailed(e -> {
            Throwable ex = task.getException();
            System.err.println("Task başarısız: " + ex.getMessage());
            ex.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Hata: " + ex.getMessage());
            showLoading(false);
        });

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    private void showLoading(boolean show) {
        loadingPane.setVisible(show);
        loadingPane.setManaged(show);
    }

    private void showAlert(Alert.AlertType type, String message) {
        Alert alert = new Alert(type, message);
        alert.showAndWait();
    }

    private void fillCalendar(List<Menu> plan) {
        calendarGrid.getChildren().clear();
        calendarGrid.getColumnConstraints().clear();
        calendarGrid.getRowConstraints().clear();

        if (plan.isEmpty()) {
            Label infoLabel = new Label("Seçilen tarih aralığında menü oluşturulamadı.");
            infoLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: red;");
            calendarGrid.add(infoLabel, 0, 0);
            return;
        }

        calendarGrid.setPrefWidth(1540);
        calendarGrid.setMaxWidth(Double.MAX_VALUE);

        for (int i = 0; i < 7; i++) {
            ColumnConstraints cc = new ColumnConstraints();
            cc.setPrefWidth(280);
            cc.setMinWidth(250);
            cc.setMaxWidth(300);
            cc.setHgrow(Priority.ALWAYS);
            calendarGrid.getColumnConstraints().add(cc);
        }

        LocalDate startDate = plan.get(0).getTarih();
        LocalDate endDate = plan.get(plan.size() - 1).getTarih();
        gridStartDate = startDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate gridEndDate = endDate.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY));
        long totalWeeks = ChronoUnit.WEEKS.between(gridStartDate, gridEndDate) + 1;

        for (int i = 0; i < totalWeeks; i++) {
            RowConstraints rc = new RowConstraints();
            rc.setPercentHeight(100.0 / totalWeeks);
            rc.setVgrow(Priority.SOMETIMES);
            calendarGrid.getRowConstraints().add(rc);
        }

        LocalDate currentWeekStart = gridStartDate;
        for (int week = 0; week < totalWeeks; week++) {
            for (int day = 0; day < 7; day++) {
                LocalDate currentDate = currentWeekStart.plusDays(day);
                Menu menuForDate = null;

                for (Menu m : plan) {
                    if (m.getTarih().equals(currentDate)) {
                        menuForDate = m;
                        break;
                    }
                }

                if (menuForDate != null) {
                    VBox cell = createCalendarCell(menuForDate);
                    calendarGrid.add(cell, day, week);
                } else {
                    VBox emptyCell = createEmptyCell(currentDate);
                    calendarGrid.add(emptyCell, day, week);
                }
            }
            currentWeekStart = currentWeekStart.plusWeeks(1);
        }
    }

    private VBox createEmptyCell(LocalDate date) {
        VBox cell = new VBox(3);
        cell.getStyleClass().add("calendar-cell");
        cell.getStyleClass().add("empty-menu");
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("d MMMM EEEE", new Locale("tr"));
        Label dateLabel = new Label(date.format(formatter));
        dateLabel.getStyleClass().add("date-label");
        dateLabel.setWrapText(true);
        dateLabel.setMaxWidth(220);
        Label emptyLabel = new Label("Menü Yok");
        emptyLabel.setStyle("-fx-font-style: italic; -fx-text-fill: #adb5bd;");
        emptyLabel.setWrapText(true);
        emptyLabel.setMaxWidth(220);
        emptyLabel.getStyleClass().add("food-label");
        cell.getChildren().addAll(dateLabel, emptyLabel);
        return cell;
    }

    private VBox createCalendarCell(Menu m) {
        VBox cell = new VBox(5);
        cell.getStyleClass().add("calendar-cell");
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("d MMMM EEEE", new Locale("tr"));
        Label dateLabel = new Label(m.getTarih().format(formatter));
        dateLabel.getStyleClass().add("date-label");
        dateLabel.setWrapText(true);
        dateLabel.setMaxWidth(220);
        cell.getChildren().add(dateLabel);

        if (m.isTatilMi()) {
            cell.getStyleClass().add("holiday-cell");
            Label holidayLabel = new Label("Resmi Tatil");
            holidayLabel.getStyleClass().add("holiday-label");
            holidayLabel.setWrapText(true);
            holidayLabel.setMaxWidth(220);
            cell.getChildren().add(holidayLabel);
        } else if (m.getAnaYemek() == null && m.getCorba() == null && m.getYanYemek() == null && m.getTatli() == null && m.getDiger() == null) {
            cell.getStyleClass().add("empty-menu");
            Label emptyLabel = new Label("Menü Yok");
            emptyLabel.setStyle("-fx-font-style: italic; -fx-text-fill: #adb5bd;");
            emptyLabel.setWrapText(true);
            emptyLabel.setMaxWidth(220);
            emptyLabel.getStyleClass().add("food-label");
            cell.getChildren().add(emptyLabel);
        } else {
            cell.getStyleClass().add("has-menu");

            if (m.getAnaYemek() != null) {
                Label mainDishLabel = new Label("Ana Yemek: " + m.getAnaYemekAdi());
                mainDishLabel.setWrapText(true);
                mainDishLabel.setMaxWidth(220);
                mainDishLabel.getStyleClass().addAll("food-label", "food-label-wrap");
                cell.getChildren().add(mainDishLabel);
            }

            if (m.getCorba() != null) {
                Label soupLabel = new Label("Çorba: " + m.getCorbaAdi());
                soupLabel.setWrapText(true);
                soupLabel.setMaxWidth(220);
                soupLabel.getStyleClass().addAll("food-label", "soup-label");
                cell.getChildren().add(soupLabel);
            }

            if (m.getYanYemek() != null) {
                Label sideDishLabel = new Label("Yan Yemek: " + m.getYanYemekAdi());
                sideDishLabel.setWrapText(true);
                sideDishLabel.setMaxWidth(220);
                sideDishLabel.getStyleClass().addAll("food-label", "side-label");
                cell.getChildren().add(sideDishLabel);
            }

            if (m.getTatli() != null) {
                Label dessertLabel = new Label("Tatlı: " + m.getTatliAdi());
                dessertLabel.setWrapText(true);
                dessertLabel.setMaxWidth(220);
                dessertLabel.getStyleClass().addAll("food-label", "dessert-label");
                cell.getChildren().add(dessertLabel);
            }

            if (m.getDiger() != null) {
                Label digerLabel = new Label("Diğer: " + m.getDigerAdi());
                digerLabel.setWrapText(true);
                digerLabel.setMaxWidth(220);
                digerLabel.getStyleClass().addAll("food-label", "diger-label");
                cell.getChildren().add(digerLabel);
            }

            int toplamKalori = m.getToplamKalori();
            Label calorieLabel = new Label("Toplam: " + toplamKalori + " kalori");
            calorieLabel.getStyleClass().add("calorie-label");
            calorieLabel.setWrapText(true);
            calorieLabel.setMaxWidth(220);
            cell.getChildren().add(calorieLabel);
        }

        cell.setOnMouseClicked(event -> {
            if (event.getClickCount() == 1) {
                handleCellClick(m);
            }
        });

        return cell;
    }

    private void showDigerYemekler(VBox cell, Menu m) {
        if (m.getAnaYemek() != null && "Diğer".equals(m.getAnaYemek().getKategori())) {
            Label digerLabel = new Label("Diğer: " + m.getAnaYemekAdi());
            digerLabel.setWrapText(true);
            digerLabel.setMaxWidth(220);
            digerLabel.getStyleClass().addAll("food-label", "diger-label");
            cell.getChildren().add(digerLabel);
        }
        if (m.getCorba() != null && "Diğer".equals(m.getCorba().getKategori())) {
            Label digerLabel = new Label("Diğer: " + m.getCorbaAdi());
            digerLabel.setWrapText(true);
            digerLabel.setMaxWidth(220);
            digerLabel.getStyleClass().addAll("food-label", "diger-label");
            cell.getChildren().add(digerLabel);
        }
        if (m.getYanYemek() != null && "Diğer".equals(m.getYanYemek().getKategori())) {
            Label digerLabel = new Label("Diğer: " + m.getYanYemekAdi());
            digerLabel.setWrapText(true);
            digerLabel.setMaxWidth(220);
            digerLabel.getStyleClass().addAll("food-label", "diger-label");
            cell.getChildren().add(digerLabel);
        }
        if (m.getTatli() != null && "Diğer".equals(m.getTatli().getKategori())) {
            Label digerLabel = new Label("Diğer: " + m.getTatliAdi());
            digerLabel.setWrapText(true);
            digerLabel.setMaxWidth(220);
            digerLabel.getStyleClass().addAll("food-label", "diger-label");
            cell.getChildren().add(digerLabel);
        }
    }

    private void handleCellClick(Menu menu) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/yemekplani/MenuEditDialog.fxml"));
            DialogPane dialogPane = loader.load();
            dialogPane.getStylesheets().add(getClass().getResource("/com/example/yemekplani/modern-theme.css").toExternalForm());

            MenuEditDialogController controller = loader.getController();
            controller.setMenu(menu);

            Dialog<Menu> dialog = new Dialog<>();
            dialog.setDialogPane(dialogPane);
            dialog.setTitle("Menüyü Düzenle");
            dialog.setHeaderText(menu.getTarih().format(DateTimeFormatter.ofPattern("d MMMM EEEE", new Locale("tr"))) + " Menüsünü Düzenle");

            ButtonType saveButtonType = new ButtonType("Kaydet", ButtonBar.ButtonData.OK_DONE);
            ButtonType cancelButtonType = new ButtonType("İptal", ButtonBar.ButtonData.CANCEL_CLOSE);
            dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, cancelButtonType);

            dialog.setResultConverter(dialogButton -> {
                if (dialogButton == saveButtonType) {
                    return controller.getUpdatedMenu();
                }
                return null;
            });

            Optional<Menu> result = dialog.showAndWait();
            result.ifPresent(updatedMenu -> {
                for (int i = 0; i < this.plan.size(); i++) {
                    if (this.plan.get(i).getTarih().equals(updatedMenu.getTarih())) {
                        this.plan.set(i, updatedMenu);
                        break;
                    }
                }

                updateCalendarCell(updatedMenu);
            });
        } catch (IOException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Düzenleme penceresi açılamadı: " + e.getMessage());
        }
    }

    private void updateCalendarCell(Menu updatedMenu) {
        LocalDate date = updatedMenu.getTarih();
        int column = date.getDayOfWeek().getValue() - 1;
        LocalDate weekStart = date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        int row = (int) ChronoUnit.WEEKS.between(gridStartDate, weekStart);

        Node oldNode = getNodeByRowColumnIndex(calendarGrid, column, row);
        if (oldNode != null) {
            calendarGrid.getChildren().remove(oldNode);
        }

        VBox newCell = createCalendarCell(updatedMenu);
        calendarGrid.add(newCell, column, row);

        new MenuDAO().updateTatilDurumu(updatedMenu.getMenuId(), updatedMenu.isTatilMi());
    }

    @FXML
    private void generatePDF() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("PDF Kaydet");
        fileChooser.getExtensionFilters().add(new ExtensionFilter("PDF Dosyaları", "*.pdf"));
        File file = fileChooser.showSaveDialog(((Node) calendarGrid).getScene().getWindow());

        if (file != null) {
            File tempFile = null;
            try {
                SnapshotParameters params = new SnapshotParameters();
                params.setFill(javafx.scene.paint.Color.WHITE);
                double scale = 2.5;
                params.setTransform(Transform.scale(scale, scale));
                WritableImage snapshot = calendarGrid.snapshot(params, null);
                BufferedImage gridImage = SwingFXUtils.fromFXImage(snapshot, null);

                int titleHeight = 300;
                BufferedImage titleImage = new BufferedImage(gridImage.getWidth(), titleHeight, BufferedImage.TYPE_INT_RGB);
                Graphics2D g2d = titleImage.createGraphics();
                g2d.setColor(java.awt.Color.WHITE);
                g2d.fillRect(0, 0, titleImage.getWidth(), titleImage.getHeight());
                g2d.setColor(java.awt.Color.BLACK);
                g2d.setFont(new Font("Arial Unicode MS", Font.BOLD, 72));
                FontMetrics fm = g2d.getFontMetrics();
                String titleText = "Aylık Yemek Planı";
                int titleWidth = fm.stringWidth(titleText);
                g2d.drawString(titleText, (titleImage.getWidth() - titleWidth) / 2, 80);

                g2d.setFont(new Font("Arial Unicode MS", Font.PLAIN, 48));
                DateTimeFormatter pdfFormatter = DateTimeFormatter.ofPattern("d MMMM yyyy", new Locale("tr"));
                LocalDate startDate = startDatePicker.getValue();
                LocalDate endDate = endDatePicker.getValue();
                String dateText = startDate.format(pdfFormatter) + " - " + endDate.format(pdfFormatter);
                FontMetrics dateFontMetrics = g2d.getFontMetrics();
                int dateWidth = dateFontMetrics.stringWidth(dateText);
                g2d.drawString(dateText, (titleImage.getWidth() - dateWidth) / 2, 160);
                g2d.dispose();

                BufferedImage combinedImage = new BufferedImage(
                        gridImage.getWidth(),
                        gridImage.getHeight() + titleHeight,
                        BufferedImage.TYPE_INT_RGB
                );

                Graphics2D g2dCombined = combinedImage.createGraphics();
                g2dCombined.setColor(java.awt.Color.WHITE);
                g2dCombined.fillRect(0, 0, combinedImage.getWidth(), combinedImage.getHeight());
                g2dCombined.drawImage(titleImage, 0, 0, null);
                g2dCombined.drawImage(gridImage, 0, titleHeight, null);
                g2dCombined.dispose();

                int width = combinedImage.getWidth();
                int height = combinedImage.getHeight();
                BufferedImage rotatedImage = new BufferedImage(height, width, BufferedImage.TYPE_INT_RGB);
                Graphics2D g2dRotated = rotatedImage.createGraphics();
                g2dRotated.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2dRotated.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                g2dRotated.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                g2dRotated.setColor(java.awt.Color.WHITE);
                g2dRotated.fillRect(0, 0, rotatedImage.getWidth(), rotatedImage.getHeight());
                g2dRotated.translate(height / 2.0, width / 2.0);
                g2dRotated.rotate(Math.PI / 2);
                g2dRotated.translate(-width / 2.0, -height / 2.0);
                g2dRotated.drawImage(combinedImage, 0, 0, null);
                g2dRotated.dispose();

                tempFile = File.createTempFile("calendar_rotated", ".png");
                ImageIO.write(rotatedImage, "png", tempFile);

                try (PDDocument document = new PDDocument()) {
                    PDPage page = new PDPage(PDRectangle.A4);
                    document.addPage(page);

                    try (PDPageContentStream contentStream = new PDPageContentStream(document, page)) {
                        float pageWidth = page.getMediaBox().getWidth();
                        float pageHeight = page.getMediaBox().getHeight();
                        PDImageXObject pdImage = PDImageXObject.createFromFile(tempFile.getAbsolutePath(), document);
                        float imageWidth = pdImage.getWidth();
                        float imageHeight = pdImage.getHeight();
                        float margin = 5;
                        float availableWidth = pageWidth - 2 * margin;
                        float availableHeight = pageHeight - 2 * margin;
                        float scaleFactor = Math.min(availableWidth / imageWidth, availableHeight / imageHeight);
                        float x = (pageWidth - imageWidth * scaleFactor) / 2;
                        float y = (pageHeight - imageHeight * scaleFactor) / 2;
                        contentStream.drawImage(pdImage, x, y,
                                imageWidth * scaleFactor, imageHeight * scaleFactor);
                    }

                    document.save(file);

                    Alert alert = new Alert(Alert.AlertType.INFORMATION);
                    alert.setTitle("Başarılı");
                    alert.setHeaderText("PDF oluşturuldu");
                    alert.setContentText("PDF başarıyla kaydedildi: " + file.getAbsolutePath());
                    alert.showAndWait();
                }
            } catch (Exception e) {
                e.printStackTrace();
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Hata");
                alert.setHeaderText("PDF oluşturulamadı");
                alert.setContentText("PDF oluşturulurken bir hata oluştu: " + e.getMessage());
                alert.showAndWait();
            } finally {
                if (tempFile != null && tempFile.exists()) {
                    tempFile.delete();
                }
            }
        }
    }

    private Node getNodeByRowColumnIndex(GridPane gridPane, int col, int row) {
        for (Node node : gridPane.getChildren()) {
            if (GridPane.getRowIndex(node) == row && GridPane.getColumnIndex(node) == col) {
                return node;
            }
        }
        return null;
    }
}


