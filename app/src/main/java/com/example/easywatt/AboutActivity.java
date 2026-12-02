package com.example.easywatt;

import android.os.Bundle;
import android.content.Intent;
import android.net.Uri;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class AboutActivity extends AppCompatActivity {

    String url = "https://github.com/namjoon-zip/EasyWatt";

    TextView textGithub;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {

                    Insets bars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars());

                    v.setPadding(bars.left, bars.top,
                            bars.right, bars.bottom);

                    return insets;
                });

        textGithub = findViewById(R.id.textGithub);
        textGithub.setText(url);

        textGithub.setOnClickListener(v -> openWebsite());

        findViewById(R.id.buttonGithub)
                .setOnClickListener(v -> openWebsite());

        findViewById(R.id.buttonBack)
                .setOnClickListener(v -> finish());
    }

    public void openWebsite() {

        try {
            Intent intent = new Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse(url));

            startActivity(intent);

        } catch (Exception e) {

            Toast.makeText(this,
                    "Unable to open website",
                    Toast.LENGTH_SHORT).show();
        }
    }
}
