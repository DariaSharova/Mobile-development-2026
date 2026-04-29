package com.example.two_dimensional_graphics;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.SurfaceHolder;
import android.view.SurfaceView;

import java.util.Random;

public class GameField extends SurfaceView implements SurfaceHolder.Callback, Runnable {

    private SurfaceHolder holder;
    private Thread gameThread;
    private boolean isRunning = false;

    private Random random = new Random();
    private Bird bird;
    private Enemy enemy;
    private int score = 0;
    private Context context;

    // Для отрисовки
    private Paint paint;

    public GameField(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        this.context = context;
        holder = getHolder();
        holder.addCallback(this);

        paint = new Paint();
        paint.setTextSize(60);
        paint.setColor(Color.WHITE);

        bird = new Bird(300, 300, getResources());
        enemy = new Enemy(2400, random.nextInt(800), getResources());
    }

    @Override
    public void surfaceCreated(SurfaceHolder holder) {
        isRunning = true;
        gameThread = new Thread(this);
        gameThread.start();
    }

    @Override
    public void surfaceChanged(SurfaceHolder holder, int format, int width, int height) {
    }

    @Override
    public void surfaceDestroyed(SurfaceHolder holder) {
        isRunning = false;
        try {
            gameThread.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void run() {
        while (isRunning) {
            update();
            draw();
            try {
                Thread.sleep(16); // ~60 FPS
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }

    private void update() {
        // Обновление логики игры
        if (enemy == null) {
            enemy = new Enemy(2400, random.nextInt(800), getResources());
        }

        if (enemy.getCenterX() < -200) {
            enemy = new Enemy(2400, random.nextInt(800), getResources());
        }

        if (bird != null && enemy != null && bird.intersect(enemy)) {
            enemy = new Enemy(2400, random.nextInt(800), getResources());
            score++;
        }

        if (bird != null) {
            bird.move();
        }

        if (enemy != null) {
            enemy.move();
        }
    }

    private void draw() {
        Canvas canvas = holder.lockCanvas();
        if (canvas != null) {
            try {
                // Очистка экрана
                canvas.drawColor(Color.BLACK);

                // Рисуем объекты
                if (bird != null) {
                    bird.draw(canvas);
                }

                if (enemy != null) {
                    enemy.draw(canvas);
                }

                // Рисуем счет
                canvas.drawText("Score: " + score, 50, 100, paint);

            } finally {
                holder.unlockCanvasAndPost(canvas);
            }
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (event.getAction() == MotionEvent.ACTION_DOWN) {
            if (bird != null) {
                bird.setXY((int) event.getX(), (int) event.getY());
            }
        }
        return true;
    }

    public void pause() {
        isRunning = false;
        if (bird != null) {
            SharedPreferences sp = context.getSharedPreferences("BIRD", Context.MODE_PRIVATE);
            SharedPreferences.Editor editor = sp.edit();
            editor.putInt("BirdX", bird.getCenterX());
            editor.putInt("BirdY", bird.getCenterY());
            editor.apply();
        }
    }

    public void resume() {
        SharedPreferences sp = context.getSharedPreferences("BIRD", Context.MODE_PRIVATE);
        bird = new Bird(sp.getInt("BirdX", 300), sp.getInt("BirdY", 300), getResources());
        isRunning = true;
        if (gameThread == null || !gameThread.isAlive()) {
            gameThread = new Thread(this);
            gameThread.start();
        }
    }

    public int getScore() {
        return score;
    }
}