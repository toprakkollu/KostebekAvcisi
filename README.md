# Samsunspor Köstebek Avcısı — Android kaynak projesi

Bu, ilk yerel Android prototipidir; henüz gerçek cihazda derlenip doğrulanmış değildir.

## APK derleme
Projeyi GitHub'da yeni bir depoya yükleyin. `main` dalına gönderince veya Actions > Build APK > Run workflow seçince `.github/workflows/build.yml` debug APK üretir. APK, Actions çalışmasının Artifacts bölümünde `KostebekAvcisi-debug-apk` adıyla çıkar.

## Telefonda ilk kullanım
1. APK'yı yükleyin.
2. Uygulamada erişilebilirlik ayarını açın ve Köstebek Avcısı hizmetini etkinleştirin.
3. Uygulamaya dönüp ekran yakalama iznini verin.
4. Oyunu açın. Durdurmak için uygulamaya dönüp DURDUR'a basın.

## Önemli teknik sınırlamalar
- Bu prototip, gönderilen ekran görüntülerinden tahmin edilen 3x3 delik merkezlerini ve basit renk eşiklerini kullanır. Ekran oranı/oyun ölçeği değişirse hedef noktaları kayabilir.
- Renk tabanlı algılama kesin nesne tanıma değildir. Kahverengi delik kenarı gibi öğeleri yanlış algılayabilir; bu yüzden gerçek oyunda dikkatli test gerekir.
- İlk sürüm otomatik oyun performansı veya bomba güvenliği garantisi vermez. Renk eşikleri ve delik bölgeleri gerçek ekran kaydıyla ayarlanmalıdır.
- Android 14+ ekran yakalama iznini her oturum için kullanıcıdan ister.
