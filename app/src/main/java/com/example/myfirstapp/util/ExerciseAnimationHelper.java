package com.example.myfirstapp.util;

import android.animation.ObjectAnimator;
import android.animation.PropertyValuesHolder;
import android.animation.ValueAnimator;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.LinearInterpolator;
import android.widget.ImageView;

import com.example.myfirstapp.R;

import java.util.HashMap;
import java.util.Map;

/**
 * Helper class to manage and apply procedural animations for exercises
 */
public class ExerciseAnimationHelper {

    private static final Map<View, ObjectAnimator> runningAnimations = new HashMap<>();

    /**
     * Apply a specific animation to an ImageView based on exercise ID
     */
    public static void applyAnimation(ImageView imageView, String exerciseId) {
        // Stop any existing animation on this view
        stopAnimation(imageView);

        ObjectAnimator animator = null;

        if (exerciseId == null) {
            return;
        }

        switch (exerciseId) {
            case "pushups":
            case "plank":
            case "superman":
                // Up and down movement (horizontal body)
                animator = ObjectAnimator.ofFloat(imageView, "translationY", 0f, 15f);
                animator.setDuration(1000);
                animator.setRepeatMode(ValueAnimator.REVERSE);
                animator.setRepeatCount(ValueAnimator.INFINITE);
                animator.setInterpolator(new AccelerateDecelerateInterpolator());
                break;

            case "squats":
            case "lunges":
            case "wall_sit":
            case "glute_bridge":
                // Up and down movement (vertical body)
                animator = ObjectAnimator.ofFloat(imageView, "translationY", 0f, 25f);
                animator.setDuration(1200);
                animator.setRepeatMode(ValueAnimator.REVERSE);
                animator.setRepeatCount(ValueAnimator.INFINITE);
                animator.setInterpolator(new AccelerateDecelerateInterpolator());
                break;

            case "jumping_jacks":
            case "mountain_climbers":
            case "burpees":
                // Pulse and scale
                PropertyValuesHolder pvhX = PropertyValuesHolder.ofFloat("scaleX", 1f, 1.2f);
                PropertyValuesHolder pvhY = PropertyValuesHolder.ofFloat("scaleY", 1f, 1.2f);
                animator = ObjectAnimator.ofPropertyValuesHolder(imageView, pvhX, pvhY);
                animator.setDuration(800);
                animator.setRepeatMode(ValueAnimator.REVERSE);
                animator.setRepeatCount(ValueAnimator.INFINITE);
                animator.setInterpolator(new AccelerateDecelerateInterpolator());
                break;

            case "situps":
            case "dips":
                // Rotation/Tilt
                animator = ObjectAnimator.ofFloat(imageView, "rotation", -10f, 10f);
                animator.setDuration(900);
                animator.setRepeatMode(ValueAnimator.REVERSE);
                animator.setRepeatCount(ValueAnimator.INFINITE);
                animator.setInterpolator(new AccelerateDecelerateInterpolator());
                break;

            default:
                // Subtle pulse for unknown exercises
                animator = ObjectAnimator.ofFloat(imageView, "alpha", 1f, 0.6f);
                animator.setDuration(1500);
                animator.setRepeatMode(ValueAnimator.REVERSE);
                animator.setRepeatCount(ValueAnimator.INFINITE);
                break;
        }

        if (animator != null) {
            animator.start();
            runningAnimations.put(imageView, animator);
        }
    }

    /**
     * Stop animation on a view
     */
    public static void stopAnimation(View view) {
        ObjectAnimator animator = runningAnimations.remove(view);
        if (animator != null) {
            animator.cancel();
            view.setTranslationY(0);
            view.setTranslationX(0);
            view.setScaleX(1f);
            view.setScaleY(1f);
            view.setRotation(0);
            view.setAlpha(1f);
        }
    }

    /**
     * Get a suitable icon for an exercise
     */
    public static int getExerciseIcon(String exerciseId) {
        // Since we don't have custom icons for each yet, 
        // return a generic one or use different system ones if available
        return android.R.drawable.ic_dialog_info; 
    }
}
