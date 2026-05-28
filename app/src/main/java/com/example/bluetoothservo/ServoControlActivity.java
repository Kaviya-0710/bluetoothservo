package com.example.bluetoothservo;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class ServoControlActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_servo_control); // This should be the XML file you provided
    }

    // Called when TEXT button is clicked
    public void openTextControl(View view) {
        Intent intent = new Intent(this, TextControlActivity.class); // Or your TextControlActivity
        startActivity(intent);
        Toast.makeText(this, "Opening Text Control", Toast.LENGTH_SHORT).show();
    }

    // Called when VOICE button is clicked
    public void openVoiceControl(View view) {
        Intent intent = new Intent(this, VoiceControlActivity.class);
        startActivity(intent);
        Toast.makeText(this, "Opening Voice Control", Toast.LENGTH_SHORT).show();
    }

    // Called when ROTATE button is clicked
    public void openRotateControl(View view) {
        Intent intent = new Intent(this, RotateSliderActivity.class);
        startActivity(intent);
        Toast.makeText(this, "Opening Rotate Control", Toast.LENGTH_SHORT).show();
    }

    // Called when SPEED button is clicked
    public void openSpeedControl(View view) {
        Intent intent = new Intent(this, SpeedSliderActivity.class);
        startActivity(intent);
        Toast.makeText(this, "Opening Speed Control", Toast.LENGTH_SHORT).show();
    }
}
