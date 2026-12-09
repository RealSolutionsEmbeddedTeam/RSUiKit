# RSUiKit 🎨

**RSUiKit**, Android projeleri için geliştirilmiş, **yeniden kullanılabilir**, **tema uyumlu (Light / Dark)**, **XML tabanlı** bir UI Kit kütüphanesidir.  
Amaç; buton, input, text, card gibi bileşenleri tek bir merkezden yönetip, farklı projelerde **aynı tasarım diliyle** hızlıca kullanabilmektir.

---

## ✨ Özellikler

- ✅ Android **Library (AAR)** olarak dağıtım
- ✅ **JitPack** üzerinden kolay entegrasyon
- ✅ XML + Java (Compose yok)
- ✅ Light / Dark theme desteği
- ✅ Custom View yapısı (`RSButton` vb.)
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
    implementation "com.github.RealSolutionsEmbeddedTeam:RSUiKit:1.0.0"
}
```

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
