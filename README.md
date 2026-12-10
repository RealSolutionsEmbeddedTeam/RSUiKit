# RSUiKit 🎨

**RSUiKit**, Android projeleri için geliştirilmiş, **yeniden kullanılabilir**, **tema uyumlu (Light / Dark)**, **XML tabanlı** bir UI Kit kütüphanesidir.  
Amaç; buton, input, text, card gibi bileşenleri tek bir merkezden yönetip, farklı projelerde **aynı tasarım diliyle** hızlıca kullanabilmektir.

---

## ✨ Özellikler

- ✅ Android **Library (AAR)** olarak dağıtım
- ✅ **JitPack** üzerinden kolay entegrasyon
- ✅ XML + Java (Compose yok)
- ✅ Light / Dark theme desteği
- ✅ Custom View yapısı (buton, input, seçim, dialog, bildirim, etiket, navigasyon…)
- ✅ Design Token yaklaşımı (renk, radius, spacing)
- ✅ Demo `app` modülü ile canlı test

---

## 📦 Modüller

| Modül | Açıklama |
|------|---------|
| `uikit` | Asıl UI Kit kütüphanesi |
| `app` | Demo / test uygulaması |

---

## 🚀 Kurulum (JitPack)

### 1️⃣  Repository ekle

**`settings.gradle`**
```gradle
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven { url "https://jitpack.io" }
    }
}
```

### 2️⃣  Dependency ekle

**`build.gradle`**
```gradle
dependencies {
    implementation "com.github.RealSolutionsEmbeddedTeam:RSUiKit:1.0.16"
}
```

### 3️⃣  Temayı uygula

RSUiKit bileşenleri Material tema ister. Uygulama (veya activity) temasının parent'ını `Theme.RSUiKit` yapın:

```xml
<style name="Theme.MyApp" parent="Theme.RSUiKit" />
```

> `RSAlertDialog` ve `RSDatePickerDialog` kendi temalarını taşır; bunlar `Theme.AppCompat` gibi Material olmayan temalarda da çalışır.

---

## 🧱 Bileşenler

Tüm sınıflar `com.realsolutions.uikit` paketindedir (alt paketler belirtilmiştir). XML attribute'ları `app:` namespace'iyle kullanılır.

### Butonlar ve formlar

| Bileşen | Açıklama | Önemli attribute / API |
|---|---|---|
| `RSButton` | Buton | `rsType` = `primary` / `secondary` / `neutral` / `plain_dark` / `plain_light` |
| `RSEditText` | Etiketli metin girişi | `rsLabel`, `rsHint`, `rsState`; `getEditText()`, `setErrorState()` |
| `RSPasswordInput` | Göster/gizle butonlu parola girişi | `rsLabel`, `rsHint`, `rsState` |
| `RSTextArea` | Çok satırlı metin, karakter sayacı | `rsHint`, `rsText`, `rsMaxLength`, `rsShowCounter`, `rsState` |
| `select.RSSelect` | Açılır liste (Spinner yerine) | `rsPlaceholder`, `rsLeadingIcon`, `rsClearable`, `rsState`; `setItems(List<String>)`, `setValue()`, `getValue()`, `setOnItemSelectedListener()` |
| `RSLabel` | Alan başlığı | `rsText`, `rsRequired`, `rsSuffixText`, `rsShowInfo` |
| `RSHelperText` | Alan altı yardım / hata metni | `rsText`, `rsState` |
| `Widget.RSUiKit.Spinner` + `RSSpinnerAdapter` | Standart `Spinner` için RSUiKit görünümü (alanın altında açılan liste) | ↓ aşağıda |
| `RSSpinner` | Uzun listelerde alanı kapatmayan Spinner (liste alttaki gerçek boşluğa göre boyutlanır, gerekirse üstte açılır) | Spinner API'si aynı; ↓ aşağıda |
| `RSCheckBox` | Onay kutusu | `rsSize` = `sm` / `md`, `rsText` |
| `RSRadioButton` | Radyo butonu | `rsSize` = `sm` / `md`, `rsText` |

### Dialog'lar

| Bileşen | Açıklama | Önemli attribute / API |
|---|---|---|
| `RSDialog` | İkonlu bilgi / onay kartı | `rsDialogTitle`, `rsDialogDescription`, `rsDialogPrimaryText`, `rsDialogNeutralText`, `rsDialogActionType`; `setOnPrimaryClickListener()`, `setOnNeutralClickListener()` |
| `RSAlertDialog` | SweetAlertDialog uyumlu uyarı / onay / yükleniyor penceresi | ↓ aşağıda |
| `RSDatePickerDialog` | Tarih seçici (DatePickerDialog uyumlu) | ↓ aşağıda |

