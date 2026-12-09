package com.realsolutions.uikit;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import java.text.DateFormatSymbols;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

/**
 * RSUiKit tarih seçici penceresi.
 * <p>
 * Android {@link android.app.DatePickerDialog} ile aynı kullanım: aynı constructor sırası,
 * {@code month} 0 tabanlı (Ocak = 0), {@link #show()} ile açılır. Geçiş için sınıf adını
 * değiştirmek yeterlidir; {@code (view, year, month, dayOfMonth) -> ...} lambda'ları aynen derlenir.
 * <pre>
 * new RSDatePickerDialog(this, (view, year, month, day) -> { ... }, year, month, day).show();
 * </pre>
 * Hafta cihaz diline göre başlar (Türkçe'de Pazartesi), ay ve gün adları cihaz dilindedir.
 * Opsiyonel: {@link #setMinDate(long)}, {@link #setMaxDate(long)}, {@link #setTitle(CharSequence)},
 * {@link #setShowQuickSelect(boolean)} (Bugün / Dün çipleri).
 * <p>
 * Pencere kendi temasını ({@code Theme.RSUiKit.AlertDialog}) taşır; Material olmayan temalı
 * activity'lerde de çalışır.
 */
public class RSDatePickerDialog extends Dialog {

    /** Tarih seçildiğinde (Seç butonu) çağrılır. {@code month} 0 tabanlıdır. */
    public interface OnDateSetListener {
        void onDateSet(RSDatePickerDialog view, int year, int month, int dayOfMonth);
    }

    private static final int ROWS = 6;
    private static final int COLUMNS = 7;

    @Nullable
    private OnDateSetListener listener;
    private final Calendar selected = Calendar.getInstance();
    private final Calendar displayed = Calendar.getInstance();
    private long minDate = Long.MIN_VALUE;
    private long maxDate = Long.MAX_VALUE;
    private CharSequence title;
    private boolean showQuickSelect = true;
    private final Locale locale;

    private View cardView;
    private TextView titleView;
    private TextView selectedTextView;
    private TextView selectedWeekdayView;
    private TextView monthTitleView;
    private ImageView prevButton;
    private ImageView nextButton;
    private LinearLayout weekdaysContainer;
    private LinearLayout gridContainer;
    private View quickContainer;
    private final TextView[] dayCells = new TextView[ROWS * COLUMNS];

    public RSDatePickerDialog(@NonNull Context context, @Nullable OnDateSetListener listener,
                              int year, int month, int dayOfMonth) {
        super(context, R.style.Theme_RSUiKit_AlertDialog);
        this.listener = listener;
        this.locale = context.getResources().getConfiguration().getLocales().get(0);
        setCancelable(true);
        setCanceledOnTouchOutside(true);
        updateDateInternal(year, month, dayOfMonth);
    }

