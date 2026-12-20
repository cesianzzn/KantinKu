package com.example.kantinku.util;

import android.widget.SeekBar;

/** SeekBar listener where only onProgressChanged has to be implemented. */
public abstract class SimpleSeekListener implements SeekBar.OnSeekBarChangeListener {
    @Override
    public void onStartTrackingTouch(SeekBar seekBar) {
    }

    @Override
    public void onStopTrackingTouch(SeekBar seekBar) {
    }
}
