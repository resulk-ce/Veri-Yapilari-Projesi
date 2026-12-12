package dosyaislemleri;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import kuyruk.SiparisKuyrugu;
import varliklar.Kullanici;
import varliklar.Siparis;
import varliklar.Urun;
import veriyapilari.BagliListe;
import veriyapilari.BagliListe.Dugum;

public class DosyaYoneticisi {

    private final String klasorAdi = "veriler";
    private final String urunler = klasorAdi + File.separator + "urunler.txt";
    private final String kullanicilar = klasorAdi + File.separator + "kullanicilar.txt";
    private final String siparisler = klasorAdi + File.separator + "siparisler.txt";

    public DosyaYoneticisi() {
        dosyalariHazirla();
    }

    public void dosyalariHazirla() {
        File klasorFile = new File(klasorAdi);
        if (!klasorFile.exists()) {
            klasorFile.mkdirs();
            System.out.println("klasör oluşturuldu");
        }
        File urunlerFile = new File(urunler);
        File kullanicilarFile = new File(kullanicilar);
        File siparislerFile = new File(siparisler);

        try {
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
        } catch (IOException e) {
            System.err.println("Dosya oluşturulurken hata: " + e.getMessage());
        }
    }

    // ==================== ÜRÜN İŞLEMLERİ ====================

    public void urunleriKaydet(BagliListe liste) {
        dosyalariHazirla();

        if (liste == null) {
            System.err.println("Kaydedilecek bağlı liste null olamaz.");
            return;
        }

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

    public void urunleriYukle(BagliListe liste) {
        dosyalariHazirla();

        if (liste == null) {
            System.err.println("Yüklenecek bağlı liste null olamaz.");
            return;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(urunler))) {
            String satir;
            while ((satir = reader.readLine()) != null) {
                satir = satir.trim();
                if (satir.isEmpty()) {
                    continue;
                }

                String[] parcalar = satir.split(";");
                if (parcalar.length >= 5) {
                    int id = Integer.parseInt(parcalar[0].trim());
                    String ad = parcalar[1].trim();
                    String kategori = parcalar[2].trim();
                    double fiyat = Double.parseDouble(parcalar[3].trim());
                    int stok = Integer.parseInt(parcalar[4].trim());

                    Urun urun = new Urun(id, ad, kategori, fiyat, stok);
                    liste.ekle(urun);
                }
            }
            System.out.println("Ürünler başarıyla yüklendi.");
        } catch (IOException e) {
            System.err.println("Ürünler yüklenirken hata: " + e.getMessage());
        } catch (NumberFormatException e) {
            System.err.println("Dosyadaki sayısal alan okunurken hata: " + e.getMessage());
        }
    }

    // ==================== KULLANICI & BÜTÇE İŞLEMLERİ ====================

