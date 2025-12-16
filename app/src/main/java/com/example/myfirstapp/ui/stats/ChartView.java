package com.example.myfirstapp.ui.stats;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;

/**
 * Simple custom view for drawing bar charts
 */
public class ChartView extends View {

    private int[] data;
    private String[] labels;
    private Paint barPaint;
    private Paint textPaint;
    private Paint linePaint;

    private static final int BAR_COLOR = Color.parseColor("#6200EE");
    private static final int TEXT_COLOR = Color.GRAY;
    private static final int LINE_COLOR = Color.LTGRAY;

    public ChartView(Context context) {
        super(context);
        init();
    }

    public ChartView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public ChartView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        barPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        barPaint.setColor(BAR_COLOR);

        textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        textPaint.setColor(TEXT_COLOR);
        textPaint.setTextSize(24);
        textPaint.setTextAlign(Paint.Align.CENTER);

        linePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        linePaint.setColor(LINE_COLOR);
        linePaint.setStrokeWidth(1);
    }

    /**
     * Set chart data and labels
     */
    public void setData(int[] data, String[] labels) {
        this.data = data;
        this.labels = labels;
        invalidate(); // Redraw
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        if (data == null || data.length == 0) {
            // Draw empty state
            textPaint.setTextAlign(Paint.Align.CENTER);
            canvas.drawText("No data available", getWidth() / 2f, getHeight() / 2f, textPaint);
            return;
        }

        int width = getWidth();
        int height = getHeight();
        int padding = 40;
        int labelHeight = 40;

        // Calculate drawing area
        int chartHeight = height - padding - labelHeight;
        int chartWidth = width - (padding * 2);

        // Find max value for scaling
        int maxValue = 1;
        for (int value : data) {
            if (value > maxValue) {
                maxValue = value;
            }
        }

        // Draw baseline
        int baseline = padding + chartHeight;
        canvas.drawLine(padding, baseline, width - padding, baseline, linePaint);

        // Calculate bar dimensions
        int barCount = data.length;
        int barSpacing = 8;
        int totalSpacing = barSpacing * (barCount + 1);
        int barWidth = (chartWidth - totalSpacing) / barCount;

        // Draw bars and labels
        for (int i = 0; i < barCount; i++) {
            // Calculate bar position and height
            int barLeft = padding + barSpacing + (i * (barWidth + barSpacing));
            int barHeight = (int) ((data[i] / (float) maxValue) * chartHeight);
            int barTop = baseline - barHeight;

            // Draw bar
            canvas.drawRect(barLeft, barTop, barLeft + barWidth, baseline, barPaint);

            // Draw value on top of bar (if bar is tall enough)
            if (barHeight > 30) {
                textPaint.setColor(Color.WHITE);
                canvas.drawText(String.valueOf(data[i]),
                        barLeft + barWidth / 2f,
                        barTop + 25,
                        textPaint);
            } else if (data[i] > 0) {
                // Draw value above bar
                textPaint.setColor(TEXT_COLOR);
                canvas.drawText(String.valueOf(data[i]),
                        barLeft + barWidth / 2f,
                        barTop - 10,
                        textPaint);
            }

            // Draw label below bar
            if (labels != null && i < labels.length) {
                textPaint.setColor(TEXT_COLOR);
                canvas.drawText(labels[i],
                        barLeft + barWidth / 2f,
                        baseline + 30,
                        textPaint);
            }
        }
    }
}