### Geri bildirim

| Bileşen | Açıklama | Önemli attribute / API |
|---|---|---|
| `RSToast` | Kısa bildirim | `RSToast.show(view, mesaj, RSToastType.SUCCESS / ERROR / WARNING / INFO)` |
| `RSSnackbar` | Aksiyon butonlu bildirim çubuğu | `rsSnackbarType`, `rsSnackbarMessage`, `rsSnackbarActionText`; `setOnActionClickListener()` |
| `RSCallout` | Sayfa içi bilgi kutusu | `rsCalloutType`, `rsCalloutTitle`, `rsCalloutMessage`, `rsCalloutActionText` |
| `RSLoadingCircle` | Dönen yükleniyor göstergesi | `rsColor`, `rsSpeed` |
| `RSLoadingBar` | Yükleniyor çubuğu | `rsLevel` |

### Etiketler ve durum

| Bileşen | Açıklama | Önemli attribute / API |
|---|---|---|
| `RSTag` | Etiket | `rsTagType`, `rsTagVariant`, `rsTagText`, `rsTagIcon` |
| `RSBadge` | Rozet (metin / sayı / ikon) | `rsBadgeType`, `rsBadgeStyle`, `rsBadgeColor`, `rsBadgeText`, `rsBadgeNumber` |
| `RSStatusBadge` | Durum rozeti (success / warning / error / info) | `rsStatusBadgeStatus`, `rsStatusBadgeVariant`, `rsStatusBadgeText` |

### Navigasyon

| Bileşen | Açıklama | Önemli attribute / API |
|---|---|---|
| `RSTabItem` | Sekme | `rsTabType`, `rsTabSize`, `rsTabLabel`, `rsTabIcon`, `rsTabCounter`, `rsTabState` |
| `navbar.RSNavBar` | Alt navigasyon çubuğu | `rsLabelMode`, `rsIndicatorMode`, `rsSelectedColor`; öğeler `RSNavBarItem` (`rsItemId`, `rsIcon`, `rsLabel`, `rsBadge`) |
| `RSMenu` / `RSMenuItem` | Açılır menü | `rsMenuWidth`; `rsMenuItemLabel`, `rsMenuItemIcon`, `rsMenuItemState` |

### Diğer

| Bileşen | Açıklama |
|---|---|
| `RSGridBackgroundView` | Izgara desenli arka plan |

### 🎨 Design token'lar

XML'de doğrudan `@color/rs_*`, `@dimen/rs_*` ile kullanılır:

- Renk paleti: `rs_brand_*`, `rs_error_*`, `rs_warning_*`, `rs_success_*` (25–950)
- Anlamsal renkler: `rs_text_*`, `rs_bg_*`, `rs_border_*` (Light / Dark otomatik)
- Ölçüler: `rs_spacing_*`, `rs_radius_sm/md/lg`, `rs_button_height_sm/md/lg`

> Projede `android.nonTransitiveRClass=true` ise Java'dan `com.realsolutions.uikit.R.color.rs_*` ile erişin.

---

### 🧩 Kullanım Örneği – RSButton

```xml
<com.realsolutions.uikit.RSButton
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:text="Primary Button"
    app:rsType="primary"/>

```

#### Desteklenen Tipler

- primary
- secondary
- neutral
- plain_dark
- plain_light

---

### 🔔 RSAlertDialog – Uyarı / Onay / Yükleniyor Penceresi

`SweetAlertDialog` (`cn.pedant.SweetAlert`) ile **birebir aynı API ve davranışa** sahip, RSUiKit tasarımında popup.
SweetAlert kullanan bir projede geçiş için yalnızca import ve sınıf adını değiştirmek yeterlidir:

```java
// import cn.pedant.SweetAlert.SweetAlertDialog;
import com.realsolutions.uikit.RSAlertDialog;

RSAlertDialog loading = new RSAlertDialog(context, RSAlertDialog.PROGRESS_TYPE);
loading.setTitleText("Yükleniyor");
loading.setCancelable(false);
loading.show();

// API cevabı gelince aynı pencere tip değiştirir
loading.changeAlertType(RSAlertDialog.SUCCESS_TYPE);
loading.setTitleText("Kayıt Başarılı.");
loading.setConfirmClickListener(d -> d.dismissWithAnimation());
```

