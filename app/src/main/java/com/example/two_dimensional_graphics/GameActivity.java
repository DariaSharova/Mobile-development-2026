package com.example.two_dimensional_graphics;

import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class GameActivity extends AppCompatActivity implements View.OnClickListener {

    private GameField gameField;
    private TextView tvScore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);

        gameField = findViewById(R.id.gameField);
        tvScore = findViewById(R.id.tvScore);

        // Таймер для обновления счета
        new CountDownTimer(Integer.MAX_VALUE, 100) {
            @Override
            public void onFinish() {}

            @Override
            public void onTick(long millisUntilFinished) {
                if (gameField != null && tvScore != null) {
                    tvScore.setText(String.valueOf(gameField.getScore()));
                }
            }
        }.start();
    }

    @Override
    public void onClick(View v) {
        if (v.getId() == R.id.btnBack) {
            finish();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (gameField != null) {
            gameField.pause();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (gameField != null) {
            gameField.resume();
        }
    }
}