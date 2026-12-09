package com.realsolutions.uikit;

import android.content.Context;
import android.widget.ArrayAdapter;

import androidx.annotation.NonNull;

import java.util.List;

/**
 * Standart {@link android.widget.Spinner} için RSUiKit görünümlü metin adapter'ı.
 * <p>
 * {@code new ArrayAdapter<>(ctx, layout, items)} + {@code setDropDownViewResource(...)} yerine:
 * <pre>
 * spinner.setAdapter(new RSSpinnerAdapter(context, items));
 * </pre>
 * Spinner'a {@code style="@style/Widget.RSUiKit.Spinner"} verildiğinde liste alanın altında,
 * yuvarlak köşeli kartta açılır; seçili satır marka renginde ve ✓ işaretli görünür.
 * Mevcut bir ArrayAdapter'ı korumak isterseniz yalnızca
 * {@code adapter.setDropDownViewResource(com.realsolutions.uikit.R.layout.rs_spinner_dropdown_item)} yeterlidir.
 */
public class RSSpinnerAdapter extends ArrayAdapter<String> {

    public RSSpinnerAdapter(@NonNull Context context, @NonNull List<String> items) {
        super(context, R.layout.rs_spinner_item, items);
        setDropDownViewResource(R.layout.rs_spinner_dropdown_item);
    }

    public RSSpinnerAdapter(@NonNull Context context, @NonNull String[] items) {
        super(context, R.layout.rs_spinner_item, items);
        setDropDownViewResource(R.layout.rs_spinner_dropdown_item);
    }
}
