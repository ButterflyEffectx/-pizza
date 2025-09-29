package com.example.pizzaorderingsystem;

import com.example.model.*;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

public class MainController implements Initializable {

    @FXML
    private ComboBox<Product> cmbProducts;
    @FXML
    private Spinner<Integer> spnQuantity;
    @FXML
    private TableView<CartItem> tblCart;
    @FXML
    private TableColumn<CartItem, String> col_ProductName;
    @FXML
    private TableColumn<CartItem, Integer> col_Quantity;
    @FXML
    private TableColumn<CartItem, Double> col_Price;

    @FXML
    private TextField txtPhoneNumber;
    @FXML
    private Label lblMemberName;
    @FXML
    private Label lblMemberExpiry;
    @FXML
    private CheckBox chkDineIn;

    @FXML
    private Label lblSubtotal;
    @FXML
    private Label lblDiscount;
    @FXML
    private Label lblTotal;
    @FXML
    private Label lblPromotion;

    @FXML
    private Button btnAddProduct;
    @FXML
    private Button btnRemoveProduct;
    @FXML
    private Button btnCheckMember;
    @FXML
    private Button btnRegisterMember;
    @FXML
    private Button btnPayment;
    @FXML
    private Button btnClear;

    private List<Product> productList;
    private List<Member> memberList;
    private Order currentOrder;
    private ObservableList<CartItem> cartItems;


    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        System.out.println("Initializing MainController...");

        // Initialize data first
        initializeProducts();
        initializeMembers();
        currentOrder = new Order();

        // Setup components (จะสร้าง cartItems ใน method นี้)
        setupComponents();

        // Update display
        updateDisplay();

