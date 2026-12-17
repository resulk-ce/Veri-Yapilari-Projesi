package com.mycompany.veriyapilariprojesi;

import varliklar.*;
import veriyapilari.*;
import dosyaislemleri.*;

public class SistemYoneticisi {

    private BagliListe urunListesi;
    private UrunAgaci urunAgaci;
    private Sepet sepet;
    private SiparisKuyrugu siparisKuyrugu;
    private IslemYigini islemYigini;
    private DosyaYoneticisi dosyaYoneticisi;

    public SistemYoneticisi() {
        urunListesi = new BagliListe();
        urunAgaci = new UrunAgaci();
        sepet = new Sepet();
        siparisKuyrugu = new SiparisKuyrugu();
        islemYigini = new IslemYigini();
        dosyaYoneticisi = new DosyaYoneticisi();
    }

    public void urunEkle(Urun yeniUrun) {
        urunListesi.ekle(yeniUrun);
        urunAgaci.ekle(yeniUrun);
    }

    // 3. Aşama: Sepette, aktif kuyrukta veya satış geçmişinde kullanılan ürünün silinmesini engeller
    public boolean urunSil(int id) {
        Urun silinecek = urunAgaci.idIleAra(id);
        if (silinecek == null) {
            return false;
        }

        // 1. Aktif sepette kullanılıyor mu kontrolü (Sepet dizisi üzerinden kontrol)
        if (sepet != null) {
            SepetElemani[] sepetUrunleri = sepet.sepetElemanlariDizisi();
            for (int i = 0; i < sepetUrunleri.length; i++) {
                if (sepetUrunleri[i] != null && sepetUrunleri[i].getUrun().getId() == id) {
                    System.out.println("Uyarı: Bu ürün aktif sepette bulunduğu için silinemez!");
                    return false;
                }
            }
        }

        // 2. Hem bekleyen siparisKuyrugu hem de dosya geçmişi tek metotla kontrol ediliyor
        boolean satislardaKullaniliyor = dosyaYoneticisi.urunSatislardaKullaniliyorMu(
                id, silinecek.getAd(), siparisKuyrugu
        );

        if (satislardaKullaniliyor) {
            System.out.println("Uyarı: Bu ürün aktif siparişlerde veya satış geçmişinde yer aldığı için silinemez!");
            return false;
        }

        urunListesi.urunSil(id);
        urunAgaci.agactanSil(id);
        return true;
    }

    public Urun urunAra(int id) {
        return urunAgaci.idIleAra(id);
    }

    public void sistemiBaslat() {
        dosyaYoneticisi.urunleriYukle(urunListesi);
        dosyaYoneticisi.siparisleriYukle(siparisKuyrugu);

        // Listedeki ürünleri getBas() ile okuyup UrunAgaci içine de aktarır
        BagliListe.Dugum gecici = urunListesi.getBas();
        while (gecici != null) {
            urunAgaci.ekle(gecici.veri);
            gecici = gecici.sonraki;
        }
        System.out.println("Sistem baslatildi.");
    }

    public void sistemiKaydetVeKapat() {
        dosyaYoneticisi.urunleriKaydet(urunListesi);
        dosyaYoneticisi.siparisleriKaydet(siparisKuyrugu);
        System.out.println("Veriler kaydedildi, sistem kapatiliyor.");
    }

    // --- 3. AŞAMA MERKEZİ SERVİS KÖPRÜ METOTLARI ---

    public void butceGuncelle(Kullanici kullanici, double yeniButce) {
        if (kullanici != null && yeniButce >= 0) {
            kullanici.setButce(yeniButce);
            dosyaYoneticisi.kullaniciGuncelle(kullanici);
        }
    }

    public boolean butceAsildiMi(double kullaniciButcesi) {
        return sepet.butceAsildiMi(kullaniciButcesi);
    }

    public Siparis siparisAraById(int id) {
        // Zeki'nin metodu hem aktif siparisKuyrugu'nu hem de geçmiş dosyaları sırayla arar
        return dosyaYoneticisi.siparisIdIleAra(id, siparisKuyrugu);
    }

    public void sepetiTutaraGoreSirala(boolean artan) {
        sepet.tutaraGoreSirala(artan);
    }
    public void adaGoreSirala(boolean aDanZye) {
    urunListesi.adaGoreSirala(aDanZye);
}
// 2. ve 3. Aşama: UrunAgaci (BST) filtreleme ve sıralı listeleme köprü metotları
    public BagliListe agactanSiraliListele() {
        return urunAgaci.inOrderListele();
    }

    public BagliListe fiyatAraliginaGoreFiltrele(double minFiyat, double maxFiyat) {
        return urunAgaci.fiyatAraligiFiltrele(minFiyat, maxFiyat);
    }

    public BagliListe kategoriyeGoreFiltrele(String kategori) {
        return urunAgaci.kategoriyeGoreFiltrele(kategori);
    }
    // --- MEVCUT GETTER METOTLARIN ---

    public BagliListe getUrunListesi() {
        return urunListesi;
    }

    public UrunAgaci getUrunAgaci() {
        return urunAgaci;
    }

    public Sepet getSepet() {
        return sepet;
    }

    public SiparisKuyrugu getSiparisKuyrugu() {
        return siparisKuyrugu;
    }

    public IslemYigini getIslemYigini() {
        return islemYigini;
    }

    public DosyaYoneticisi getDosyaYoneticisi() {
        return dosyaYoneticisi;
    }
    
    
    public boolean sepeteKuponKoduUygula(String kod) {
    if (kod == null) return false;
    String temiz = kod.trim().toUpperCase();
    varliklar.Kupon kupon = null;
    if ("INDIRIM10".equals(temiz)) {
        kupon = new varliklar.Kupon("INDIRIM10", 0.10, 0.0);
    } else if ("YAZ20".equals(temiz)) {
        kupon = new varliklar.Kupon("YAZ20", 0.20, 500.0);
    }
    return kupon != null && sepet.kuponUygula(kupon);
}
    public varliklar.Siparis siradakiSiparisiIsle() {
    varliklar.Siparis islenen = siparisKuyrugu.dequeue();
    if (islenen != null) {
        islenen.setDurum("Tamamlandı");
        dosyaYoneticisi.siparisleriKaydet(siparisKuyrugu);
        dosyaYoneticisi.logKaydet("Siparis isleme alindi: #" + islenen.getSiparisId());
    }
    return islenen;
}

public varliklar.Siparis siparisAra(int siparisId) {
    return siparisKuyrugu.siparisAraById(siparisId);
}

}