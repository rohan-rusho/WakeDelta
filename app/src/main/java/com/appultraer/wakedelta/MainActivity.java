package com.appultraer.wakedelta;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;

import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;

public class MainActivity extends AppCompatActivity {

    private EditText editTextAlarm, editTextSnooze;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textResult;
    private String resultText = "";
    private static final int SNOOZE_MINUTES = 8; // assume each snooze is 8 minutes

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextAlarm = findViewById(R.id.editTextAlarm);
        editTextSnooze = findViewById(R.id.editTextSnooze);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnCopy = findViewById(R.id.btnCopy);
        btnShare = findViewById(R.id.btnShare);
        btnReset = findViewById(R.id.btnReset);
        resultCard = findViewById(R.id.resultCard);
        textResult = findViewById(R.id.textResult);

        resultCard.setVisibility(View.VISIBLE);
        textResult.setText("Result will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateWakeDelta();
            }
        });

        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void calculateWakeDelta() {
        String alarmStr = editTextAlarm.getText().toString().trim();
        String snoozeStr = editTextSnooze.getText().toString().trim();

        if (alarmStr.isEmpty() || snoozeStr.isEmpty()) {
            Toast.makeText(this, "Enter both alarm time and snooze count.", Toast.LENGTH_SHORT).show();
            return;
        }

        int snoozeCount;
        try {
            snoozeCount = Integer.parseInt(snoozeStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Enter valid snooze count.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (snoozeCount < 0) {
            resultText = "Snooze count can't be negative.";
            textResult.setText(resultText);
            btnCopy.setVisibility(View.GONE);
            btnShare.setVisibility(View.GONE);
            return;
        }

        int totalDelay = snoozeCount * SNOOZE_MINUTES;

        if (snoozeCount == 0) {
            resultText = "No delay! Right up with the alarm!";
        } else if (snoozeCount == 1) {
            resultText = "You delayed your wake-up by 8 minutes.";
        } else {
            resultText = "You delayed your wake-up by " + totalDelay + " minutes (" + snoozeCount + " snoozes).";
        }
        textResult.setText(resultText);
        btnCopy.setVisibility(View.VISIBLE);
        btnShare.setVisibility(View.VISIBLE);
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("WakeDelta Result", resultText);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        if (resultText.isEmpty()) return;
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, resultText);
        startActivity(Intent.createChooser(shareIntent, "Share Result"));
    }

    private void resetFields() {
        editTextAlarm.setText("");
        editTextSnooze.setText("");
        resultText = "";
        textResult.setText("Result will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}