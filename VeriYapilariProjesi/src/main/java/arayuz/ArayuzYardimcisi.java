package arayuz;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import varliklar.Kullanici;
import varliklar.SepetElemani;
import varliklar.Urun;
import veriyapilari.BagliListe;
import veriyapilari.Sepet;

// arayüzün ihtiyaç duyduğu sıralama, bütçe kontrolü ve dosya işlemlerini burada topladım
public class ArayuzYardimcisi {

    private static final String KULLANICI_DOSYASI = "veriler" + File.separator + "kullanicilar.txt";
    private static final String URUN_DOSYASI = "veriler" + File.separator + "urunler.txt";

    // ---------------------------------------------------------------
    // SIRALAMA VE BÜTÇE
    // ---------------------------------------------------------------

    // ürünleri ada göre alfabetik sıralar (hazır koleksiyon yok, düğümlerin içindeki ürünler yer değiştirir)
    public static void adaGoreSirala(BagliListe liste, boolean aDanZye) {
        BagliListe.Dugum bas = liste.getBas();
        if (bas == null || bas.sonraki == null) {
            return;
        }

        boolean degisti;
        do {
            degisti = false;
            BagliListe.Dugum mevcut = bas;
            while (mevcut.sonraki != null) {
                int sonuc = mevcut.veri.getAd().compareToIgnoreCase(mevcut.sonraki.veri.getAd());
                boolean yerDegistirsinMi = aDanZye ? (sonuc > 0) : (sonuc < 0);

                if (yerDegistirsinMi) {
                    Urun geciciUrun = mevcut.veri;
                    mevcut.veri = mevcut.sonraki.veri;
                    mevcut.sonraki.veri = geciciUrun;
                    degisti = true;
                }
                mevcut = mevcut.sonraki;
            }
        } while (degisti);
    }

    // sepet elemanları dizisini ara toplam tutarına göre sıralar (ekranda gösterilen dizi için)
    public static void tutaraGoreSirala(SepetElemani[] dizi, boolean artan) {
        boolean degisti;
        do {
            degisti = false;
            for (int i = 0; i < dizi.length - 1; i++) {
                double tutar1 = dizi[i].araToplamHesapla();
                double tutar2 = dizi[i + 1].araToplamHesapla();
                boolean yerDegistirsinMi = artan ? (tutar1 > tutar2) : (tutar1 < tutar2);

                if (yerDegistirsinMi) {
                    SepetElemani gecici = dizi[i];
                    dizi[i] = dizi[i + 1];
                    dizi[i + 1] = gecici;
                    degisti = true;
                }
            }
        } while (degisti);
    }

    // sepetin indirimli genel toplamı kullanıcının bütçesinden büyükse true döner
    public static boolean butceAsildiMi(Sepet sepet, double butce) {
        return sepet.indirimliToplamTutar() > butce;
    }

    // ---------------------------------------------------------------
    // KULLANICI DOSYASI  (kullaniciAdi;sifre;rol;butce)
    // ---------------------------------------------------------------

    // dosyadaki tek satırı Kullanici nesnesine çevirir, hatalı satırda null döner
    private static Kullanici satirdanKullanici(String satir) {
        if (satir == null || satir.trim().isEmpty()) {
            return null;
        }
        String[] parcalar = satir.split(";");
        if (parcalar.length < 3) {
            return null;
        }
        // eski 3 sütunlu satırlarda bütçe yok, 0.0 kabul ediyoruz
        double butce = 0.0;
        if (parcalar.length >= 4) {
            try {
                butce = Double.parseDouble(parcalar[3].trim().replace(',', '.'));
            } catch (NumberFormatException e) {
                butce = 0.0;
            }
        }
        return new Kullanici(parcalar[0].trim(), parcalar[1].trim(), parcalar[2].trim(), butce);
    }

    // kullanıcı adına göre arar (büyük/küçük harf fark etmez), yoksa null döner
    public static Kullanici kullaniciBul(String kullaniciAdi) {
        if (kullaniciAdi == null) {
            return null;
        }
        String[] satirlar = satirlariOku(KULLANICI_DOSYASI);
        for (int i = 0; i < satirlar.length; i++) {
            Kullanici k = satirdanKullanici(satirlar[i]);
            if (k != null && k.getKullaniciAdi().equalsIgnoreCase(kullaniciAdi.trim())) {
                return k;
            }
        }
        return null;
    }

    // yeni kullanıcıyı dosyanın sonuna ekler, aynı ad varsa false döner
    public static boolean kullaniciEkle(Kullanici yeni) {
        if (yeni == null || kullaniciBul(yeni.getKullaniciAdi()) != null) {
            return false;
        }
        satirlariYaz(KULLANICI_DOSYASI, new String[]{yeni.toDosyaFormati()}, true);
        return true;
    }

