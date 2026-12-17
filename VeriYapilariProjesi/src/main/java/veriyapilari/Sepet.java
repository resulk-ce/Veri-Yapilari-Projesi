package veriyapilari;
import varliklar.Kupon;
import varliklar.SepetElemani;
import varliklar.Urun;

public class Sepet{
    private class SepetDugum{
        SepetElemani veri;
        SepetDugum onceki;
        SepetDugum sonraki;
    public SepetDugum(SepetElemani veri){
        this.veri=veri;
        this.sonraki=null;
        this.onceki=null;
    }   
  }
  private SepetDugum head;
  private SepetDugum tail;
  private Kupon aktifKupon;
  private IslemYigini islemYigini;
  private Urun sonSilinenUrun;

  public Sepet(){
    this.head=null;
    this.tail=null;
    this.aktifKupon=null;
    this.islemYigini=new IslemYigini();

  }
  public Sepet(IslemYigini islemYigini){
    this.head=null;
    this.tail=null;
    this.aktifKupon=null;
    this.islemYigini=(islemYigini != null)? islemYigini:new IslemYigini();
  }
  public IslemYigini getIslemYigini(){
    return islemYigini;
  }
  public boolean sepeteEkle(Urun urun,int adet){
    return sepeteEkleIc(urun,adet,true);
  }
  public boolean sepeteEkleIc(Urun urun,int adet,boolean yiginaKaydet){
    if(urun==null || adet<=0){
      System.out.println("Hata:Geçersiz ürün veya adet!");
      return false;
    }
    SepetDugum mevcut=head;
    while(mevcut != null){
      if(mevcut.veri.getUrun().getId()==urun.getId()){
        int eskiAdet=mevcut.veri.getAdet();
        int toplamIstenenAdet=eskiAdet+adet;
        if(toplamIstenenAdet>urun.getStok()){
          System.out.println("Yetersiz stok! Mevcut stok: "+urun.getStok()+", Sepetteki: "+eskiAdet);
          return false;
        }
        mevcut.veri.setAdet(toplamIstenenAdet);
        if(yiginaKaydet){
          islemYigini.push("GUNCELLE;"+urun.getId()+ ";"+eskiAdet+";"+urun.getAd()+" adedi artırıldı");
        }
        System.out.println(urun.getAd()+" ürününün sepet adedi "+toplamIstenenAdet+" olarak güncellendi.");
        return true;
      }
      mevcut=mevcut.sonraki;
    }
    if(adet >urun.getStok()){
      System.out.println("Yetersiz stok! Maksimum eklenebilir adet: "+urun.getStok());
      return false;
    }
    SepetDugum yeniDugum = new SepetDugum(new SepetElemani(urun,adet));

    if(head == null){
      head=yeniDugum;
      tail=yeniDugum;
    }
    else{
      tail.sonraki=yeniDugum;
      yeniDugum.onceki=tail;
      tail=yeniDugum;
    }
    if(yiginaKaydet){
      islemYigini.push("EKLE;"+urun.getId()+";"+adet+";"+urun.getAd()+"sepete eklendi");

    }
    System.out.println(urun.getAd()+"("+adet+"adet) sepete eklendi.");
    return true;
  }
  public boolean adetGuncelle(int urunId,int yeniAdet){
    return adetGuncelleIc(urunId, yeniAdet,true);
  }
  public boolean adetGuncelleIc(int urunId,int yeniAdet,boolean yiginaKaydet){
    if(head==null){
      System.out.println("Sepet boş.");
      return false;
    }
    if(yeniAdet<=0){
     return sepettenCikarIc(urunId,yiginaKaydet);
    }
    SepetDugum mevcut =head;
    while(mevcut!=null){
      if(mevcut.veri.getUrun().getId()==urunId){
        Urun urun= mevcut.veri.getUrun();
        if(yeniAdet>urun.getStok()){
          System.out.println("Yetersiz stok! Maksimum adet: "+urun.getStok());
          return false;
        }
        int eskiAdet=mevcut.veri.getAdet();
        mevcut.veri.setAdet(yeniAdet);
        if(yiginaKaydet){
          islemYigini.push("GUNCELLE;"+urunId+";"+eskiAdet+";"+urun.getAd()+ "adedi güncellendi");
        }
        System.out.println(urun.getAd()+" adedi "+yeniAdet+" olarak güncellendi. ");
        return true;
      }
      mevcut= mevcut.sonraki;
    }
    System.out.println("ID: "+urunId+" numaralı ürün sepette bulunamadı.");
    return false;
  }
  public boolean sepettenCikar(int urunId){
      return sepettenCikarIc(urunId,true);
  }
  public boolean sepettenCikarIc(int urunId,boolean yiginaKaydet){
    if(head==null){
      System.out.println("Sepet zaten boş.");
      return false;
    }
    SepetDugum mevcut =head;
    while(mevcut!=null){
      if(mevcut.veri.getUrun().getId()==urunId){
        Urun silinenUrun=mevcut.veri.getUrun();
        int silinenAdet = mevcut.veri.getAdet();
        if(head==tail){
          head=null;
          tail=null;
        }
        else if(mevcut==head){
          head=head.sonraki;
          head.onceki=null;
        }
        else if(mevcut==tail){
          tail=tail.onceki;
          tail.sonraki=null;
        }
        else{
          mevcut.onceki.sonraki=mevcut.sonraki;
          mevcut.sonraki.onceki=mevcut.onceki;
        }
        if(yiginaKaydet){
          this.sonSilinenUrun=silinenUrun;
          islemYigini.push("CIKAR;"+urunId+";"+silinenAdet+";"+silinenUrun.getAd()+" sepetten çıkarıldı");
        }
        System.out.println(silinenUrun.getAd()+" sepetten çıkarıldı.");
        return true;
      }
      mevcut=mevcut.sonraki;
    }
    System.out.println("ID: "+urunId+" numaralı ürün sepette bulunamadı.");
    return false;
  }
  public boolean sonIslemiGeriAl(BagliListe urunKatalogu){
    if(islemYigini.bosMu()){
      System.out.println("Geri alınacak bir sepet işlemi bulunamadı.");
      return false;
    
  }
  String sonIslem=islemYigini.pop();
  String[] parcalar=sonIslem.split(";");
  if(parcalar.length<3){
    return false;
  }
  String tip=parcalar[0];
  int urunId=Integer.parseInt(parcalar[1]);
  int deger= Integer.parseInt(parcalar[2]);

  switch(tip){
    case "EKLE":
      System.out.println("Geri alındı: "+(parcalar.length >3 ? parcalar[3]: "Ekleme"));
      return sepettenCikarIc(urunId, false);

    case "GUNCELLE":
      System.out.println("Geri alındı: "+(parcalar.length > 3 ? parcalar[3]: "Adet güncelleme"));
      return adetGuncelleIc(urunId, deger, false);

    case "CIKAR":
      Urun geriEklenecek = (urunKatalogu != null) ? urunKatalogu.urunAraById(urunId): sonSilinenUrun;
      if(geriEklenecek != null){
        System.out.println("Geri alındı : "+(parcalar.length > 3 ? parcalar[3]: "Çıkarma"));
        return sepeteEkleIc(geriEklenecek, deger, false);
      }
      return false;

    default:
      return false;
    }
  }
  public void tutaraGoreSirala(boolean artan){
    if(head==null || head.sonraki==null){
      return;
    }
    boolean degisti;
    do{
      degisti=false;
      SepetDugum mevcut =head;
      while(mevcut.sonraki!=null){
        double tutar1= mevcut.veri.araToplamHesapla();
        double tutar2=mevcut.sonraki.veri.araToplamHesapla();

        boolean yerDegistir=artan ? (tutar1 >tutar2):(tutar1 < tutar2);
        if(yerDegistir){
          SepetElemani gecici = mevcut.veri;
          mevcut.veri=mevcut.sonraki.veri;
          mevcut.sonraki.veri=gecici;
          degisti=true;
        }
        mevcut=mevcut.sonraki;
      }  
    }while(degisti);
  }
  public boolean butceAsildiMi(double kullaniciButcesi){
    return indirimliToplamTutar() > kullaniciButcesi;
  }
  public double butceAsimTutari(double kullaniciButcesi){
    double toplam = indirimliToplamTutar();
    if(toplam > kullaniciButcesi){
      return toplam - kullaniciButcesi;
    }
    return 0.0;
  }

