/*
 * Controller for the Electric Bill Generator UI and file output.
 */
package com.electricbill;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.text.DecimalFormat;
import java.util.Arrays;
import java.util.List;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.stage.FileChooser;

public class MainController {

	private static final double POWER_RATE = 11.5;

	@FXML
	private TextField nameField;

	@FXML
	private TextField addressField;

	@FXML
	private ComboBox<String> monthField;

	@FXML
	private TextField presentField;

	@FXML
	private TextField previousField;

	@FXML
	private Button downloadBtn;

	@FXML
	private TextArea outputArea;

	@FXML
	private Label statusLabel;

	private String billContent;
	private String lastName;

	@FXML
	public void initialize() {
		List<String> months = Arrays.asList(
				"January", "February", "March", "April", "May", "June",
				"July", "August", "September", "October", "November", "December");
		monthField.setItems(FXCollections.observableArrayList(months));

		TextFormatter<String> numericFormatter = new TextFormatter<>(change -> {
			String text = change.getControlNewText();
			if (text.matches("\\d*(\\.\\d*)?")) {
				return change;
			}
			return null;
		});
		TextFormatter<String> numericFormatter2 = new TextFormatter<>(change -> {
			String text = change.getControlNewText();
			if (text.matches("\\d*(\\.\\d*)?")) {
				return change;
			}
			return null;
		});
		presentField.setTextFormatter(numericFormatter);
		previousField.setTextFormatter(numericFormatter2);

		outputArea.setEditable(false);
		downloadBtn.setDisable(true);
	}

	@FXML
	private void handleGenerateBill() {
		statusLabel.setText("");

		String fullName = nameField.getText().trim();
		String address = addressField.getText().trim();
		String month = monthField.getValue();
		String presentText = presentField.getText().trim();
		String previousText = previousField.getText().trim();

		if (fullName.isEmpty()) {
			statusLabel.setText("Please enter your full name.");
			return;
		}
		if (address.isEmpty()) {
			statusLabel.setText("Please enter your address.");
			return;
		}
		if (month == null || month.isBlank()) {
			statusLabel.setText("Please select a billing month.");
			return;
		}
		if (presentText.isEmpty()) {
			statusLabel.setText("Please enter the present reading.");
			return;
		}
		if (previousText.isEmpty()) {
			statusLabel.setText("Please enter the previous reading.");
			return;
		}

		double presentValue;
		double previousValue;
		try {
			presentValue = Double.parseDouble(presentText);
		} catch (NumberFormatException ex) {
			statusLabel.setText("Present reading must be a valid number.");
			return;
		}
		try {
			previousValue = Double.parseDouble(previousText);
		} catch (NumberFormatException ex) {
			statusLabel.setText("Previous reading must be a valid number.");
			return;
		}

		if (presentValue <= 0) {
			statusLabel.setText("Present reading must be a positive number.");
			return;
		}
		if (previousValue <= 0) {
			statusLabel.setText("Previous reading must be a positive number.");
			return;
		}
		if (presentValue <= previousValue) {
			statusLabel.setText("Present reading must be greater than previous reading.");
			return;
		}

		double consumption = presentValue - previousValue;
		double totalAmount = consumption * POWER_RATE;
		DecimalFormat amountFormat = new DecimalFormat("0.00");

		lastName = extractLastName(fullName);
		billContent = buildBill(fullName, address, month, previousValue, presentValue, consumption,
				amountFormat.format(totalAmount));

		outputArea.setText(billContent);
		downloadBtn.setDisable(false);
		statusLabel.setText("Bill generated successfully.");
	}

	@FXML
	private void handleDownloadBill() {
		if (billContent == null || billContent.isBlank()) {
			statusLabel.setText("Please generate a bill first.");
			return;
		}

		FileChooser fileChooser = new FileChooser();
		fileChooser.setTitle("Save Electric Bill");
		String safeLastName = lastName == null || lastName.isBlank() ? "BILL" : lastName;
		fileChooser.setInitialFileName(safeLastName + "_bill.txt");
		fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Text Files", "*.txt"));

		File file = fileChooser.showSaveDialog(downloadBtn.getScene().getWindow());
		if (file == null) {
			statusLabel.setText("Save cancelled.");
			return;
		}

		try {
			FileWriter writer = new FileWriter(file);
			writer.write(billContent);
			writer.close();
			statusLabel.setText("Bill saved as " + file.getName());
		} catch (IOException ex) {
			statusLabel.setText("Failed to save bill. Please try again.");
		}
	}

	private String extractLastName(String fullName) {
		String[] parts = fullName.trim().split("\\s+");
		if (parts.length == 0) {
			return "BILL";
		}
		return parts[parts.length - 1].toUpperCase();
	}

	private String buildBill(String fullName, String address, String month, double previousValue,
			double presentValue, double consumption, String totalAmount) {
		StringBuilder builder = new StringBuilder();
		builder.append("===========================================\n");
		builder.append("         ELECTRIC BILL STATEMENT\n");
		builder.append("===========================================\n");
		builder.append("Name    : ").append(fullName).append("\n");
		builder.append("Address : ").append(address).append("\n");
		builder.append("Month   : ").append(month).append("\n");
		builder.append("-------------------------------------------\n");
		builder.append("Previous Reading : ").append(formatReading(previousValue)).append(" kWh\n");
		builder.append("Present Reading  : ").append(formatReading(presentValue)).append(" kWh\n");
		builder.append("Consumption      : ").append(formatReading(consumption)).append(" kWh\n");
		builder.append("-------------------------------------------\n");
		builder.append("Power Rate       : ₱11.50 per kWh\n");
		builder.append("TOTAL AMOUNT DUE : ₱").append(totalAmount).append("\n");
		builder.append("===========================================\n");
		builder.append("   Thank you for paying on time!\n");
		builder.append("===========================================\n");
		return builder.toString();
	}

	private String formatReading(double value) {
		if (value == Math.floor(value)) {
			return String.format("%.0f", value);
		}
		return String.format("%.2f", value);
	}
}
