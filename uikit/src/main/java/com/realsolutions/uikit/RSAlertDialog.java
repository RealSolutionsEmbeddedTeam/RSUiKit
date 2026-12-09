package com.realsolutions.uikit;

import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.text.Html;
import android.text.Spanned;
import android.util.DisplayMetrics;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.view.inputmethod.InputMethodManager;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.core.content.ContextCompat;

import com.google.android.material.progressindicator.CircularProgressIndicator;

/**
 * RSAlertDialog — RealSolutions UI Kit uyarı / onay / yükleniyor penceresi.
 * <p>
 * API'si {@code cn.pedant.SweetAlert.SweetAlertDialog} ile birebir uyumludur; bir projede
 * SweetAlert'ten geçiş için yalnızca import ve sınıf adını değiştirmek yeterlidir.
 * Davranış da aynıdır:
 * <ul>
 *     <li>Tip sabitleri aynı değerlerdedir (NORMAL=0, ERROR=1, SUCCESS=2, WARNING=3, CUSTOM_IMAGE=4, PROGRESS=5).</li>
 *     <li>{@link #PROGRESS_TYPE}'ta onay butonu gizlenir; {@link #changeAlertType(int)} ile başka tipe geçince geri gelir.</li>
 *     <li>Onay / iptal butonuna listener verilmemişse buton pencereyi animasyonla kapatır.</li>
 *     <li>{@link #setCancelText(String)} iptal butonunu görünür yapar.</li>
 *     <li>Başlık ve içerik metni HTML olarak yorumlanır; boş başlık gizlenir.</li>
 *     <li>Varsayılan: {@code setCancelable(true)}, {@code setCanceledOnTouchOutside(true)}; geri tuşu animasyonla kapatır.</li>
 * </ul>
 * Pencere kendi temasını ({@code Theme.RSUiKit.AlertDialog}) taşır; host activity Material
 * olmayan bir temada olsa bile çalışır.
 *
 * <pre>
 * RSAlertDialog loading = new RSAlertDialog(context, RSAlertDialog.PROGRESS_TYPE);
 * loading.setTitleText("Yükleniyor");
 * loading.setCancelable(false);
 * loading.show();
 * // ... cevap gelince
 * loading.changeAlertType(RSAlertDialog.SUCCESS_TYPE);
 * loading.setTitleText("Kayıt Başarılı.");
 * loading.setConfirmClickListener(d -&gt; d.dismissWithAnimation());
 * </pre>
 */
public class RSAlertDialog extends Dialog implements View.OnClickListener {

    // SweetAlertDialog ile aynı değerler
    public static final int NORMAL_TYPE = 0;
    public static final int ERROR_TYPE = 1;
    public static final int SUCCESS_TYPE = 2;
    public static final int WARNING_TYPE = 3;
    public static final int CUSTOM_IMAGE_TYPE = 4;
    public static final int PROGRESS_TYPE = 5;

    public static final int BUTTON_CONFIRM = DialogInterface.BUTTON_POSITIVE;
    public static final int BUTTON_CANCEL = DialogInterface.BUTTON_NEGATIVE;
    public static final int BUTTON_NEUTRAL = DialogInterface.BUTTON_NEUTRAL;

    public interface OnRSAlertClickListener {
        void onClick(RSAlertDialog dialog);
    }

    // Views
    private View cardView;
    private ImageView iconView;
    private ImageView customImageView;
    private CircularProgressIndicator progressView;
    private TextView titleView;
    private TextView contentView;
    private FrameLayout customViewContainer;
    private LinearLayout buttonsContainer;
    private RSButton confirmButton;
    private RSButton cancelButton;
    private RSButton neutralButton;

    // State (onCreate'ten önce de set edilebilir)
    private int alertType;
    private String titleText;
    private String contentText;
    private boolean showContent;
    private String confirmText;
    private String cancelText;
    private boolean showCancel;
    private String neutralText;
    private boolean hideConfirmButton = false;
    private Drawable customImageDrawable;
    private View customView;
    private int contentTextSizeSp = 0;
    private boolean hideKeyBoardOnDismiss = true;
    private boolean dismissing = false;