  public boolean kuponUygula(Kupon kupon){
    if(kupon==null || !kupon.isAktif()){
      System.out.println("Geçersiz veya pasif kupon!");
      return false;
    }
    double araToplam = toplamTutar();
    if(araToplam < kupon.getMinimumTutar()){
      System.out.println(" Bu kupon için minimum sepet tutarı:"+ kupon.getMinimumTutar()+" TL");
      return false;
    }
    this.aktifKupon=kupon;
    System.out.println(kupon.getKod()+" kuponu uygulandı");
    return true;
  }
  public void kuponKaldir(){
    this.aktifKupon=null;
  }
  public Kupon getAktifKupon(){
    return aktifKupon;
  }
  
  public double toplamTutar(){
   double toplam=0.0;
   SepetDugum mevcut=head;
   while(mevcut!=null){
    toplam +=mevcut.veri.araToplamHesapla();
    mevcut=mevcut.sonraki;
   }
   return toplam;
  }
  public double indirimliToplamTutar(){
    double hamToplam = toplamTutar();
    if(aktifKupon != null){
      return aktifKupon.indirimliTutariHesapla(hamToplam);
    }
    return hamToplam;
  }
  public boolean tumStoklarYeterliMi(){
    SepetDugum mevcut =head;
    while(mevcut != null){
      Urun urun=mevcut.veri.getUrun();
      int istenenAdet=mevcut.veri.getAdet();
      if(urun==null || istenenAdet > urun.getStok()){
        return false;
      }
      mevcut=mevcut.sonraki;
    }
    return true;
  }
  public void sepetStoklariniDus(){
    SepetDugum mevcut = head;
    while(mevcut != null){
      Urun urun = mevcut.veri.getUrun();
      int adet= mevcut.veri.getAdet();
      if(urun != null){
        urun.stokDus(adet);
      }
      mevcut=mevcut.sonraki;
    }
  }
  public String sepetOzetMetni(){
    if(head==null){
      return "";
    }
    StringBuilder ozet = new StringBuilder();
    SepetDugum mevcut = head;
    while(mevcut != null){
      Urun urun = mevcut.veri.getUrun();
    ozet.append(urun.getAd()).append(" x").append(mevcut.veri.getAdet()).append(" (Birim: ").append(urun.getFiyat()).append(" TL)");
      if(mevcut.sonraki != null){
        ozet.append(", ");
      }
      mevcut=mevcut.sonraki;
    }
    if(aktifKupon !=null){
      ozet.append(" [Kupon: ").append(aktifKupon.getKod()).append("]");
    }
    return ozet.toString();
  }
  public int elemanSayisi(){
    int sayac=0;
    SepetDugum mevcut = head;
    while(mevcut != null){
      sayac++;
      mevcut=mevcut.sonraki;
    }
    return sayac;
  }
  public SepetElemani[] sepetElemanlariDizisi(){
    SepetElemani[] dizi=new SepetElemani[elemanSayisi()];
    SepetDugum mevcut =head;
    int i=0;
    while(mevcut!= null){
      dizi[i++]= mevcut.veri;
      mevcut= mevcut.sonraki;
    }
    return dizi;
  }

