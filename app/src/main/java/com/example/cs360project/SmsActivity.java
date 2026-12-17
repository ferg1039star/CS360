package com.example.cs360project;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.telephony.SmsManager;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

public class SmsActivity extends AppCompatActivity {
    private static final int SMS_PERMISSION_CODE = 100;
    private TextView permissionStatus;
    private Button requestPermissionButton;

    //initializes the screen, binds the view, sets up the listeners

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sms);
        permissionStatus = findViewById(R.id.permissionStatus);
        requestPermissionButton = findViewById(R.id.requestPermissionButton);

        requestPermissionButton.setOnClickListener(v -> {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[] {Manifest.permission.SEND_SMS}, SMS_PERMISSION_CODE);
            }
            else {
                sendLowInventorySms("SMS alerts enabled");
                goToInventory();
            }
        });
        updateStatusText();
    }
    //updates the status Textview to show whether sms permissoion is currently granted
    private void updateStatusText() {
        int result = ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS);
        if (result == PackageManager.PERMISSION_GRANTED) {
            permissionStatus.setText("Status: Permission granted");
        }
        else {
            permissionStatus.setText("Status: Not granted");
        }
    }

    //handles the users allow or deny choice fro the system sms permission dialog

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == SMS_PERMISSION_CODE) {
            updateStatusText();
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                sendLowInventorySms("SMS alerts enabled");
                goToInventory();
            }
            else {
                Toast.makeText(this, "SMS permission denied", Toast.LENGTH_SHORT).show();
                goToInventory();
            }
        }
    }
    //sends a low inventory text message
    private void sendLowInventorySms(String message) {
        try {
            SmsManager sms = SmsManager.getDefault();
            sms.sendTextMessage("9039186999", null, message, null, null);
            Toast.makeText(this, "SMS sent", Toast.LENGTH_SHORT).show();
        }
        catch (Exception e) {
            Toast.makeText(this, "Failed to send SMS", Toast.LENGTH_SHORT).show();
        }
    }

    //sends a confrimation sms and moves the user to the inventory screen

    private void goToInventory() {
        startActivity(new Intent(this, InventoryActivity.class));
        finish();
    }

}