    private OnRSAlertClickListener confirmClickListener;
    private OnRSAlertClickListener cancelClickListener;
    private OnRSAlertClickListener neutralClickListener;

    private final ProgressHelper progressHelper;

    public RSAlertDialog(@NonNull Context context) {
        this(context, NORMAL_TYPE);
    }

    public RSAlertDialog(@NonNull Context context, int alertType) {
        super(context, R.style.Theme_RSUiKit_AlertDialog);
        setCancelable(true);
        setCanceledOnTouchOutside(true);
        this.alertType = alertType;
        this.progressHelper = new ProgressHelper(this);
    }

    // ------------------------------------------------------------------
    // Lifecycle
    // ------------------------------------------------------------------

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.rs_alert_dialog);

        cardView = findViewById(R.id.rs_alert_card);
        iconView = findViewById(R.id.rs_alert_icon);
        customImageView = findViewById(R.id.rs_alert_custom_image);
        progressView = findViewById(R.id.rs_alert_progress);
        titleView = findViewById(R.id.rs_alert_title);
        contentView = findViewById(R.id.rs_alert_content);
        customViewContainer = findViewById(R.id.rs_alert_custom_view_container);
        buttonsContainer = findViewById(R.id.rs_alert_buttons_container);
        confirmButton = findViewById(R.id.rs_alert_confirm_button);
        cancelButton = findViewById(R.id.rs_alert_cancel_button);
        neutralButton = findViewById(R.id.rs_alert_neutral_button);

        confirmButton.setOnClickListener(this);
        cancelButton.setOnClickListener(this);
        neutralButton.setOnClickListener(this);

        // Saklanan değerleri uygula
        setTitleText(titleText);
        if (contentText != null) {
            setContentText(contentText);
        } else {
            showContentText(showContent);
        }
        setCustomView(customView);
        setCancelText(cancelText);
        showCancelButton(showCancel);
        setConfirmText(confirmText);
        setNeutralText(neutralText);
        progressHelper.apply();
        changeAlertType(alertType, true);
    }

    @Override
    protected void onStart() {
        super.onStart();
        dismissing = false;
        applyWindowSize();
        playShowAnimation();
    }

    private void applyWindowSize() {
        Window window = getWindow();
        if (window == null) return;
        DisplayMetrics dm = getContext().getResources().getDisplayMetrics();
        int margin = getContext().getResources().getDimensionPixelSize(R.dimen.rs_alert_screen_margin);
        int maxWidth = getContext().getResources().getDimensionPixelSize(R.dimen.rs_alert_max_width);
        int width = Math.min(dm.widthPixels - margin * 2, maxWidth);
        window.setLayout(width, WindowManager.LayoutParams.WRAP_CONTENT);
    }

    // ------------------------------------------------------------------
    // Tip
    // ------------------------------------------------------------------

    public int getAlertType() {
        return alertType;
    }

    public void changeAlertType(int alertType) {
        changeAlertType(alertType, false);
    }

    private void changeAlertType(int alertType, boolean fromCreate) {
        this.alertType = alertType;
        if (cardView == null) return;

        // restore
        iconView.setVisibility(View.GONE);
        customImageView.setVisibility(View.GONE);
        progressView.setVisibility(View.GONE);
        confirmButton.setVisibility(hideConfirmButton ? View.GONE : View.VISIBLE);

        View statusContainer = findViewById(R.id.rs_alert_status_container);
        statusContainer.setVisibility(View.VISIBLE);

        switch (alertType) {
            case ERROR_TYPE:
                showIcon(R.drawable.rs_alert_icon_error);
                break;
            case SUCCESS_TYPE:
                showIcon(R.drawable.rs_alert_icon_success);
                break;
            case WARNING_TYPE:
                showIcon(R.drawable.rs_alert_icon_warning);
                break;
            case CUSTOM_IMAGE_TYPE:
                setCustomImage(customImageDrawable);
                break;
            case PROGRESS_TYPE:
                progressView.setVisibility(View.VISIBLE);
                confirmButton.setVisibility(View.GONE);
                break;
            case NORMAL_TYPE:
            default:
                statusContainer.setVisibility(View.GONE);
                break;
        }

        adjustButtonContainerVisibility();

        if (!fromCreate) {
            playIconAnimation();
        }
    }

    private void showIcon(@DrawableRes int res) {
        iconView.setImageResource(res);
        iconView.setVisibility(View.VISIBLE);
    }

    // ------------------------------------------------------------------
    // Metinler
    // ------------------------------------------------------------------

    public String getTitleText() {
        return titleText;
    }

    public RSAlertDialog setTitleText(@StringRes int resId) {
        return setTitleText(getContext().getString(resId));
    }

    public RSAlertDialog setTitleText(String text) {
        titleText = text;
        if (titleView != null && titleText != null) {
            if (titleText.isEmpty()) {
                titleView.setVisibility(View.GONE);
            } else {
                titleView.setVisibility(View.VISIBLE);
                titleView.setText(fromHtml(titleText));
            }
        }
        return this;
    }

    @Override
    public void setTitle(CharSequence title) {
        setTitleText(title == null ? null : title.toString());
    }

    @Override
    public void setTitle(int titleId) {
        setTitleText(getContext().getString(titleId));
    }

    public String getContentText() {
        return contentText;
    }

    public RSAlertDialog setContentText(String text) {
        contentText = text;
        if (contentView != null && contentText != null) {
            showContentText(true);
            if (contentTextSizeSp != 0) {
                contentView.setTextSize(contentTextSizeSp);
            }
            contentView.setText(fromHtml(contentText));
            contentView.setVisibility(View.VISIBLE);
            customViewContainer.setVisibility(View.GONE);
        }
        return this;
    }

    public RSAlertDialog setContentTextSize(int sp) {
        contentTextSizeSp = sp;
        if (contentView != null && sp != 0) contentView.setTextSize(sp);
        return this;
    }

    public int getContentTextSize() {
        return contentTextSizeSp;
    }

    public boolean isShowContentText() {
        return showContent;
    }

    public RSAlertDialog showContentText(boolean show) {
        showContent = show;
        if (contentView != null) {
            contentView.setVisibility(show ? View.VISIBLE : View.GONE);
        }
        return this;
    }

    // ------------------------------------------------------------------
    // Butonlar
    // ------------------------------------------------------------------

    public String getConfirmText() {
        return confirmText;
    }

    public RSAlertDialog setConfirmText(String text) {
        confirmText = text;
        if (confirmButton != null && confirmText != null) {
            confirmButton.setText(confirmText);
        }
        return this;
    }

    public String getCancelText() {
        return cancelText;
    }

    public RSAlertDialog setCancelText(String text) {
        cancelText = text;
        if (cancelButton != null && cancelText != null) {
            showCancelButton(true);
            cancelButton.setText(cancelText);
        }
        return this;
    }

    public RSAlertDialog setNeutralText(String text) {
        neutralText = text;
        if (neutralButton != null && neutralText != null && !neutralText.isEmpty()) {
            neutralButton.setVisibility(View.VISIBLE);
            neutralButton.setText(neutralText);
            adjustButtonContainerVisibility();
        }
        return this;
    }

    public boolean isShowCancelButton() {
        return showCancel;
    }

    public RSAlertDialog showCancelButton(boolean show) {
        showCancel = show;
        if (cancelButton != null) {
            cancelButton.setVisibility(show ? View.VISIBLE : View.GONE);
            adjustButtonContainerVisibility();
        }
        return this;
    }

    public RSAlertDialog hideConfirmButton() {
        hideConfirmButton = true;
        if (confirmButton != null) {
            confirmButton.setVisibility(View.GONE);
            adjustButtonContainerVisibility();
        }
        return this;
    }

    public RSAlertDialog setConfirmClickListener(OnRSAlertClickListener listener) {
        confirmClickListener = listener;
        return this;
    }

    public RSAlertDialog setCancelClickListener(OnRSAlertClickListener listener) {
        cancelClickListener = listener;
        return this;
    }

    public RSAlertDialog setNeutralClickListener(OnRSAlertClickListener listener) {
        neutralClickListener = listener;
        return this;
    }

    public RSAlertDialog setConfirmButton(String text, OnRSAlertClickListener listener) {
        setConfirmText(text);
        return setConfirmClickListener(listener);
    }

    public RSAlertDialog setConfirmButton(@StringRes int resId, OnRSAlertClickListener listener) {
        return setConfirmButton(getContext().getString(resId), listener);
    }

    public RSAlertDialog setCancelButton(String text, OnRSAlertClickListener listener) {
        setCancelText(text);
        return setCancelClickListener(listener);
    }

    public RSAlertDialog setCancelButton(@StringRes int resId, OnRSAlertClickListener listener) {
        return setCancelButton(getContext().getString(resId), listener);
    }

    public RSAlertDialog setNeutralButton(String text, OnRSAlertClickListener listener) {
        setNeutralText(text);
        return setNeutralClickListener(listener);
    }

    public RSAlertDialog setNeutralButton(@StringRes int resId, OnRSAlertClickListener listener) {
        return setNeutralButton(getContext().getString(resId), listener);
    }

    /**
     * BUTTON_CONFIRM / BUTTON_CANCEL / BUTTON_NEUTRAL için butonu döndürür (show() sonrası).
     */
    @Nullable
    public RSButton getButton(int which) {
        if (which == BUTTON_CONFIRM) return confirmButton;
        if (which == BUTTON_CANCEL) return cancelButton;
        if (which == BUTTON_NEUTRAL) return neutralButton;
        return null;
    }

    private void adjustButtonContainerVisibility() {
        if (buttonsContainer == null) return;
        boolean any = false;
        for (int i = 0; i < buttonsContainer.getChildCount(); i++) {
            if (buttonsContainer.getChildAt(i).getVisibility() == View.VISIBLE) {
                any = true;
                break;
            }
        }
        buttonsContainer.setVisibility(any ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.rs_alert_cancel_button) {
            if (cancelClickListener != null) cancelClickListener.onClick(this);
            else dismissWithAnimation();
        } else if (id == R.id.rs_alert_confirm_button) {
            if (confirmClickListener != null) confirmClickListener.onClick(this);
            else dismissWithAnimation();
        } else if (id == R.id.rs_alert_neutral_button) {
            if (neutralClickListener != null) neutralClickListener.onClick(this);
            else dismissWithAnimation();
        }
    }

    // ------------------------------------------------------------------
    // Özel görsel / view
    // ------------------------------------------------------------------

    public RSAlertDialog setCustomImage(@DrawableRes int resId) {
        return setCustomImage(ContextCompat.getDrawable(getContext(), resId));
    }

    public RSAlertDialog setCustomImage(@Nullable Drawable drawable) {
        customImageDrawable = drawable;
        if (customImageView != null && customImageDrawable != null) {
            customImageView.setVisibility(View.VISIBLE);
            customImageView.setImageDrawable(customImageDrawable);
        }
        return this;
    }

    public RSAlertDialog setCustomView(@Nullable View view) {
        customView = view;
        if (customView != null && customViewContainer != null) {
            if (customView.getParent() instanceof ViewGroup) {
                ((ViewGroup) customView.getParent()).removeView(customView);
            }
            customViewContainer.removeAllViews();
            customViewContainer.addView(customView);
            customViewContainer.setVisibility(View.VISIBLE);
            contentView.setVisibility(View.GONE);
        }
        return this;
    }

    // ------------------------------------------------------------------
    // Kapatma
    // ------------------------------------------------------------------

    public RSAlertDialog setHideKeyBoardOnDismiss(boolean hide) {
        hideKeyBoardOnDismiss = hide;
        return this;
    }

    public boolean isHideKeyBoardOnDismiss() {
        return hideKeyBoardOnDismiss;
    }

    /** Geri tuşu / dışarı dokunma: SweetAlert'teki gibi animasyonla kapanır. */
    @Override
    public void cancel() {
        dismissWithAnimation(true);
    }

    public void dismissWithAnimation() {
        dismissWithAnimation(false);
    }

    private void dismissWithAnimation(boolean fromCancel) {
        if (dismissing) return;
        dismissing = true;
        if (cardView == null || !isShowing()) {
            finishDismiss(fromCancel);
            return;
        }
        cardView.animate()
                .alpha(0f)
                .scaleX(0.94f)
                .scaleY(0.94f)
                .setDuration(140)
                .setInterpolator(new DecelerateInterpolator())
                .withEndAction(() -> finishDismiss(fromCancel))
                .start();
    }

    private void finishDismiss(boolean fromCancel) {
        if (hideKeyBoardOnDismiss) hideSoftKeyboard();
        try {
            if (fromCancel) {
                super.cancel();
            } else {
                super.dismiss();
            }
        } catch (IllegalArgumentException | IllegalStateException ignored) {
            // Activity kapanmışsa pencere zaten kopmuş olabilir.
        }
        if (cardView != null) {
            cardView.setAlpha(1f);
            cardView.setScaleX(1f);
            cardView.setScaleY(1f);
        }
    }

    private void hideSoftKeyboard() {
        Window window = getWindow();
        if (window == null) return;
        View focus = window.getCurrentFocus();
        if (focus == null) return;
        InputMethodManager imm = (InputMethodManager) getContext().getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) imm.hideSoftInputFromWindow(focus.getWindowToken(), 0);
    }

    // ------------------------------------------------------------------
    // Yükleniyor göstergesi (SweetAlert ProgressHelper uyumluluğu)
    // ------------------------------------------------------------------

    public ProgressHelper getProgressHelper() {
        return progressHelper;
    }

    /**
     * SweetAlert'in {@code getProgressHelper()} API'si ile uyumlu sarmalayıcı.
     * RSUiKit'te gösterge Material CircularProgressIndicator'dır.
     */
    public static class ProgressHelper {
        private final RSAlertDialog owner;
        private Integer barColor;
        private Integer rimColor;
        private boolean spinning = true;

        ProgressHelper(RSAlertDialog owner) {
            this.owner = owner;
        }

        void apply() {
            CircularProgressIndicator p = owner.progressView;
            if (p == null) return;
            if (barColor != null) p.setIndicatorColor(barColor);
            if (rimColor != null) p.setTrackColor(rimColor);
        }

        public void setBarColor(int color) {
            barColor = color;
            apply();
        }

        public int getBarColor() {
            return barColor != null ? barColor
                    : ContextCompat.getColor(owner.getContext(), R.color.rs_brand_600);
        }

        public void setRimColor(int color) {
            rimColor = color;
            apply();
        }

        public int getRimColor() {
            return rimColor != null ? rimColor
                    : ContextCompat.getColor(owner.getContext(), R.color.rs_brand_100);
        }

        public void spin() {
            spinning = true;
            if (owner.progressView != null) owner.progressView.setIndeterminate(true);
        }

        public void stopSpinning() {
            spinning = false;
        }

        public boolean isSpinning() {
            return spinning;
        }

        // SweetAlert'te olup burada görsel karşılığı olmayan ayarlar (uyumluluk için)
        public void setBarWidth(int width) { }

        public void setRimWidth(int width) { }

        public void setCircleRadius(int radius) { }

        public void setSpinSpeed(float speed) { }

        public void setInstantProgress(float progress) { }

        public void setProgress(float progress) { }

        public void resetCount() { }
    }

    // ------------------------------------------------------------------
    // Animasyonlar
    // ------------------------------------------------------------------

    private void playShowAnimation() {
        if (cardView == null) return;
        cardView.setAlpha(0f);
        cardView.setScaleX(0.9f);
        cardView.setScaleY(0.9f);
        cardView.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(220)
                .setInterpolator(new OvershootInterpolator(1.2f))
                .start();
        playIconAnimation();
    }

    private void playIconAnimation() {
        if (iconView == null || iconView.getVisibility() != View.VISIBLE) return;
        iconView.setScaleX(0.5f);
        iconView.setScaleY(0.5f);
        iconView.setAlpha(0f);
        iconView.animate()
                .scaleX(1f)
                .scaleY(1f)
                .alpha(1f)
                .setStartDelay(60)
                .setDuration(320)
                .setInterpolator(new OvershootInterpolator(2f))
                .start();
    }

    // ------------------------------------------------------------------
    // Yardımcılar
    // ------------------------------------------------------------------

    private static Spanned fromHtml(String text) {
        return Html.fromHtml(text, Html.FROM_HTML_MODE_LEGACY);
    }

}
