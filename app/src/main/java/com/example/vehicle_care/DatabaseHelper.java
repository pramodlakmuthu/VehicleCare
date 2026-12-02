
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
        createVehicleTable(db);
        createServiceTable(db);
        createReminderTable(db);
        createDocumentTable(db);
    }

    private void createVehicleTable(SQLiteDatabase db) {
        db.execSQL(
                "CREATE TABLE IF NOT EXISTS vehicles (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "car_name TEXT, " +
                        "registration TEXT UNIQUE, " +
                        "model TEXT, " +
                        "manufacturing_year INTEGER, " +
                        "fuel_type TEXT)"
        );
    }

    private void createServiceTable(SQLiteDatabase db) {
        db.execSQL(
                "CREATE TABLE IF NOT EXISTS service_records (" +
                        "service_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "vehicle_id INTEGER, " +
                        "service_date TEXT, " +
                        "service_type TEXT, " +
                        "service_cost REAL, " +
                        "description TEXT, " +
                        "FOREIGN KEY(vehicle_id) REFERENCES vehicles(id) " +
                        "ON DELETE CASCADE)"
        );
    }

    private void createReminderTable(SQLiteDatabase db) {
        db.execSQL(
                "CREATE TABLE IF NOT EXISTS maintenance_reminders (" +
                        "reminder_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "vehicle_id INTEGER, " +
                        "reminder_title TEXT, " +
                        "reminder_date TEXT, " +
                        "reminder_description TEXT, " +
                        "FOREIGN KEY(vehicle_id) REFERENCES vehicles(id) " +
                        "ON DELETE CASCADE)"
        );
    }

    private void createDocumentTable(SQLiteDatabase db) {
        db.execSQL(
                "CREATE TABLE IF NOT EXISTS vehicle_documents (" +
                        "document_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "vehicle_id INTEGER, " +
                        "document_type TEXT, " +
                        "expiry_date TEXT, " +
                        "description TEXT, " +
                        "FOREIGN KEY(vehicle_id) REFERENCES vehicles(id) " +
                        "ON DELETE CASCADE)"
        );
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {

        // Preserve existing records and create any missing tables.
        createVehicleTable(db);
        createServiceTable(db);
        createReminderTable(db);
        createDocumentTable(db);
    }

    // =====================================================
    // VEHICLE METHODS
    // =====================================================

    public boolean insertVehicle(
            String carName,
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

        long result = db.insert("vehicles", null, values);

        return result != -1;
    }

    public ArrayList<String> getAllVehicles() {

        ArrayList<String> vehicleList = new ArrayList<>();

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM vehicles ORDER BY id DESC",
                null
        );

        if (cursor.moveToFirst()) {
            do {
                String vehicle =
                        "Car Name: " + cursor.getString(1) +
                                "\nRegistration: " + cursor.getString(2) +
                                "\nModel: " + cursor.getString(3) +
                                "\nManufacturing Year: " + cursor.getInt(4) +
                                "\nFuel Type: " + cursor.getString(5);

                vehicleList.add(vehicle);

            } while (cursor.moveToNext());
        }

        cursor.close();

        return vehicleList;
    }

    public ArrayList<String> getVehicleNames() {

        ArrayList<String> names = new ArrayList<>();

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT car_name FROM vehicles ORDER BY id DESC",
                null
        );

        if (cursor.moveToFirst()) {
            do {
                names.add(cursor.getString(0));
            } while (cursor.moveToNext());
        }

        cursor.close();

        return names;
    }

    public ArrayList<Integer> getVehicleIds() {

        ArrayList<Integer> ids = new ArrayList<>();

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT id FROM vehicles ORDER BY id DESC",
                null
        );

        if (cursor.moveToFirst()) {
            do {
                ids.add(cursor.getInt(0));
            } while (cursor.moveToNext());
        }

        cursor.close();

        return ids;
    }

    public ArrayList<String> getVehicleDetails(int vehicleId) {

        ArrayList<String> details = new ArrayList<>();

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM vehicles WHERE id = ?",
                new String[]{String.valueOf(vehicleId)}
        );

        if (cursor.moveToFirst()) {
            details.add(cursor.getString(1)); // Car name
            details.add(cursor.getString(2)); // Registration
            details.add(cursor.getString(3)); // Model
            details.add(cursor.getString(4)); // Manufacturing year
            details.add(cursor.getString(5)); // Fuel type
        }

        cursor.close();

        return details;
    }

    public boolean deleteVehicle(int vehicleId) {

        SQLiteDatabase db = this.getWritableDatabase();

        int result = db.delete(
                "vehicles",
                "id = ?",
                new String[]{String.valueOf(vehicleId)}
        );

        return result > 0;
    }

    public int getVehicleCount() {

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM vehicles",
                null
        );

        int count = 0;

        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }

        cursor.close();

        return count;
    }

    // =====================================================
    // SERVICE HISTORY METHODS
    // =====================================================

    public boolean insertService(
            int vehicleId,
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

        long result = db.insert("service_records", null, values);

        return result != -1;
    }

    public ArrayList<String> getAllServiceRecords() {

        ArrayList<String> records = new ArrayList<>();

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT s.*, v.car_name " +
                        "FROM service_records s " +
                        "INNER JOIN vehicles v ON s.vehicle_id = v.id " +
                        "ORDER BY s.service_id DESC",
                null
        );

        if (cursor.moveToFirst()) {
            do {
                String record =
                        "Vehicle: " + cursor.getString(6) +
                                "\nService Date: " + cursor.getString(2) +
                                "\nService Type: " + cursor.getString(3) +
                                "\nService Cost: " + cursor.getDouble(4) +
                                "\nDescription: " + cursor.getString(5);

                records.add(record);

            } while (cursor.moveToNext());
        }

        cursor.close();

        return records;
    }

    public ArrayList<Integer> getAllServiceRecordIds() {

        ArrayList<Integer> ids = new ArrayList<>();

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT service_id FROM service_records " +
                        "ORDER BY service_id DESC",
                null
        );

        if (cursor.moveToFirst()) {
            do {
                ids.add(cursor.getInt(0));
            } while (cursor.moveToNext());
        }

        cursor.close();

        return ids;
    }

    public ArrayList<String> getServiceRecordDetails(int serviceId) {

        ArrayList<String> details = new ArrayList<>();

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT vehicle_id, service_date, service_type, " +
                        "service_cost, description " +
                        "FROM service_records WHERE service_id = ?",
                new String[]{String.valueOf(serviceId)}
        );

        if (cursor.moveToFirst()) {
            details.add(cursor.getString(0));
            details.add(cursor.getString(1));
            details.add(cursor.getString(2));
            details.add(cursor.getString(3));
            details.add(cursor.getString(4));
        }

        cursor.close();

        return details;
    }

    public boolean updateService(
            int serviceId,
            int vehicleId,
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

        int result = db.update(
                "service_records",
                values,
                "service_id = ?",
                new String[]{String.valueOf(serviceId)}
        );

        return result > 0;
    }

    public boolean deleteService(int serviceId) {

        SQLiteDatabase db = this.getWritableDatabase();

        int result = db.delete(
                "service_records",
                "service_id = ?",
                new String[]{String.valueOf(serviceId)}
        );

        return result > 0;
    }

    public int getServiceCount() {

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM service_records",
                null
        );

        int count = 0;

        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }

        cursor.close();

        return count;
    }

    // =====================================================
    // MAINTENANCE REMINDER METHODS
    // =====================================================

    public boolean insertReminder(
            int vehicleId,
            String title,
            String date,
            String description) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("vehicle_id", vehicleId);
        values.put("reminder_title", title);
        values.put("reminder_date", date);
        values.put("reminder_description", description);

        long result = db.insert(
                "maintenance_reminders",
                null,
                values
        );

        return result != -1;
    }

    public ArrayList<String> getAllReminders() {

        ArrayList<String> reminders = new ArrayList<>();

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT r.*, v.car_name " +
                        "FROM maintenance_reminders r " +
                        "INNER JOIN vehicles v ON r.vehicle_id = v.id " +
                        "ORDER BY r.reminder_id DESC",
                null
        );

        if (cursor.moveToFirst()) {
            do {
                String reminder =
                        "Vehicle: " + cursor.getString(5) +
                                "\nReminder Title: " + cursor.getString(2) +
                                "\nReminder Date: " + cursor.getString(3) +
                                "\nDescription: " + cursor.getString(4);

                reminders.add(reminder);

            } while (cursor.moveToNext());
        }

        cursor.close();

        return reminders;
    }

    public ArrayList<Integer> getAllReminderIds() {

        ArrayList<Integer> ids = new ArrayList<>();

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT reminder_id FROM maintenance_reminders " +
                        "ORDER BY reminder_id DESC",
                null
        );

        if (cursor.moveToFirst()) {
            do {
                ids.add(cursor.getInt(0));
            } while (cursor.moveToNext());
        }

        cursor.close();

        return ids;
    }

    public ArrayList<String> getReminderDetails(int reminderId) {

        ArrayList<String> details = new ArrayList<>();

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT vehicle_id, reminder_title, reminder_date, " +
                        "reminder_description " +
                        "FROM maintenance_reminders WHERE reminder_id = ?",
                new String[]{String.valueOf(reminderId)}
        );

        if (cursor.moveToFirst()) {
            details.add(cursor.getString(0));
            details.add(cursor.getString(1));
            details.add(cursor.getString(2));
            details.add(cursor.getString(3));
        }

        cursor.close();

        return details;
    }

    public boolean updateReminder(
            int reminderId,
            int vehicleId,
            String title,
            String date,
            String description) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("vehicle_id", vehicleId);
        values.put("reminder_title", title);
        values.put("reminder_date", date);
        values.put("reminder_description", description);

        int result = db.update(
                "maintenance_reminders",
                values,
                "reminder_id = ?",
                new String[]{String.valueOf(reminderId)}
        );

        return result > 0;
    }

    public boolean deleteReminder(int reminderId) {

        SQLiteDatabase db = this.getWritableDatabase();

        int result = db.delete(
                "maintenance_reminders",
                "reminder_id = ?",
                new String[]{String.valueOf(reminderId)}
        );

        return result > 0;
    }

    public int getReminderCount() {

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM maintenance_reminders",
                null
        );

        int count = 0;

        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }

        cursor.close();

        return count;
    }

    // =====================================================
    // DOCUMENT EXPIRY METHODS
    // =====================================================

    public boolean insertDocument(
            int vehicleId,
            String documentType,
            String expiryDate,
            String description) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("vehicle_id", vehicleId);
        values.put("document_type", documentType);
        values.put("expiry_date", expiryDate);
        values.put("description", description);

        long result = db.insert(
                "vehicle_documents",
                null,
                values
        );

        return result != -1;
    }

    public ArrayList<String> getAllDocuments() {

        ArrayList<String> documents = new ArrayList<>();

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT d.*, v.car_name " +
                        "FROM vehicle_documents d " +
                        "INNER JOIN vehicles v ON d.vehicle_id = v.id " +
                        "ORDER BY d.document_id DESC",
                null
        );

        if (cursor.moveToFirst()) {
            do {
                String document =
                        "Vehicle: " + cursor.getString(5) +
                                "\nDocument Type: " + cursor.getString(2) +
                                "\nExpiry Date: " + cursor.getString(3) +
                                "\nDescription: " + cursor.getString(4);

                documents.add(document);

            } while (cursor.moveToNext());
        }

        cursor.close();

        return documents;
    }

    public ArrayList<Integer> getAllDocumentIds() {

        ArrayList<Integer> ids = new ArrayList<>();

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT document_id FROM vehicle_documents " +
                        "ORDER BY document_id DESC",
                null
        );

        if (cursor.moveToFirst()) {
            do {
                ids.add(cursor.getInt(0));
            } while (cursor.moveToNext());
        }

        cursor.close();

        return ids;
    }

    public ArrayList<String> getDocumentDetails(int documentId) {

        ArrayList<String> details = new ArrayList<>();

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT vehicle_id, document_type, expiry_date, description " +
                        "FROM vehicle_documents WHERE document_id = ?",
                new String[]{String.valueOf(documentId)}
        );

        if (cursor.moveToFirst()) {
            details.add(cursor.getString(0));
            details.add(cursor.getString(1));
            details.add(cursor.getString(2));
            details.add(cursor.getString(3));
        }

        cursor.close();

        return details;
    }

    public boolean updateDocument(
            int documentId,
            int vehicleId,
            String documentType,
            String expiryDate,
            String description) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("vehicle_id", vehicleId);
        values.put("document_type", documentType);
        values.put("expiry_date", expiryDate);
        values.put("description", description);

        int result = db.update(
                "vehicle_documents",
                values,
                "document_id = ?",
                new String[]{String.valueOf(documentId)}
        );

        return result > 0;
    }

    public boolean deleteDocument(int documentId) {

        SQLiteDatabase db = this.getWritableDatabase();

        int result = db.delete(
                "vehicle_documents",
                "document_id = ?",
                new String[]{String.valueOf(documentId)}
        );

        return result > 0;
    }

    public int getDocumentCount() {

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM vehicle_documents",
                null
        );

        int count = 0;

        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }

        cursor.close();

        return count;
    }
}