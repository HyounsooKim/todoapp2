package com.todoapp2.ui;

import com.todoapp2.todo.DayMarker;
import com.todoapp2.todo.TodoItem;
import com.todoapp2.todo.TodoService;
import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.Map;

@Component
@Lazy
public class MainView {

    private final TodoService todoService;

    private final DatePicker datePicker = new DatePicker();
    private final ListView<TodoItem> listView = new ListView<>();

    private final TextField titleField = new TextField();
    private final TextArea detailsArea = new TextArea();
    private final CheckBox doneCheckBox = new CheckBox("완료");
    private final Button saveButton = new Button("Save");
    private final Button deleteButton = new Button("Delete");

    private Long selectedId;

    private final Map<YearMonth, Map<LocalDate, DayMarker>> markerCache = new HashMap<>();

    public MainView(TodoService todoService) {
        this.todoService = todoService;
    }

    public Parent createRoot() {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(12));

        root.setLeft(createCalendarPane());
        root.setCenter(createRightPane());
        BorderPane.setMargin(root.getCenter(), new Insets(0, 0, 0, 12));

        wireEvents();
        configureListCell();
        configureDatePickerMarkers();

        return root;
    }

    public void onShown() {
        LocalDate today = LocalDate.now();
        datePicker.setValue(today);
        loadListFor(today);
    }

    private Parent createCalendarPane() {
        VBox box = new VBox(8);
        Label label = new Label("Calendar");

        datePicker.setShowWeekNumbers(false);
        datePicker.setEditable(false);

        box.getChildren().addAll(label, datePicker);
        return box;
    }

    private Parent createRightPane() {
        SplitPane split = new SplitPane();
        split.setOrientation(Orientation.VERTICAL);

        VBox listBox = new VBox(8);
        Label listLabel = new Label("ToDos");
        VBox.setVgrow(listView, Priority.ALWAYS);
        listBox.getChildren().addAll(listLabel, listView);

        VBox detailsBox = new VBox(8);
        Label detailsLabel = new Label("Details");

        titleField.setPromptText("제목");
        detailsArea.setPromptText("상세 (멀티라인)");
        detailsArea.setWrapText(true);
        detailsArea.setPrefRowCount(8);

        HBox buttons = new HBox(8, saveButton, deleteButton);
        buttons.setAlignment(Pos.CENTER_LEFT);

        deleteButton.setDisable(true);

        detailsBox.getChildren().addAll(
                detailsLabel,
                new Label("Title"),
                titleField,
                new Label("Details"),
                detailsArea,
                doneCheckBox,
                buttons
        );

        split.getItems().addAll(listBox, detailsBox);
        split.setDividerPositions(0.55);
        return split;
    }

    private void wireEvents() {
        datePicker.valueProperty().addListener((obs, oldV, newV) -> {
            if (newV == null) {
                return;
            }
            clearSelectionAndEditor();
            loadListFor(newV);
        });

        listView.getSelectionModel().selectedItemProperty().addListener((obs, oldItem, newItem) -> {
            if (newItem == null) {
                clearSelectionAndEditor();
                return;
            }
            selectedId = newItem.getId();
            titleField.setText(nullToEmpty(newItem.getTitle()));
            detailsArea.setText(nullToEmpty(newItem.getDetails()));
            doneCheckBox.setSelected(newItem.isDone());
            deleteButton.setDisable(false);
        });

        saveButton.setOnAction(e -> onSave());
        deleteButton.setOnAction(e -> onDelete());

        titleField.textProperty().addListener((obs, oldV, newV) -> updateSaveButtonState());
        updateSaveButtonState();
    }

    private void onSave() {
        LocalDate date = datePicker.getValue();
        if (date == null) {
            return;
        }

        String title = nullToEmpty(titleField.getText()).trim();
        if (title.isBlank()) {
            return;
        }

        String details = nullToEmpty(detailsArea.getText());
        boolean done = doneCheckBox.isSelected();

        TodoItem saved = todoService.saveOrUpdate(selectedId, date, title, details, done);
        loadListFor(date);
        selectById(saved.getId());

        invalidateMonth(date);
        refreshMarkersIfShowing();
    }

    private void onDelete() {
        TodoItem selected = listView.getSelectionModel().getSelectedItem();
        if (selected == null || selected.getId() == null) {
            return;
        }

        LocalDate date = datePicker.getValue();
        todoService.delete(selected.getId());

        clearSelectionAndEditor();
        if (date != null) {
            loadListFor(date);
            invalidateMonth(date);
            refreshMarkersIfShowing();
        }
    }

    private void loadListFor(LocalDate date) {
        listView.getItems().setAll(todoService.getTodos(date));
    }

    private void selectById(Long id) {
        if (id == null) {
            return;
        }
        for (TodoItem item : listView.getItems()) {
            if (id.equals(item.getId())) {
                listView.getSelectionModel().select(item);
                listView.scrollTo(item);
                break;
            }
        }
    }

    private void clearSelectionAndEditor() {
        selectedId = null;
        listView.getSelectionModel().clearSelection();
        titleField.clear();
        detailsArea.clear();
        doneCheckBox.setSelected(false);
        deleteButton.setDisable(true);
        updateSaveButtonState();
    }

    private void updateSaveButtonState() {
        String title = titleField.getText();
        boolean disabled = (title == null) || title.trim().isEmpty() || (datePicker.getValue() == null);
        saveButton.setDisable(disabled);
    }

    private void configureListCell() {
        listView.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(TodoItem item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setTextFill(Color.BLACK);
                    return;
                }
                setText(item.getTitle());
                if (item.isDone()) {
                    setTextFill(Color.LIGHTGRAY);
                } else {
                    setTextFill(Color.BLACK);
                }
            }
        });
    }

    private void configureDatePickerMarkers() {
        datePicker.setDayCellFactory(dp -> new DateCell() {
            @Override
            public void updateItem(LocalDate item, boolean empty) {
                super.updateItem(item, empty);

                if (empty || item == null) {
                    setGraphic(null);
                    return;
                }

                YearMonth month = YearMonth.from(item);
                Map<LocalDate, DayMarker> monthMarkers = markerCache.computeIfAbsent(month, todoService::getMonthMarkers);
                DayMarker marker = monthMarkers.getOrDefault(item, DayMarker.NONE);

                if (marker == DayMarker.NONE) {
                    setGraphic(null);
                    return;
                }

                Circle circle = new Circle(4);
                circle.setFill(Color.TRANSPARENT);
                circle.setStroke(marker == DayMarker.INCOMPLETE ? Color.ORANGE : Color.GREEN);
                circle.setStrokeWidth(1.5);

                setGraphic(circle);
                setContentDisplay(ContentDisplay.BOTTOM);
                setAlignment(Pos.CENTER);
            }
        });
    }

    private void invalidateMonth(LocalDate date) {
        markerCache.remove(YearMonth.from(date));
    }

    private void refreshMarkersIfShowing() {
        if (!datePicker.isShowing()) {
            return;
        }
        datePicker.hide();
        datePicker.show();
    }

    private static String nullToEmpty(String s) {
        return s == null ? "" : s;
    }
}