        System.out.println("MainController initialized successfully");
        System.out.println("Cart items initialized: " + (cartItems != null ? cartItems.size() : "null"));
    }

    private void initializeProducts() {
        productList = new ArrayList<>();
        // อาหาร
        productList.add(new Product("พิซซ่าไก่ทอดเกาหลี", 299.0, "อาหาร"));
        productList.add(new Product("พิซซ่าไก่บาร์บีคิว", 279.0, "อาหาร"));
        productList.add(new Product("พิซซ่าซีฟู้ด", 349.0, "อาหาร"));
        productList.add(new Product("เฟรนช์ฟรายส์", 89.0, "อาหาร"));
        productList.add(new Product("ชีสสติ๊ก", 119.0, "อาหาร"));
        productList.add(new Product("คลีบไก่ทอด", 159.0, "อาหาร"));
        productList.add(new Product("สลัด", 99.0, "อาหาร"));

        // เครื่องดื่ม
        productList.add(new Product("โค้ก 1.25 ลิตร", 45.0, "เครื่องดื่ม"));
        productList.add(new Product("โค้กไม่มีน้ำตาล", 45.0, "เครื่องดื่ม"));
        productList.add(new Product("สไปร์ท", 45.0, "เครื่องดื่ม"));

        System.out.println("Products initialized: " + productList.size());
    }

    private void initializeMembers() {
        memberList = new ArrayList<>();
        // สมาชิกตัวอย่าง
        memberList.add(new Member("พีระพัฒน์", "0830497720", LocalDate.of(1990, 5, 15)));
        memberList.add(new Member("จักรพรรดิ์", "0830497721", LocalDate.now())); // วันเกิดวันนี้

        Member oldMember = new Member("หนมปิ๊ป", "0830497722", LocalDate.of(1995, 5, 20));
        oldMember.setExpiryDate(LocalDate.now().minusDays(10)); // หมดอายุตั้งแต่ 10 วันก่อน
        oldMember.setMembershipYear(3);
        memberList.add(oldMember);


    }

    private void setupComponents() {
        System.out.println("Setting up components...");

        // Setup ComboBox
        cmbProducts.setItems(FXCollections.observableArrayList(productList));

        // Setup Spinner
        spnQuantity.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 10, 1));

        // Initialize cartItems
        cartItems = FXCollections.observableArrayList();

        // Setup TableView columns with proper CellValueFactory
        col_ProductName.setCellValueFactory(cellData -> {
            CartItem item = cellData.getValue();
            return new javafx.beans.property.SimpleStringProperty(item.getName());
        });

        col_Quantity.setCellValueFactory(cellData -> {
            CartItem item = cellData.getValue();
            return new javafx.beans.property.SimpleIntegerProperty(item.getQuantity()).asObject();
        });

        col_Price.setCellValueFactory(cellData -> {
            CartItem item = cellData.getValue();
            return new javafx.beans.property.SimpleDoubleProperty(item.getTotalPrice()).asObject();
        });

        // Set items to TableView
        tblCart.setItems(cartItems);

        // Custom cell factory สำหรับแสดงราคาแบบ 2 ทศนิยม
        col_Price.setCellFactory(column -> new TableCell<CartItem, Double>() {
            @Override
            protected void updateItem(Double price, boolean empty) {
                super.updateItem(price, empty);
                if (empty || price == null) {
                    setText("");
                } else {
                    setText(String.format("%.2f", price));
                }
            }
        });

        // Custom cell factory สำหรับแสดงจำนวน
        col_Quantity.setCellFactory(column -> new TableCell<CartItem, Integer>() {
            @Override
            protected void updateItem(Integer quantity, boolean empty) {
                super.updateItem(quantity, empty);
                if (empty || quantity == null) {
                    setText("");
                } else {
                    setText(quantity.toString());
                }
            }
        });

        // Custom cell factory สำหรับแสดงชื่อสินค้า (เผื่อมีปัญหา)
        col_ProductName.setCellFactory(column -> new TableCell<CartItem, String>() {
            @Override
            protected void updateItem(String name, boolean empty) {
                super.updateItem(name, empty);
                if (empty || name == null) {
                    setText("");
                } else {
                    setText(name);
                }
            }
        });

        // Setup default values
        chkDineIn.setSelected(true);
        lblMemberName.setText("ไม่ได้เป็นสมาชิก");
        lblMemberExpiry.setText("");

        System.out.println("Components setup completed");
        System.out.println("TableView columns count: " + tblCart.getColumns().size());
    }

    @FXML
    private void handleAddProduct(ActionEvent event) {
        System.out.println("Add product button clicked");

        Product selectedProduct = cmbProducts.getValue();
        Integer quantity = spnQuantity.getValue();

        System.out.println("Selected product: " + (selectedProduct != null ? selectedProduct.getName() : "null"));
        System.out.println("Quantity: " + quantity);

        if (selectedProduct != null && quantity > 0) {
            // เช็ค cartItems ว่า null หรือไม่
            if (cartItems == null) {
                System.out.println("ERROR: cartItems is null!");
                cartItems = FXCollections.observableArrayList();
                tblCart.setItems(cartItems);
            }

            // เช็คว่ามีสินค้านี้ในตะกร้าแล้วหรือไม่
            CartItem existingItem = null;
            for (CartItem item : cartItems) {
                if (item.getProduct().getName().equals(selectedProduct.getName())) {
                    existingItem = item;
                    break;
                }
            }

            if (existingItem != null) {
                // ถ้ามีแล้วให้เพิ่มจำนวน
                System.out.println("Adding to existing item");
                existingItem.addQuantity(quantity);
            } else {
                // ถ้าไม่มีให้สร้างใหม่
                System.out.println("Creating new cart item");
                CartItem newItem = new CartItem(selectedProduct, quantity);
                cartItems.add(newItem);
                System.out.println("Cart items size after add: " + cartItems.size());
            }

            // เพิ่มลงใน Order
            currentOrder.addProduct(selectedProduct, quantity);

            // Force refresh TableView
            tblCart.refresh();
            updateDisplay();

            // Reset selection
            cmbProducts.setValue(null);
            spnQuantity.getValueFactory().setValue(1);

            System.out.println("Product added successfully");
            System.out.println("TableView items count: " + tblCart.getItems().size());

        } else {
            System.out.println("Invalid selection");
            showAlert("กรุณาเลือกสินค้าและจำนวน");
        }
    }

    @FXML
    private void handleRemoveProduct() {
        CartItem selectedItem = tblCart.getSelectionModel().getSelectedItem();
        if (selectedItem != null) {
            System.out.println("Removing product: " + selectedItem.getName());
            currentOrder.removeProduct(selectedItem.getProduct());
            cartItems.remove(selectedItem);

            tblCart.refresh();
            updateDisplay();
        } else {
            showAlert("กรุณาเลือกสินค้าที่ต้องการลบ");
        }
    }

    @FXML
    private void handleCheckMember() {
        String phoneNumber = txtPhoneNumber.getText().trim();
        if (phoneNumber.isEmpty()) {
            showAlert("กรุณากรอกเบอร์โทรศัพท์");
            return;
        }

        Member foundMember = null;
        for (Member member : memberList) {
            if (member.getPhoneNumber().equals(phoneNumber)) {
                foundMember = member;
                break;
            }
        }

        if (foundMember != null) {
            currentOrder.setMember(foundMember);
            lblMemberName.setText("สมาชิก: " + foundMember.getName());
            lblMemberExpiry.setText("หมดอายุ: " + foundMember.getFormattedExpiryDate());
            if (foundMember.isBirthday()) {
                lblMemberName.setText(lblMemberName.getText() + " (วันเกิด! 🎉)");
            }
        } else {
            showAlert("ไม่พบข้อมูลสมาชิก");
            currentOrder.setMember(null);
            lblMemberName.setText("ไม่ได้เป็นสมาชิก");
            lblMemberExpiry.setText("");
        }
        updateDisplay();
    }

    @FXML
    private void handleRegisterMember() {
        // สร้าง Dialog
        Dialog<Member> dialog = new Dialog<>();
        dialog.setTitle("สมัครสมาชิกใหม่");
        dialog.setHeaderText("กรอกข้อมูลสมาชิกใหม่");

        // สร้างปุ่ม
        ButtonType registerButtonType = new ButtonType("สมัครสมาชิก", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(registerButtonType, ButtonType.CANCEL);

        // สร้าง input fields
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField nameField = new TextField();
        nameField.setPromptText("ชื่อ-นามสกุล");

        TextField phoneField = new TextField();
        phoneField.setPromptText("เบอร์โทรศัพท์ (เช่น 0812345678)");

        DatePicker birthDatePicker = new DatePicker();
        birthDatePicker.setPromptText("วันเกิด");
        birthDatePicker.setValue(LocalDate.now().minusYears(20)); // ค่าเริ่มต้น

        grid.add(new Label("ชื่อ-นามสกุล:"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(new Label("เบอร์โทรศัพท์:"), 0, 1);
        grid.add(phoneField, 1, 1);
        grid.add(new Label("วันเกิด:"), 0, 2);
        grid.add(birthDatePicker, 1, 2);

        // เพิ่ม validation
        Node registerButton = dialog.getDialogPane().lookupButton(registerButtonType);
        registerButton.setDisable(true);

        // Validation listener
        nameField.textProperty().addListener((observable, oldValue, newValue) -> {
            validateInputs(registerButton, nameField, phoneField, birthDatePicker);
        });

        phoneField.textProperty().addListener((observable, oldValue, newValue) -> {
            validateInputs(registerButton, nameField, phoneField, birthDatePicker);
        });

        birthDatePicker.valueProperty().addListener((observable, oldValue, newValue) -> {
            validateInputs(registerButton, nameField, phoneField, birthDatePicker);
        });

        dialog.getDialogPane().setContent(grid);

        // Focus ไปที่ชื่อ
        Platform.runLater(() -> nameField.requestFocus());

        // Convert result
        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == registerButtonType) {
                String name = nameField.getText().trim();
                String phone = phoneField.getText().trim();
                LocalDate birthDate = birthDatePicker.getValue();

                // เช็คว่าเบอร์โทรซ้ำหรือไม่
                for (Member existingMember : memberList) {
                    if (existingMember.getPhoneNumber().equals(phone)) {
                        Platform.runLater(() -> {
                            showAlert("เบอร์โทรศัพท์นี้เป็นสมาชิกอยู่แล้ว");
                        });
                        return null;
                    }
                }

                return new Member(name, phone, birthDate);
            }
            return null;
        });

        // แสดง dialog และรอผลลัพธ์
        Optional<Member> result = dialog.showAndWait();

        result.ifPresent(newMember -> {
            // เพิ่มสมาชิกใหม่เข้าไปในระบบ
            memberList.add(newMember);

            // แสดงข้อความสำเร็จ
            String successMessage = "สมัครสมาชิกสำเร็จ!\n\n" +
                    "ชื่อ: " + newMember.getName() + "\n" +
                    "เบอร์โทร: " + newMember.getPhoneNumber() + "\n" +
                    "วันเกิด: " + newMember.getBirthDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) + "\n" +
                    "หมดอายุ: " + newMember.getFormattedExpiryDate() + "\n" +
                    "ค่าสมัคร: " + newMember.getMembershipFee() + " บาท";

            Alert successAlert = new Alert(Alert.AlertType.INFORMATION);
            successAlert.setTitle("สำเร็จ");
            successAlert.setHeaderText("สมัครสมาชิกสำเร็จ");
            successAlert.setContentText(successMessage);
            successAlert.showAndWait();

            // ใส่เบอร์โทรใหม่ในช่องค้นหาและค้นหาอัตโนมัติ
            txtPhoneNumber.setText(newMember.getPhoneNumber());
            handleCheckMember();

            System.out.println("New member registered: " + newMember.getName());
            System.out.println("Total members: " + memberList.size());
        });
    }

    private void validateInputs(Node registerButton, TextField nameField, TextField phoneField, DatePicker birthDatePicker) {
        String name = nameField.getText().trim();
        String phone = phoneField.getText().trim();
        LocalDate birthDate = birthDatePicker.getValue();

        boolean isValid = !name.isEmpty() &&
                !phone.isEmpty() &&
                birthDate != null &&
                isValidPhoneNumber(phone);

        registerButton.setDisable(!isValid);
    }

    private boolean isValidPhoneNumber(String phoneNumber) {
        // เช็ค format โทรศัพท์ไทย (แบบง่าย)
        return phoneNumber.matches("\\d{3}-\\d{3}-\\d{4}") ||
                phoneNumber.matches("\\d{10}") ||
                phoneNumber.matches("0\\d{2}-\\d{3}-\\d{4}");
    }

    @FXML
    void handleContinueMember() {
        Dialog<String> dialog = new Dialog<>();
        dialog.setTitle("ต่ออายุสมาชิก");
        dialog.setHeaderText("กรอกเบอร์โทรสมาชิก");

        ButtonType continueButtonType = new ButtonType("ต่ออายุ", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(continueButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField phoneField = new TextField();
        phoneField.setPromptText("เบอร์โทรศัพท์");

        grid.add(new Label("เบอร์โทรศัพท์:"), 0, 0);
        grid.add(phoneField, 1, 0);

        Node continueButton = dialog.getDialogPane().lookupButton(continueButtonType);
        continueButton.setDisable(true);

        phoneField.textProperty().addListener((obs, oldValue, newValue) -> {
            continueButton.setDisable(newValue.trim().isEmpty());
        });

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == continueButtonType) {
                return phoneField.getText().trim();
            }
            return null;
        });

        Optional<String> result = dialog.showAndWait();

        result.ifPresent(phone -> {
            Member foundMember = null;
            for (Member m : memberList) {
                if (m.getPhoneNumber().equals(phone)) {
                    foundMember = m;
                    break;
                }
            }

            if (foundMember == null) {
                showAlert("ไม่พบสมาชิกเบอร์นี้");
                return;
            }

            // ถ้ายังไม่หมดอายุ
            if (!foundMember.isExpired()) {
                long daysLeft = ChronoUnit.DAYS.between(LocalDate.now(), foundMember.getExpiryDate());
                showAlert("สมาชิกยังไม่หมดอายุ\nเหลืออีก " + daysLeft + " วัน\nหมดอายุวันที่: "
                        + foundMember.getFormattedExpiryDate());
                return;
            }

            // ถ้าหมดอายุแล้ว
            double fee = foundMember.getMembershipFee(); // จะคำนวณจาก membershipYear ปัจจุบัน
            foundMember.renewMembership(); // ต่ออายุ และเพิ่ม membershipYear

            String message = "ต่ออายุสมาชิกสำเร็จ!\n\n" +
                    "ชื่อ: " + foundMember.getName() + "\n" +
                    "เบอร์โทร: " + foundMember.getPhoneNumber() + "\n" +
                    "ปีสมาชิก: " + foundMember.getMembershipYear() + "\n" +
                    "หมดอายุใหม่: " + foundMember.getFormattedExpiryDate() + "\n" +
                    "ค่าสมัคร: " + fee + " บาท";

            showAlert(message);
        });
    }

    @FXML
    private void handleDineInChanged() {
        currentOrder.setDineIn(chkDineIn.isSelected());
        updateDisplay();
    }

    @FXML
    private void handlePayment() {
        if (cartItems.isEmpty()) {
            showAlert("กรุณาเลือกสินค้าก่อนชำระเงิน");
            return;
        }

        try {
            // สร้าง Receipt
            Receipt receipt = new Receipt(currentOrder);

            // แสดงหน้าต่างใบเสร็จ
            FXMLLoader loader = new FXMLLoader(getClass().getResource("receipt.fxml"));
            Parent root = loader.load();

            ReceiptController receiptController = loader.getController();
            receiptController.setReceipt(receipt);

            Stage receiptStage = new Stage();
            receiptStage.setTitle("ใบเสร็จ");
            receiptStage.setScene(new Scene(root));
            receiptStage.initModality(Modality.APPLICATION_MODAL);
            receiptStage.showAndWait();

            // เคลียร์ออเดอร์หลังจากชำระเงิน
            handleClear();

        } catch (IOException e) {
            e.printStackTrace();
            showAlert("เกิดข้อผิดพลาดในการแสดงใบเสร็จ");
        }
    }

    @FXML
    private void handleClear() {
        System.out.println("Clearing cart...");
        currentOrder.clear();
        cartItems.clear();
        txtPhoneNumber.clear();
        lblMemberName.setText("ไม่ได้เป็นสมาชิก");
        lblMemberExpiry.setText("");
        chkDineIn.setSelected(true);
        updateDisplay();
        tblCart.refresh();
        System.out.println("Cart cleared");
    }

    private void updateDisplay() {
        // อัพเดทราคา
        lblSubtotal.setText(String.format("%.2f บาท", currentOrder.getSubtotal()));
        lblDiscount.setText(String.format("%.2f บาท", currentOrder.getMemberDiscount()));
        lblTotal.setText(String.format("%.2f บาท", currentOrder.getTotalPrice()));

        // แสดงโปรโมชั่น
        if (currentOrder.hasWednesdayPromo()) {
            lblPromotion.setText("🎁 ได้รับพิซซ่าเรดฮาวาเอี้ยน 1 ถาดฟรี!");
            lblPromotion.setVisible(true);
        } else {
            lblPromotion.setVisible(false);
        }

        // Debug information
        System.out.println("Display updated:");
        System.out.println("- Cart items size: " + (cartItems != null ? cartItems.size() : "null"));
        System.out.println("- TableView items size: " + (tblCart.getItems() != null ? tblCart.getItems().size() : "null"));
        System.out.println("- Order products size: " + currentOrder.getProducts().size());

        if (cartItems != null) {
            for (int i = 0; i < cartItems.size(); i++) {
                CartItem item = cartItems.get(i);
                System.out.println("  Item " + i + ": " + item.toString());
            }
        }
    }

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("แจ้งเตือน");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}