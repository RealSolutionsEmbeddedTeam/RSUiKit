package com.realsolutions.uikit;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Rect;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AbsListView;
import android.widget.BaseAdapter;
import android.widget.ListView;
import android.widget.PopupWindow;
import android.widget.SpinnerAdapter;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.AppCompatSpinner;

import android.database.DataSetObserver;

/**
 * Uzun listelerde de alanı kapatmayan {@link android.widget.Spinner}.
 * <p>
 * Standart Spinner, liste ekrana sığmadığında yüksekliği hesaplarken alttaki gezinme çubuğunu da
 * kullanılabilir alan sayar; sonra pencereyi yukarı kaydırır ve liste alanın üstüne biner.
 * RSSpinner listeyi alanın altındaki <b>gerçek</b> boşluğa göre boyutlar (kaydırılabilir).
 * Altta yer azsa ve üstte daha çok yer varsa liste alanın üstüne açılır; her iki durumda da alan görünür kalır.
 * <p>
 * Spinner'ın bütün API'si aynıdır ({@code setAdapter}, {@code setSelection},
 * {@code OnItemSelectedListener}…); XML'de {@code <Spinner>} yerine {@code <com.realsolutions.uikit.RSSpinner>} yazmak yeterlidir.
 * {@code style="@style/Widget.RSUiKit.Spinner"} ile birlikte kullanın. {@code android:spinnerMode="dialog"} verilirse standart davranış kullanılır.
 */
public class RSSpinner extends AppCompatSpinner {

    private final boolean dialogMode;
    @Nullable
    private PopupWindow popup;

    public RSSpinner(@NonNull Context context) {
        this(context, null);
    }

    public RSSpinner(@NonNull Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, androidx.appcompat.R.attr.spinnerStyle);
    }

    public RSSpinner(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        TypedArray a = context.obtainStyledAttributes(attrs, new int[]{android.R.attr.spinnerMode}, defStyleAttr, 0);
        dialogMode = a.getInt(0, 1) == 0; // spinnerMode: 0 = dialog, 1 = dropdown
        a.recycle();
    }

    @Override
    public boolean performClick() {
        SpinnerAdapter adapter = getAdapter();
        if (dialogMode || adapter == null || adapter.getCount() == 0) {
            return super.performClick();
        }
        // Tıklama sesi / erişilebilirlik olayı (View.performClick davranışı)
        playSoundEffect(android.view.SoundEffectConstants.CLICK);
        sendAccessibilityEvent(android.view.accessibility.AccessibilityEvent.TYPE_VIEW_CLICKED);
        if (popup == null || !popup.isShowing()) showDropDown(adapter);
        return true;
    }

    private void showDropDown(@NonNull SpinnerAdapter adapter) {
        Context ctx = getPopupContext() != null ? getPopupContext() : getContext();

        ListView list = new ListView(ctx);
        list.setDivider(null);
        list.setSelector(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        list.setVerticalScrollBarEnabled(true);
        list.setChoiceMode(AbsListView.CHOICE_MODE_SINGLE);
        DropDownListAdapter listAdapter = new DropDownListAdapter(adapter);
        list.setAdapter(listAdapter);

        Drawable background = getPopupBackground();
        Rect pad = new Rect();
        if (background != null) background.getPadding(pad);

        int width = getDropDownWidth() > 0 ? getDropDownWidth() : getWidth();
        int offset = getDropDownVerticalOffset();
        int margin = dp(8);

        // Gerçek görünür alan: sistem çubukları hariç
        Rect frame = new Rect();
        getWindowVisibleDisplayFrame(frame);
        int[] loc = new int[2];
        getLocationOnScreen(loc);
        int spaceBelow = frame.bottom - (loc[1] + getHeight()) - offset - margin;
        int spaceAbove = loc[1] - frame.top - offset - margin;

        int limit = Math.max(spaceBelow, spaceAbove);
        int natural = measureContent(listAdapter, list, width - pad.left - pad.right, limit) + pad.top + pad.bottom;
        boolean below = natural <= spaceBelow || spaceBelow >= spaceAbove;
        int height = Math.min(natural, below ? spaceBelow : spaceAbove);

        PopupWindow pw = new PopupWindow(list, width, height, true);
        pw.setBackgroundDrawable(background);
        pw.setOutsideTouchable(true);
        pw.setInputMethodMode(PopupWindow.INPUT_METHOD_NOT_NEEDED);
        pw.setElevation(getResources().getDimension(R.dimen.rs_spinner_popup_elevation));
        pw.setClippingEnabled(false);

        list.setOnItemClickListener((parent, view, position, id) -> {
            setSelection(position);
            pw.dismiss();
        });
        pw.setOnDismissListener(() -> popup = null);

        int selected = getSelectedItemPosition();
        if (selected >= 0) {
            list.setItemChecked(selected, true);
            list.setSelection(selected);
        }

        int x = getDropDownHorizontalOffset();
        if (below) {
            pw.showAsDropDown(this, x, offset);
        } else {
            pw.showAsDropDown(this, x, -(getHeight() + offset + height));
        }
        popup = pw;
    }

    /** Liste içeriğinin yüksekliği; {@code limit}'i aşınca ölçmeyi bırakır. */
    private int measureContent(DropDownListAdapter adapter, ListView parent, int width, int limit) {
        int widthSpec = MeasureSpec.makeMeasureSpec(Math.max(width, 0), MeasureSpec.EXACTLY);
        int heightSpec = MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED);
        int total = 0;
        View[] reuse = new View[Math.max(adapter.getViewTypeCount(), 1)];
        for (int i = 0; i < adapter.getCount(); i++) {
            int type = adapter.getItemViewType(i);
            View child = adapter.getView(i, type >= 0 && type < reuse.length ? reuse[type] : null, parent);
            if (type >= 0 && type < reuse.length) reuse[type] = child;
            if (child.getLayoutParams() == null) {
                child.setLayoutParams(new AbsListView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            }
            child.measure(widthSpec, heightSpec);
            total += child.getMeasuredHeight();
            if (total > limit) break;
        }
        return total;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    @Override
    protected void onDetachedFromWindow() {
        if (popup != null && popup.isShowing()) popup.dismiss();
        super.onDetachedFromWindow();
    }

    /** SpinnerAdapter'ı liste satırları (getDropDownView) ile gösteren ListAdapter. */
    private static final class DropDownListAdapter extends BaseAdapter {
        private final SpinnerAdapter adapter;

        DropDownListAdapter(SpinnerAdapter adapter) {
            this.adapter = adapter;
        }

        @Override public int getCount() { return adapter.getCount(); }
        @Override public Object getItem(int position) { return adapter.getItem(position); }
        @Override public long getItemId(int position) { return adapter.getItemId(position); }
        @Override public boolean hasStableIds() { return adapter.hasStableIds(); }
        @Override public int getViewTypeCount() { return Math.max(adapter.getViewTypeCount(), 1); }
        @Override public int getItemViewType(int position) { return adapter.getItemViewType(position); }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            return adapter.getDropDownView(position, convertView, parent);
        }

        @Override
        public void registerDataSetObserver(DataSetObserver observer) {
            adapter.registerDataSetObserver(observer);
        }

        @Override
        public void unregisterDataSetObserver(DataSetObserver observer) {
            adapter.unregisterDataSetObserver(observer);
        }
    }
}
