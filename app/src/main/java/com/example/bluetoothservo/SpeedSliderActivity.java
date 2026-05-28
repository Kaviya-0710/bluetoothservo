package com.example.bluetoothservo;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.slider.Slider;

public class SpeedSliderActivity extends AppCompatActivity {

    private Slider speedSlider;
    private TextView speedLabel;
    private Button applySpeedButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_speed_slider);

        // Initialize UI Components
        speedSlider = findViewById(R.id.speedSlider);
        speedLabel = findViewById(R.id.speedLabel);
        applySpeedButton = findViewById(R.id.applySpeedButton);

        // Update speed label when slider moves
        speedSlider.addOnChangeListener((slider, value, fromUser) -> {
            int speed = (int) value;
            speedLabel.setText("Speed: " + speed + "%");
        });

        // Send speed command on button click
        applySpeedButton.setOnClickListener(v -> {
            int speed = (int) speedSlider.getValue();
            sendSpeedCommand(speed);
        });
    }

    // Send speed data via Bluetooth
    private void sendSpeedCommand(int speed) {
        String command = "SPEED:" + speed;
        if (BluetoothService.sendData(command)) {
            Toast.makeText(this, "Sent: " + command, Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Failed to send speed!", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        BluetoothService.closeSocket(); // Close Bluetooth when activity is destroyed
    }
}
