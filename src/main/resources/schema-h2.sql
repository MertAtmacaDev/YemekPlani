CREATE TABLE IF NOT EXISTS EngellenenYemek (
    tercih_id INT NOT NULL,
    yemek_id INT NOT NULL,
    PRIMARY KEY (tercih_id, yemek_id)
);

CREATE TABLE IF NOT EXISTS KullaniciGunKurali (
    tercih_id INT NOT NULL,
    gun_adi VARCHAR(9) NOT NULL CHECK (gun_adi IN ('Pazartesi', 'Salı', 'Çarşamba', 'Perşembe', 'Cuma', 'Cumartesi', 'Pazar')),
    kategori VARCHAR(50) NOT NULL,
    PRIMARY KEY (tercih_id, gun_adi, kategori)
);

CREATE TABLE IF NOT EXISTS KullaniciTercihleri (
    tercih_id INT AUTO_INCREMENT PRIMARY KEY
);

CREATE TABLE IF NOT EXISTS Menu (
    menu_id INT AUTO_INCREMENT PRIMARY KEY,
    tarih DATE NOT NULL,
    ana_yemek_id INT NOT NULL,
    corba_id INT NULL,
    yan_yemek_id INT NULL,
    tatli_id INT NULL,
    tatil_mi BOOLEAN DEFAULT FALSE
);

CREATE TABLE IF NOT EXISTS MenuGecmisi (
    gecmis_id INT AUTO_INCREMENT PRIMARY KEY,
    baslangic_tarihi DATE NULL,
    olusturma_tarihi TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    menu_json VARCHAR
);

CREATE TABLE IF NOT EXISTS Yemekler (
    yemek_id INT AUTO_INCREMENT PRIMARY KEY,
    ad VARCHAR(100) NOT NULL,
    kategori VARCHAR(50) NULL,
    kalori INT NULL,
    tarif VARCHAR
);

CREATE TABLE IF NOT EXISTS KurulumDurumu (
    id INT PRIMARY KEY,
    ilk_kurulum_tarihi TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

ALTER TABLE EngellenenYemek ADD FOREIGN KEY (tercih_id) REFERENCES KullaniciTercihleri(tercih_id);
ALTER TABLE EngellenenYemek ADD FOREIGN KEY (yemek_id) REFERENCES Yemekler(yemek_id);
ALTER TABLE KullaniciGunKurali ADD FOREIGN KEY (tercih_id) REFERENCES KullaniciTercihleri(tercih_id);
ALTER TABLE Menu ADD FOREIGN KEY (tatli_id) REFERENCES Yemekler(yemek_id);
ALTER TABLE Menu ADD FOREIGN KEY (yan_yemek_id) REFERENCES Yemekler(yemek_id);
ALTER TABLE Menu ADD FOREIGN KEY (ana_yemek_id) REFERENCES Yemekler(yemek_id);
ALTER TABLE Menu ADD FOREIGN KEY (corba_id) REFERENCES Yemekler(yemek_id);
