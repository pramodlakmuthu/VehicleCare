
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

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Calendar;

public class ServiceHistoryActivity extends AppCompatActivity {

    private Spinner spServiceVehicle, spServiceType;
    private EditText etServiceDate, etServiceCost, etServiceDescription;
    private Button btnSaveService;

    private LinearLayout serviceHistoryContainer;

    private DatabaseHelper databaseHelper;
    private ArrayList<Integer> vehicleIds;

    // -1 means a new service record is being added.
    private int editingServiceId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_service_history);

        // Connect XML views
        spServiceVehicle = findViewById(R.id.spServiceVehicle);
        spServiceType = findViewById(R.id.spServiceType);
        etServiceDate = findViewById(R.id.etServiceDate);
        etServiceCost = findViewById(R.id.etServiceCost);
        etServiceDescription = findViewById(R.id.etServiceDescription);
        btnSaveService = findViewById(R.id.btnSaveService);

        serviceHistoryContainer =
                findViewById(R.id.serviceHistoryContainer);

        databaseHelper = new DatabaseHelper(this);

        // Load data
        loadVehicles();
        loadServiceTypes();
        displayServiceRecords();

        // Open date picker
        etServiceDate.setOnClickListener(v -> showDatePicker());

        // Save or update service
        btnSaveService.setOnClickListener(v -> saveService());
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (databaseHelper != null && serviceHistoryContainer != null) {
            loadVehicles();
            displayServiceRecords();
        }
    }

    // Load saved vehicles into spinner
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

        spServiceVehicle.setAdapter(adapter);

        btnSaveService.setEnabled(!vehicleNames.isEmpty());

        if (vehicleNames.isEmpty()) {
            Toast.makeText(
                    this,
                    "Please add a vehicle first.",
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    // Load service types into spinner
    private void loadServiceTypes() {

        String[] serviceTypes = {
                "Full Service",
                "Oil Change",
                "Repair",
                "Tire Replacement",
                "Brake Service",
                "Other"
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                serviceTypes
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spServiceType.setAdapter(adapter);
    }

    // Display date picker
    private void showDatePicker() {

        Calendar calendar = Calendar.getInstance();

        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog =
                new DatePickerDialog(
                        this,
                        (view, selectedYear, selectedMonth, selectedDay) -> {

                            String date = String.format(
                                    java.util.Locale.getDefault(),
                                    "%04d-%02d-%02d",
                                    selectedYear,
                                    selectedMonth + 1,
                                    selectedDay
                            );

                            etServiceDate.setText(date);
                        },
                        year,
                        month,
                        day
                );

        datePickerDialog.show();
    }

    // Add a new service or update an existing one
    private void saveService() {

        if (vehicleIds == null || vehicleIds.isEmpty()) {
            Toast.makeText(
                    this,
                    "Please add a vehicle first.",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        String serviceDate = etServiceDate.getText()
                .toString().trim();

        String serviceCostText = etServiceCost.getText()
                .toString().trim();

        String description = etServiceDescription.getText()
                .toString().trim();

        if (serviceDate.isEmpty()) {
            etServiceDate.setError("Please select a date");
            etServiceDate.requestFocus();
            return;
        }

        if (serviceCostText.isEmpty()) {
            etServiceCost.setError("Please enter service cost");
            etServiceCost.requestFocus();
            return;
        }

        int selectedPosition =
                spServiceVehicle.getSelectedItemPosition();

        if (selectedPosition < 0 ||
                selectedPosition >= vehicleIds.size()) {

            Toast.makeText(
                    this,
                    "Please select a vehicle.",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        if (spServiceType.getSelectedItem() == null) {
            Toast.makeText(
                    this,
                    "Please select a service type.",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        double serviceCost;

        try {
            serviceCost = Double.parseDouble(serviceCostText);

            if (!Double.isFinite(serviceCost) || serviceCost < 0) {
                etServiceCost.setError("Enter a valid cost");
                etServiceCost.requestFocus();
                return;
            }

        } catch (NumberFormatException e) {
            etServiceCost.setError("Enter a valid cost");
            etServiceCost.requestFocus();
            return;
        }

        int vehicleId = vehicleIds.get(selectedPosition);

        String serviceType =
                spServiceType.getSelectedItem().toString();

        boolean success;

        if (editingServiceId == -1) {

            // Insert new service record
            success = databaseHelper.insertService(
                    vehicleId,
                    serviceDate,
                    serviceType,
                    serviceCost,
                    description
            );

        } else {

            // Update existing service record
            success = databaseHelper.updateService(
                    editingServiceId,
                    vehicleId,
                    serviceDate,
                    serviceType,
                    serviceCost,
                    description
            );
        }

        if (success) {

            if (editingServiceId == -1) {
                Toast.makeText(
                        this,
                        "Service record saved successfully.",
                        Toast.LENGTH_SHORT
                ).show();
            } else {
                Toast.makeText(
                        this,
                        "Service record updated successfully.",
                        Toast.LENGTH_SHORT
                ).show();
            }

            resetForm();
            displayServiceRecords();

        } else {

            Toast.makeText(
                    this,
                    "Operation failed. Please try again.",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    // Display all service records with Edit and Delete buttons
    private void displayServiceRecords() {

        serviceHistoryContainer.removeAllViews();

        ArrayList<String> serviceRecords =
                databaseHelper.getAllServiceRecords();

        ArrayList<Integer> serviceIds =
                databaseHelper.getAllServiceRecordIds();

        if (serviceRecords == null || serviceRecords.isEmpty()) {

            TextView emptyMessage = new TextView(this);

            emptyMessage.setText("No service records available.");
            emptyMessage.setTextSize(16);
            emptyMessage.setPadding(16, 20, 16, 20);

            serviceHistoryContainer.addView(emptyMessage);
            return;
        }

        if (serviceIds == null || serviceIds.isEmpty()) {
            return;
        }

        int count = Math.min(
                serviceRecords.size(),
                serviceIds.size()
        );

        for (int i = 0; i < count; i++) {

            final int serviceId = serviceIds.get(i);
            final String serviceText = serviceRecords.get(i);

            // Record card
            LinearLayout card = new LinearLayout(this);

            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(20, 16, 20, 16);

            LinearLayout.LayoutParams cardParams =
                    new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                    );

            cardParams.setMargins(0, 8, 0, 8);
            card.setLayoutParams(cardParams);

            android.graphics.drawable.GradientDrawable background =
                    new android.graphics.drawable.GradientDrawable();

            background.setColor(android.graphics.Color.WHITE);
            background.setCornerRadius(16);
            background.setStroke(
                    1,
                    android.graphics.Color.LTGRAY
            );

            card.setBackground(background);

            // Service details
            TextView recordText = new TextView(this);

            recordText.setText(serviceText);
            recordText.setTextSize(15);
            recordText.setTextColor(android.graphics.Color.BLACK);

            card.addView(recordText);

            // Buttons layout
            LinearLayout buttonLayout = new LinearLayout(this);

            buttonLayout.setOrientation(LinearLayout.HORIZONTAL);
            buttonLayout.setPadding(0, 12, 0, 0);

            // Edit button
            Button btnEdit = new Button(this);
            btnEdit.setText("Edit");

            // Delete button
            Button btnDelete = new Button(this);
            btnDelete.setText("Delete");

            // Give each button its own layout parameters
            LinearLayout.LayoutParams editParams =
                    new LinearLayout.LayoutParams(
                            0,
                            LinearLayout.LayoutParams.WRAP_CONTENT,
                            1
                    );

            editParams.setMargins(4, 0, 4, 0);

            LinearLayout.LayoutParams deleteParams =
                    new LinearLayout.LayoutParams(
                            0,
                            LinearLayout.LayoutParams.WRAP_CONTENT,
                            1
                    );

            deleteParams.setMargins(4, 0, 4, 0);

            buttonLayout.addView(btnEdit, editParams);
            buttonLayout.addView(btnDelete, deleteParams);

            card.addView(buttonLayout);

            serviceHistoryContainer.addView(card);

            // Edit action
            btnEdit.setOnClickListener(v ->
                    editServiceRecord(serviceId)
            );

            // Delete action
            btnDelete.setOnClickListener(v ->
                    confirmDeleteService(serviceId)
            );
        }
    }

    // Load selected record into the form for editing
    private void editServiceRecord(int serviceId) {

        ArrayList<String> details =
                databaseHelper.getServiceRecordDetails(serviceId);

        if (details == null || details.size() < 5) {

            Toast.makeText(
                    this,
                    "Could not load service record.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        try {

            int vehicleId = Integer.parseInt(details.get(0));

            int vehiclePosition = vehicleIds.indexOf(vehicleId);

            if (vehiclePosition == -1) {

                Toast.makeText(
                        this,
                        "The vehicle for this record is unavailable.",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            // Select vehicle
            spServiceVehicle.setSelection(vehiclePosition);

            // Set date
            etServiceDate.setText(details.get(1));

            // Select service type
            String serviceType = details.get(2);

            for (int i = 0;
                 i < spServiceType.getCount();
                 i++) {

                if (spServiceType.getItemAtPosition(i)
                        .toString().equals(serviceType)) {

                    spServiceType.setSelection(i);
                    break;
                }
            }

            // Set cost and description
            etServiceCost.setText(details.get(3));
            etServiceDescription.setText(details.get(4));

            // Enter edit mode
            editingServiceId = serviceId;

            btnSaveService.setText("Update Service");

            Toast.makeText(
                    this,
                    "Edit the details and press Update Service.",
                    Toast.LENGTH_LONG
            ).show();

        } catch (Exception e) {

            Toast.makeText(
                    this,
                    "Unable to edit this service record.",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    // Ask for confirmation before deleting
    private void confirmDeleteService(int serviceId) {

        new AlertDialog.Builder(this)
                .setTitle("Delete Service Record")
                .setMessage(
                        "Are you sure you want to delete this service record?"
                )
                .setPositiveButton("Delete", (dialog, which) -> {

                    boolean deleted =
                            databaseHelper.deleteService(serviceId);

                    if (deleted) {

                        Toast.makeText(
                                this,
                                "Service record deleted successfully.",
                                Toast.LENGTH_SHORT
                        ).show();

                        if (editingServiceId == serviceId) {
                            resetForm();
                        }

                        displayServiceRecords();

                    } else {

                        Toast.makeText(
                                this,
                                "Unable to delete service record.",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    // Clear form and return to add mode
    private void resetForm() {

        editingServiceId = -1;

        etServiceDate.setText("");
        etServiceCost.setText("");
        etServiceDescription.setText("");

        if (spServiceVehicle.getCount() > 0) {
            spServiceVehicle.setSelection(0);
        }

        if (spServiceType.getCount() > 0) {
            spServiceType.setSelection(0);
        }

        btnSaveService.setText("Save Service");
    }
}