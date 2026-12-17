/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dosyaislemleri;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import varliklar.Kullanici;
import varliklar.Siparis;
import varliklar.Urun;
import veriyapilari.BagliListe;
import veriyapilari.BagliListe.Dugum;
import veriyapilari.SiparisKuyrugu;

public class DosyaYoneticisi {

    //! Klasör ve dosya yollarını tek merkezden tanımlayalım
    private final String klasorAdi = "veriler";
    private final String yedekKlasoruAdi = klasorAdi + File.separator + "yedekler";
    private final String urunler = klasorAdi + File.separator + "urunler.txt";
    private final String kullanicilar = klasorAdi + File.separator + "kullanicilar.txt";
    private final String siparisler = klasorAdi + File.separator + "siparisler.txt";
    private final String tamamlananSatislar = klasorAdi + File.separator + "tamamlanan_satislar.txt";
    private final String islemGecmisi = klasorAdi + File.separator + "islem_gecmisi.txt";

    private final DateTimeFormatter zamanFormat = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private final DateTimeFormatter dosyaZamanFormat = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    public DosyaYoneticisi() {
        dosyalariHazirla();
    }

    //! Gerekli klasörleri ve metin dosyalarını yoksa otomatik oluşturalım
    public void dosyalariHazirla() {
        File klasorFile = new File(klasorAdi);                  //* Ana veri klasörü
        if (!klasorFile.exists()) {                             //* Klasör yoksa oluştur
            klasorFile.mkdirs();
            System.out.println("klasör oluşturuldu");
        }

        File yedekFile = new File(yedekKlasoruAdi);            //* Yedek klasörü
        if (!yedekFile.exists()) {
            yedekFile.mkdirs();
        }

        File urunlerFile = new File(urunler);                    //* Ürünler dosyası
        File kullanicilarFile = new File(kullanicilar);          //* Kullanıcılar dosyası
        File siparislerFile = new File(siparisler);              //* Siparişler dosyası
        File tamamlananFile = new File(tamamlananSatislar);      //* Tamamlanan satışlar dosyası
        File logFile = new File(islemGecmisi);                  //* İşlem geçmişi dosyası

        try {                                                   //* Dosya oluşturma hatalarını yakala
            if (!urunlerFile.exists()) {
                urunlerFile.createNewFile();
                System.out.println("ürünler dosyası oluşturuldu");
            }
            if (!kullanicilarFile.exists()) {
                kullanicilarFile.createNewFile();
                System.out.println("kullanicilar dosyası oluşturuldu");
            }
            if (!siparislerFile.exists()) {
                siparislerFile.createNewFile();
                System.out.println("siparisler dosyası oluşturuldu");
            }
            if (!tamamlananFile.exists()) {
                tamamlananFile.createNewFile();
            }
            if (!logFile.exists()) {
                logFile.createNewFile();
            }
        } catch (IOException e) {
            System.err.println("Dosya oluşturulurken hata: " + e.getMessage());
        }
    }

