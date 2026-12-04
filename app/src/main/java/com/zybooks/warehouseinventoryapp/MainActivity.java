package com.zybooks.warehouseinventoryapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private EditText editUsername;
    private EditText editPassword;
    private Button buttonLogin;
    private Button buttonCreateAccount;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Open up our database connection so we can query registered users
        dbHelper = new DatabaseHelper(this);

        // Bind our UI input fields and buttons from the login layout
        editUsername = findViewById(R.id.usernameInput);
        editPassword = findViewById(R.id.passwordInput);
        buttonLogin = findViewById(R.id.loginButton);
        buttonCreateAccount = findViewById(R.id.createAccountButton);

        // Handle user login when the worker taps the login button
        buttonLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                performLogin();
            }
        });

        // Let a new warehouse worker create an account right from this screen
        buttonCreateAccount.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                performRegistration();
            }
        });
    }

    private void performLogin() {
        String username = editUsername.getText().toString().trim();
        String password = editPassword.getText().toString().trim();

        // Make sure both fields are filled out before hitting the database
        if (username.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please enter both username and password", Toast.LENGTH_SHORT).show();
            return;
        }

        // Verify credentials against our SQLite user table
        if (dbHelper.verifyUser(username, password)) {
            Toast.makeText(this, "Login successful", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(MainActivity.this, InventoryActivity.class);
            startActivity(intent);
            finish();
        } else {
            Toast.makeText(this, "Invalid credentials. Register if you need an account.", Toast.LENGTH_SHORT).show();
        }
    }

    private void performRegistration() {
        String username = editUsername.getText().toString().trim();
        String password = editPassword.getText().toString().trim();

        // Prevent blank credentials from getting saved to SQLite
        if (username.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please provide a username and password to create an account", Toast.LENGTH_SHORT).show();
            return;
        }

        // Check if the worker username already exists before creating a new account
        if (dbHelper.checkUsernameExists(username)) {
            Toast.makeText(this, "Username is already taken", Toast.LENGTH_SHORT).show();
        } else {
            boolean success = dbHelper.addUser(username, password);
            if (success) {
                Toast.makeText(this, "Account created successfully. You can now log in.", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Error saving new user to database", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
