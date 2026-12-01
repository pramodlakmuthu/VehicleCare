
package com.example.vehicle_care;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "vehiclecare.db";
    private static final int DATABASE_VERSION = 4;

    private static final String TABLE_VEHICLES = "vehicles";
    private static final String TABLE_SERVICES = "service_records";
    private static final String TABLE_REMINDERS = "maintenance_reminders";
    private static final String TABLE_DOCUMENTS = "vehicle_documents";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        String createVehiclesTable =
                "CREATE TABLE vehicles (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "car_name TEXT, " +
                        "registration TEXT UNIQUE, " +
                        "model TEXT, " +
                        "manufacturing_year INTEGER, " +
                        "fuel_type TEXT)";

        db.execSQL(createVehiclesTable);

        createServiceTable(db);
        createReminderTable(db);
        createDocumentTable(db);
    }

    // Create service history table
    private void createServiceTable(SQLiteDatabase db) {

        String createServicesTable =
                "CREATE TABLE service_records (" +
                        "service_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "vehicle_id INTEGER, " +
                        "service_date TEXT, " +
                        "service_type TEXT, " +
                        "service_cost REAL, " +
                        "description TEXT, " +
                        "FOREIGN KEY(vehicle_id) REFERENCES vehicles(id) " +
                        "ON DELETE CASCADE)";

        db.execSQL(createServicesTable);
    }

    // Create maintenance reminders table
    private void createReminderTable(SQLiteDatabase db) {

        String createReminderTable =
                "CREATE TABLE maintenance_reminders (" +
                        "reminder_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "vehicle_id INTEGER, " +
                        "reminder_title TEXT, " +
                        "reminder_date TEXT, " +
                        "reminder_description TEXT, " +
                        "FOREIGN KEY(vehicle_id) REFERENCES vehicles(id) " +
                        "ON DELETE CASCADE)";

        db.execSQL(createReminderTable);
    }

    // Create document expiry table
    private void createDocumentTable(SQLiteDatabase db) {

        String createDocumentTable =
                "CREATE TABLE vehicle_documents (" +
                        "document_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "vehicle_id INTEGER, " +
                        "document_type TEXT, " +
                        "expiry_date TEXT, " +
                        "description TEXT, " +
                        "FOREIGN KEY(vehicle_id) REFERENCES vehicles(id) " +
                        "ON DELETE CASCADE)";

        db.execSQL(createDocumentTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db,
                          int oldVersion,
                          int newVersion) {

        if (oldVersion < 2) {
            createServiceTable(db);
        }

        if (oldVersion < 3) {
            createReminderTable(db);
        }

        if (oldVersion < 4) {
            createDocumentTable(db);
        }
    }

    // Insert vehicle
    public boolean insertVehicle(String carName,
                                 String registration,
                                 String model,
                                 int year,
                                 String fuelType) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put("car_name", carName);
        values.put("registration", registration);
        values.put("model", model);
        values.put("manufacturing_year", year);
        values.put("fuel_type", fuelType);

        long result = db.insert(TABLE_VEHICLES, null, values);

        return result != -1;
    }

    // Get all vehicles for dashboard
    public ArrayList<String> getAllVehicles() {

        ArrayList<String> vehicleList = new ArrayList<>();

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM vehicles ORDER BY id DESC",
                null
        );

        if (cursor.moveToFirst()) {
            do {
                String carName = cursor.getString(1);
                String registration = cursor.getString(2);
                String model = cursor.getString(3);
                String year = cursor.getString(4);
                String fuelType = cursor.getString(5);

                String vehicleDetails =
                        carName + "\n" +
                                "Registration: " + registration + "\n" +
                                "Model: " + model + "\n" +
                                "Year: " + year + "\n" +
                                "Fuel: " + fuelType;

                vehicleList.add(vehicleDetails);

            } while (cursor.moveToNext());
        }

        cursor.close();

        return vehicleList;
    }

    // Get vehicle names
    public ArrayList<String> getVehicleNames() {

        ArrayList<String> vehicleNames = new ArrayList<>();

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT car_name, registration FROM vehicles ORDER BY id DESC",
                null
        );

        if (cursor.moveToFirst()) {
            do {
                String name = cursor.getString(0);
                String registration = cursor.getString(1);

                vehicleNames.add(name + " - " + registration);

            } while (cursor.moveToNext());
        }

        cursor.close();

        return vehicleNames;
    }

    // Get vehicle IDs
    public ArrayList<Integer> getVehicleIds() {

        ArrayList<Integer> vehicleIds = new ArrayList<>();

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT id FROM vehicles ORDER BY id DESC",
                null
        );

        if (cursor.moveToFirst()) {
            do {
                vehicleIds.add(cursor.getInt(0));
            } while (cursor.moveToNext());
        }

        cursor.close();

        return vehicleIds;
    }

    // Insert service record
    public boolean insertService(int vehicleId,
                                 String serviceDate,
                                 String serviceType,
                                 double serviceCost,
                                 String description) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put("vehicle_id", vehicleId);
        values.put("service_date", serviceDate);
        values.put("service_type", serviceType);
        values.put("service_cost", serviceCost);
        values.put("description", description);

        long result = db.insert(TABLE_SERVICES, null, values);

        return result != -1;
    }

    // Get all service records
    public ArrayList<String> getAllServiceRecords() {

        ArrayList<String> serviceList = new ArrayList<>();

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT vehicles.car_name, vehicles.registration, " +
                        "service_records.service_date, " +
                        "service_records.service_type, " +
                        "service_records.service_cost, " +
                        "service_records.description " +
                        "FROM service_records " +
                        "INNER JOIN vehicles " +
                        "ON service_records.vehicle_id = vehicles.id " +
                        "ORDER BY service_records.service_id DESC",
                null
        );

        if (cursor.moveToFirst()) {
            do {
                String carName = cursor.getString(0);
                String registration = cursor.getString(1);
                String date = cursor.getString(2);
                String type = cursor.getString(3);
                String cost = cursor.getString(4);
                String description = cursor.getString(5);

                String serviceDetails =
                        carName + " (" + registration + ")\n" +
                                "Date: " + date + "\n" +
                                "Service: " + type + "\n" +
                                "Cost: " + cost + "\n" +
                                "Description: " + description;

                serviceList.add(serviceDetails);

            } while (cursor.moveToNext());
        }

        cursor.close();

        return serviceList;
    }

    // Insert maintenance reminder
    public boolean insertReminder(int vehicleId,
                                  String title,
                                  String date,
                                  String description) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put("vehicle_id", vehicleId);
        values.put("reminder_title", title);
        values.put("reminder_date", date);
        values.put("reminder_description", description);

        long result = db.insert(TABLE_REMINDERS, null, values);

        return result != -1;
    }

    // Get all maintenance reminders
    public ArrayList<String> getAllReminders() {

        ArrayList<String> reminderList = new ArrayList<>();

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT vehicles.car_name, " +
                        "vehicles.registration, " +
                        "maintenance_reminders.reminder_title, " +
                        "maintenance_reminders.reminder_date, " +
                        "maintenance_reminders.reminder_description " +
                        "FROM maintenance_reminders " +
                        "INNER JOIN vehicles " +
                        "ON maintenance_reminders.vehicle_id = vehicles.id " +
                        "ORDER BY maintenance_reminders.reminder_id DESC",
                null
        );

        if (cursor.moveToFirst()) {
            do {
                String carName = cursor.getString(0);
                String registration = cursor.getString(1);
                String title = cursor.getString(2);
                String date = cursor.getString(3);
                String description = cursor.getString(4);

                String reminderDetails =
                        carName + " (" + registration + ")\n" +
                                "Reminder: " + title + "\n" +
                                "Date: " + date + "\n" +
                                "Description: " + description;

                reminderList.add(reminderDetails);

            } while (cursor.moveToNext());
        }

        cursor.close();

        return reminderList;
    }

    // Insert document
    public boolean insertDocument(int vehicleId,
                                  String documentType,
                                  String expiryDate,
                                  String description) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put("vehicle_id", vehicleId);
        values.put("document_type", documentType);
        values.put("expiry_date", expiryDate);
        values.put("description", description);

        long result = db.insert(TABLE_DOCUMENTS, null, values);

        return result != -1;
    }

    // Get all documents
    public ArrayList<String> getAllDocuments() {

        ArrayList<String> documentList = new ArrayList<>();

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT vehicles.car_name, " +
                        "vehicles.registration, " +
                        "vehicle_documents.document_type, " +
                        "vehicle_documents.expiry_date, " +
                        "vehicle_documents.description " +
                        "FROM vehicle_documents " +
                        "INNER JOIN vehicles " +
                        "ON vehicle_documents.vehicle_id = vehicles.id " +
                        "ORDER BY vehicle_documents.document_id DESC",
                null
        );

        if (cursor.moveToFirst()) {
            do {
                String carName = cursor.getString(0);
                String registration = cursor.getString(1);
                String type = cursor.getString(2);
                String date = cursor.getString(3);
                String description = cursor.getString(4);

                String documentDetails =
                        carName + " (" + registration + ")\n" +
                                "Document: " + type + "\n" +
                                "Expiry Date: " + date + "\n" +
                                "Description: " + description;

                documentList.add(documentDetails);

            } while (cursor.moveToNext());
        }

        cursor.close();

        return documentList;
    }

    // Get total number of registered vehicles
    public int getVehicleCount() {

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM " + TABLE_VEHICLES,
                null
        );

        int count = 0;

        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }

        cursor.close();

        return count;
    }

    // Get total number of service records
    public int getServiceCount() {

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM " + TABLE_SERVICES,
                null
        );

        int count = 0;

        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }

        cursor.close();

        return count;
    }

    // Get total number of maintenance reminders
    public int getReminderCount() {

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM " + TABLE_REMINDERS,
                null
        );

        int count = 0;

        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }

        cursor.close();

        return count;
    }

    // Get total number of saved documents
    public int getDocumentCount() {

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM " + TABLE_DOCUMENTS,
                null
        );

        int count = 0;

        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }

        cursor.close();

        return count;
    }

    // Get details of one vehicle using its ID
    public ArrayList<String> getVehicleDetails(int vehicleId) {

        ArrayList<String> vehicleDetails = new ArrayList<>();

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT car_name, registration, model, " +
                        "manufacturing_year, fuel_type " +
                        "FROM vehicles WHERE id = ?",
                new String[]{String.valueOf(vehicleId)}
        );

        if (cursor.moveToFirst()) {

            vehicleDetails.add(cursor.getString(0));
            vehicleDetails.add(cursor.getString(1));
            vehicleDetails.add(cursor.getString(2));
            vehicleDetails.add(cursor.getString(3));
            vehicleDetails.add(cursor.getString(4));
        }

        cursor.close();

        return vehicleDetails;
    }


}