- Tipler: `NORMAL_TYPE`, `ERROR_TYPE`, `SUCCESS_TYPE`, `WARNING_TYPE`, `CUSTOM_IMAGE_TYPE`, `PROGRESS_TYPE`
- `setTitleText`, `setContentText`, `setConfirmText`, `setCancelText`, `setNeutralText`, `setConfirmClickListener`, `setCancelClickListener`, `changeAlertType`, `dismissWithAnimation`, `hideConfirmButton`, `setCustomImage`, `setCustomView`, `getProgressHelper().setBarColor(...)`
- Listener verilmeyen buton pencereyi kapatır; `PROGRESS_TYPE`'ta onay butonu gizlenir.
- Pencere kendi temasını taşır: host activity `Theme.AppCompat` gibi Material olmayan bir temada olsa da çalışır.

---

### 📅 RSDatePickerDialog – Tarih Seçici

Android `DatePickerDialog` ile **aynı kullanım** (constructor sırası, 0 tabanlı ay, `show()`), RSUiKit tasarımında takvim penceresi.
Geçiş için sınıf adını ve import'u değiştirmek yeterlidir; mevcut lambda'lar aynen derlenir:

```java
// import android.app.DatePickerDialog;
import com.realsolutions.uikit.RSDatePickerDialog;

Calendar c = Calendar.getInstance();
new RSDatePickerDialog(context, (view, year, month, dayOfMonth) -> {
    // month 0 tabanlı (Ocak = 0)
}, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
```

- Üstte seçili tarih ("9 Aralık 2026 · Çarşamba"), ay ileri/geri okları, gün ızgarası; seçili gün dolu daire, bugün çerçeveli daire.
- **Bugün / Dün** hızlı seçim çipleri (`setShowQuickSelect(false)` ile gizlenir).
- Opsiyonel: `setMinDate(long)`, `setMaxDate(long)`, `setTitle(...)`, `updateDate(y, m, d)`, `getYear()` / `getMonth()` / `getDayOfMonth()`.
- Ay/gün adları ve haftanın ilk günü cihaz diline göre (Türkçe'de Pazartesi); buton metinleri `values-tr` ile Türkçe.
- **İptal** veya dışarı dokunma listener'ı çağırmadan kapatır; **Seç** listener'ı çağırır.
- Pencere kendi temasını taşır: Material olmayan temalı activity'lerde de çalışır.

---

### 🔽 Widget.RSUiKit.Spinner – Açılır Liste Görünümü

Mevcut `Spinner` kodunu (seçim mantığı, `setSelection`, `OnItemSelectedListener`) değiştirmeden RSUiKit görünümü verir:
beyaz alan + ok, **alanın altında** açılan yuvarlak köşeli gölgeli liste, seçili satır marka renginde ve ✓ işaretli.

```xml
<Spinner
    android:id="@+id/lineSelectSpinner"
    style="@style/Widget.RSUiKit.Spinner"
    android:layout_width="match_parent"
    android:layout_height="52dp" />
```

```java
spinner.setAdapter(new RSSpinnerAdapter(context, items)); // List<String> veya String[]

// Mevcut ArrayAdapter'ı korumak için yalnızca liste satırını değiştirin:
adapter.setDropDownViewResource(com.realsolutions.uikit.R.layout.rs_spinner_dropdown_item);
```

- Kaynaklar: `rs_spinner_item` (seçili değer), `rs_spinner_dropdown_item` (liste satırı), `rs_spinner_bg`, `rs_spinner_popup_bg`.
- Alanın kendi arka planını korumak isterseniz `android:background` verin; açılır liste yine RSUiKit görünümünde olur.
- Tema istemez: `Theme.AppCompat` temalı ekranlarda da çalışır.

#### RSSpinner – uzun listeler

Standart Spinner'da liste ekrana sığmazsa Android alttaki gezinme çubuğunu da boşluk sayar ve listeyi yukarı kaydırır;
liste alanın üstüne biner. `RSSpinner` (bir `AppCompatSpinner`) listeyi alanın altındaki gerçek boşluğa göre boyutlar
ve kaydırılabilir yapar; altta yer azsa ve üstte daha çok yer varsa alanın üstüne açar. Alan her zaman görünür kalır.

```xml
<com.realsolutions.uikit.RSSpinner
    android:id="@+id/lineSelectSpinner"
    style="@style/Widget.RSUiKit.Spinner"
    android:layout_width="match_parent"
    android:layout_height="52dp" />
```

- Java tarafı değişmez: `Spinner` tipinde tutulabilir (`Spinner s = findViewById(...)`), `setAdapter`, `setSelection`, `OnItemSelectedListener` aynı.
- `android:dropDownVerticalOffset` liste ile alan arasındaki boşluktur (stilde 6dp); alan yüksekliği kadar vermeyin.
- `android:spinnerMode="dialog"` verilirse standart Spinner davranışı kullanılır.
