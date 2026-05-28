package com.example.bluetoothservo;

import android.content.Intent;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.speech.tts.TextToSpeech;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.Locale;

public class VoiceControlActivity extends AppCompatActivity {

    private static final int REQUEST_CODE_SPEECH_INPUT = 1;
    private TextView voiceCommandText;
    private ImageButton micButton;
    private EditText commandInput;
    private Button sendCommandButton;
    private TextToSpeech textToSpeech;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_voice_control);

        // Initialize UI Components
        voiceCommandText = findViewById(R.id.voiceCommandText);
        micButton = findViewById(R.id.micButton);
        commandInput = findViewById(R.id.commandInput);
        sendCommandButton = findViewById(R.id.sendCommandButton);

        // Initialize Text-to-Speech
        textToSpeech = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
                textToSpeech.setLanguage(Locale.US);
            }
        });

        // Voice Recognition Button Click
        micButton.setOnClickListener(v -> startVoiceRecognition());

        // Send Text Command Button Click
        sendCommandButton.setOnClickListener(v -> {
            String command = commandInput.getText().toString().trim();
            if (!command.isEmpty()) {
                sendBluetoothCommand(command);
            } else {
                Toast.makeText(this, "Please enter a command!", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Start Google Voice Recognition
    private void startVoiceRecognition() {
        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault());

        if (intent.resolveActivity(getPackageManager()) != null) {
            startActivityForResult(intent, REQUEST_CODE_SPEECH_INPUT);
        } else {
            Toast.makeText(this, "Your device does not support voice input!", Toast.LENGTH_SHORT).show();
        }
    }

    // Handle Speech Recognition Result
    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == REQUEST_CODE_SPEECH_INPUT && resultCode == RESULT_OK && data != null) {
            ArrayList<String> result = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
            if (result != null && !result.isEmpty()) {
                String voiceCommand = result.get(0).toLowerCase();
                voiceCommandText.setText(voiceCommand);
                processVoiceCommand(voiceCommand);
            }
        }
    }

    // Process Recognized Voice Command
    private void processVoiceCommand(String command) {
        String action;

        switch (command) {
            case "turn left":
            case "left":
                action = "L";
                break;

            case "turn right":
            case "right":
                action = "R";
                break;

            case "stop":
            case "halt":
                action = "S";
                break;

            case "start":
            case "go":
                action = "G";
                break;

            default:
                textToSpeech.speak("Command not recognized!", TextToSpeech.QUEUE_FLUSH, null, null);
                return;
        }

        sendBluetoothCommand(action);
    }

    // Send Command via Bluetooth
    private void sendBluetoothCommand(String command) {
        boolean success = BluetoothService.sendData(command);

        if (success) {
            Toast.makeText(this, "Sent: " + command, Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Failed to send command!", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onDestroy() {
        if (textToSpeech != null) {
            textToSpeech.stop();
            textToSpeech.shutdown();
        }
        super.onDestroy();
    }
}
