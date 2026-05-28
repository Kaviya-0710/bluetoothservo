
package com.example.bluetoothservo;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class TextControlActivity extends AppCompatActivity {

    private EditText editTextCommand;
    private Button sendButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_text_control);

        editTextCommand = findViewById(R.id.commandInput);
        sendButton = findViewById(R.id.sendCommandButton);

        sendButton.setOnClickListener(v -> {
            String command = editTextCommand.getText().toString();
            if (!command.isEmpty()) {
                if (BluetoothService.isConnected()) {
                    BluetoothService.sendData(command);
                    Toast.makeText(this, "Sent: " + command, Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "Bluetooth not connected", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }
}
