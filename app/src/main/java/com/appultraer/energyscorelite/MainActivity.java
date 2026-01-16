package com.appultraer.energyscorelite;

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
import java.text.DecimalFormat;

public class MainActivity extends AppCompatActivity {

    private EditText editTextSleep, editTextStress;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextSleep = findViewById(R.id.editTextSleep);
        editTextStress = findViewById(R.id.editTextStress);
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
                calculateEnergyScore();
            }
        });

        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void calculateEnergyScore() {
        String sleepStr = editTextSleep.getText().toString().trim();
        String stressStr = editTextStress.getText().toString().trim();

        if (sleepStr.isEmpty() || stressStr.isEmpty()) {
            Toast.makeText(this, "Enter both sleep hours and stress level.", Toast.LENGTH_SHORT).show();
            return;
        }

        double sleep;
        int stress;
        try {
            sleep = Double.parseDouble(sleepStr);
            stress = Integer.parseInt(stressStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Enter valid numbers for both fields.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (sleep <= 0 || sleep > 24) {
            resultText = "Sleep hours must be between 0 and 24.";
            textResult.setText(resultText);
            btnCopy.setVisibility(View.GONE);
            btnShare.setVisibility(View.GONE);
            return;
        }
        if (stress < 1 || stress > 10) {
            resultText = "Stress level should be 1 (low) to 10 (high).";
            textResult.setText(resultText);
            btnCopy.setVisibility(View.GONE);
            btnShare.setVisibility(View.GONE);
            return;
        }

        // Simple energy score model
        // Max score = 100. Sleep is positive, stress is negative.
        double score = (sleep / 8.0) * 70.0 + (10.0 - stress) * 3.0;
        score = Math.max(0, Math.min(100, score));
        DecimalFormat df = new DecimalFormat("#");

        String rating;
        if (score >= 80) {
            rating = "Excellent";
        } else if (score >= 65) {
            rating = "Good";
        } else if (score >= 50) {
            rating = "Fair";
        } else {
            rating = "Low";
        }

        resultText = "Energy Score: " + df.format(score) + " (" + rating + ")";
        textResult.setText(resultText);
        btnCopy.setVisibility(View.VISIBLE);
        btnShare.setVisibility(View.VISIBLE);
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("EnergyScoreLite Result", resultText);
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
        editTextSleep.setText("");
        editTextStress.setText("");
        resultText = "";
        textResult.setText("Result will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}