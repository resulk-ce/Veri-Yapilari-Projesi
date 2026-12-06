/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.veriyapilariprojesi;
import varliklar.*;
import veriyapilari.*;
import dosyaislemleri.*;
/**
 *
 * @author Resul KIZILTAŞ
 */
public class SistemYoneticisi {


    private BagliListe urunListesi;
    private UrunAgaci urunAgaci;
    private SiparisKuyrugu siparisKuyrugu;
    private IslemYigini islemYigini;
    private DosyaYoneticisi dosyaYoneticisi;

    public SistemYoneticisi() {
        urunListesi = new BagliListe();
        urunAgaci = new UrunAgaci();
        siparisKuyrugu = new SiparisKuyrugu();
        islemYigini = new IslemYigini();
        dosyaYoneticisi = new DosyaYoneticisi();
    }
    public void urunEkle(Urun yeniUrun) {
    urunListesi.ekle(yeniUrun);
    // urunAgaci.ekle(yeniUrun);  <-- Ağacı yazınca başındaki // işaretini sileceksin
}

public void urunSil(int id) {
    urunListesi.urunSil(id);
    // urunAgaci.agactanSil(id);  <-- Ağacı yazınca başındaki // işaretini sileceksin
}

public Urun urunAra(int id) {
    return urunListesi.urunAraById(id);
    // Ağacı yazınca burayı: return urunAgaci.idIleAra(id); yapacaksın
}

public void sistemiBaslat() {
    // Zeki DosyaYoneticisi'ni bitirince dosyadan okuma kodu buraya gelecek
    System.out.println("Sistem baslatildi.");
}

public void sistemiKaydetVeKapat() {
    // Zeki DosyaYoneticisi'ni bitirince dosyaya kaydetme kodu buraya gelecek
    System.out.println("Veriler kaydedildi, sistem kapatiliyor.");
}

public BagliListe getUrunListesi() {
    return urunListesi;
}

public UrunAgaci getUrunAgaci() {
    return urunAgaci;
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
}



