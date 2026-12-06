package veriyapilari;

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

  public Sepet(){
    this.head=null;
    this.tail=null;

  }
  public void sepeteEkle(Urun urun,int adet){
    if(urun==null || adet<=0){
      System.out.println("Hata:Geçersiz ürün veya adet!");
      return;
    }
    SepetDugum mevcut=head;
    while(mevcut != null){
      if(mevcut.veri.getUrun().getId()==urun.getId()){
        int toplamIstenenAdet=mevcut.veri.getAdet()+adet;
        if(toplamIstenenAdet>urun.getStok()){
          System.out.println("Yetersiz stok! Mevcut stok: "+urun.getStok()+", Sepetteki: "+mevcut.veri.getAdet());
          return;
        }
        mevcut.veri.setAdet(toplamIstenenAdet);
        System.out.println(urun.getAd()+" ürününün sepet adedi "+toplamIstenenAdet+" olarak güncellendi.");
        return;
      }
      mevcut=mevcut.sonraki;
    }
    if(adet >urun.getStok()){
      System.out.println("Yetersiz stok! Maksimum eklenebilir adet: "+urun.getStok());
      return;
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
    System.out.println(urun.getAd()+"("+adet+"adet) sepete eklendi.");

  }
  public void adetGuncelle(int urunId,int yeniAdet){
    if(head==null){
      System.out.println("Sepet boş.");
      return;
    }
    if(yeniAdet<=0){
      sepettenCikar(urunId);
      return;
    }
    SepetDugum mevcut =head;
    while(mevcut!=null){
      if(mevcut.veri.getUrun().getId()==urunId){
        Urun urun= mevcut.veri.getUrun();
        if(yeniAdet>urun.getStok()){
          System.out.println("Yetersiz stok! Maksimum adet: "+urun.getStok());
          return;
        }
        mevcut.veri.setAdet(yeniAdet);
        System.out.println(urun.getAd()+" adedi "+yeniAdet+" olarak güncellendi. ");
        return;
      }
      mevcut= mevcut.sonraki;
    }
    System.out.println("ID: "+urunId+" numaralı ürün sepette bulunamadı.");

  }
  public void sepettenCikar(int urunId){
    if(head==null){
      System.out.println("Sepet zaten boş.");
      return;
    }
    SepetDugum mevcut =head;
    while(mevcut!=null){
      if(mevcut.veri.getUrun().getId()==urunId){
        String silinenAd = mevcut.veri.getUrun().getAd();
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
        System.out.println(silinenAd+" sepetten çıkarıldı.");
        return;
      }
      mevcut=mevcut.sonraki;
    }
    System.out.println("ID: "+urunId+" numaralı ürün sepette bulunamadı.");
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
   System.out.println("GENEL TOPLAM: "+toplamTutar()+" TL\n");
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
    System.out.println("GENEL TOPLAM: "+ toplamTutar()+" TL\n");
  }
  public boolean bosMu(){
    return head==null;
  }
  public void sepetiTemizle(){
    this.head=null;
    this.tail=null;
    System.out.println("Sepet temizlendi.");
  }
}
