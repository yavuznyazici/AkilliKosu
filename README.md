# Akıllı Koşu — ilk geliştirme sürümü (0.1)
Android Java / Gradle, yerel SharedPreferences. Flutter yerine yerel Android seçildi; arka plan servisi ve alarm doğrudan Android API kullanır. Android 8 ve üstü hedeflenir. Bu sürüm tamamlanmış ürün değildir.

## GitHub
ZIP içeriğini depo köküne yükleyin. GitHub Add file > Create new file ile `.github/workflows/android.yml` oluşturun; APK-derleme.yml içeriğini kopyalayın ve commit edin. Actions > Android APK > Run workflow. Başarılı çalışmanın Artifacts bölümünden AkilliKosu-APK dosyasını indirin. İçindeki app-debug.apk test kurulumuna uygundur. Release imzalama yoktur.

## Durum
Ana ekran, başlangıç seviye tablosu, temel adaptif kontrol, yerel kayıtlar, manuel OK zamanlayıcısı, foreground service, yaklaşık saatli hatırlatma, temel takvim ve özet, profil/BMI, basit rozet, paylaşım ve silme mevcut. Derleme ve gerçek cihaz testleri henüz yapılmadı. Android pil yönetimi ve izinleri alarm/bildirim davranışını etkileyebilir.

## Eksikler
12 grafik, özel tarih filtreleri, kilo geçmişi, ayrıntılı günlük hazırlık, plan geçmişi ve geçmiş düzenleme, güvenli dönüşün tüm kuralları, yüzme alternatifleri, ayrıntılı hedefler, haftalık görevler, tam yedek geri yükleme, alarm tekrar/ses seviyesi ayarları, otomatik normal geçiş, süreç/yeniden başlatma kurtarma testleri, erişilebilirlik ve release imzalama tamamlanmadı. Manuel tamamlamalarda gerçek süre kaydedilmez. Kısmi set süreleri kaydedilmez. Sağlık güvenliği açısından algoritma henüz doğrulanmadı; gerçek antrenmanlarda güvenilirliği test edilmeden kullanılmamalı.
