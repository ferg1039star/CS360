package com.example.cs360project;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class AccountCreationActivity extends AppCompatActivity {
    private EditText username, password, passwordConfirm;
    private Button createAccountButton;
    private DatabaseHelper dbHelper;

    //validates the form and creates the new user account, on success this sends the user to the sms permission screen
    //intitializes the screen, binds the views, and sets the listeners

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_account_creation);
        username = findViewById(R.id.username);
        password = findViewById(R.id.password);
        passwordConfirm = findViewById(R.id.passwordConfirm);
        createAccountButton = findViewById(R.id.createAccountButton);
        dbHelper = new DatabaseHelper(this);
        createAccountButton.setOnClickListener(v -> {
            String user = username.getText().toString().trim();
            String pass = password.getText().toString().trim();
            String confirm = passwordConfirm.getText().toString().trim();
            if (user.isEmpty() || pass.isEmpty()) {

                Toast.makeText(this, "Enter username and password", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!pass.equals(confirm)) {
                Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show();
                return;
            }
            if (dbHelper.addUser(user, pass)) {
                Toast.makeText(this, "Account created", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(this, SmsActivity.class));
                finish();
            }
            else {
                Toast.makeText(this, "Username already exists", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
