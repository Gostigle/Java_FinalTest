package com.rm.thread;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;

import com.rm.database.RegistrationDatabase;

import javafx.application.Platform;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;

public class LoadRegistrations implements Runnable {

    private TableView<String[]> list;
    private Label message;

    public LoadRegistrations(TableView<String[]> list, Label message) {
        this.list = list;
        this.message = message;
    }

    @Override
    public void run() {
        String sql = "SELECT * FROM registrations";
        ArrayList<String[]> rows = new ArrayList<>();

        try (Connection c = RegistrationDatabase.getConnection();
             PreparedStatement p = c.prepareStatement(sql);
             ResultSet rs = p.executeQuery()) {

            while (rs.next()) {
                rows.add(new String[] {
                        String.valueOf(rs.getInt("registration_id")),
                        rs.getString("student_id"),
                        rs.getString("student_name"),
                        rs.getString("course_code"),
                        rs.getString("course_name"),
                        rs.getString("semester"),
                        String.valueOf(rs.getDate("registration_date"))
                });
            }

            Platform.runLater(() -> {
                list.getItems().setAll(rows);
                message.setText("Records found: " + rows.size());
            });

        } catch (Exception e) {
            Platform.runLater(() -> message.setText("Database error: " + e.getMessage()));
        }
    }
}