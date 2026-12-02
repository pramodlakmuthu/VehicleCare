
package com.example.vehicle_care;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.app.AlertDialog;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private Button btnAddVehicle;
    private LinearLayout vehicleContainer;
    private LinearLayout btnServiceHistory;
    private LinearLayout btnMaintenanceReminders;
    private LinearLayout btnDocumentExpiry;
    private LinearLayout btnVehicleDetails;

    private TextView tvTotalVehicles;
    private TextView tvTotalServices;
    private TextView tvTotalReminders;
    private TextView tvTotalDocuments;

    private DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        btnAddVehicle = findViewById(R.id.btnAddVehicle);
        vehicleContainer = findViewById(R.id.vehicleContainer);
        btnServiceHistory = findViewById(R.id.btnServiceHistory);
        btnMaintenanceReminders =
                findViewById(R.id.btnMaintenanceReminders);
        btnDocumentExpiry = findViewById(R.id.btnDocumentExpiry);
        btnVehicleDetails = findViewById(R.id.btnVehicleDetails);

        tvTotalVehicles = findViewById(R.id.tvTotalVehicles);
        tvTotalServices = findViewById(R.id.tvTotalServices);
        tvTotalReminders = findViewById(R.id.tvTotalReminders);
        tvTotalDocuments = findViewById(R.id.tvTotalDocuments);

        databaseHelper = new DatabaseHelper(this);

        btnAddVehicle.setOnClickListener(v -> {
            startActivity(new Intent(
                    MainActivity.this,
                    AddVehicleActivity.class
            ));
        });

        btnServiceHistory.setOnClickListener(v -> {
            startActivity(new Intent(
                    MainActivity.this,
                    ServiceHistoryActivity.class
            ));
        });

        btnMaintenanceReminders.setOnClickListener(v -> {
            startActivity(new Intent(
                    MainActivity.this,
                    MaintenanceRemindersActivity.class
            ));
        });

        btnDocumentExpiry.setOnClickListener(v -> {
            startActivity(new Intent(
                    MainActivity.this,
                    DocumentExpiryActivity.class
            ));
        });

        btnVehicleDetails.setOnClickListener(v -> {
            startActivity(new Intent(
                    MainActivity.this,
                    VehicleDetailsActivity.class
            ));
        });

        displayVehicles();
        updateDashboardCounts();
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (databaseHelper != null) {
            displayVehicles();
            updateDashboardCounts();
        }
    }

    // Update dashboard summary numbers
    private void updateDashboardCounts() {

        tvTotalVehicles.setText(
                String.valueOf(databaseHelper.getVehicleCount())
        );

        tvTotalServices.setText(
                String.valueOf(databaseHelper.getServiceCount())
        );

        tvTotalReminders.setText(
                String.valueOf(databaseHelper.getReminderCount())
        );

        tvTotalDocuments.setText(
                String.valueOf(databaseHelper.getDocumentCount())
        );
    }

    // Display saved vehicles with Delete buttons
    private void displayVehicles() {

        vehicleContainer.removeAllViews();

        ArrayList<String> vehicles =
                databaseHelper.getAllVehicles();

        ArrayList<Integer> vehicleIds =
                databaseHelper.getVehicleIds();

        if (vehicles.isEmpty()) {

            TextView emptyMessage = new TextView(this);
            emptyMessage.setText("No vehicles added yet.");
            emptyMessage.setTextSize(16);
            emptyMessage.setPadding(8, 12, 8, 12);

            vehicleContainer.addView(emptyMessage);

        } else {

            for (int i = 0; i < vehicles.size(); i++) {

                final int vehicleId = vehicleIds.get(i);

                LinearLayout vehicleCard =
                        new LinearLayout(this);

                vehicleCard.setOrientation(
                        LinearLayout.VERTICAL
                );

                vehicleCard.setPadding(20, 20, 20, 20);
                vehicleCard.setBackgroundResource(
                        android.R.drawable.dialog_holo_light_frame
                );

                TextView vehicleText = new TextView(this);

                vehicleText.setText(vehicles.get(i));
                vehicleText.setTextSize(16);

                vehicleCard.addView(vehicleText);

                Button btnDelete = new Button(this);

                btnDelete.setText("Delete Vehicle");

                vehicleCard.addView(btnDelete);

                btnDelete.setOnClickListener(v -> {

                    new AlertDialog.Builder(MainActivity.this)
                            .setTitle("Delete Vehicle?")
                            .setMessage(
                                    "Are you sure you want to delete this vehicle?\n\n" +
                                            "Its service history, maintenance reminders " +
                                            "and document records will also be deleted."
                            )
                            .setPositiveButton("Delete", (dialog, which) -> {

                                boolean deleted =
                                        databaseHelper.deleteVehicle(vehicleId);

                                if (deleted) {

                                    Toast.makeText(
                                            MainActivity.this,
                                            "Vehicle deleted successfully",
                                            Toast.LENGTH_SHORT
                                    ).show();

                                    displayVehicles();
                                    updateDashboardCounts();

                                } else {

                                    Toast.makeText(
                                            MainActivity.this,
                                            "Vehicle deletion failed",
                                            Toast.LENGTH_SHORT
                                    ).show();
                                }
                            })
                            .setNegativeButton("Cancel", null)
                            .show();
                });

                LinearLayout.LayoutParams params =
                        new LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.MATCH_PARENT,
                                LinearLayout.LayoutParams.WRAP_CONTENT
                        );

                params.setMargins(0, 8, 0, 8);

                vehicleContainer.addView(vehicleCard, params);
            }
        }
    }
}
