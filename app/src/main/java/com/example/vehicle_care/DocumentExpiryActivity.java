
package com.example.vehicle_care;

import android.app.DatePickerDialog;
import android.app.AlertDialog;
import android.os.Bundle;
import android.graphics.Color;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;

public class DocumentExpiryActivity extends AppCompatActivity {

    Spinner spDocumentVehicle, spDocumentType;
    EditText etDocumentExpiryDate, etDocumentDescription;
    Button btnSaveDocument;
    LinearLayout documentContainer;

    DatabaseHelper databaseHelper;

    ArrayList<Integer> vehicleIds;

    private int editingDocumentId = -1;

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

        loadDocumentTypes();
        loadVehicles();
        displayDocuments();

        etDocumentExpiryDate.setOnClickListener(v -> showDatePicker());

        btnSaveDocument.setOnClickListener(v -> saveDocument());
    }

    @Override
    protected void onResume() {
        super.onResume();

        loadVehicles();
        displayDocuments();
    }

    // =========================================
    // LOAD VEHICLES
    // =========================================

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

        } else {
            btnSaveDocument.setEnabled(true);
        }
    }

    // =========================================
    // LOAD DOCUMENT TYPES
    // =========================================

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

    // =========================================
    // DATE PICKER
    // =========================================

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

    // =========================================
    // SAVE OR UPDATE DOCUMENT
    // =========================================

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

        if (spDocumentType.getSelectedItem() == null) {
            Toast.makeText(this,
                    "Please select a document type.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        String documentType =
                spDocumentType.getSelectedItem().toString();

        if (date.isEmpty()) {

            Toast.makeText(this,
                    "Please select an expiry date.",
                    Toast.LENGTH_SHORT).show();

            return;
        }

        // Validate date format.
        LocalDate selectedDate;

        try {

            selectedDate = LocalDate.parse(date);

        } catch (Exception e) {

            Toast.makeText(this,
                    "Invalid date. Please select again.",
                    Toast.LENGTH_SHORT).show();

            return;
        }

        // Prevent past expiry dates for new documents.
        // When editing, allow an existing expired document to be saved.
        if (editingDocumentId == -1 &&
                selectedDate.isBefore(LocalDate.now())) {

            Toast.makeText(this,
                    "Please select a future expiry date.",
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

        boolean success;

        if (editingDocumentId == -1) {

            // Add new document.
            success = databaseHelper.insertDocument(
                    vehicleId,
                    documentType,
                    date,
                    description
            );

        } else {

            // Update existing document.
            success = databaseHelper.updateDocument(
                    editingDocumentId,
                    vehicleId,
                    documentType,
                    date,
                    description
            );
        }

        if (success) {

            if (editingDocumentId == -1) {

                Toast.makeText(this,
                        "Document saved successfully!",
                        Toast.LENGTH_SHORT).show();

            } else {

                Toast.makeText(this,
                        "Document updated successfully!",
                        Toast.LENGTH_SHORT).show();
            }

            resetForm();
            displayDocuments();

        } else {

            Toast.makeText(this,
                    "Unable to save document.",
                    Toast.LENGTH_SHORT).show();
        }
    }

    // =========================================
    // EXPIRY STATUS
    // =========================================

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

    // =========================================
    // DISPLAY DOCUMENTS
    // =========================================

    private void displayDocuments() {

        documentContainer.removeAllViews();

        ArrayList<String> documents =
                databaseHelper.getAllDocuments();

        ArrayList<Integer> documentIds =
                databaseHelper.getAllDocumentIds();

        if (documents.isEmpty()) {

            TextView emptyMessage = new TextView(this);

            emptyMessage.setText("No documents available.");
            emptyMessage.setTextSize(16);

            documentContainer.addView(emptyMessage);

        } else {

            for (int i = 0; i < documents.size(); i++) {

                String document = documents.get(i);

                int documentId = documentIds.get(i);

                String expiryDate = "";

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

                // Document information.
                TextView documentText = new TextView(this);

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

                // Edit button.
                Button btnEdit = new Button(this);

                btnEdit.setText("Edit");

                btnEdit.setOnClickListener(v ->
                        editDocument(documentId)
                );

                // Delete button.
                Button btnDelete = new Button(this);

                btnDelete.setText("Delete");

                btnDelete.setOnClickListener(v ->
                        confirmDeleteDocument(documentId)
                );

                // Buttons layout.
                LinearLayout buttonLayout = new LinearLayout(this);

                buttonLayout.setOrientation(LinearLayout.HORIZONTAL);

                buttonLayout.addView(
                        btnEdit,
                        new LinearLayout.LayoutParams(
                                0,
                                LinearLayout.LayoutParams.WRAP_CONTENT,
                                1
                        )
                );

                buttonLayout.addView(
                        btnDelete,
                        new LinearLayout.LayoutParams(
                                0,
                                LinearLayout.LayoutParams.WRAP_CONTENT,
                                1
                        )
                );

                // Document card layout.
                LinearLayout cardLayout = new LinearLayout(this);

                cardLayout.setOrientation(LinearLayout.VERTICAL);
                cardLayout.setPadding(10, 10, 10, 10);

                cardLayout.addView(documentText);
                cardLayout.addView(buttonLayout);

                LinearLayout.LayoutParams params =
                        new LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.MATCH_PARENT,
                                LinearLayout.LayoutParams.WRAP_CONTENT
                        );

                params.setMargins(0, 8, 0, 8);

                documentContainer.addView(cardLayout, params);
            }
        }
    }

    // =========================================
    // EDIT DOCUMENT
    // =========================================

    private void editDocument(int documentId) {

        ArrayList<String> details =
                databaseHelper.getDocumentDetails(documentId);

        if (details.isEmpty()) {

            Toast.makeText(this,
                    "Document not found.",
                    Toast.LENGTH_SHORT).show();

            return;
        }

        int vehicleId = Integer.parseInt(details.get(0));

        String documentType = details.get(1);
        String expiryDate = details.get(2);
        String description = details.get(3);

        // Select saved vehicle.
        int vehiclePosition = vehicleIds.indexOf(vehicleId);

        if (vehiclePosition >= 0) {
            spDocumentVehicle.setSelection(vehiclePosition);
        }

        // Select saved document type.
        for (int i = 0; i < documentTypes.length; i++) {

            if (documentTypes[i].equals(documentType)) {

                spDocumentType.setSelection(i);
                break;
            }
        }

        etDocumentExpiryDate.setText(expiryDate);
        etDocumentDescription.setText(description);

        editingDocumentId = documentId;

        btnSaveDocument.setText("Update Document");

        Toast.makeText(this,
                "Edit the document and press Update Document.",
                Toast.LENGTH_LONG).show();
    }

    // =========================================
    // DELETE CONFIRMATION
    // =========================================

    private void confirmDeleteDocument(int documentId) {

        new AlertDialog.Builder(this)
                .setTitle("Delete Document")
                .setMessage(
                        "Are you sure you want to delete this document?"
                )
                .setPositiveButton("Delete", (dialog, which) -> {

                    boolean deleted =
                            databaseHelper.deleteDocument(documentId);

                    if (deleted) {

                        Toast.makeText(this,
                                "Document deleted successfully!",
                                Toast.LENGTH_SHORT).show();

                        if (editingDocumentId == documentId) {
                            resetForm();
                        }

                        displayDocuments();

                    } else {

                        Toast.makeText(this,
                                "Unable to delete document.",
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", (dialog, which) ->
                        dialog.dismiss()
                )
                .show();
    }

    // =========================================
    // RESET FORM
    // =========================================

    private void resetForm() {

        editingDocumentId = -1;

        etDocumentExpiryDate.setText("");
        etDocumentDescription.setText("");

        if (spDocumentVehicle.getCount() > 0) {
            spDocumentVehicle.setSelection(0);
        }

        if (spDocumentType.getCount() > 0) {
            spDocumentType.setSelection(0);
        }

        btnSaveDocument.setText("Save Document");
    }
}
