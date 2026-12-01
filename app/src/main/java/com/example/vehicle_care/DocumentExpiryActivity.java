
package com.example.vehicle_care;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import android.graphics.Color;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class DocumentExpiryActivity extends AppCompatActivity {

    Spinner spDocumentVehicle, spDocumentType;
    EditText etDocumentExpiryDate, etDocumentDescription;
    Button btnSaveDocument;
    LinearLayout documentContainer;

    DatabaseHelper databaseHelper;
    ArrayList<Integer> vehicleIds;

    String[] documentTypes = {
            "Insurance",
            "Revenue Licence",
            "Emission Test Certificate"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_document_expiry);

        spDocumentVehicle = findViewById(R.id.spDocumentVehicle);
        spDocumentType = findViewById(R.id.spDocumentType);
        etDocumentExpiryDate = findViewById(R.id.etDocumentExpiryDate);
        etDocumentDescription = findViewById(R.id.etDocumentDescription);
        btnSaveDocument = findViewById(R.id.btnSaveDocument);
        documentContainer = findViewById(R.id.documentContainer);

        databaseHelper = new DatabaseHelper(this);

        loadVehicles();
        loadDocumentTypes();
        displayDocuments();

        etDocumentExpiryDate.setOnClickListener(v -> showDatePicker());

        btnSaveDocument.setOnClickListener(v -> saveDocument());
    }

    private void loadVehicles() {

        ArrayList<String> vehicleNames =
                databaseHelper.getVehicleNames();

        vehicleIds = databaseHelper.getVehicleIds();

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                vehicleNames
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spDocumentVehicle.setAdapter(adapter);

        if (vehicleNames.isEmpty()) {
            btnSaveDocument.setEnabled(false);

            Toast.makeText(this,
                    "Please add a vehicle first.",
                    Toast.LENGTH_LONG).show();
        }
    }

    private void loadDocumentTypes() {

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                documentTypes
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spDocumentType.setAdapter(adapter);
    }

    private void showDatePicker() {

        Calendar calendar = Calendar.getInstance();

        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, year, month, day) -> {

                    String date = String.format(
                            Locale.US,
                            "%04d-%02d-%02d",
                            year,
                            month + 1,
                            day
                    );

                    etDocumentExpiryDate.setText(date);
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );

        dialog.show();
    }

    private void saveDocument() {

        if (vehicleIds == null || vehicleIds.isEmpty()) {
            Toast.makeText(this,
                    "Please add a vehicle first.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        String date = etDocumentExpiryDate.getText()
                .toString().trim();

        String description = etDocumentDescription.getText()
                .toString().trim();

        String documentType =
                spDocumentType.getSelectedItem().toString();

        if (date.isEmpty()) {
            Toast.makeText(this,
                    "Please select an expiry date.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        // Validate date and prevent past expiry dates for new records
        try {
            LocalDate selectedDate = LocalDate.parse(date);

            if (selectedDate.isBefore(LocalDate.now())) {
                Toast.makeText(this,
                        "Please select a future expiry date.",
                        Toast.LENGTH_SHORT).show();
                return;
            }

        } catch (Exception e) {
            Toast.makeText(this,
                    "Invalid date. Please select again.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        int position = spDocumentVehicle.getSelectedItemPosition();

        if (position < 0 || position >= vehicleIds.size()) {
            Toast.makeText(this,
                    "Please select a vehicle.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        int vehicleId = vehicleIds.get(position);

        boolean inserted = databaseHelper.insertDocument(
                vehicleId,
                documentType,
                date,
                description
        );

        if (inserted) {

            Toast.makeText(this,
                    "Document saved successfully!",
                    Toast.LENGTH_SHORT).show();

            etDocumentExpiryDate.setText("");
            etDocumentDescription.setText("");

            displayDocuments();

        } else {

            Toast.makeText(this,
                    "Unable to save document.",
                    Toast.LENGTH_SHORT).show();
        }
    }

    // Calculate document expiry status
    private String getExpiryStatus(String expiryDate) {

        try {
            LocalDate expiry = LocalDate.parse(expiryDate);
            LocalDate today = LocalDate.now();

            long daysRemaining = ChronoUnit.DAYS.between(
                    today,
                    expiry
            );

            if (daysRemaining < 0) {
                return "Expired";
            } else if (daysRemaining <= 30) {
                return "Expiring Soon";
            } else {
                return "Valid";
            }

        } catch (Exception e) {
            return "Invalid Date";
        }
    }

    // Display saved documents with expiry status
    private void displayDocuments() {

        documentContainer.removeAllViews();

        ArrayList<String> documents =
                databaseHelper.getAllDocuments();

        if (documents.isEmpty()) {

            TextView emptyMessage = new TextView(this);
            emptyMessage.setText("No documents available.");
            emptyMessage.setTextSize(16);

            documentContainer.addView(emptyMessage);

        } else {

            for (String document : documents) {

                TextView documentText = new TextView(this);

                String expiryDate = "";

                // Extract expiry date from saved document details
                String[] lines = document.split("\n");

                for (String line : lines) {
                    if (line.startsWith("Expiry Date: ")) {
                        expiryDate = line.replace(
                                "Expiry Date: ", ""
                        ).trim();
                        break;
                    }
                }

                String status = getExpiryStatus(expiryDate);

                documentText.setText(
                        document + "\nStatus: " + status
                );

                documentText.setTextSize(16);
                documentText.setPadding(20, 20, 20, 20);

                if (status.equals("Expired")) {
                    documentText.setTextColor(Color.RED);
                } else if (status.equals("Expiring Soon")) {
                    documentText.setTextColor(Color.rgb(230, 140, 0));
                } else {
                    documentText.setTextColor(Color.rgb(0, 130, 60));
                }

                documentText.setBackgroundResource(
                        android.R.drawable.dialog_holo_light_frame
                );

                LinearLayout.LayoutParams params =
                        new LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.MATCH_PARENT,
                                LinearLayout.LayoutParams.WRAP_CONTENT
                        );

                params.setMargins(0, 8, 0, 8);

                documentContainer.addView(documentText, params);
            }
        }
    }
}