    //! Üzerine yazmadan önce mevcut dosyayı tarih-saat bilgisiyle yedekler klasörüne kopyalayalım
    public void yedekAl(String kaynakDosyaYolu) {
        dosyalariHazirla();

        if (kaynakDosyaYolu == null || kaynakDosyaYolu.trim().isEmpty()) {
            return;
        }

        File kaynak = new File(kaynakDosyaYolu);
        if (!kaynak.exists() || kaynak.length() == 0) {         //* Boş veya olmayan dosyayı yedeklemeye gerek yok
            return;
        }

        String temelAd = kaynak.getName().replace(".txt", "");
        String zamanDamgasi = LocalDateTime.now().format(dosyaZamanFormat);
        File hedef = new File(yedekKlasoruAdi + File.separator + temelAd + "_" + zamanDamgasi + ".txt");

        try (BufferedReader reader = new BufferedReader(new FileReader(kaynak));
             BufferedWriter writer = new BufferedWriter(new FileWriter(hedef, false))) {
            String satir;
            while ((satir = reader.readLine()) != null) {
                writer.write(satir);
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("Yedek alınırken hata (" + kaynak.getName() + "): " + e.getMessage());
        }
    }

    //! Yapılan işlemleri zaman damgasıyla islem_gecmisi.txt dosyasına ekleyelim
    public void logKaydet(String kullanici, String islem) {
        dosyalariHazirla();

        String zaman = LocalDateTime.now().format(zamanFormat);
        String kisi = (kullanici != null && !kullanici.trim().isEmpty()) ? kullanici.trim() : "SISTEM";
        String aciklama = (islem != null) ? islem.replace(";", ",") : "";

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(islemGecmisi, true))) {
            writer.write(zaman + ";" + kisi + ";" + aciklama);
            writer.newLine();
        } catch (IOException e) {
            System.err.println("İşlem logu kaydedilirken hata: " + e.getMessage());
        }
    }

    //! Bağlı listedeki tüm ürünleri yedek alıp urunler.txt dosyasına yazalım
    public void urunleriKaydet(BagliListe liste) {
        dosyalariHazirla();

        if (liste == null) {                                    //* Liste boşsa işlemi durdur
            System.err.println("Kaydedilecek bağlı liste null olamaz.");
            return;
        }

        yedekAl(urunler);                                       //* Yazma öncesi otomatik yedek al

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(urunler, false))) {
            Dugum gecici = liste.getBas();
            while (gecici != null) {
                Urun u = gecici.veri;
                if (u != null) {
                    writer.write(u.toDosyaFormati());
                    writer.newLine();
                }
                gecici = gecici.sonraki;
            }
            System.out.println("Ürünler başarıyla kaydedildi.");
        } catch (IOException e) {
            System.err.println("Ürünler kaydedilirken hata: " + e.getMessage());
        }
    }

    //! urunler.txt dosyasını satır satır okuyup bozuk satırları atlayarak bağlı listeye ekleyelim
    public void urunleriYukle(BagliListe liste) {
        dosyalariHazirla();

        if (liste == null) {
            System.err.println("Yüklenecek bağlı liste null olamaz.");
            return;
        }

        int satirNo = 0;
        try (BufferedReader reader = new BufferedReader(new FileReader(urunler))) {
            String satir;
            while ((satir = reader.readLine()) != null) {
                satirNo++;
                satir = satir.trim();
                if (satir.isEmpty()) {                          //* Boş satırları atla
                    continue;
                }

                String[] parcalar = satir.split(";");
                if (parcalar.length < 5) {                      //* Eksik sütunlu satırı atla ve uyar
                    System.err.println("Ürün dosyasında eksik sütun (satır " + satirNo + "): " + satir);
                    continue;
                }

                try {
                    int id = Integer.parseInt(parcalar[0].trim());
                    String ad = parcalar[1].trim();
                    String kategori = parcalar[2].trim();
                    double fiyat = Double.parseDouble(parcalar[3].trim().replace(",", "."));
                    int stok = Integer.parseInt(parcalar[4].trim());

                    Urun urun = new Urun(id, ad, kategori, fiyat, stok);
                    liste.ekle(urun);
                } catch (NumberFormatException ex) {            //* Bozuk sayı formatı programı çökertmesin
                    System.err.println("Ürün satırında sayısal hata (satır " + satirNo + "): " + satir);
                }
            }
            System.out.println("Ürünler başarıyla yüklendi.");
        } catch (IOException e) {
            System.err.println("Ürünler yüklenirken hata: " + e.getMessage());
        }
    }

    //! Yeni kullanıcıyı kullanicilar.txt dosyasına (kullaniciAdi;sifre;rol;butce) ekleyelim
    public void kullaniciKaydet(Kullanici k) {
        dosyalariHazirla();

        if (k == null) {
            System.err.println("Kaydedilecek kullanıcı null olamaz.");
            return;
        }

        String rol = (k.getRol() != null && !k.getRol().trim().isEmpty()) ? k.getRol().trim() : "MUSTERI";
        double butce = Math.max(0.0, k.getButce());

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(kullanicilar, true))) {
            writer.write(k.getKullaniciAdi() + ";" + k.getSifre() + ";" + rol + ";" + butce);
            writer.newLine();
            System.out.println("Kullanıcı başarıyla kaydedildi.");
        } catch (IOException e) {
            System.err.println("Kullanıcı kaydedilirken hata: " + e.getMessage());
        }
    }

    //! Mevcut kullanıcının bütçe veya rol/şifre bilgisini kullanicilar.txt içinde güncelleyelim
    public boolean kullaniciGuncelle(Kullanici guncelKullanici) {
        dosyalariHazirla();

        if (guncelKullanici == null || guncelKullanici.getKullaniciAdi() == null) {
            return false;
        }

        yedekAl(kullanicilar);                                  //* Kullanıcı dosyasını güncellemeden önce yedekle

        StringBuilder yeniIcerik = new StringBuilder();
        boolean bulundu = false;
        int satirNo = 0;

        try (BufferedReader reader = new BufferedReader(new FileReader(kullanicilar))) {
            String satir;
            while ((satir = reader.readLine()) != null) {
                satirNo++;
                String temiz = satir.trim();
                if (temiz.isEmpty()) {
                    continue;
                }

                String[] parcalar = temiz.split(";");
                if (parcalar.length < 2) {
                    yeniIcerik.append(temiz).append(System.lineSeparator());
                    continue;
                }

                String kayitliAd = parcalar[0].trim();
                String kayitliSifre = parcalar[1].trim();
                String kayitliRol = (parcalar.length >= 3 && !parcalar[2].trim().isEmpty())
                        ? parcalar[2].trim()
                        : "MUSTERI";
                double kayitliButce = 0.0;

                if (parcalar.length >= 4) {
                    try {
                        kayitliButce = Double.parseDouble(parcalar[3].trim().replace(",", "."));
                    } catch (NumberFormatException ex) {
                        System.err.println("Kullanıcı bütçesi okunamadı (satır " + satirNo + "), 0.0 alındı.");
                    }
                }

                if (kayitliAd.equalsIgnoreCase(guncelKullanici.getKullaniciAdi().trim())) {
                    bulundu = true;
                    String yeniSifre = (guncelKullanici.getSifre() != null) ? guncelKullanici.getSifre() : kayitliSifre;
                    String yeniRol = (guncelKullanici.getRol() != null && !guncelKullanici.getRol().trim().isEmpty())
                            ? guncelKullanici.getRol().trim()
                            : kayitliRol;
                    double yeniButce = Math.max(0.0, guncelKullanici.getButce());
                    yeniIcerik.append(kayitliAd).append(";")
                            .append(yeniSifre).append(";")
                            .append(yeniRol).append(";")
                            .append(yeniButce)
                            .append(System.lineSeparator());
                } else {
                    yeniIcerik.append(kayitliAd).append(";")
                            .append(kayitliSifre).append(";")
                            .append(kayitliRol).append(";")
                            .append(kayitliButce)
                            .append(System.lineSeparator());
                }
            }
        } catch (IOException e) {
            System.err.println("Kullanıcı güncellenirken okuma hatası: " + e.getMessage());
            return false;
        }

        if (!bulundu) {
            kullaniciKaydet(guncelKullanici);
            return true;
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(kullanicilar, false))) {
            writer.write(yeniIcerik.toString());
            return true;
        } catch (IOException e) {
            System.err.println("Kullanıcı güncellenirken yazma hatası: " + e.getMessage());
            return false;
        }
    }

    //! kullanicilar.txt dosyasını okuyup eşleşen kullanıcıyı bütçesi ve rolüyle döndürelim
    public Kullanici girisKontrol(String kullaniciAdi, String sifre) {
        dosyalariHazirla();

        if (kullaniciAdi == null || sifre == null) {
            return null;
        }

        int satirNo = 0;
        try (BufferedReader reader = new BufferedReader(new FileReader(kullanicilar))) {
            String satir;
            while ((satir = reader.readLine()) != null) {
                satirNo++;
                satir = satir.trim();
                if (satir.isEmpty()) {
                    continue;
                }

                String[] parcalar = satir.split(";");
                if (parcalar.length >= 2) {
                    String kayitliKullaniciAdi = parcalar[0].trim();
                    String kayitliSifre = parcalar[1].trim();
                    String kayitliRol = (parcalar.length >= 3 && !parcalar[2].trim().isEmpty())
                            ? parcalar[2].trim()
                            : "MUSTERI";
                    double kayitliButce = 0.0;

                    if (parcalar.length >= 4) {
                        try {
                            kayitliButce = Double.parseDouble(parcalar[3].trim().replace(",", "."));
                        } catch (NumberFormatException ex) {        //* Eski veya bozuk satırda varsayılan 0.0 bütçe kullan
                            System.err.println("Bütçe formatı hatalı (satır " + satirNo + "), 0.0 varsayıldı.");
                        }
                    }

                    if (kayitliKullaniciAdi.equals(kullaniciAdi.trim()) && kayitliSifre.equals(sifre)) {
                       Kullanici kullanici = new Kullanici(kayitliKullaniciAdi, kayitliSifre, kayitliRol, kayitliButce);
                        return kullanici;
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Kullanıcı girişi kontrol edilirken hata: " + e.getMessage());
        }

        return null;
    }

    //! Bekleyen siparişleri sırası bozulmadan siparisler.txt dosyasına yazalım
    public void siparisleriKaydet(SiparisKuyrugu kuyruk) {
        dosyalariHazirla();

        if (kuyruk == null) {
            System.err.println("Kaydedilecek sipariş kuyruğu null olamaz.");
            return;
        }

        yedekAl(siparisler);                                    //* Sipariş dosyası güncellenmeden önce yedek al

        SiparisKuyrugu geciciKuyruk = new SiparisKuyrugu();

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(siparisler, false))) {
            while (!kuyruk.bosMu()) {
                Siparis s = kuyruk.dequeue();
                if (s != null) {
                    writer.write(s.toDosyaFormati());
                    writer.newLine();
                    geciciKuyruk.enqueue(s);
                }
            }

            while (!geciciKuyruk.bosMu()) {                     //* Kuyruğu eski sırasıyla geri doldur
               kuyruk.enqueue(geciciKuyruk.dequeue());
            }

            System.out.println("Siparişler başarıyla kaydedildi.");
        } catch (IOException e) {
            System.err.println("Siparişler kaydedilirken hata: " + e.getMessage());
        }
    }

    //! siparisler.txt dosyasını okuyup sırası bozulmadan kuyruğa geri yükleyelim
    public void siparisleriYukle(SiparisKuyrugu kuyruk) {
        dosyalariHazirla();

        if (kuyruk == null) {
            System.err.println("Yüklenecek sipariş kuyruğu null olamaz.");
            return;
        }

        int satirNo = 0;
        try (BufferedReader reader = new BufferedReader(new FileReader(siparisler))) {
            String satir;
            while ((satir = reader.readLine()) != null) {
                satirNo++;
                satir = satir.trim();
                if (satir.isEmpty()) {
                    continue;
                }

                String[] parcalar = satir.split(";");
                if (parcalar.length < 4) {                      //* Eksik alanlı satırı atla
                    System.err.println("Sipariş dosyasında eksik sütun (satır " + satirNo + "): " + satir);
                    continue;
                }

                try {
                    int siparisId = Integer.parseInt(parcalar[0].trim());
                    String kullaniciAdi = parcalar[1].trim();
                    String urunlerDetay = parcalar[2].trim();
                    double toplamTutar = Double.parseDouble(parcalar[3].trim().replace(",", "."));

                    Siparis siparis = new Siparis(siparisId, kullaniciAdi, urunlerDetay, toplamTutar);
                    if (parcalar.length >= 5 && !parcalar[4].trim().isEmpty()) {
                        siparis.setDurum(parcalar[4].trim());
                    }
                    kuyruk.enqueue(siparis);
                } catch (NumberFormatException ex) {
                    System.err.println("Sipariş satırında sayısal hata (satır " + satirNo + "): " + satir);
                }
            }
            System.out.println("Siparişler başarıyla yüklendi.");
        } catch (IOException e) {
            System.err.println("Siparişler yüklenirken hata: " + e.getMessage());
        }
    }

    //! Tamamlanan siparişi geçmiş satışlar dosyasına kalıcı olarak kaydedelim
    public void tamamlananSatisEkle(Siparis siparis) {
        dosyalariHazirla();

        if (siparis == null) {
            return;
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(tamamlananSatislar, true))) {
            writer.write(siparis.toDosyaFormati());
            writer.newLine();
        } catch (IOException e) {
            System.err.println("Tamamlanan satış kaydedilirken hata: " + e.getMessage());
        }
    }

    //! Sipariş ID değerini hem aktif kuyrukta hem de geçmiş satış kayıtlarında arayalım
    public Siparis siparisIdIleAra(int siparisId, SiparisKuyrugu aktifKuyruk) {
        dosyalariHazirla();

        if (aktifKuyruk != null && !aktifKuyruk.bosMu()) {
            SiparisKuyrugu gecici = new SiparisKuyrugu();
            Siparis bulunan = null;

            while (!aktifKuyruk.bosMu()) {
                Siparis s = aktifKuyruk.dequeue();
                if (s != null) {
                    if (bulunan == null && s.getSiparisId() == siparisId) {
                        bulunan = s;
                    }
                    gecici.enqueue(s);
                }
            }

            while (!gecici.bosMu()) {
                aktifKuyruk.enqueue(gecici.dequeue());
            }

            if (bulunan != null) {
                return bulunan;
            }
        }

        Siparis gecmisteBulunan = dosyadanSiparisAra(siparisler, siparisId);
        if (gecmisteBulunan != null) {
            return gecmisteBulunan;
        }

        return dosyadanSiparisAra(tamamlananSatislar, siparisId);
    }

    //! Ürünün aktif kuyrukta veya geçmiş sipariş/satış kayıtlarında kullanılıp kullanılmadığını kontrol edelim
    public boolean urunSatislardaKullaniliyorMu(int urunId, String urunAdi, SiparisKuyrugu aktifKuyruk) {
        dosyalariHazirla();

        String adKucuk = (urunAdi != null) ? urunAdi.trim().toLowerCase() : "";

        if (aktifKuyruk != null && !aktifKuyruk.bosMu()) {
            SiparisKuyrugu gecici = new SiparisKuyrugu();
            boolean bulundu = false;

            while (!aktifKuyruk.bosMu()) {
                Siparis s = aktifKuyruk.dequeue();
                if (s != null) {
                    if (siparisUrunIceriyorMu(s, urunId, adKucuk)) {
                        bulundu = true;
                    }
                    gecici.enqueue(s);
                }
            }

            while (!gecici.bosMu()) {
                aktifKuyruk.enqueue(gecici.dequeue());
            }

            if (bulundu) {
                return true;
            }
        }

        return dosyadaUrunKullanilmisMi(siparisler, urunId, adKucuk)
                || dosyadaUrunKullanilmisMi(tamamlananSatislar, urunId, adKucuk);
    }

    //* Belirtilen sipariş dosyasında ID ile eşleşen Siparis nesnesini arar
    private Siparis dosyadanSiparisAra(String dosyaYolu, int arananId) {
        File f = new File(dosyaYolu);
        if (!f.exists()) {
            return null;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(f))) {
            String satir;
            while ((satir = reader.readLine()) != null) {
                satir = satir.trim();
                if (satir.isEmpty()) {
                    continue;
                }

                String[] parcalar = satir.split(";");
                if (parcalar.length >= 4) {
                    try {
                        int id = Integer.parseInt(parcalar[0].trim());
                        if (id == arananId) {
                            String musteri = parcalar[1].trim();
                            String detay = parcalar[2].trim();
                            double tutar = Double.parseDouble(parcalar[3].trim().replace(",", "."));
                            Siparis s = new Siparis(id, musteri, detay, tutar);
                            if (parcalar.length >= 5 && !parcalar[4].trim().isEmpty()) {
                                s.setDurum(parcalar[4].trim());
                            }
                            return s;
                        }
                    } catch (NumberFormatException ignored) {
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Sipariş arama sırasında dosya hatası: " + e.getMessage());
        }

        return null;
    }

    //* Sipariş detayında ürün adı veya ID geçip geçmediğini denetler
    private boolean siparisUrunIceriyorMu(Siparis s, int urunId, String adKucuk) {
       String detay = (s.getUrunOzeti() != null) ? s.getUrunOzeti().toLowerCase() : "";
        boolean adEslesmesi = !adKucuk.isEmpty() && detay.contains(adKucuk);
        boolean idEslesmesi = urunId > 0 && detay.matches(".*\\b" + urunId + "\\b.*");
        return adEslesmesi || idEslesmesi;
    }

    //* Dosya satırlarında ürün ID veya adına rastlanıp rastlanmadığını kontrol eder
    private boolean dosyadaUrunKullanilmisMi(String dosyaYolu, int urunId, String adKucuk) {
        File f = new File(dosyaYolu);
        if (!f.exists()) {
            return false;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(f))) {
            String satir;
            while ((satir = reader.readLine()) != null) {
                satir = satir.trim();
                if (satir.isEmpty()) {
                    continue;
                }

                String kucuk = satir.toLowerCase();
                boolean adEslesmesi = !adKucuk.isEmpty() && kucuk.contains(adKucuk);
                boolean idEslesmesi = urunId > 0 && kucuk.matches(".*\\b" + urunId + "\\b.*");
                if (adEslesmesi || idEslesmesi) {
                    return true;
                }
            }
        } catch (IOException e) {
            System.err.println("Ürün geçmişi kontrolünde hata: " + e.getMessage());
        }

        return false;
    }
    public void logKaydet(String mesaj) {
        try {
            java.io.File klasor = new java.io.File("veriler");
            if (!klasor.exists()) {
                klasor.mkdirs();
            }
            java.io.File dosya = new java.io.File(klasor, "islem_gecmisi.txt");
            try (java.io.BufferedWriter bw = new java.io.BufferedWriter(
                    new java.io.OutputStreamWriter(
                            new java.io.FileOutputStream(dosya, true),
                            java.nio.charset.StandardCharsets.UTF_8))) {
                String zaman = java.time.LocalDateTime.now().format(
                        java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                bw.write("[" + zaman + "] " + mesaj);
                bw.newLine();
            }
        } catch (Exception ignored) {
        }
    }
}