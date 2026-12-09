package com.realsolutions.rsuikit;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.realsolutions.rsuikit.R;
import com.realsolutions.uikit.RSAlertDialog;
import com.realsolutions.uikit.RSDatePickerDialog;
import com.realsolutions.uikit.RSButton;
import com.realsolutions.uikit.RSCheckBox;
import com.realsolutions.uikit.RSCallout;
import com.realsolutions.uikit.RSDialog;
import com.realsolutions.uikit.RSEditText;
import com.realsolutions.uikit.RSLabel;
import com.realsolutions.uikit.RSPasswordInput;
import com.realsolutions.uikit.RSToast;
import com.realsolutions.uikit.RSToastType;
import com.realsolutions.uikit.navbar.RSNavBar;
import com.realsolutions.uikit.select.RSSelect;

import java.util.Arrays;

public class MainActivity extends AppCompatActivity {

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        // Demo layout - all components shown statically

        setupAlertDialogDemo();
    }

    private void setupAlertDialogDemo() {
        findViewById(R.id.btnDatePicker).setOnClickListener(v -> {
            java.util.Calendar c = java.util.Calendar.getInstance();
            new RSDatePickerDialog(this, (view, year, month, day) ->
                    RSToast.show(v, String.format(java.util.Locale.getDefault(), "%02d.%02d.%d", day, month + 1, year), RSToastType.SUCCESS),
                    c.get(java.util.Calendar.YEAR), c.get(java.util.Calendar.MONTH), c.get(java.util.Calendar.DAY_OF_MONTH)).show();
        });

        findViewById(R.id.btnDatePickerLimited).setOnClickListener(v -> {
            java.util.Calendar c = java.util.Calendar.getInstance();
            RSDatePickerDialog d = new RSDatePickerDialog(this, (view, year, month, day) ->
                    RSToast.show(v, String.format(java.util.Locale.getDefault(), "%02d.%02d.%d", day, month + 1, year), RSToastType.SUCCESS),
                    c.get(java.util.Calendar.YEAR), c.get(java.util.Calendar.MONTH), c.get(java.util.Calendar.DAY_OF_MONTH));
            d.setMaxDate(System.currentTimeMillis());
            d.setTitle("Rapor tarihi");
            d.show();
        });

        findViewById(R.id.btnAlertSuccess).setOnClickListener(v -> {
            RSAlertDialog d = new RSAlertDialog(this, RSAlertDialog.SUCCESS_TYPE);
            d.setTitleText("Kayıt Başarılı.");
            d.setConfirmText("OK");
            d.show();
        });

        findViewById(R.id.btnAlertError).setOnClickListener(v -> {
            RSAlertDialog d = new RSAlertDialog(this, RSAlertDialog.ERROR_TYPE);
            d.setTitleText("Sunucu Bağlantısı Kurulamadı");
            d.setContentText("Lütfen ağ bağlantınızı kontrol edip tekrar deneyiniz.");
            d.setConfirmText("OK");
            d.show();
        });

        findViewById(R.id.btnAlertWarning).setOnClickListener(v -> {
            RSAlertDialog d = new RSAlertDialog(this, RSAlertDialog.WARNING_TYPE);
            d.setTitleText("Tüm Alanlar Doldurulmalıdır !");
            d.setConfirmText("OK");
            d.show();
        });

        findViewById(R.id.btnAlertConfirm).setOnClickListener(v -> {
            RSAlertDialog d = new RSAlertDialog(this, RSAlertDialog.WARNING_TYPE);
            d.setTitleText("Çıkış işlemi yapılacaktır. Onaylıyor musunuz ?");
            d.setConfirmText("Evet");
            d.setCancelText("Hayır");
            d.setConfirmClickListener(RSAlertDialog::dismissWithAnimation);
            d.setCancelClickListener(RSAlertDialog::dismissWithAnimation);
            d.show();
        });

        findViewById(R.id.btnAlertProgress).setOnClickListener(v -> {
            RSAlertDialog loading = new RSAlertDialog(this, RSAlertDialog.PROGRESS_TYPE);
            loading.setTitleText("Yükleniyor");
            loading.setCancelable(false);
            loading.setConfirmText("OK");
            loading.show();

            // Gerçek kullanımdaki gibi: API cevabı gelince aynı pencere tip değiştirir
            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                loading.changeAlertType(RSAlertDialog.SUCCESS_TYPE);
                loading.setTitleText("Kayıt Başarılı.");
                loading.setCancelable(true);
            }, 1500);
        });
    }
}