    // ------------------------------------------------------------------
    // Lifecycle
    // ------------------------------------------------------------------

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.rs_date_picker_dialog);

        cardView = findViewById(R.id.rs_date_card);
        titleView = findViewById(R.id.rs_date_title);
        selectedTextView = findViewById(R.id.rs_date_selected_text);
        selectedWeekdayView = findViewById(R.id.rs_date_selected_weekday);
        monthTitleView = findViewById(R.id.rs_date_month_title);
        prevButton = findViewById(R.id.rs_date_prev);
        nextButton = findViewById(R.id.rs_date_next);
        weekdaysContainer = findViewById(R.id.rs_date_weekdays);
        gridContainer = findViewById(R.id.rs_date_grid);
        quickContainer = findViewById(R.id.rs_date_quick_container);

        prevButton.setOnClickListener(v -> shiftMonth(-1));
        nextButton.setOnClickListener(v -> shiftMonth(1));

        findViewById(R.id.rs_date_quick_today).setOnClickListener(v -> selectRelativeDay(0));
        findViewById(R.id.rs_date_quick_yesterday).setOnClickListener(v -> selectRelativeDay(-1));

        findViewById(R.id.rs_date_cancel_button).setOnClickListener(v -> cancel());
        findViewById(R.id.rs_date_confirm_button).setOnClickListener(v -> {
            if (listener != null) {
                listener.onDateSet(this, getYear(), getMonth(), getDayOfMonth());
            }
            dismiss();
        });

        buildWeekdayHeader();
        buildGrid();
        setTitle(title);
        setShowQuickSelect(showQuickSelect);
        render();
    }

    @Override
    protected void onStart() {
        super.onStart();
        applyWindowSize();
        playShowAnimation();
    }

    private void applyWindowSize() {
        Window window = getWindow();
        if (window == null) return;
        DisplayMetrics dm = getContext().getResources().getDisplayMetrics();
        int margin = getContext().getResources().getDimensionPixelSize(R.dimen.rs_alert_screen_margin);
        int maxWidth = getContext().getResources().getDimensionPixelSize(R.dimen.rs_date_max_width);
        int width = Math.min(dm.widthPixels - margin * 2, maxWidth);
        window.setLayout(width, WindowManager.LayoutParams.WRAP_CONTENT);
    }

    private void playShowAnimation() {
        if (cardView == null) return;
        cardView.setAlpha(0f);
        cardView.setScaleX(0.92f);
        cardView.setScaleY(0.92f);
        cardView.animate().alpha(1f).setDuration(160).setInterpolator(new DecelerateInterpolator()).start();
        cardView.animate().scaleX(1f).scaleY(1f).setDuration(260).setInterpolator(new OvershootInterpolator(1.2f)).start();
    }

    // ------------------------------------------------------------------
    // Public API (DatePickerDialog ile uyumlu)
    // ------------------------------------------------------------------

    /** Seçili tarihi değiştirir; {@code month} 0 tabanlı. */
    public void updateDate(int year, int month, int dayOfMonth) {
        updateDateInternal(year, month, dayOfMonth);
        render();
    }

    public void setOnDateSetListener(@Nullable OnDateSetListener listener) {
        this.listener = listener;
    }

    public int getYear() {
        return selected.get(Calendar.YEAR);
    }

    /** 0 tabanlı ay. */
    public int getMonth() {
        return selected.get(Calendar.MONTH);
    }

    public int getDayOfMonth() {
        return selected.get(Calendar.DAY_OF_MONTH);
    }

    /** Seçilebilecek en erken tarih (epoch ms). */
    public void setMinDate(long minDate) {
        this.minDate = startOfDay(minDate);
        clampSelection();
        render();
    }

    /** Seçilebilecek en geç tarih (epoch ms). */
    public void setMaxDate(long maxDate) {
        this.maxDate = startOfDay(maxDate);
        clampSelection();
        render();
    }

    @Override
    public void setTitle(@Nullable CharSequence title) {
        this.title = title;
        if (titleView == null) return;
        titleView.setText(title != null ? title : getContext().getString(R.string.rs_date_title));
    }

    @Override
    public void setTitle(int titleId) {
        setTitle(getContext().getText(titleId));
    }

    /** Bugün / Dün hızlı seçim çiplerini gösterir/gizler (varsayılan: açık). */
    public void setShowQuickSelect(boolean show) {
        this.showQuickSelect = show;
        if (quickContainer != null) quickContainer.setVisibility(show ? View.VISIBLE : View.GONE);
    }

    // ------------------------------------------------------------------
    // İç işleyiş
    // ------------------------------------------------------------------

    private void updateDateInternal(int year, int month, int dayOfMonth) {
        selected.clear();
        selected.set(year, month, dayOfMonth);
        displayed.clear();
        displayed.set(year, month, 1);
    }

    private void clampSelection() {
        long t = selected.getTimeInMillis();
        if (t < minDate) selected.setTimeInMillis(minDate);
        if (t > maxDate) selected.setTimeInMillis(maxDate);
        displayed.clear();
        displayed.set(selected.get(Calendar.YEAR), selected.get(Calendar.MONTH), 1);
    }

    private void shiftMonth(int delta) {
        displayed.add(Calendar.MONTH, delta);
        render();
    }

    private void selectRelativeDay(int deltaDays) {
        Calendar c = Calendar.getInstance();
        c.add(Calendar.DAY_OF_MONTH, deltaDays);
        long day = startOfDay(c.getTimeInMillis());
        if (day < minDate || day > maxDate) return;
        updateDate(c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH));
    }

    private int firstDayOfWeek() {
        return Calendar.getInstance(locale).getFirstDayOfWeek();
    }

    private void buildWeekdayHeader() {
        weekdaysContainer.removeAllViews();
        String[] shortNames = new DateFormatSymbols(locale).getShortWeekdays();
        int first = firstDayOfWeek();
        for (int i = 0; i < COLUMNS; i++) {
            int dow = ((first - 1 + i) % 7) + 1;
            TextView tv = new TextView(getContext());
            tv.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            tv.setGravity(Gravity.CENTER);
            tv.setText(shortNames[dow]);
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            tv.setTextColor(ContextCompat.getColor(getContext(), R.color.rs_text_tertiary));
            tv.setAllCaps(false);
            weekdaysContainer.addView(tv);
        }
    }

    private void buildGrid() {
        gridContainer.removeAllViews();
        int cell = getContext().getResources().getDimensionPixelSize(R.dimen.rs_date_day_size);
        float textSize = getContext().getResources().getDimension(R.dimen.rs_date_day_text_size);
        for (int r = 0; r < ROWS; r++) {
            LinearLayout row = new LinearLayout(getContext());
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, cell + dp(4)));
            for (int c = 0; c < COLUMNS; c++) {
                LinearLayout slot = new LinearLayout(getContext());
                slot.setGravity(Gravity.CENTER);
                slot.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f));

                TextView day = new TextView(getContext());
                day.setLayoutParams(new LinearLayout.LayoutParams(cell, cell));
                day.setGravity(Gravity.CENTER);
                day.setTextSize(TypedValue.COMPLEX_UNIT_PX, textSize);
                slot.addView(day);
                row.addView(slot);
                dayCells[r * COLUMNS + c] = day;
            }
            gridContainer.addView(row);
        }
    }

    private void render() {
        if (gridContainer == null) return;

        // Seçili tarih başlığı
        SimpleDateFormat full = new SimpleDateFormat("d MMMM yyyy", locale);
        SimpleDateFormat weekday = new SimpleDateFormat("EEEE", locale);
        selectedTextView.setText(full.format(selected.getTime()));
        selectedWeekdayView.setText(weekday.format(selected.getTime()));

        // Ay başlığı
        SimpleDateFormat monthFmt = new SimpleDateFormat("LLLL yyyy", locale);
        String monthTitle = monthFmt.format(displayed.getTime());
        monthTitleView.setText(monthTitle.substring(0, 1).toUpperCase(locale) + monthTitle.substring(1));

        // Ay gezinme sınırları
        Calendar prevEnd = (Calendar) displayed.clone();
        prevEnd.add(Calendar.DAY_OF_MONTH, -1);
        Calendar nextStart = (Calendar) displayed.clone();
        nextStart.add(Calendar.MONTH, 1);
        setNavEnabled(prevButton, startOfDay(prevEnd.getTimeInMillis()) >= minDate);
        setNavEnabled(nextButton, nextStart.getTimeInMillis() <= maxDate);

        // Gün ızgarası
        int first = firstDayOfWeek();
        int offset = (displayed.get(Calendar.DAY_OF_WEEK) - first + 7) % 7;
        int daysInMonth = displayed.getActualMaximum(Calendar.DAY_OF_MONTH);
        long today = startOfDay(System.currentTimeMillis());
        long selectedDay = startOfDay(selected.getTimeInMillis());
        int year = displayed.get(Calendar.YEAR);
        int month = displayed.get(Calendar.MONTH);

        int usedRows = (int) Math.ceil((offset + daysInMonth) / 7.0);
        for (int r = 0; r < ROWS; r++) {
            ((View) gridContainer.getChildAt(r)).setVisibility(r < usedRows ? View.VISIBLE : View.GONE);
        }

        for (int i = 0; i < dayCells.length; i++) {
            TextView cell = dayCells[i];
            int dayNum = i - offset + 1;
            if (dayNum < 1 || dayNum > daysInMonth) {
                cell.setText("");
                cell.setBackground(null);
                cell.setOnClickListener(null);
                cell.setClickable(false);
                continue;
            }
            Calendar c = Calendar.getInstance();
            c.clear();
            c.set(year, month, dayNum);
            long t = c.getTimeInMillis();
            boolean enabled = t >= minDate && t <= maxDate;
            boolean isSelected = t == selectedDay;
            boolean isToday = t == today;

            cell.setText(String.valueOf(dayNum));
            cell.setTypeface(null, isSelected || isToday ? android.graphics.Typeface.BOLD : android.graphics.Typeface.NORMAL);
            if (isSelected) {
                cell.setBackgroundResource(R.drawable.rs_date_day_selected);
                cell.setTextColor(ContextCompat.getColor(getContext(), R.color.rs_text_white));
            } else if (isToday) {
                cell.setBackgroundResource(R.drawable.rs_date_day_today);
                cell.setTextColor(ContextCompat.getColor(getContext(), R.color.rs_text_brand_secondary));
            } else {
                cell.setBackgroundResource(enabled ? R.drawable.rs_date_day_default : 0);
                cell.setTextColor(ContextCompat.getColor(getContext(),
                        enabled ? R.color.rs_text_primary : R.color.rs_text_disabled));
            }
            if (enabled) {
                final int d = dayNum;
                cell.setOnClickListener(v -> updateDate(year, month, d));
            } else {
                cell.setOnClickListener(null);
                cell.setClickable(false);
            }
        }
    }

    private void setNavEnabled(ImageView button, boolean enabled) {
        button.setEnabled(enabled);
        button.setAlpha(enabled ? 1f : 0.35f);
    }

    private static long startOfDay(long millis) {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(millis);
        int y = c.get(Calendar.YEAR), m = c.get(Calendar.MONTH), d = c.get(Calendar.DAY_OF_MONTH);
        c.clear();
        c.set(y, m, d);
        return c.getTimeInMillis();
    }

    private int dp(int value) {
        return Math.round(value * getContext().getResources().getDisplayMetrics().density);
    }
}