    // aynı adlı kullanıcının satırını güncel haliyle değiştirir (bütçe değişince kullanıyoruz)
    public static boolean kullaniciGuncelle(Kullanici guncel) {
        if (guncel == null) {
            return false;
        }
        String[] satirlar = satirlariOku(KULLANICI_DOSYASI);
        boolean bulundu = false;
        for (int i = 0; i < satirlar.length; i++) {
            Kullanici k = satirdanKullanici(satirlar[i]);
            if (k != null && k.getKullaniciAdi().equalsIgnoreCase(guncel.getKullaniciAdi())) {
                satirlar[i] = guncel.toDosyaFormati();
                bulundu = true;
            }
        }
        if (bulundu) {
            satirlariYaz(KULLANICI_DOSYASI, satirlar, false);
        }
        return bulundu;
    }

    // ---------------------------------------------------------------
    // ÜRÜN DOSYASI  (id;ad;kategori;fiyat;stok)
    // ---------------------------------------------------------------

    // urunler.txt içindeki ürünleri dizi olarak döndürür, hatalı satırı atlar
    public static Urun[] urunleriOku() {
        String[] satirlar = satirlariOku(URUN_DOSYASI);

        // dosya boşsa main'deki deneme ürünlerini yazıyoruz ki tablo boş kalmasın
        if (bosMu(satirlar)) {
            String[] ornek = {
                    "101;Mekanik Klavye;Elektronik;850.0;15",
                    "102;Kablosuz Mouse;Elektronik;450.0;25",
                    "103;Oyuncu Kulaklığı;Aksesuar;1200.0;10",
                    "104;Klavye Bilek Desteği;Aksesuar;250.0;30"
            };
            satirlariYaz(URUN_DOSYASI, ornek, false);
            satirlar = ornek;
        }

        Urun[] gecici = new Urun[satirlar.length];
        int sayac = 0;
        for (int i = 0; i < satirlar.length; i++) {
            String[] p = satirlar[i].trim().split(";");
            if (p.length < 5) {
                continue;
            }
            try {
                int id = Integer.parseInt(p[0].trim());
                double fiyat = Double.parseDouble(p[3].trim().replace(',', '.'));
                int stok = Integer.parseInt(p[4].trim());
                gecici[sayac++] = new Urun(id, p[1].trim(), p[2].trim(), fiyat, stok);
            } catch (NumberFormatException e) {
                System.out.println("Hatalı ürün satırı atlandı: " + satirlar[i]);
            }
        }

        Urun[] sonuc = new Urun[sayac];
        for (int i = 0; i < sayac; i++) {
            sonuc[i] = gecici[i];
        }
        return sonuc;
    }

    // bağlı listedeki bütün ürünleri urunler.txt dosyasına baştan yazar (stok değişince kullanıyoruz)
    public static void urunleriKaydet(BagliListe liste) {
        int adet = 0;
        BagliListe.Dugum gecici = liste.getBas();
        while (gecici != null) {
            adet++;
            gecici = gecici.sonraki;
        }

        String[] satirlar = new String[adet];
        gecici = liste.getBas();
        int i = 0;
        while (gecici != null) {
            satirlar[i++] = gecici.veri.toDosyaFormati();
            gecici = gecici.sonraki;
        }
        satirlariYaz(URUN_DOSYASI, satirlar, false);
    }

    // ---------------------------------------------------------------
    // DOSYA OKUMA / YAZMA (Türkçe karakterler bozulmasın diye UTF-8)
    // ---------------------------------------------------------------

    private static String[] satirlariOku(String yol) {
        File dosya = new File(yol);
        if (!dosya.exists()) {
            return new String[0];
        }
        StringBuilder icerik = new StringBuilder();
        try (BufferedReader okuyucu = new BufferedReader(
                new InputStreamReader(new FileInputStream(dosya), StandardCharsets.UTF_8))) {
            String satir;
            while ((satir = okuyucu.readLine()) != null) {
                icerik.append(satir).append("\n");
            }
        } catch (IOException e) {
            System.err.println(yol + " okunurken hata: " + e.getMessage());
            return new String[0];
        }
        if (icerik.length() == 0) {
            return new String[0];
        }
        return icerik.toString().split("\n");
    }

    // sonunaEkle true ise dosyanın sonuna ekler, false ise dosyayı baştan yazar
    private static void satirlariYaz(String yol, String[] satirlar, boolean sonunaEkle) {
        File dosya = new File(yol);
        File klasor = dosya.getParentFile();
        if (klasor != null && !klasor.exists()) {
            klasor.mkdirs();
        }
        try (BufferedWriter yazici = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(dosya, sonunaEkle), StandardCharsets.UTF_8))) {
            for (int i = 0; i < satirlar.length; i++) {
                yazici.write(satirlar[i]);
                yazici.newLine();
            }
        } catch (IOException e) {
            System.err.println(yol + " yazılırken hata: " + e.getMessage());
        }
    }

    private static boolean bosMu(String[] satirlar) {
        for (int i = 0; i < satirlar.length; i++) {
            if (!satirlar[i].trim().isEmpty()) {
                return false;
            }
        }
        return true;
    }
}
