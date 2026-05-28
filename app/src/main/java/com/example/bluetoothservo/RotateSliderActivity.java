package com.example.bluetoothservo;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.slider.Slider;

public class RotateSliderActivity extends AppCompatActivity {

    private Slider rotateSlider;
    private TextView angleDisplay;
    private Button applyRotationButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_rotate_slider);

        // Initialize UI Components
        rotateSlider = findViewById(R.id.rotateSlider);
        angleDisplay = findViewById(R.id.angleDisplay);
        applyRotationButton = findViewById(R.id.applyRotationButton);

        // Update angle display when slider moves
        rotateSlider.addOnChangeListener((slider, value, fromUser) -> {
            int angle = (int) value;
            angleDisplay.setText("Angle: " + angle + "°");
        });

        // Send rotation data when button is clicked
        applyRotationButton.setOnClickListener(v -> {
            int angle = (int) rotateSlider.getValue();
            sendRotationCommand(angle);
        });
    }

    // Send rotation command via Bluetooth
    private void sendRotationCommand(int angle) {
        if (BluetoothService.isConnected()) {
            String command = "ROTATE:" + angle; // Command format
            BluetoothService.sendData(command);

            Toast.makeText(this, "Sent: " + command, Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Bluetooth not connected!", Toast.LENGTH_SHORT).show();
            BluetoothService.reconnectBluetooth(); // Attempt to reconnect
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        BluetoothService.closeSocket(); // Close Bluetooth when activity is destroyed
    }
}
