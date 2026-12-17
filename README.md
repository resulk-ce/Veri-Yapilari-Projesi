# Satış ve Alışveriş Sepeti Uygulaması (VeriYapilariProjesi)

Veri Yapıları dersi dönem projesi olarak geliştirdiğimiz masaüstü satış ve alışveriş sepeti uygulamasıdır. Projede Java'nın hazır `ArrayList`, `LinkedList`, `Stack` veya `Queue` sınıfları kullanılmamış, tüm veri yapıları kendi düğüm (`Node`) sınıflarımızla sıfırdan yazılmıştır.

## Kullanılan Teknolojiler
* **Dil:** Java
* **Arayüz:** Java Swing
* **Proje Yapısı:** Apache Maven (NetBeans IDE)
* **Veri Kaydı:** Metin dosyaları (`.txt` formatında, `;` ayırıcılı yapı)

## Ekip Üyeleri ve İş Bölümü
* **Resul Kızıltaş (`resulk-ce`):** `Urun`, `BagliListe` (ürün ekleme, ID ve isimle arama, silme, fiyat/stok güncelleme, fiyata ve isme göre sıralama), `UrunAgaci` (BST ile hızlı arama ve filtreleme), `SistemYoneticisi` (merkezi kontrol ve kullanılan ürünün silinmesini engelleme) ve `VeriYapilariProjesi` ana test sınıfı.
* **Fatmanur Bakırcı (`fatmanurbkrc`):** `SepetElemani`, `Sepet` (çift yönlü bağlı liste ile sepete ürün ekleme, stok kontrolü, adet güncelleme, çıkarma, toplam tutar hesaplama, tutara göre sıralama ve bütçe aşım kontrolü), `SiparisYoneticisi` (sipariş oluşturma, stok/bütçe düşümü) ve geri alma (Undo) / indirim-kupon mantığı.
* **Muhammed Fatih Dündar (`fatih-dndr02`):** `Kullanici` (bütçe alanı dahil), `Siparis`, `SiparisKuyrugu` (FIFO sipariş sırası ve ID ile arama), `IslemYigini` (LIFO işlem geçmişi) ve müşteri Swing arayüzleri (`GirisEkrani`, `AnaEkran`, `SepetPaneli`).
* **Zeki Aslan (`ZekiAslan21`):** `DosyaYoneticisi` (verilerin `.txt` dosyalarına kaydedilmesi, 4 sütunlu bütçe kaydı, açılışta yüklenmesi, otomatik yedekleme, işlem logları ve geçmiş satış sorgulama), `RaporYoneticisi` (satış ve kritik stok raporları) ve `AdminPaneli` arayüzü.

## Projenin Temel İşlevleri
* Ürün kataloğuna yeni ürün ekleme, güncelleme, sepette veya satış geçmişinde kullanılan ürünlerin silinmesini engelleme, ID/isim/kategori/fiyat aralığına göre arama ve sıralama.
* Kullanıcı kaydı, rol bazlı giriş kontrolü (Müşteri / Admin) ve bütçe yönetimi.
* Sepete ürün ekleme, sepetteki ürün adedini değiştirme, sepetten çıkarma, kupon uygulama, bütçe aşım kontrolü ve son işlemi geri alma (Undo).
* Stok ve bütçe onaylı sipariş oluşturma, verilen siparişlerin sıraya alınması ve satış numarası (ID) ile sorgulanması.
* Kullanıcının yaptığı son işlemlerin geçmiş olarak listelenmesi.
* Ürün, kullanıcı ve sipariş verilerinin program kapandığında dosyaya kaydedilip açılışta geri yüklenmesi, otomatik yedekleme ve satış/kritik stok raporlarının oluşturulması.

## Kullanılan Veri Yapıları ve Tercih Nedenleri
* **Çift Yönlü Bağlı Liste (`Sepet`):** Sepetteki ürün sayısı sürekli değiştiği için sabit boyutlu dizi yerine bağlı liste tercih ettik. Düğümlerde hem `onceki` hem de `sonraki` işaretçileri tutulduğu için aradan ürün silme ve güncelleme işlemlerinde listeyi baştan sona tekrar gezmeden doğrudan bağlantı güncellemesi yapabiliyoruz.
* **Tek Yönlü Bağlı Liste (`BagliListe`):** Ürün kataloğu dinamik olduğu için bellek israfı olmadan ekleme, silme ve sıralama işlemleri yapabilmek adına kendi düğüm yapımızla geliştirdik.
* **İkili Arama Ağacı - BST (`UrunAgaci`):** Ürün ID'sine göre hızlı arama, sıralı listeleme (In-Order) ve fiyat aralığı/kategori filtreleme işlemlerini verimli şekilde gerçekleştirmek için kullandık.
* **Kuyruk - FIFO (`SiparisKuyrugu`):** Müşterilerin oluşturduğu siparişlerin geliş sırasına göre (ilk gelen ilk işlenir mantığıyla) hazırlanması gerektiği için kuyruk yapısı kullandık. `front` ve `rear` işaretçileri ile ekleme ve çıkarma işlemlerini listeyi baştan sona gezmeden yapabiliyoruz.
* **Yığın - LIFO (`IslemYigini`):** Kullanıcının yaptığı son işlemleri en yeniden eskiye doğru görebilmesi ve son işlemi geri alabilmesi (Undo) için son giren ilk çıkar mantığıyla çalışan yığın yapısını seçtik.

## Temel Sınıf ve Düğüm Yapıları Taslağı
```text
Urun
- id: int, ad: String, kategori: String, fiyat: double, stok: int
- stokDus(), stokEkle(), toDosyaFormati()

Kullanici
- kullaniciAdi: String, sifre: String, rol: String, butce: double
- butceDus(), toDosyaFormati()

Siparis
- siparisId: int, musteriAdi: String, urunOzeti: String, toplamTutar: double, durum: String
- toDosyaFormati()

BagliListe -> Dugum (veri: Urun, sonraki: Dugum)
- bas: Dugum
- ekle(), urunAraById(), urunAraByAd(), urunSil(), urunGuncelle(), fiyataGoreSirala(), adaGoreSirala()

UrunAgaci -> AgacDugum (veri: Urun, sol: AgacDugum, sag: AgacDugum)
- kok: AgacDugum
- ekle(), idIleAra(), agactanSil(), inOrderListele(), fiyatAraligiFiltrele(), kategoriyeGoreFiltrele()

Sepet -> SepetDugum (urun: Urun, adet: int, onceki: SepetDugum, sonraki: SepetDugum)
- head: SepetDugum, tail: SepetDugum
- sepeteEkle(), sepettenCikar(), adetGuncelle(), toplamTutar(), butceAsildiMi(), tutaraGoreSirala(), sepetiTemizle()

SiparisKuyrugu -> SiparisDugum (siparis: Siparis, sonraki: SiparisDugum)
- front: SiparisDugum, rear: SiparisDugum
- enqueue(), dequeue(), peek(), siparisAraById(), bekleyenSiparisleriListele()

IslemYigini -> YiginDugum (islem: String, sonraki: YiginDugum)
- top: YiginDugum
- push(), pop(), peek(), gecmisiListele()
