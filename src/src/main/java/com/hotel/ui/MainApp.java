package com.hotel.ui;

import com.hotel.logic.HotelManager;
import com.hotel.model.DeluxeRoom;
import com.hotel.model.Guest;
import com.hotel.model.Room;
import com.hotel.model.StandardRoom;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.control.Spinner;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.text.DecimalFormat;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class MainApp extends Application {
    private static final DecimalFormat MONEY = new DecimalFormat("'Rs. '##,##0.00");

    private final HotelManager hotelManager = new HotelManager();
    private final ObservableList<Room> roomItems = FXCollections.observableArrayList();

    private TableView<Room> roomTable;
    private Label totalRoomsValue;
    private Label occupiedRoomsValue;
    private Label availableRoomsValue;
    private Label selectedRoomTitle;
    private Label selectedRoomStatus;
    private Label selectedRoomGuest;
    private Label selectedRoomPrice;
    private Label selectedRoomHint;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        Scene scene = new Scene(createRoot(), 1280, 800);
        scene.getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());

        stage.setTitle("Hotel Management System");
        stage.setScene(scene);
        stage.setMinWidth(1140);
        stage.setMinHeight(720);
        stage.setOnCloseRequest(event -> {
            hotelManager.shutdown();
            Platform.exit();
        });

        refreshRooms();
        stage.show();
    }

    private BorderPane createRoot() {
        BorderPane root = new BorderPane();
        root.getStyleClass().add("app-root");

        root.setTop(createHeader());
        root.setCenter(createMainLayout());
        return root;
    }

    private Node createHeader() {
        HBox header = new HBox(18);
        header.getStyleClass().add("hero");
        header.setPadding(new Insets(22, 26, 22, 26));
        header.setAlignment(Pos.CENTER_LEFT);

        VBox titleBlock = new VBox(4);
        Label title = new Label("Hotel Management System");
        title.getStyleClass().add("hero-title");

        Label subtitle = new Label("Add rooms, manage bookings, and keep the property dashboard tidy.");
        subtitle.getStyleClass().add("hero-subtitle");
        titleBlock.getChildren().addAll(title, subtitle);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label liveBadge = new Label("Live data stored in rooms.dat");
        liveBadge.getStyleClass().add("status-badge");

        Button addRoomButton = new Button("Add Room");
        addRoomButton.getStyleClass().addAll("primary-button", "hero-button");
        addRoomButton.setOnAction(event -> showAddRoomDialog());

        header.getChildren().addAll(titleBlock, spacer, liveBadge, addRoomButton);
        return header;
    }

    private Node createMainLayout() {
        BorderPane content = new BorderPane();
        content.getStyleClass().add("content-shell");
        content.setPadding(new Insets(20));

        VBox left = new VBox(18);
        Node statsRow = createStatsRow();
        Node roomsCard = createRoomsCard();
        left.getChildren().addAll(statsRow, roomsCard);
        VBox.setVgrow(roomsCard, Priority.ALWAYS);

        VBox sidebar = new VBox(16);
        sidebar.getStyleClass().add("sidebar");
        sidebar.setPrefWidth(360);
        sidebar.setMinWidth(340);
        sidebar.getChildren().addAll(createActionsCard(), createSelectedRoomCard());

        ScrollPane sidebarScroll = new ScrollPane(sidebar);
        sidebarScroll.getStyleClass().add("sidebar-scroll");
        sidebarScroll.setFitToWidth(true);
        sidebarScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        sidebarScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        sidebarScroll.setPrefWidth(380);

        content.setCenter(left);
        content.setRight(sidebarScroll);
        return content;
    }

    private Node createStatsRow() {
        HBox row = new HBox(14);
        row.getChildren().addAll(
            metricCard("Total Rooms", totalRoomsValue = metricValue("0"), "All rooms in the system"),
            metricCard("Occupied", occupiedRoomsValue = metricValue("0"), "Rooms currently booked"),
            metricCard("Available", availableRoomsValue = metricValue("0"), "Rooms ready to book")
        );
        return row;
    }

    private Node metricCard(String labelText, Label valueLabel, String hintText) {
        VBox card = new VBox(6);
        card.getStyleClass().add("metric-card");
        card.setPadding(new Insets(18));
        HBox.setHgrow(card, Priority.ALWAYS);

        Label label = new Label(labelText);
        label.getStyleClass().add("metric-label");

        Label hint = new Label(hintText);
        hint.getStyleClass().add("metric-hint");

        valueLabel.getStyleClass().add("metric-value");
        card.getChildren().addAll(label, valueLabel, hint);
        return card;
    }

    private Label metricValue(String text) {
        Label label = new Label(text);
        label.setFont(Font.font("System", FontWeight.BOLD, 28));
        return label;
    }

    private Node createRoomsCard() {
        VBox card = new VBox(14);
        card.getStyleClass().add("card");
        card.setPadding(new Insets(18));

        HBox heading = new HBox(12);
        heading.setAlignment(Pos.CENTER_LEFT);

        VBox titleBlock = new VBox(4);
        Label title = new Label("Rooms Overview");
        title.getStyleClass().add("card-title");
        Label hint = new Label("Select a room to book or check out.");
        hint.getStyleClass().add("card-hint");
        titleBlock.getChildren().addAll(title, hint);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button refreshButton = new Button("Refresh");
        refreshButton.getStyleClass().add("ghost-button");
        refreshButton.setOnAction(event -> refreshRooms());

        heading.getChildren().addAll(titleBlock, spacer, refreshButton);

        roomTable = new TableView<>();
        roomTable.getStyleClass().add("rooms-table");
        roomTable.setItems(roomItems);
        roomTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        roomTable.setPlaceholder(new Label("No rooms yet. Use Add Room to create the first one."));

        TableColumn<Room, Integer> roomNumberCol = new TableColumn<>("Room #");
        roomNumberCol.setCellValueFactory(new PropertyValueFactory<>("roomNumber"));

        TableColumn<Room, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(cell.getValue().getRoomType()));

        TableColumn<Room, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(cell.getValue().isOccupied() ? "Occupied" : "Available"));

        TableColumn<Room, String> guestCol = new TableColumn<>("Guest");
        guestCol.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(
            cell.getValue().isOccupied() && cell.getValue().getOccupant() != null ? cell.getValue().getOccupant().getName() : "-"
        ));

        TableColumn<Room, String> priceCol = new TableColumn<>("Base Price");
        priceCol.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(MONEY.format(cell.getValue().getBasePrice())));

        roomTable.getColumns().addAll(roomNumberCol, typeCol, statusCol, guestCol, priceCol);
        roomTable.getSelectionModel().selectedItemProperty().addListener((obs, oldRoom, newRoom) -> updateSelectedRoom(newRoom));

        roomTable.setRowFactory(table -> new javafx.scene.control.TableRow<Room>() {
            @Override
            protected void updateItem(Room room, boolean empty) {
                super.updateItem(room, empty);
                if (empty || room == null) {
                    getStyleClass().removeAll("occupied-row", "available-row");
                    setStyle("");
                } else {
                    getStyleClass().removeAll("occupied-row", "available-row");
                    getStyleClass().add(room.isOccupied() ? "occupied-row" : "available-row");
                }
            }
        });

        card.getChildren().addAll(heading, roomTable);
        VBox.setVgrow(roomTable, Priority.ALWAYS);
        return card;
    }

    private Node createActionsCard() {
        VBox card = new VBox(12);
        card.getStyleClass().add("card");
        card.setPadding(new Insets(18));

        Label title = new Label("Quick Actions");
        title.getStyleClass().add("card-title");

        Label hint = new Label("Add a room first, then select a room to book or check out.");
        hint.getStyleClass().add("card-hint");
        hint.setWrapText(true);

        Button addRoomButton = new Button("Add Room");
        addRoomButton.getStyleClass().addAll("primary-button", "prominent-button");
        addRoomButton.setMaxWidth(Double.MAX_VALUE);
        addRoomButton.setOnAction(event -> showAddRoomDialog());

        Button bookButton = new Button("Book Selected Room");
        bookButton.getStyleClass().add("secondary-button");
        bookButton.setMaxWidth(Double.MAX_VALUE);
        bookButton.setOnAction(event -> bookSelectedRoom());

        Button checkoutButton = new Button("Checkout Selected Room");
        checkoutButton.getStyleClass().add("secondary-button");
        checkoutButton.setMaxWidth(Double.MAX_VALUE);
        checkoutButton.setOnAction(event -> checkoutSelectedRoom());

        Button deleteButton = new Button("Delete Selected Room");
        deleteButton.getStyleClass().add("danger-button");
        deleteButton.setMaxWidth(Double.MAX_VALUE);
        deleteButton.setOnAction(event -> deleteSelectedRoom());

        Button refreshButton = new Button("Refresh Rooms");
        refreshButton.getStyleClass().add("ghost-button");
        refreshButton.setMaxWidth(Double.MAX_VALUE);
        refreshButton.setOnAction(event -> refreshRooms());

        card.getChildren().addAll(title, hint, addRoomButton, bookButton, checkoutButton, deleteButton, refreshButton);
        return card;
    }

    private Node createSelectedRoomCard() {
        VBox card = new VBox(10);
        card.getStyleClass().add("card");
        card.setPadding(new Insets(18));

        Label title = new Label("Selected Room");
        title.getStyleClass().add("card-title");

        selectedRoomTitle = new Label("No room selected");
        selectedRoomTitle.getStyleClass().add("selected-room-title");
        selectedRoomTitle.setWrapText(true);

        selectedRoomStatus = detailLine("Status", "Select a room to see details.");
        selectedRoomGuest = detailLine("Guest", "-");
        selectedRoomPrice = detailLine("Base Price", "-");
        selectedRoomHint = detailLine("Tip", "Use Add Room to create a room or pick one from the table.");

        card.getChildren().addAll(title, selectedRoomTitle, new Separator(), selectedRoomStatus, selectedRoomGuest, selectedRoomPrice, selectedRoomHint);
        return card;
    }

    private Label detailLine(String label, String value) {
        Label text = new Label(label + ": " + value);
        text.getStyleClass().add("detail-line");
        text.setWrapText(true);
        return text;
    }

    private void showAddRoomDialog() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Add Room");
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.getDialogPane().getStyleClass().add("dialog-pane");

        ButtonType addType = new ButtonType("Add Room", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(addType, ButtonType.CANCEL);

        TextField roomNumberField = new TextField();
        roomNumberField.setPromptText("Room number");

        TextField priceField = new TextField();
        priceField.setPromptText("Base price");

        ComboBox<String> typeCombo = new ComboBox<>(FXCollections.observableArrayList("Standard", "Deluxe"));
        typeCombo.getSelectionModel().selectFirst();

        GridPane form = new GridPane();
        form.getStyleClass().add("dialog-grid");
        form.setHgap(12);
        form.setVgap(12);
        form.setPadding(new Insets(18));
        form.getColumnConstraints().addAll(new ColumnConstraints(120), new ColumnConstraints(220));
        form.addRow(0, new Label("Room number"), roomNumberField);
        form.addRow(1, new Label("Base price"), priceField);
        form.addRow(2, new Label("Room type"), typeCombo);

        dialog.getDialogPane().setContent(form);

        Button addButton = (Button) dialog.getDialogPane().lookupButton(addType);
        addButton.getStyleClass().add("primary-button");

        Platform.runLater(roomNumberField::requestFocus);

        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isPresent() && result.get() == addType) {
            try {
                int roomNumber = Integer.parseInt(roomNumberField.getText().trim());
                double basePrice = Double.parseDouble(priceField.getText().trim());
                String roomType = typeCombo.getValue();

                Room room = "Deluxe".equals(roomType)
                    ? new DeluxeRoom(roomNumber, basePrice)
                    : new StandardRoom(roomNumber, basePrice);

                hotelManager.addRoom(room);
                refreshRooms();
                showAlert(Alert.AlertType.INFORMATION, "Room added", "Room " + roomNumber + " was added successfully.");
            } catch (NumberFormatException ex) {
                showAlert(Alert.AlertType.ERROR, "Invalid input", "Room number and base price must be numeric.");
            } catch (RuntimeException ex) {
                showAlert(Alert.AlertType.ERROR, "Error", ex.getMessage());
            }
        }
    }

    private void bookSelectedRoom() {
        Room selectedRoom = roomTable.getSelectionModel().getSelectedItem();
        if (selectedRoom == null) {
            showAlert(Alert.AlertType.WARNING, "No room selected", "Select a room from the table first.");
            return;
        }
        if (selectedRoom.isOccupied()) {
            showAlert(Alert.AlertType.ERROR, "Room occupied", "This room is already occupied.");
            return;
        }

        Optional<Guest> guest = showGuestDialog(selectedRoom);
        if (!guest.isPresent()) {
            return;
        }

        try {
            hotelManager.bookRoom(selectedRoom.getRoomNumber(), guest.get());
            refreshRooms();
            showAlert(Alert.AlertType.INFORMATION, "Booking complete", "Room " + selectedRoom.getRoomNumber() + " is now booked.");
        } catch (RuntimeException ex) {
            showAlert(Alert.AlertType.ERROR, "Error", ex.getMessage());
        }
    }

    private Optional<Guest> showGuestDialog(Room room) {
        Dialog<Guest> dialog = new Dialog<>();
        dialog.setTitle("Book Room " + room.getRoomNumber());
        dialog.initModality(Modality.APPLICATION_MODAL);

        ButtonType bookType = new ButtonType("Book Room", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(bookType, ButtonType.CANCEL);

        TextField nameField = new TextField();
        nameField.setPromptText("Guest name");

        TextField contactField = new TextField();
        contactField.setPromptText("Contact number");

        GridPane form = new GridPane();
        form.setHgap(12);
        form.setVgap(12);
        form.setPadding(new Insets(18));
        form.addRow(0, new Label("Guest name"), nameField);
        form.addRow(1, new Label("Contact"), contactField);
        dialog.getDialogPane().setContent(form);

        Platform.runLater(nameField::requestFocus);
        dialog.setResultConverter(button -> {
            if (button == bookType) {
                String name = nameField.getText().trim();
                String contact = contactField.getText().trim();
                if (name.isEmpty() || contact.isEmpty()) {
                    return null;
                }
                return new Guest(name, contact);
            }
            return null;
        });

        Optional<Guest> result = dialog.showAndWait();
        if (result.isPresent()) {
            return result;
        }
        return Optional.empty();
    }

    private void checkoutSelectedRoom() {
        Room selectedRoom = roomTable.getSelectionModel().getSelectedItem();
        if (selectedRoom == null) {
            showAlert(Alert.AlertType.WARNING, "No room selected", "Select a room from the table first.");
            return;
        }
        if (!selectedRoom.isOccupied()) {
            showAlert(Alert.AlertType.ERROR, "Room is empty", "This room is not occupied.");
            return;
        }

        TextInputDialog dialog = new TextInputDialog("1");
        dialog.setTitle("Checkout Room " + selectedRoom.getRoomNumber());
        dialog.setHeaderText("Enter the number of days stayed");
        dialog.setContentText("Days:");

        Optional<String> result = dialog.showAndWait();
        if (!result.isPresent()) {
            return;
        }

        try {
            int days = Integer.parseInt(result.get().trim());
            if (days <= 0) {
                throw new NumberFormatException("Days must be positive");
            }

            double bill = selectedRoom.calculateTotalBill(days);
            hotelManager.checkoutRoom(selectedRoom.getRoomNumber());
            refreshRooms();
            showAlert(
                Alert.AlertType.INFORMATION,
                "Checkout complete",
                "Total bill for room " + selectedRoom.getRoomNumber() + " is " + MONEY.format(bill)
            );
        } catch (NumberFormatException ex) {
            showAlert(Alert.AlertType.ERROR, "Invalid input", "Enter a valid number of days greater than zero.");
        } catch (RuntimeException ex) {
            showAlert(Alert.AlertType.ERROR, "Error", ex.getMessage());
        }
    }

    private void deleteSelectedRoom() {
        Room selectedRoom = roomTable.getSelectionModel().getSelectedItem();
        if (selectedRoom == null) {
            showAlert(Alert.AlertType.WARNING, "No room selected", "Select a room from the table first.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Delete Room");
        confirm.setHeaderText("Delete room #" + selectedRoom.getRoomNumber() + "?");
        confirm.setContentText("This will remove the room from the system.");

        Optional<ButtonType> choice = confirm.showAndWait();
        if (!choice.isPresent() || choice.get().getButtonData() != ButtonBar.ButtonData.OK_DONE) {
            return;
        }

        try {
            hotelManager.deleteRoom(selectedRoom.getRoomNumber());
            refreshRooms();
            showAlert(Alert.AlertType.INFORMATION, "Room deleted", "Room " + selectedRoom.getRoomNumber() + " was deleted successfully.");
        } catch (RuntimeException ex) {
            showAlert(Alert.AlertType.ERROR, "Error", ex.getMessage());
        }
    }

    private void refreshRooms() {
        List<Room> rooms = hotelManager.getAllRooms();
        rooms.sort(Comparator.comparingInt(Room::getRoomNumber));
        roomItems.setAll(rooms);

        long occupied = rooms.stream().filter(Room::isOccupied).count();
        long available = rooms.size() - occupied;

        totalRoomsValue.setText(String.valueOf(rooms.size()));
        occupiedRoomsValue.setText(String.valueOf(occupied));
        availableRoomsValue.setText(String.valueOf(available));

        if (rooms.isEmpty()) {
            updateSelectedRoom(null);
        } else if (!roomItems.contains(roomTable.getSelectionModel().getSelectedItem())) {
            roomTable.getSelectionModel().clearSelection();
            updateSelectedRoom(null);
        }
    }

    private void updateSelectedRoom(Room room) {
        if (room == null) {
            selectedRoomTitle.setText("No room selected");
            selectedRoomStatus.setText("Status: Select a room to see details.");
            selectedRoomGuest.setText("Guest: -");
            selectedRoomPrice.setText("Base Price: -");
            selectedRoomHint.setText("Tip: Use Add Room to create a room or pick one from the table.");
            return;
        }

        selectedRoomTitle.setText("Room #" + room.getRoomNumber() + " - " + room.getRoomType());
        selectedRoomStatus.setText("Status: " + (room.isOccupied() ? "Occupied" : "Available"));
        selectedRoomGuest.setText("Guest: " + (room.isOccupied() && room.getOccupant() != null ? room.getOccupant().getName() : "-"));
        selectedRoomPrice.setText("Base Price: " + MONEY.format(room.getBasePrice()));
        selectedRoomHint.setText(room.isOccupied()
            ? "Tip: You can check out this room from the sidebar."
            : "Tip: This room is available for booking.");
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
