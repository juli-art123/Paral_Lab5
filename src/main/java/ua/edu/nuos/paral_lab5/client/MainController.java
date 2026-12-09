package ua.edu.nuos.paral_lab5.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import javafx.application.Platform;
import javafx.beans.binding.Bindings;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.CheckBoxTableCell;
import ua.edu.nuos.paral_lab5.shared.Request;
import ua.edu.nuos.paral_lab5.shared.adapter.AvgTemperatureByRegionAreaDTOAdapter;
import ua.edu.nuos.paral_lab5.shared.adapter.RegionDTOAdapter;
import ua.edu.nuos.paral_lab5.shared.adapter.ResidentTypeDTOAdapter;
import ua.edu.nuos.paral_lab5.shared.adapter.WeatherDTOAdapter;
import ua.edu.nuos.paral_lab5.shared.dto.AvgTemperatureByRegionAreaDTO;
import ua.edu.nuos.paral_lab5.shared.dto.RegionDTO;
import ua.edu.nuos.paral_lab5.shared.dto.ResidentTypeDTO;
import ua.edu.nuos.paral_lab5.shared.dto.WeatherDTO;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainController {
    @FXML
    private Button deleteButton;
    @FXML
    private Button editButton;
    @FXML
    private TableView<WeatherDTO> weatherTable;
    @FXML
    private TableColumn<WeatherDTO, Boolean> selectColumn;
    @FXML
    private TableColumn<WeatherDTO, String> regionColumn;
    @FXML
    private TableColumn<WeatherDTO, LocalDate> dateColumn;
    @FXML
    private TableColumn<WeatherDTO, Integer> temperatureColumn;
    @FXML
    private TableColumn<WeatherDTO, String> precipitationColumn;

    private final Map<Integer, BooleanProperty> selectionProperties = new HashMap<>();
    private final ObservableList<Integer> selectedWeatherIDs = FXCollections.observableArrayList();
    private final ObservableList<WeatherDTO> currentWeather = FXCollections.observableArrayList();

    private record AddWeatherData(
            ObservableList<RegionDTO> regions,
            ObservableList<ResidentTypeDTO> residentTypes
    ) {}

    private Client client;
    private final String host = "localhost";
    private final int port = 8080;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    private CompletableFuture<JsonObject> executeRequest(Request operation, JsonObject params) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                if (client == null) {
                    client = new Client(host, port);
                }
                return client.sendRequest(operation, params);
            } catch (Exception e) {
                throw new CompletionException(e);
            }
        }, executor);
    }

    public void initialize() {
        setWeatherTable();
        weatherTable.setItems(currentWeather);
        deleteButton.disableProperty().bind(Bindings.isEmpty(selectedWeatherIDs));
        editButton.disableProperty().bind(Bindings.size(selectedWeatherIDs).isNotEqualTo(1));
        restoreTable();
    }

    private void setWeatherTable() {
        selectColumn.setCellValueFactory(cell -> {
            Integer id = cell.getValue().id();
            return selectionProperties.computeIfAbsent(id, key -> {
                BooleanProperty selected = new SimpleBooleanProperty(false);
                selected.addListener((observable, oldValue, newValue) -> {
                    if (newValue) {
                        if (!selectedWeatherIDs.contains(key)) {
                            selectedWeatherIDs.add(key);
                        }
                    } else {
                        selectedWeatherIDs.remove(key);
                    }
                });
                return selected;
            });
        });
        selectColumn.setCellFactory(CheckBoxTableCell.forTableColumn(selectColumn));
        regionColumn.setCellValueFactory(
                cell -> new SimpleStringProperty(cell.getValue().regionName())
        );
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");
        dateColumn.setCellValueFactory(
                cell -> new SimpleObjectProperty<>(cell.getValue().date())
        );
        dateColumn.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                setText(empty || date == null ? null : date.format(formatter));
            }
        });
        temperatureColumn.setCellValueFactory(
                cell -> new SimpleObjectProperty<>(cell.getValue().temperature())
        );
        temperatureColumn.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(Integer temperature, boolean empty) {
                super.updateItem(temperature, empty);
                setText(empty || temperature == null ? null : temperature + "°C");
            }
        });
        precipitationColumn.setCellValueFactory(
                cell -> new SimpleStringProperty(cell.getValue().precipitation())
        );
    }

    public void restoreTable() {
        executeRequest(Request.ALL_WEATHER, new JsonObject()).thenAccept(response -> {
            List<WeatherDTO> weatherList = WeatherDTOAdapter.fromJson(response.getAsJsonArray("data"));
            Set<Integer> weatherIds = new HashSet<>();
            weatherList.forEach(weather -> weatherIds.add(weather.id()));
            Platform.runLater(() -> {
                clearSelection();
                currentWeather.setAll(weatherList);
                selectionProperties.keySet().retainAll(weatherIds);
            });
        }).exceptionally(error -> {
            Platform.runLater(() -> WeatherAlerts.showError(
                    error, "Помилка завантаження", "Не вдалося завантажити дані"
            ));
            return null;
        });
    }

    private void clearSelection() {
        selectionProperties.values().forEach(property -> property.set(false));
    }

    public void shutdown() {
        executor.shutdown();
        try {
            if (client != null) {
                client.close();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void addWeather() {
        showWeatherDialog(null);
    }

    private void showWeatherDialog(WeatherDTO weatherToEdit) {
        CompletableFuture<JsonObject> regionsRequest = executeRequest(Request.ALL_REGIONS, new JsonObject());
        CompletableFuture<JsonObject> typesRequest = executeRequest(Request.ALL_RESIDENT_TYPES, new JsonObject());
        regionsRequest.thenCombine(typesRequest, (regionsResponse, typesResponse) -> {
            ObservableList<RegionDTO> regions = FXCollections.observableArrayList(
                            RegionDTOAdapter.fromJson(regionsResponse.getAsJsonArray("data")));
            ObservableList<ResidentTypeDTO> residentTypes = FXCollections.observableArrayList(
                            ResidentTypeDTOAdapter.fromJson(typesResponse.getAsJsonArray("data")));
            return new AddWeatherData(regions, residentTypes);
        }).thenAccept(data -> Platform.runLater(() -> {
            boolean editing = weatherToEdit != null;
            WeatherAlerts.WeatherDialog weatherDialog =
                    WeatherAlerts.createSaveWeatherDialog(
                            editing ? "Редагування запису" : "Додавання запису",
                            editing ? "Змініть інформацію про погоду" : "Введіть інформацію про погоду",
                            editing ? "Зберегти" : "Додати",
                            weatherToEdit,
                            data.regions()
                    );
            weatherDialog.addRegionButton().setOnAction(event ->
                    addRegion(data.regions(), data.residentTypes(), weatherDialog.regionComboBox())
            );
            weatherDialog.showAndWait().ifPresent(form ->
                    saveWeather(
                            editing ? Request.UPDATE_WEATHER : Request.ADD_WEATHER,
                            editing ? weatherToEdit.id() : null,
                            form
                    )
            );
        })).exceptionally(error -> {
                Platform.runLater(() -> WeatherAlerts.showError(error));
                return null;
        });
    }

    public void addRegion(
            ObservableList<RegionDTO> regions,
            ObservableList<ResidentTypeDTO> residentTypes,
            ComboBox<RegionDTO> regionComboBox) {
        WeatherAlerts.RegionDialog regionDialog = WeatherAlerts.createAddRegionDialog(residentTypes);
        regionDialog.addTypeButton().setOnAction(event ->
                addResidentType(residentTypes, regionDialog.residentTypeComboBox())
        );
        regionDialog.showAndWait().ifPresent(form ->
                saveRegion(regions, regionComboBox, form)
        );
    }

    public void addResidentType(
            ObservableList<ResidentTypeDTO> residentTypes,
            ComboBox<ResidentTypeDTO> residentTypeComboBox) {
        WeatherAlerts.ResidentTypeDialog residentTypeDialog = WeatherAlerts.createAddResidentTypeDialog();
        residentTypeDialog.showAndWait().ifPresent(form ->
                saveResidentType(residentTypes, residentTypeComboBox, form)
        );
    }

    public void editWeather() {
        if (selectedWeatherIDs.size() != 1) {
            return;
        }
        Integer selectedId = selectedWeatherIDs.getFirst();
        WeatherDTO selectedWeather = currentWeather.stream()
                .filter(weather -> weather.id().equals(selectedId))
                .findFirst()
                .orElse(null);
        if (selectedWeather == null) {
            return;
        }
        showWeatherDialog(selectedWeather);
    }

    public void deleteSelectedWeather() {
        if (!WeatherAlerts.confirmDeletion(selectedWeatherIDs.size())) {
            return;
        }
        List<Integer> idsToDelete = new ArrayList<>(selectedWeatherIDs);
        JsonArray ids = new JsonArray();
        idsToDelete.forEach(ids::add);
        JsonObject params = new JsonObject();
        params.add("ids", ids);
        executeRequest(Request.DELETE_WEATHER, params)
                .thenAccept(response -> Platform.runLater(() -> {
                    currentWeather.removeIf(weather -> idsToDelete.contains(weather.id()));
                    idsToDelete.forEach(selectionProperties::remove);
                    selectedWeatherIDs.removeAll(idsToDelete);
                })
        ).exceptionally(error -> {
            Platform.runLater(() -> WeatherAlerts.showError(
                    error, "Помилка видалення", "Не вдалося видалити записи"
            ));
            return null;
        });
    }

    public void executeQueries() {
        Optional<Request> query = WeatherAlerts.showQueryDialog();
        if (query.isEmpty()) {
            return;
        }
        JsonObject params = new JsonObject();
        Request operation;
        switch (query.get()) {
            case WEATHER_REGION -> {
                Optional<String> region = WeatherAlerts.showTextInput("Регіон", "Введіть назву регіону");
                if (region.isEmpty()) {
                    return;
                }
                operation = Request.WEATHER_REGION;
                params.addProperty("regionName", region.get());
            }
            case SNOW_AND_TEMPERATURE_REGION -> {
                Optional<String> region = WeatherAlerts.showTextInput("Регіон", "Введіть назву регіону");
                if (region.isEmpty()) {
                    return;
                }
                Optional<Integer> temperature = WeatherAlerts.showNegativeIntegerInput(
                        "Температура", "Введіть температуру (нижче 0°C)"
                );
                if (temperature.isEmpty()) {
                    return;
                }
                operation = Request.SNOW_AND_TEMPERATURE_REGION;
                params.addProperty("regionName", region.get());
                params.addProperty("temperature", temperature.get());
            }
            case LAST_WEEK_REGION_LANGUAGE -> {
                Optional<String> language = WeatherAlerts.showTextInput(
                        "Мова", "Введіть мову, якою спілкуються жителі регіону"
                );
                if (language.isEmpty()) {
                    return;
                }
                operation = Request.LAST_WEEK_REGION_LANGUAGE;
                params.addProperty("language", language.get());
            }
            case LAST_WEEK_AVG_TEMPERATURE_REGION_AREA -> {
                Optional<Double> area = WeatherAlerts.showPositiveDoubleInput(
                        "Площа регіону", "Введіть мінімальне значення площі для пошуку"
                );
                if (area.isEmpty()) {
                    return;
                }
                operation = Request.LAST_WEEK_AVG_TEMPERATURE_REGION_AREA;
                params.addProperty("area", area.get());
            }
            default -> {
                return;
            }
        }
            executeRequest(operation, params)
                    .thenAccept(response -> {
                        JsonArray data = response.getAsJsonArray("data");
                        if (operation == Request.LAST_WEEK_AVG_TEMPERATURE_REGION_AREA) {
                            List<AvgTemperatureByRegionAreaDTO> res = AvgTemperatureByRegionAreaDTOAdapter.fromJson(data);
                            Platform.runLater(() ->
                                WeatherAlerts.showAvgTemperatureByRegionArea(res, params.get("area").getAsDouble())
                            );
                        } else {
                            List<WeatherDTO> res = WeatherDTOAdapter.fromJson(data);
                            Set<Integer> weatherIds = new HashSet<>();
                            res.forEach(weather -> weatherIds.add(weather.id()));
                            Platform.runLater(() -> {
                                clearSelection();
                                currentWeather.setAll(res);
                                selectionProperties.keySet().retainAll(weatherIds);
                            });
                        }
                    }).exceptionally(error -> {
                        Platform.runLater(() -> WeatherAlerts.showError(
                                error, "Помилка", "Не вдалося виконати запит")
                        );
                        return null;
                    });
    }

    private void saveWeather(Request operation, Integer id, WeatherAlerts.WeatherForm form) {
        JsonObject params = WeatherDTOAdapter.toJson(
                id,
                form.regionId(),
                form.date(),
                form.temperature(),
                form.precipitation()
        );
        executeRequest(operation, params)
                .thenAccept(response -> Platform.runLater(this::restoreTable))
                .exceptionally(error -> {
                    Platform.runLater(() -> WeatherAlerts.showError(error));
                    return null;
                });
    }

    private void saveRegion(
            ObservableList<RegionDTO> regions,
            ComboBox<RegionDTO> regionComboBox,
            WeatherAlerts.RegionForm form) {
        JsonObject params = RegionDTOAdapter.toJson(null, form.name(), form.area(), form.residentTypeId());
        executeRequest(Request.ADD_REGION, params)
                .thenAccept(response -> {
                    RegionDTO newRegion = RegionDTOAdapter.fromJson(response.getAsJsonObject("data"));
                    Platform.runLater(() -> {
                        regions.add(newRegion);
                        regionComboBox.setValue(newRegion);
                    });
                }).exceptionally(error -> {
                    Platform.runLater(() -> WeatherAlerts.showError(error));
                    return null;
                });
    }

    private void saveResidentType(
            ObservableList<ResidentTypeDTO> residentTypes,
            ComboBox<ResidentTypeDTO> residentTypeComboBox,
            WeatherAlerts.ResidentTypeForm form) {
        JsonObject params = ResidentTypeDTOAdapter.toJson(form.name(), form.language());
        executeRequest(Request.ADD_RESIDENT_TYPE, params)
                .thenAccept(response -> {
                        ResidentTypeDTO newResidentType = ResidentTypeDTOAdapter.fromJson(
                                response.getAsJsonObject("data")
                        );
                        Platform.runLater(() -> {
                            residentTypes.add(newResidentType);
                            residentTypeComboBox.setValue(newResidentType);
                        });
                }).exceptionally(error -> {
                    Platform.runLater(() -> WeatherAlerts.showError(error));
                    return null;
                });
    }
}
