
package com.example.vehicle_care;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class VehicleDetailsActivity extends AppCompatActivity {

    Spinner spDetailsVehicle;

    TextView tvDetailsCarName;
    TextView tvDetailsRegistration;
    TextView tvDetailsModel;
    TextView tvDetailsYear;
    TextView tvDetailsFuel;

    DatabaseHelper databaseHelper;

    ArrayList<Integer> vehicleIds;
    ArrayList<String> vehicleNames;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vehicle_details);

        databaseHelper = new DatabaseHelper(this);

        spDetailsVehicle = findViewById(R.id.spDetailsVehicle);

        tvDetailsCarName = findViewById(R.id.tvDetailsCarName);
        tvDetailsRegistration = findViewById(R.id.tvDetailsRegistration);
        tvDetailsModel = findViewById(R.id.tvDetailsModel);
        tvDetailsYear = findViewById(R.id.tvDetailsYear);
        tvDetailsFuel = findViewById(R.id.tvDetailsFuel);

        loadVehicles();
    }

    private void loadVehicles() {

        vehicleIds = databaseHelper.getVehicleIds();
        vehicleNames = databaseHelper.getVehicleNames();

        if (vehicleIds.isEmpty()) {
            Toast.makeText(this,
                    "No vehicles registered yet",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                vehicleNames
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spDetailsVehicle.setAdapter(adapter);

        spDetailsVehicle.setOnItemSelectedListener(
                new AdapterView.OnItemSelectedListener() {

                    @Override
                    public void onItemSelected(
                            AdapterView<?> parent,
                            View view,
                            int position,
                            long id) {

                        int selectedVehicleId = vehicleIds.get(position);

                        displayVehicleDetails(selectedVehicleId);
                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> parent) {
                    }
                }
        );
    }

    private void displayVehicleDetails(int vehicleId) {

        ArrayList<String> details =
                databaseHelper.getVehicleDetails(vehicleId);

        if (details.size() == 5) {

            tvDetailsCarName.setText(details.get(0));
            tvDetailsRegistration.setText(details.get(1));
            tvDetailsModel.setText(details.get(2));
            tvDetailsYear.setText(details.get(3));
            tvDetailsFuel.setText(details.get(4));

        }
    }
}