    // Format: kullaniciAdi;sifre;rol(opsiyonel);butce
    // Eski 3 sütunlu (veya 2 sütunlu) satırlarda çökmeden varsayılan 0.0 bütçe atanır
    public void kullaniciKaydet(Kullanici k) {
        dosyalariHazirla();

        if (k == null) {
            System.err.println("Kaydedilecek kullanıcı null olamaz.");
            return;
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(kullanicilar, true))) {
            writer.write(kullaniciSatirinaCevir(k));
            writer.newLine();
            System.out.println("Kullanıcı başarıyla kaydedildi.");
        } catch (IOException e) {
            System.err.println("Kullanıcı kaydedilirken hata: " + e.getMessage());
        }
    }

    public Kullanici girisKontrol(String kullaniciAdi, String sifre) {
        dosyalariHazirla();

        if (kullaniciAdi == null || sifre == null) {
            return null;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(kullanicilar))) {
            String satir;
            while ((satir = reader.readLine()) != null) {
                satir = satir.trim();
                if (satir.isEmpty()) {
                    continue;
                }

                Kullanici k = satirDanKullaniciOlustur(satir);
                if (k != null
                        && k.getKullaniciAdi().equals(kullaniciAdi.trim())
                        && k.getSifre().equals(sifre)) {
                    return k;
                }
            }
        } catch (IOException e) {
            System.err.println("Kullanıcı girişi kontrol edilirken hata: " + e.getMessage());
        }

        return null;
    }

    // Bütçe veya diğer bilgileri güncellenen kullanıcının satırını dosyada kalıcı olarak günceller
    public boolean kullaniciGuncelle(Kullanici guncelKullanici) {
        dosyalariHazirla();

        if (guncelKullanici == null || guncelKullanici.getKullaniciAdi() == null) {
            System.err.println("Güncellenecek kullanıcı geçersiz.");
            return false;
        }

        List<String> tumSatirlar = new ArrayList<>();
        boolean bulundu = false;

        try (BufferedReader reader = new BufferedReader(new FileReader(kullanicilar))) {
            String satir;
            while ((satir = reader.readLine()) != null) {
                String temiz = satir.trim();
                if (temiz.isEmpty()) {
                    continue;
                }

                String[] parcalar = temiz.split(";");
                String kayitliAd = parcalar[0].trim();

                if (kayitliAd.equalsIgnoreCase(guncelKullanici.getKullaniciAdi().trim())) {
                    tumSatirlar.add(kullaniciSatirinaCevir(guncelKullanici));
                    bulundu = true;
                } else {
                    tumSatirlar.add(temiz);
                }
            }
        } catch (IOException e) {
            System.err.println("Kullanıcılar okunurken hata: " + e.getMessage());
            return false;
        }

        if (!bulundu) {
            System.err.println("Güncellenecek kullanıcı bulunamadı: " + guncelKullanici.getKullaniciAdi());
            return false;
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(kullanicilar, false))) {
            for (String s : tumSatirlar) {
                writer.write(s);
                writer.newLine();
            }
            System.out.println("Kullanıcı bilgileri ve bütçesi güncellendi.");
            return true;
        } catch (IOException e) {
            System.err.println("Kullanıcı dosyası güncellenirken hata: " + e.getMessage());
            return false;
        }
    }

    private Kullanici satirDanKullaniciOlustur(String satir) {
        String[] parcalar = satir.split(";");
        if (parcalar.length < 2) {
            return null;
        }

        String ad = parcalar[0].trim();
        String sifre = parcalar[1].trim();
        double butce = 0.0;

        // 4. sütun (indeks 3) varsa bütçe olarak oku; eski 3 sütunlu yapıda varsayılan 0.0 kalır
        if (parcalar.length >= 4) {
            try {
                butce = Double.parseDouble(parcalar[3].trim().replace(",", "."));
            } catch (NumberFormatException e) {
                butce = 0.0;
            }
        }

        Kullanici k = new Kullanici(ad, sifre);
        k.setButce(butce);
        return k;
    }

    private String kullaniciSatirinaCevir(Kullanici k) {
        // 4 sütun: kullaniciAdi;sifre;kullanici;butce
        return k.getKullaniciAdi() + ";" + k.getSifre() + ";kullanici;" + k.getButce();
    }

    // ==================== SİPARİŞ & SATIŞ GEÇMİŞİ İŞLEMLERİ ====================

    public void siparisleriKaydet(SiparisKuyrugu kuyruk) {
        dosyalariHazirla();

        if (kuyruk == null) {
            System.err.println("Kaydedilecek sipariş kuyruğu null olamaz.");
            return;
        }

        SiparisKuyrugu geciciKuyruk = new SiparisKuyrugu();

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(siparisler, false))) {
            while (!kuyruk.bosMu()) {
                Siparis s = kuyruk.cikar();
                if (s != null) {
                    writer.write(s.toDosyaFormati());
                    writer.newLine();
                    geciciKuyruk.ekle(s);
                }
            }

            while (!geciciKuyruk.bosMu()) {
                kuyruk.ekle(geciciKuyruk.cikar());
            }

            System.out.println("Siparişler başarıyla kaydedildi.");
        } catch (IOException e) {
            System.err.println("Siparişler kaydedilirken hata: " + e.getMessage());
        }
    }

    // Tek bir tamamlanan satışı dosyaya ekler (mevcut satırları silmeden)
    public void tamamlananSatisEkle(Siparis satis) {
        dosyalariHazirla();
        if (satis == null) {
            return;
        }
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(siparisler, true))) {
            writer.write(satis.toDosyaFormati());
            writer.newLine();
        } catch (IOException e) {
            System.err.println("Tamamlanan satış kaydedilirken hata: " + e.getMessage());
        }
    }

    public void siparisleriYukle(SiparisKuyrugu kuyruk) {
        dosyalariHazirla();

        if (kuyruk == null) {
            System.err.println("Yüklenecek sipariş kuyruğu null olamaz.");
            return;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(siparisler))) {
            String satir;
            while ((satir = reader.readLine()) != null) {
                Siparis siparis = satirDanSiparisOlustur(satir);
                if (siparis != null) {
                    kuyruk.ekle(siparis);
                }
            }
            System.out.println("Siparişler başarıyla yüklendi.");
        } catch (IOException e) {
            System.err.println("Siparişler yüklenirken hata: " + e.getMessage());
        }
    }

    // siparisler.txt içindeki tüm kayıtları liste olarak döndürür
    public List<Siparis> gecmisSatislariGetir() {
        dosyalariHazirla();
        List<Siparis> liste = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(siparisler))) {
            String satir;
            while ((satir = reader.readLine()) != null) {
                Siparis siparis = satirDanSiparisOlustur(satir);
                if (siparis != null) {
                    liste.add(siparis);
                }
            }
        } catch (IOException e) {
            System.err.println("Geçmiş satışlar okunurken hata: " + e.getMessage());
        }

        return liste;
    }

    // Satış Numarası (siparisId) ile hem aktif kuyrukta hem tamamlanmış satışlarda (siparisler.txt) arar
    public Siparis siparisIdIleAra(int siparisId, SiparisKuyrugu aktifKuyruk) {
        // 1. Aktif kuyruğu sırasını bozmadan tara
        if (aktifKuyruk != null) {
            SiparisKuyrugu gecici = new SiparisKuyrugu();
            Siparis bulunan = null;

            while (!aktifKuyruk.bosMu()) {
                Siparis s = aktifKuyruk.cikar();
                if (s != null && s.getSiparisId() == siparisId && bulunan == null) {
                    bulunan = s;
                }
                gecici.ekle(s);
            }
            while (!gecici.bosMu()) {
                aktifKuyruk.ekle(gecici.cikar());
            }

            if (bulunan != null) {
                return bulunan;
            }
        }

        // 2. siparisler.txt içindeki tamamlanmış satışlarda ara
        for (Siparis s : gecmisSatislariGetir()) {
            if (s.getSiparisId() == siparisId) {
                return s;
            }
        }

        return null;
    }

    // Ürün ID veya Ürün Adına göre aktif kuyruk ve siparisler.txt içinde kullanım var mı kontrol eder
    public boolean urunSatislardaKullaniliyorMu(int urunId, String urunAdi, SiparisKuyrugu aktifKuyruk) {
        String arananAd = (urunAdi != null) ? urunAdi.trim().toLowerCase() : "";
        String idDeseni = String.valueOf(urunId);

        // 1. Aktif kuyruk kontrolü
        if (aktifKuyruk != null) {
            SiparisKuyrugu gecici = new SiparisKuyrugu();
            boolean bulundu = false;

            while (!aktifKuyruk.bosMu()) {
                Siparis s = aktifKuyruk.cikar();
                if (s != null && siparisUrunIceriyorMu(s, urunId, idDeseni, arananAd)) {
                    bulundu = true;
                }
                gecici.ekle(s);
            }
            while (!gecici.bosMu()) {
                aktifKuyruk.ekle(gecici.cikar());
            }

            if (bulundu) {
                return true;
            }
        }

        // 2. Tamamlanmış satışlar (siparisler.txt) kontrolü
        for (Siparis s : gecmisSatislariGetir()) {
            if (siparisUrunIceriyorMu(s, urunId, idDeseni, arananAd)) {
                return true;
            }
        }

        return false;
    }

    // İlgili ürünün yer aldığı tüm siparişleri döndürür (admin sorgulama ekranları için)
    public List<Siparis> uruneGoreSiparisleriGetir(int urunId, String urunAdi, SiparisKuyrugu aktifKuyruk) {
        List<Siparis> eslesenler = new ArrayList<>();
        String arananAd = (urunAdi != null) ? urunAdi.trim().toLowerCase() : "";
        String idDeseni = String.valueOf(urunId);

        if (aktifKuyruk != null) {
            SiparisKuyrugu gecici = new SiparisKuyrugu();
            while (!aktifKuyruk.bosMu()) {
                Siparis s = aktifKuyruk.cikar();
                if (s != null && siparisUrunIceriyorMu(s, urunId, idDeseni, arananAd)) {
                    eslesenler.add(s);
                }
                gecici.ekle(s);
            }
            while (!gecici.bosMu()) {
                aktifKuyruk.ekle(gecici.cikar());
            }
        }

        for (Siparis s : gecmisSatislariGetir()) {
            if (siparisUrunIceriyorMu(s, urunId, idDeseni, arananAd)) {
                eslesenler.add(s);
            }
        }

        return eslesenler;
    }

    private boolean siparisUrunIceriyorMu(Siparis s, int urunId, String idDeseni, String arananAd) {
        if (s == null || s.getUrunlerDetay() == null) {
            return false;
        }
        String detay = s.getUrunlerDetay().toLowerCase();

        boolean adEslesiyor = !arananAd.isEmpty() && detay.contains(arananAd);
        // "ID:5", "[5]", "5 -" veya tam sayı token olarak geçme durumlarını yakalar
        boolean idEslesiyor = urunId > 0 && detay.matches(".*\\b" + idDeseni + "\\b.*");

        return adEslesiyor || idEslesiyor;
    }

    private Siparis satirDanSiparisOlustur(String satir) {
        if (satir == null) {
            return null;
        }
        String temiz = satir.trim();
        if (temiz.isEmpty()) {
            return null;
        }

        String[] parcalar = temiz.split(";");
        if (parcalar.length >= 4) {
            try {
                int siparisId = Integer.parseInt(parcalar[0].trim());
                String kullaniciAdi = parcalar[1].trim();
                String urunlerDetay = parcalar[2].trim();
                double toplamTutar = Double.parseDouble(parcalar[3].trim().replace(",", "."));
                return new Siparis(siparisId, kullaniciAdi, urunlerDetay, toplamTutar);
            } catch (NumberFormatException e) {
                System.err.println("Sipariş satırı ayrıştırılamadı: " + temiz);
            }
        }
        return null;
    }
}
