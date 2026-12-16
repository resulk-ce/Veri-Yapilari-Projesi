<h1>EKRAN GÖRÜNTÜLERİ </h1>
<h4>Giriş Bölümü</h4>
<img width="1655" height="1042" alt="Ekran görüntüsü 2026-12-12 160736" src="https://github.com/user-attachments/assets/3c4411e9-e63d-4142-b7eb-453944b79601" />
<h4>Ana Ekran </h4>
<img width="1988" height="1147" alt="Ekran görüntüsü 2026-12-12 160749" src="https://github.com/user-attachments/assets/06fa35e4-9939-4861-bf80-b9b19820b691" />
<h4>Sepet Bölümü</h4>
<img width="2008" height="1158" alt="Ekran görüntüsü 2026-12-12 160804" src="https://github.com/user-attachments/assets/0f952596-571f-429a-9e01-115a0a7e4a50" />
<h4>Bütçe Güncellemesi</h4>
<img width="1990" height="1161" alt="Ekran görüntüsü 2026-12-12 160833" src="https://github.com/user-attachments/assets/abfa0b02-f228-419a-8502-a50c434c6ab2" />




<h4>Satış ve Alışveriş Sepeti Uygulaması (VeriYapilariProjesi)</h4>

<p>Veri Yapıları dersi dönem projesi olarak geliştirdiğimiz masaüstü satış ve alışveriş sepeti uygulamasıdır. Projede Java'nın hazır `ArrayList`, `LinkedList`, `Stack` veya `Queue` sınıfları kullanılmamış, tüm veri yapıları kendi düğüm (`Node`) yapılarımızla sıfırdan yazılmıştır.</p>

<p>Kullanılan Teknolojiler
Dil: Java
Arayüz:Java Swing
Proje Yapısı: Apache Maven (NetBeans IDE)
Veri Kaydı: Metin dosyaları (`.txt` formatında, `;` ayırıcılı yapı)</p>

<p>Ekip Üyeleri ve İş Bölümü
Muhammed Fatih Dündar (`fatih-dndr02`): `Kullanici`, `Siparis`, `SiparisKuyrugu` (sipariş sırası) ve `IslemYigini` (işlem geçmişi) sınıfları.
Zeki Aslan (`ZekiAslan21`): `DosyaYoneticisi` sınıfı (verilerin `.txt` dosyalarına kaydedilmesi ve uygulama açılışında dosyadan okunması).
Resul Kızıltaş (`resulk-ce`): `Urun` ve `BagliListe` sınıfları (ürün ekleme, ID ve isimle arama, silme, fiyat/stok güncelleme, fiyata göre sıralama) ve `VeriYapilariProjesi` ana test sınıfı.
Fatmanur Bakırcı (`fatmanurbkrc`):`SepetElemani` ve `Sepet` sınıfları (sepete ürün ekleme, stok kontrolü, adet güncelleme, sepetten ürün çıkarma ve toplam tutar hesaplama).
</p>
<p> Projenin Temel İşlevleri
* Ürün kataloğuna yeni ürün ekleme, ürün silme, fiyat/stok güncelleme, ID veya isme göre arama ve fiyata göre sıralama.
* Kullanıcı kaydı ve giriş kontrolü.
* Sepete ürün ekleme, sepetteki ürün adedini değiştirme, sepetten çıkarma ve toplam tutarı görme.
* Verilen siparişlerin sıraya alınması ve sırayla işlenmesi.
* Kullanıcının yaptığı son işlemlerin geçmiş olarak listelenmesi.
* Ürün, kullanıcı ve sipariş verilerinin program kapandığında dosyaya kaydedilip açılışta geri yüklenmesi.
</p>
<p>Kullanılan Veri Yapıları ve Tercih Nedenleri

Tek Yönlü Bağlı Liste (`BagliListe` ve `Sepet`): Ürün listesi ve sepetteki ürün sayısı sürekli değiştiği için sabit boyutlu dizi yerine bağlı liste tercih ettik. Dinamik düğüm yapısı sayesinde baştan, ortadan ve sondan ekleme-silme işlemleri bellek israfı olmadan yapılabiliyor.
Kuyruk - FIFO (`SiparisKuyrugu`): Müşterilerin oluşturduğu siparişlerin geliş sırasına göre (ilk gelen ilk işlenir mantığıyla) hazırlanması gerektiği için kuyruk yapısı kullandık. `front` ve `rear` işaretçileri ile ekleme ve çıkarma işlemlerini listeyi baştan sona gezmeden yapabiliyoruz.
Yığın - LIFO (`IslemYigini`): Kullanıcının yaptığı son işlemleri en yeniden eskiye doğru görebilmesi ve son işlemi takip edebilmesi için son giren ilk çıkar mantığıyla çalışan yığın yapısını seçtik.
</p>
<p> Temel Sınıf ve Düğüm Yapıları Taslağı

text
Urun
- id: int, ad: String, kategori: String, fiyat: double, stok: int
+ stokDus(), stokEkle(), toDosyaFormati()

BagliListe -> Dugum (veri: Urun, sonraki: Dugum)
- bas: Dugum
+ ekle(), urunAraById(), urunAraByAd(), urunSil(), urunGuncelle(), fiyataGoreSirala()

Sepet -> SepetElemani (urun: Urun, adet: int, sonraki: SepetElemani)
- bas: SepetElemani
+ sepeteEkle(), sepettenCikar(), adetGuncelle(), toplamTutar()

SiparisKuyrugu -> SiparisDugum (siparis: Siparis, sonraki: SiparisDugum)
- front: SiparisDugum, rear: SiparisDugum
+ enqueue(), dequeue(), peek(), bekleyenSiparisleriListele()

IslemYigini -> YiginDugum (islem: String, sonraki: YiginDugum)
- top: YiginDugum
+ push(), pop(), peek(), gecmisiListele()</p>
