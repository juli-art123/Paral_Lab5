package ua.edu.nuos.paral_lab5.client;

import javafx.application.Platform;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import ua.edu.nuos.paral_lab5.shared.Request;
import ua.edu.nuos.paral_lab5.shared.dto.AvgTemperatureByRegionAreaDTO;
import ua.edu.nuos.paral_lab5.shared.dto.RegionDTO;
import ua.edu.nuos.paral_lab5.shared.dto.ResidentTypeDTO;
import ua.edu.nuos.paral_lab5.shared.dto.WeatherDTO;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class WeatherAlerts {
    public record WeatherForm(
            LocalDate date,
            int temperature,
            String precipitation,
            Integer regionId
    ) {}

    public record RegionForm(
            String name,
            double area,
            Integer residentTypeId
    ) {}

    public record ResidentTypeForm(String name, String language) {}

    public record WeatherDialog(
            Dialog<ButtonType> dialog,
            DatePicker datePicker,
            TextField temperatureField,
            TextField precipitationField,
            ComboBox<RegionDTO> regionComboBox,
            Button addRegionButton,
            ButtonType saveButton
    ) {
        public Optional<WeatherForm> showAndWait() {
            return dialog.showAndWait()
                    .filter(result -> result == saveButton)
                    .map(result -> new WeatherForm(
                            datePicker.getValue(),
                            Integer.parseInt(temperatureField.getText().trim()),
                            precipitationField.getText().trim(),
                            regionComboBox.getValue().id()
                    ));
        }
    }

    public record RegionDialog(
            Dialog<ButtonType> dialog,
            TextField nameField,
            TextField areaField,
            ComboBox<ResidentTypeDTO> residentTypeComboBox,
            Button addTypeButton,
            ButtonType saveButton
    ) {
        public Optional<RegionForm> showAndWait() {
            return dialog.showAndWait()
                    .filter(result -> result == saveButton)
                    .map(result -> new RegionForm(
                            nameField.getText().trim(),
                            Double.parseDouble(areaField.getText().trim().replace(',', '.')),
                            residentTypeComboBox.getValue().id()
                    ));
        }
    }

    public record ResidentTypeDialog(
            Dialog<ButtonType> dialog,
            TextField nameField,
            TextField languageField,
            ButtonType saveButton
    ) {
        public Optional<ResidentTypeForm> showAndWait() {
            return dialog.showAndWait()
                    .filter(result -> result == saveButton)
                    .map(result -> new ResidentTypeForm(
                            nameField.getText().trim(),
                            languageField.getText().trim()
                    ));
        }
    }

    public static boolean confirmDeletion(int count) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Підтвердження видалення");
        alert.setHeaderText("Видалити обрані записи (" + count + ")?");
        return alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK;
    }

    public static WeatherDialog createSaveWeatherDialog(
            String title,
            String header,
            String buttonText,
            WeatherDTO initialWeather,
            ObservableList<RegionDTO> regions) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(title);
        dialog.setHeaderText(header);
        ButtonType saveButton = new ButtonType(buttonText, ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButton, ButtonType.CANCEL);

        DatePicker datePicker = new DatePicker(initialWeather == null ? LocalDate.now() : initialWeather.date());
        TextField temperatureField = new TextField();
        temperatureField.setPromptText("Температура, °C");
        TextField precipitationField = new TextField();
        precipitationField.setPromptText("Наприклад, дощ");
        if (initialWeather != null) {
            temperatureField.setText(String.valueOf(initialWeather.temperature()));
            precipitationField.setText(initialWeather.precipitation());
        }
        ComboBox<RegionDTO> regionComboBox = new ComboBox<>(regions);
        regionComboBox.setPromptText("Оберіть регіон");
        regionComboBox.setMaxWidth(Double.MAX_VALUE);
        if (initialWeather != null) {
            regions.stream()
                    .filter(region ->
                            region.name().equals(initialWeather.regionName()))
                    .findFirst()
                    .ifPresent(regionComboBox::setValue);
        }

        Button addRegionButton = new Button("Додати регіон");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(12);
        grid.setPadding(new Insets(15));
        grid.addRow(0, new Label("Дата:"), datePicker);
        grid.addRow(1, new Label("Температура:"), temperatureField);
        grid.addRow(2, new Label("Опади:"), precipitationField);
        grid.addRow(3, new Label("Регіон:"), regionComboBox);
        grid.add(addRegionButton, 1, 4);
        dialog.getDialogPane().setContent(grid);

        Button saveDialogButton = (Button) dialog.getDialogPane().lookupButton(saveButton);
        saveDialogButton.addEventFilter(javafx.event.ActionEvent.ACTION, event -> {
                    String temperature = temperatureField.getText().trim();
                    if (datePicker.getValue() == null
                        || regionComboBox.getValue() == null
                        || temperature.isEmpty()
                        || precipitationField.getText().isBlank()) {
                            showMessage(Alert.AlertType.WARNING, "Заповніть усі поля");
                            event.consume();
                            return;
                    }
                    try {
                        Integer.parseInt(temperature);
                    } catch (NumberFormatException e) {
                        showMessage(Alert.AlertType.WARNING, "Температура повинна бути цілим числом");
                        event.consume();
                    }
                }
        );
        return new WeatherDialog(
                dialog,
                datePicker,
                temperatureField,
                precipitationField,
                regionComboBox,
                addRegionButton,
                saveButton
        );
    }

    public static RegionDialog createAddRegionDialog(ObservableList<ResidentTypeDTO> residentTypes) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Додавання регіону");
        dialog.setHeaderText("Введіть інформацію про регіон");
        ButtonType saveButton = new ButtonType("Додати", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButton, ButtonType.CANCEL);

        TextField nameField = new TextField();
        nameField.setPromptText("Назва регіону");
        TextField areaField = new TextField();
        areaField.setPromptText("Площа");
        ComboBox<ResidentTypeDTO> residentTypeComboBox = new ComboBox<>(residentTypes);
        residentTypeComboBox.setPromptText("Тип жителів");
        residentTypeComboBox.setMaxWidth(Double.MAX_VALUE);

        Button addTypeButton = new Button("Додати тип жителів");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(12);
        grid.setPadding(new Insets(15));
        grid.addRow(0, new Label("Назва:"), nameField);
        grid.addRow(1, new Label("Площа:"), areaField);
        grid.addRow(2, new Label("Тип жителів:"), residentTypeComboBox);
        grid.add(addTypeButton, 1, 3);
        dialog.getDialogPane().setContent(grid);

        Button saveDialogButton = (Button) dialog.getDialogPane().lookupButton(saveButton);
        saveDialogButton.addEventFilter(javafx.event.ActionEvent.ACTION, event -> {
                    if (nameField.getText().isBlank()
                        || areaField.getText().isBlank()
                        || residentTypeComboBox.getValue() == null) {
                            showMessage(Alert.AlertType.WARNING, "Заповніть усі поля");
                            event.consume();
                            return;
                    }
                    try {
                        double area = Double.parseDouble(areaField.getText().trim().replace(',', '.'));
                        if (area <= 0) {
                            throw new NumberFormatException();
                        }
                    } catch (NumberFormatException e) {
                        showMessage(Alert.AlertType.WARNING, "Площа повинна бути додатним числом");
                        event.consume();
                    }
                }
        );
        return new RegionDialog(
                dialog,
                nameField,
                areaField,
                residentTypeComboBox,
                addTypeButton,
                saveButton
        );
    }

    public static ResidentTypeDialog createAddResidentTypeDialog() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Додавання типу жителів");
        dialog.setHeaderText("Введіть інформацію про тип жителів");
        ButtonType saveButton = new ButtonType("Додати", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButton, ButtonType.CANCEL);

        TextField nameField = new TextField();
        nameField.setPromptText("Назва типу");
        TextField languageField = new TextField();
        languageField.setPromptText("Мова");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(12);
        grid.setPadding(new Insets(15));
        grid.addRow(0, new Label("Назва:"), nameField);
        grid.addRow(1, new Label("Мова:"), languageField);
        dialog.getDialogPane().setContent(grid);

        Button saveDialogButton = (Button) dialog.getDialogPane().lookupButton(saveButton);
        saveDialogButton.addEventFilter(javafx.event.ActionEvent.ACTION, event -> {
                    if (nameField.getText().isBlank() || languageField.getText().isBlank()) {
                        showMessage(Alert.AlertType.WARNING, "Заповніть усі поля");
                        event.consume();
                    }
                }
        );
        return new ResidentTypeDialog(
                dialog,
                nameField,
                languageField,
                saveButton
        );
    }

    public static Optional<Request> showQueryDialog() {
        ChoiceDialog<Request> dialog = new ChoiceDialog<>(Request.WEATHER_REGION, List.of(
                Request.WEATHER_REGION,
                Request.SNOW_AND_TEMPERATURE_REGION,
                Request.LAST_WEEK_REGION_LANGUAGE,
                Request.LAST_WEEK_AVG_TEMPERATURE_REGION_AREA
        ));
        dialog.setTitle("Запити до бази даних");
        dialog.setHeaderText("Оберіть потрібний запит");
        dialog.setContentText("Тип запиту:");
        return dialog.showAndWait();
    }

    public static void showAvgTemperatureByRegionArea(
            List<AvgTemperatureByRegionAreaDTO> avgTemperatureList,
            double area) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Середня температура");
        alert.setHeaderText("Середня температура за минулий тиждень у регіонах, площа яких більше заданої");

        TableView<AvgTemperatureByRegionAreaDTO> table = new TableView<>();
        TableColumn<AvgTemperatureByRegionAreaDTO, String> regionColumn = new TableColumn<>("Регіон");
        regionColumn.setCellValueFactory(
                cell -> new SimpleStringProperty(cell.getValue().regionName())
        );
        TableColumn<AvgTemperatureByRegionAreaDTO, Number> areaColumn = new TableColumn<>("Площа");
        areaColumn.setCellValueFactory(
                cell -> new SimpleDoubleProperty(cell.getValue().area())
        );
        TableColumn<AvgTemperatureByRegionAreaDTO, Number> temperatureColumn = new TableColumn<>("Середня температура");
        temperatureColumn.setCellValueFactory(
                cell -> new SimpleDoubleProperty(cell.getValue().avgTemperature())
        );
        temperatureColumn.setCellFactory(column ->
                new TableCell<>() {
                @Override
                protected void updateItem(Number value, boolean empty) {
                super.updateItem(value, empty);
                setText(empty || value == null ? null : String.format("%.2f°C", value.doubleValue()));
            }
        });

        table.getColumns().addAll(regionColumn, areaColumn, temperatureColumn);
        table.getItems().setAll(avgTemperatureList);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        Label areaLabel = new Label("Площа: " + area + " км²");
        VBox content = new VBox(10, areaLabel, table);
        alert.getDialogPane().setContent(content);
        alert.showAndWait();
    }

    public static Optional<String> showTextInput(String title, String contentText) {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle(title);
        dialog.setHeaderText(null);
        dialog.setContentText(contentText);
        return dialog.showAndWait().map(String::trim).filter(s -> !s.isEmpty());
    }

    public static Optional<Integer> showNegativeIntegerInput(String title, String contentText) {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle(title);
        dialog.setHeaderText(null);
        dialog.setContentText(contentText);
        return dialog.showAndWait().flatMap(value -> {
            try {
                int n = Integer.parseInt(value.trim());
                if (n >= 0) {
                    showMessage(Alert.AlertType.WARNING, "Введіть від'ємне число");
                    return Optional.empty();
                }
                return Optional.of(n);
            } catch (NumberFormatException e) {
                showError(e, "Помилка", "Введіть ціле від'ємне число");
                return Optional.empty();
            }
        });
    }

    public static Optional<Double> showPositiveDoubleInput(String title, String contentText) {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle(title);
        dialog.setHeaderText(null);
        dialog.setContentText(contentText);
        return dialog.showAndWait().flatMap(value -> {
            try {
                double n = Double.parseDouble(value.trim().replace(",", "."));
                if (n < 0) {
                    showMessage(Alert.AlertType.WARNING, "Введіть додатне число");
                    return Optional.empty();
                }
                return Optional.of(n);
            } catch (NumberFormatException e) {
                showError(e, "Помилка", "Введіть число");
                return Optional.empty();
            }
        });
    }

    private static void showMessage(Alert.AlertType type, String message) {
        Alert alert = new Alert(type);
        alert.setTitle("Повідомлення");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static void showError(Throwable error) {
        showError(error, "Повідомлення", null);
    }

    public static void showError(Throwable error, String title, String header) {
        Throwable cause = error;
        while (cause.getCause() != null) {
            cause = cause.getCause();
        }
        Throwable finalCause = cause;
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle(title);
            alert.setHeaderText(header);
            alert.setContentText(finalCause.getMessage());
            alert.showAndWait();
        });
    }
}