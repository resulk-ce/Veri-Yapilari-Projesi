package veriyapilari;

import varliklar.Urun;

public class UrunAgaci {

  
    public class AgacDugum {
        Urun veri;
        AgacDugum sol;
        AgacDugum sag;

        public AgacDugum(Urun veri) {
            this.veri = veri;
            this.sol = null;
            this.sag = null;
        }
    }

    public AgacDugum root;

    public UrunAgaci() {
        root = null;
    }

   
    public AgacDugum newNode(Urun veri) {
        AgacDugum yeni = new AgacDugum(veri);
        return yeni;
    }

   
    public AgacDugum ekle(AgacDugum root, Urun urun) {
        if (root != null) {
            if (urun.getId() < root.veri.getId()) {
                root.sol = ekle(root.sol, urun);
            } else if (urun.getId() > root.veri.getId()) {
                root.sag = ekle(root.sag, urun);
            }
        } else {
            root = newNode(urun);
        }
        return root;
    }

    
    public void ekle(Urun urun) {
        root = ekle(root, urun);
    }

  
    public Urun idIleAra(AgacDugum root, int id) {
        if (root == null) {
            return null;
        }
        if (id == root.veri.getId()) {
            return root.veri;
        } else if (id < root.veri.getId()) {
            return idIleAra(root.sol, id);
        } else {
            return idIleAra(root.sag, id);
        }
    }

    public Urun idIleAra(int id) {
        return idIleAra(root, id);
    }

      public AgacDugum agactanSil(AgacDugum root, int id) {
        AgacDugum t1, t2;

        if (root == null) {
            return null;
        }

        if (root.veri.getId() == id) {
      
            if (root.sol == null && root.sag == null) {
                return null;
            }
            
            else if (root.sol == null) {
                t1 = root.sag;
                return t1;
            }
         
            else if (root.sag == null) {
                t1 = root.sol;
                return t1;
            }
           
            else {
                t1 = t2 = root.sag;
                while (t1.sol != null) {
                    t1 = t1.sol;
                }
                t1.sol = root.sol;
                return t2;
            }
        } else {
            if (id < root.veri.getId()) {
                root.sol = agactanSil(root.sol, id);
            } else {
                root.sag = agactanSil(root.sag, id);
            }
        }
        return root;
    }

    public void agactanSil(int id) {
        root = agactanSil(root, id);
    }

    
    public void inOrderListele(AgacDugum root, BagliListe liste) {
        if (root != null) {
            inOrderListele(root.sol, liste);
            liste.ekle(root.veri);
            inOrderListele(root.sag, liste);
        }
    }

   
    public void fiyatAraligiFiltrele(AgacDugum root, double minFiyat, double maxFiyat, BagliListe liste) {
        if (root != null) {
            fiyatAraligiFiltrele(root.sol, minFiyat, maxFiyat, liste);

            if (root.veri.getFiyat() >= minFiyat && root.veri.getFiyat() <= maxFiyat) {
                liste.ekle(root.veri);
            }

            fiyatAraligiFiltrele(root.sag, minFiyat, maxFiyat, liste);
        }
    }

   
    public void kategoriyeGoreFiltrele(AgacDugum root, String kategori, BagliListe liste) {
        if (root != null) {
            kategoriyeGoreFiltrele(root.sol, kategori, liste);

            if (root.veri.getKategori().equalsIgnoreCase(kategori)) {
                liste.ekle(root.veri);
            }

            kategoriyeGoreFiltrele(root.sag, kategori, liste);
        }
    }
    
    // Arayüz ve SistemYoneticisi'nin root düğümüne erişmeden çağırabilmesi için sarmalayıcı metotlar
    public BagliListe inOrderListele() {
        BagliListe liste = new BagliListe();
        inOrderListele(root, liste);
        return liste;
    }

    public BagliListe fiyatAraligiFiltrele(double minFiyat, double maxFiyat) {
        BagliListe liste = new BagliListe();
        fiyatAraligiFiltrele(root, minFiyat, maxFiyat, liste);
        return liste;
    }

    public BagliListe kategoriyeGoreFiltrele(String kategori) {
        BagliListe liste = new BagliListe();
        kategoriyeGoreFiltrele(root, kategori, liste);
        return liste;
    }
}