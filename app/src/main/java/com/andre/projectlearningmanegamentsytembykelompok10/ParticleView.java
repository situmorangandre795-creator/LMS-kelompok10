package com.andre.projectlearningmanegamentsytembykelompok10;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.View;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class ParticleView extends View {
    private final List<Object> particles = new ArrayList<>();
    private final Paint paint = new Paint();
    private final Random random = new Random();
    private final int numShards = 20;
    private final int numDrops = 15;

    public ParticleView(Context context, AttributeSet attrs) {
        super(context, attrs);
        paint.setAntiAlias(true);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        particles.clear();
        for (int i = 0; i < numShards; i++) {
            particles.add(new Shard(w, h));
        }
        for (int i = 0; i < numDrops; i++) {
            particles.add(new WaterDrop(w, h));
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        for (Object p : particles) {
            if (p instanceof Shard) {
                drawShard(canvas, (Shard) p);
            } else if (p instanceof WaterDrop) {
                drawWaterDrop(canvas, (WaterDrop) p);
            }
        }
        postInvalidateOnAnimation();
    }

    private void drawShard(Canvas canvas, Shard s) {
        paint.setColor(s.color);
        paint.setAlpha(s.alpha);
        Path path = new Path();
        float angleRad = (float) Math.toRadians(s.rotation);
        for (int i = 0; i < 3; i++) {
            float cornerAngle = angleRad + (float) (i * 2 * Math.PI / 3) + s.offsets[i];
            float px = s.x + (float) Math.cos(cornerAngle) * s.size;
            float py = s.y + (float) Math.sin(cornerAngle) * s.size;
            if (i == 0) path.moveTo(px, py);
            else path.lineTo(px, py);
        }
        path.close();
        canvas.drawPath(path, paint);
        s.update(getWidth(), getHeight());
    }

    private void drawWaterDrop(Canvas canvas, WaterDrop d) {
        paint.setColor(d.color);
        paint.setAlpha(d.alpha);
        paint.setStrokeWidth(d.width);
        canvas.drawLine(d.x, d.y, d.x, d.y + d.length, paint);
        d.update(getWidth(), getHeight());
    }

    private class Shard {
        float x, y, size, vx, vy, rotation, vRot;
        int color, alpha;
        float[] offsets = new float[3];

        Shard(int w, int h) {
            x = random.nextFloat() * w;
            y = random.nextFloat() * h;
            size = random.nextFloat() * 15 + 10;
            vx = (random.nextFloat() - 0.5f) * 1.2f;
            vy = (random.nextFloat() - 0.5f) * 1.2f;
            rotation = random.nextFloat() * 360;
            vRot = (random.nextFloat() - 0.5f) * 3.0f;
            alpha = random.nextInt(100) + 50;
            int[] colors = {Color.WHITE, Color.parseColor("#A1C4FD"), Color.parseColor("#D4FC79")};
            color = colors[random.nextInt(colors.length)];
            for (int i = 0; i < 3; i++) offsets[i] = (random.nextFloat() - 0.5f) * 1.2f;
        }

        void update(int w, int h) {
            x += vx; y += vy; rotation += vRot;
            if (x < -size) x = w + size; else if (x > w + size) x = -size;
            if (y < -size) y = h + size; else if (y > h + size) y = -size;
        }
    }

    private class WaterDrop {
        float x, y, length, width, speed;
        int color, alpha;

        WaterDrop(int w, int h) {
            x = random.nextFloat() * w;
            y = random.nextFloat() * h;
            length = random.nextFloat() * 30 + 20;
            width = random.nextFloat() * 2 + 2;
            speed = random.nextFloat() * 4 + 4;
            color = Color.parseColor("#4FC3F7");
            alpha = random.nextInt(120) + 80;
        }

        void update(int w, int h) {
            y += speed;
            if (y > h) {
                y = -length;
                x = random.nextFloat() * w;
            }
        }
    }
}