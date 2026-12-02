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
import java.util.Locale;

public class MaintenanceRemindersActivity extends AppCompatActivity {

    Spinner spReminderVehicle;
    EditText etReminderTitle, etReminderDate;
    EditText etReminderDescription;
    Button btnSaveReminder;
    LinearLayout reminderContainer;

    DatabaseHelper databaseHelper;

    ArrayList<Integer> vehicleIds;

    // -1 means a new reminder is being added
    private int editingReminderId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_maintenance_reminders);

        spReminderVehicle = findViewById(R.id.spReminderVehicle);
        etReminderTitle = findViewById(R.id.etReminderTitle);
        etReminderDate = findViewById(R.id.etReminderDate);
        etReminderDescription =
                findViewById(R.id.etReminderDescription);

        btnSaveReminder = findViewById(R.id.btnSaveReminder);
        reminderContainer = findViewById(R.id.reminderContainer);

        databaseHelper = new DatabaseHelper(this);

        loadVehicles();
        displayReminders();

        etReminderDate.setOnClickListener(v -> showDatePicker());

        btnSaveReminder.setOnClickListener(v -> saveReminder());
    }

    @Override
    protected void onResume() {
        super.onResume();

        loadVehicles();
        displayReminders();
    }

    // Load registered vehicles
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

        spReminderVehicle.setAdapter(adapter);

        btnSaveReminder.setEnabled(!vehicleNames.isEmpty());

        if (vehicleNames.isEmpty()) {
            Toast.makeText(
                    this,
                    "Please add a vehicle first.",
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    // Show date picker
    private void showDatePicker() {

        Calendar calendar = Calendar.getInstance();

        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog =
                new DatePickerDialog(
                        this,
                        (view, selectedYear,
                         selectedMonth, selectedDay) -> {

                            String date = String.format(
                                    Locale.US,
                                    "%04d-%02d-%02d",
                                    selectedYear,
                                    selectedMonth + 1,
                                    selectedDay
                            );

                            etReminderDate.setText(date);
                        },
                        year,
                        month,
                        day
                );

        datePickerDialog.show();
    }

    // Save a new reminder or update an existing reminder
    private void saveReminder() {

        if (vehicleIds == null || vehicleIds.isEmpty()) {
            Toast.makeText(
                    this,
                    "Please add a vehicle first.",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        String title =
                etReminderTitle.getText().toString().trim();

        String date =
                etReminderDate.getText().toString().trim();

        String description =
                etReminderDescription.getText().toString().trim();

        if (title.isEmpty() || date.isEmpty()) {
            Toast.makeText(
                    this,
                    "Please enter reminder title and date.",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        int selectedPosition =
                spReminderVehicle.getSelectedItemPosition();

        if (selectedPosition < 0 ||
                selectedPosition >= vehicleIds.size()) {

            Toast.makeText(
                    this,
                    "Please select a vehicle.",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        int vehicleId = vehicleIds.get(selectedPosition);

        boolean result;

        if (editingReminderId == -1) {

            // Add a new reminder
            result = databaseHelper.insertReminder(
                    vehicleId,
                    title,
                    date,
                    description
            );

            if (result) {
                Toast.makeText(
                        this,
                        "Reminder saved successfully!",
                        Toast.LENGTH_SHORT
                ).show();
            }

        } else {

            // Update an existing reminder
            result = databaseHelper.updateReminder(
                    editingReminderId,
                    vehicleId,
                    title,
                    date,
                    description
            );

            if (result) {
                Toast.makeText(
                        this,
                        "Reminder updated successfully!",
                        Toast.LENGTH_SHORT
                ).show();
            }
        }

        if (result) {
            resetForm();
            displayReminders();
        } else {
            Toast.makeText(
                    this,
                    "Unable to save reminder.",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    // Display saved reminders with Edit and Delete buttons
    private void displayReminders() {

        reminderContainer.removeAllViews();

        ArrayList<String> reminders =
                databaseHelper.getAllReminders();

        ArrayList<Integer> reminderIds =
                databaseHelper.getAllReminderIds();

        if (reminders.isEmpty()) {

            TextView emptyMessage = new TextView(this);
            emptyMessage.setText("No reminders available.");
            emptyMessage.setTextSize(16);

            reminderContainer.addView(emptyMessage);
            return;
        }

        for (int i = 0; i < reminders.size(); i++) {

            String reminder = reminders.get(i);
            int reminderId = reminderIds.get(i);

            LinearLayout reminderCard =
                    new LinearLayout(this);

            reminderCard.setOrientation(LinearLayout.VERTICAL);
            reminderCard.setPadding(20, 20, 20, 20);

            reminderCard.setBackgroundResource(
                    android.R.drawable.dialog_holo_light_frame
            );

            TextView reminderText = new TextView(this);
            reminderText.setText(reminder);
            reminderText.setTextSize(16);

            reminderCard.addView(reminderText);

            // Button row
            LinearLayout buttonRow =
                    new LinearLayout(this);

            buttonRow.setOrientation(LinearLayout.HORIZONTAL);

            Button btnEdit = new Button(this);
            btnEdit.setText("Edit");

            Button btnDelete = new Button(this);
            btnDelete.setText("Delete");

            LinearLayout.LayoutParams editParams =
                    new LinearLayout.LayoutParams(
                            0,
                            LinearLayout.LayoutParams.WRAP_CONTENT,
                            1
                    );

            editParams.setMargins(0, 12, 8, 0);

            LinearLayout.LayoutParams deleteParams =
                    new LinearLayout.LayoutParams(
                            0,
                            LinearLayout.LayoutParams.WRAP_CONTENT,
                            1
                    );

            deleteParams.setMargins(8, 12, 0, 0);

            buttonRow.addView(btnEdit, editParams);
            buttonRow.addView(btnDelete, deleteParams);

            reminderCard.addView(buttonRow);

            LinearLayout.LayoutParams cardParams =
                    new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                    );

            cardParams.setMargins(0, 8, 0, 8);

            reminderContainer.addView(reminderCard, cardParams);

            // Edit button
            btnEdit.setOnClickListener(
                    v -> editReminder(reminderId)
            );

            // Delete button
            btnDelete.setOnClickListener(
                    v -> confirmDeleteReminder(reminderId)
            );
        }
    }

    // Load selected reminder details into the form
    private void editReminder(int reminderId) {

        ArrayList<String> details =
                databaseHelper.getReminderDetails(reminderId);

        if (details.size() < 4) {
            Toast.makeText(
                    this,
                    "Unable to load reminder details.",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        int vehicleId = Integer.parseInt(details.get(0));

        int vehiclePosition = vehicleIds.indexOf(vehicleId);

        if (vehiclePosition == -1) {
            Toast.makeText(
                    this,
                    "The vehicle for this reminder was not found.",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        editingReminderId = reminderId;

        spReminderVehicle.setSelection(vehiclePosition);

        etReminderTitle.setText(details.get(1));
        etReminderDate.setText(details.get(2));
        etReminderDescription.setText(details.get(3));

        btnSaveReminder.setText("Update Reminder");

        Toast.makeText(
                this,
                "Edit the reminder and press Update Reminder.",
                Toast.LENGTH_LONG
        ).show();
    }

    // Ask for confirmation before deleting
    private void confirmDeleteReminder(int reminderId) {

        new AlertDialog.Builder(this)
                .setTitle("Delete Reminder")
                .setMessage(
                        "Are you sure you want to delete this reminder?"
                )
                .setPositiveButton("Delete", (dialog, which) -> {

                    boolean isDeleted =
                            databaseHelper.deleteReminder(reminderId);

                    if (isDeleted) {

                        Toast.makeText(
                                this,
                                "Reminder deleted successfully!",
                                Toast.LENGTH_SHORT
                        ).show();

                        if (editingReminderId == reminderId) {
                            resetForm();
                        }

                        displayReminders();

                    } else {

                        Toast.makeText(
                                this,
                                "Unable to delete reminder.",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    // Clear the form and return to Add Reminder mode
    private void resetForm() {

        editingReminderId = -1;

        etReminderTitle.setText("");
        etReminderDate.setText("");
        etReminderDescription.setText("");

        btnSaveReminder.setText("Save Reminder");

        if (spReminderVehicle.getCount() > 0) {
            spReminderVehicle.setSelection(0);
        }
    }
}