  public void sepetiListele(){
   if(head==null){
    System.out.println("Sepetiniz şu anda boş.");
    return;
   }
   System.out.println("\n---ALIŞVERİŞ SEPETİ---");
   SepetDugum mevcut =head;
   while(mevcut!= null){
    System.out.println(mevcut.veri.toString());
    mevcut=mevcut.sonraki;
   }
   System.out.println("------------------------");
   System.out.println("ARA TOPLAM: "+toplamTutar()+" TL");
   if(aktifKupon != null){
    System.out.println("UYGULANAN KUPON ("+aktifKupon.getKod()+"): -"+aktifKupon.indirimTutariHesapla(toplamTutar())+" TL");
    System.out.println("İNDİRİMLİ TOPLAM: "+ indirimliToplamTutar()+ " TL\n");
   }
   else{
    System.out.println("GENEL TOPLAM: "+ toplamTutar()+" TL\n");
   }
  }
  public void sepetiTerstenListele(){
    if(tail==null){
      System.out.println("Sepetiniz şu anda boş.");
      return;
    }
    System.out.println("\n--- ALIŞVERİŞ SEPETİ(SON EKLENENDEN İLKE) ---");
    SepetDugum mevcut=tail;
    while(mevcut!=null){
      System.out.println(mevcut.veri.toString());
      mevcut=mevcut.onceki;
    }
    System.out.println("----------------------------------------------");
    System.out.println("GENEL TOPLAM: "+ indirimliToplamTutar()+" TL\n");
  }
  public boolean bosMu(){
    return head==null;
  }
  public void sepetiTemizle(){
    this.head=null;
    this.tail=null;
    this.aktifKupon=null;
    System.out.println("Sepet temizlendi.");
  }
  public boolean urunSepetteMi(int urunId){
    SepetDugum gecici =head;
    while(gecici != null){
      if(gecici.veri.getUrun().getId() == urunId){
        return true;
      }
      gecici = gecici.sonraki;
    }
    return false;
  }
}
