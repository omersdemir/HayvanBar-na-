"use strict";

/* =========================================================
   Sabitler
   ========================================================= */
const TURLER = [
  ["KEDI", "Kedi"], ["KOPEK", "Köpek"], ["KUS", "Kuş"],
  ["TAVSAN", "Tavşan"], ["HAMSTER", "Hamster"], ["KAPLUMBAGA", "Kaplumbağa"],
];
const TUR_ADI = Object.fromEntries(TURLER);
const SILUET = {
  KEDI: "resimler/kedi.webp", KOPEK: "resimler/kopek.jpg", KUS: "resimler/kus.png",
  TAVSAN: "resimler/tavsan.png", HAMSTER: "resimler/hamster.png", KAPLUMBAGA: "resimler/kaplumbaga_kara.png",
};
const SILUET_SU_KAPLUMBAGASI = "resimler/kaplumbaga_su.jpg";
// [kod, ekranda görünen ad, varsayılan kapasite]
const YER_TIPLERI = [
  ["KEDI_UNITESI", "Kedi ünitesi", 1],
  ["KOPEK_KULUBESI", "Köpek kulübesi", 1],
  ["KUS_KAFESI", "Kuş kafesi", 2],
  ["TAVSAN_KUMESI", "Tavşan kümesi", 2],
  ["HAMSTER_KAFESI", "Hamster kafesi", 1],
  ["KAPLUMBAGA_TERARYUMU", "Kaplumbağa teraryumu (kara)", 3],
  ["KAPLUMBAGA_AKVARYUMU", "Kaplumbağa akvaryumu (su)", 3],
];
const BOYUT_ADI = { KUCUK: "Küçük", NORMAL: "Normal", BUYUK: "Büyük" };
const CINSIYET_ADI = { ERKEK: "Erkek", DISI: "Dişi" };
const KISI_CINSIYET_ADI = { KADIN: "Kadın", ERKEK: "Erkek", BELIRTILMEDI: "Belirtilmedi" };
const KAPLUMBAGA_ADI = { KARA: "Kara", SU: "Su" };
// Kısırlaştırma sadece bu türlerde uygulanır (Hayvan.kisirlastirmaYasiAy())
const KISIR_TURLER = ["KEDI", "KOPEK", "TAVSAN"];
const GUN_ADI = ["Pazar", "Pazartesi", "Salı", "Çarşamba", "Perşembe", "Cuma", "Cumartesi"];
const SAYFA_ADI = {
  sahiplen: "Sahiplen", "ilan-ver": "Hayvanımı sahiplendir", ziyaret: "Ziyaret et", iade: "İade et",
  yonetim: "Barınak yönetimi", giris: "Personel girişi",
};
// Her türün cins listesi sunucudan (Hayvan.cinsler()) bir kez alınır
let cinsListesi = null;

/* =========================================================
   Küçük yardımcılar
   ========================================================= */
const $ = (s, kok = document) => kok.querySelector(s);
const $$ = (s, kok = document) => [...kok.querySelectorAll(s)];

function esc(v) {
  return String(v ?? "").replace(/[&<>"']/g, c =>
    ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[c]));
}
function tarihYaz(t) {
  if (!t) return "—";
  const [y, a, g] = t.split("-");
  return `${g}.${a}.${y}`;
}
function gunAdi(t) {
  const [y, a, g] = t.split("-").map(Number);
  return GUN_ADI[new Date(y, a - 1, g).getDay()];
}
function tarihStr(d) {
  const iki = n => String(n).padStart(2, "0");
  return `${d.getFullYear()}-${iki(d.getMonth() + 1)}-${iki(d.getDate())}`;
}
const bugun = () => tarihStr(new Date());
function gunEkle(t, n) {
  const [y, a, g] = t.split("-").map(Number);
  return tarihStr(new Date(y, a - 1, g + n));
}
const sayi = (n, basamak = 0) => Number(n).toLocaleString("tr-TR", { maximumFractionDigits: basamak });
const gramYaz = g => (g >= 1000 ? `${sayi(g / 1000, 2)} kg` : `${sayi(g)} g`);
function geciktir(fn, ms = 250) {
  let z;
  return (...a) => { clearTimeout(z); z = setTimeout(() => fn(...a), ms); };
}
/** "2 yaş", "1 yaş 3 ay", "4 aylık" */
function yasYaz(yil, ay = 0) {
  if (!yil) return `${ay || 0} aylık`;
  return ay ? `${yil} yaş ${ay} ay` : `${yil} yaş`;
}
const yasAydanYaz = toplamAy => yasYaz(Math.floor(toplamAy / 12), toplamAy % 12);
/** 79212345678 -> "792 1234 5678" (11 hane) */
const cipYaz = c => (c ? `${c.slice(0, 3)} ${c.slice(3, 7)} ${c.slice(7)}` : "—");
const sadeceRakam = s => String(s ?? "").replace(/\D/g, "");
/** ["a","b","c"] -> "a, b ve c" */
function veIleBagla(l) {
  return l.length < 2 ? l.join("") : `${l.slice(0, -1).join(", ")} ve ${l[l.length - 1]}`;
}
function hayvanOzelligi(h) {
  if (h.tur === "KOPEK" && h.boyut) return BOYUT_ADI[h.boyut] + " boy";
  if (h.tur === "KAPLUMBAGA" && h.kaplumbagaTuru) return KAPLUMBAGA_ADI[h.kaplumbagaTuru] + " kaplumbağası";
  if (h.tur === "HAMSTER") return h.elleTutulmayaAlismis ? "Ele alışkın" : "Ele alışkın değil";
  return "";
}
/** Hayvanın silüet resmi: sunucu verdiyse o, yoksa türe göre (su kaplumbağasının resmi ayrı). */
function siluetYolu(h) {
  if (typeof h === "string") return SILUET[h];
  if (h.siluet) return h.siluet;
  return h.tur === "KAPLUMBAGA" && h.kaplumbagaTuru === "SU" ? SILUET_SU_KAPLUMBAGASI : SILUET[h.tur];
}
/** Hayvan resmini ev biçimli bir yuvanın içinde gösterir. h: hayvan nesnesi ya da tür kodu. */
function yuva(h, sinif = "yuva", alt = "") {
  const tur = typeof h === "string" ? h : h.tur;
  return `<div class="${sinif}" style="background:var(--${tur})"><img src="${siluetYolu(h)}" alt="${esc(alt)}"></div>`;
}
function stresCubugu(stres) {
  const sinif = stres > 75 ? "yuksek" : stres >= 50 ? "orta" : "";
  return `<div class="stres ${sinif}" role="img" aria-label="Stres ${stres} / 100"><span style="width:${Math.min(100, stres)}%"></span></div>`;
}

/* =========================================================
   Sunucu ile konuşma
   ========================================================= */
async function istek(yol, veri) {
  const ayar = veri
    ? { method: "POST", headers: { "Content-Type": "application/x-www-form-urlencoded;charset=UTF-8" }, body: new URLSearchParams(veri) }
    : {};
  let cevap;
  try {
    cevap = await fetch("/api/" + yol, ayar);
  } catch {
    throw new Error("Sunucuya ulaşılamadı. Eclipse'te WebSunucu çalışıyor mu?");
  }
  const json = await cevap.json().catch(() => ({ hata: "Sunucudan geçersiz cevap geldi." }));
  if (cevap.status === 401 && json.girisGerekli) {
    oturumGuncelle(null);
    girisSonrasi = location.hash;
    location.hash = "#/giris";
  }
  if (!cevap.ok || json.hata) throw new Error(json.hata || "Bilinmeyen hata");
  return json;
}
const al = (yol, parametre) => istek(yol + (parametre ? "?" + new URLSearchParams(parametre) : ""));
const gonder = (yol, veri) => istek(yol, veri);

async function cinsleriYukle() {
  if (!cinsListesi) cinsListesi = await al("cinsler");
}

/* =========================================================
   Bildirim ve pencere (modal)
   ========================================================= */
function bildir(mesaj, hata = false) {
  const b = document.createElement("div");
  b.className = "bildirim" + (hata ? " hata" : "");
  b.setAttribute("role", hata ? "alert" : "status");
  b.textContent = mesaj;
  $("#bildirimler").append(b);
  setTimeout(() => b.remove(), hata ? 5500 : 3200);
}

/**
 * Pencere açar. dugmeler: [{yazi, sinif, deger, tik}] — tik bir işlem yapar;
 * hata fırlatırsa pencere açık kalır ve hata gösterilir.
 */
function pencere({ baslik, icerik, dugmeler = [], dar = false }) {
  const perde = $("#perde");
  $(".pencere", perde).classList.toggle("dar", dar);
  $("#pencereBaslik").textContent = baslik;
  const ic = $("#pencereIcerik");
  ic.innerHTML = "";
  if (typeof icerik === "string") ic.innerHTML = icerik; else ic.append(icerik);
  const alt = $("#pencereAlt");
  alt.innerHTML = "";
  const onceOdak = document.activeElement;

  return new Promise(coz => {
    const kapat = deger => {
      perde.hidden = true;
      document.removeEventListener("keydown", tus);
      onceOdak?.focus?.();
      coz(deger);
    };
    const tus = e => { if (e.key === "Escape") kapat(null); };
    document.addEventListener("keydown", tus);
    perde.onclick = e => { if (e.target === perde) kapat(null); };

    for (const d of dugmeler) {
      const b = document.createElement("button");
      b.type = "button";
      b.className = "dugme " + (d.sinif || "bos");
      b.textContent = d.yazi;
      if (d.id) b.id = d.id;
      b.onclick = async () => {
        if (!d.tik) return kapat(d.deger);
        b.disabled = true;
        try {
          if ((await d.tik()) !== false) kapat(d.deger ?? true);
        } catch (h) {
          bildir(h.message, true);
        } finally {
          b.disabled = false;
        }
      };
      alt.append(b);
    }
    perde.hidden = false;
    (ic.querySelector("input:not([type=hidden]):not(:disabled), select:not(:disabled), textarea") || alt.lastElementChild)?.focus();
  });
}

function onayla(baslik, html, evet = "Evet", sinif = "birincil") {
  return pencere({
    baslik, icerik: html, dar: true,
    dugmeler: [{ yazi: "Vazgeç", deger: false }, { yazi: evet, sinif, deger: true }],
  }).then(Boolean);
}
function uyar(baslik, html) {
  return pencere({ baslik, icerik: html, dar: true, dugmeler: [{ yazi: "Tamam", sinif: "koyu", deger: true }] });
}

/* Zorunlu alanları kontrol eder; boşları kırmızı yapar. */
function zorunlulariKontrolEt(form) {
  let ilkHatali = null;
  for (const a of $$("[required]", form)) {
    if (a.closest("[hidden]")) continue;
    const bos = !String(a.value).trim();
    a.classList.toggle("hatali", bos);
    if (bos && !ilkHatali) ilkHatali = a;
  }
  if (ilkHatali) {
    ilkHatali.focus();
    throw new Error("Lütfen kırmızı işaretli alanları doldurun.");
  }
}
document.addEventListener("input", e => e.target.classList?.remove("hatali"));
document.addEventListener("change", e => e.target.classList?.remove("hatali"));
window.addEventListener("scroll", () => $(".ust").classList.toggle("golgeli", scrollY > 8), { passive: true });

/* =========================================================
   Açılır menü (sol üstteki üç çizgi)
   ========================================================= */
function menuAc() {
  const m = $("#menu");
  m.classList.add("acik");
  m.setAttribute("aria-hidden", "false");
  m.inert = false;
  $("#menuPerde").hidden = false;
  $("#menuAc").setAttribute("aria-expanded", "true");
  document.body.classList.add("menu-acik");
  ($("a.aktif", m) || $("a", m)).focus();
}
function menuKapat(odakGeri = true) {
  const m = $("#menu");
  if (!m.classList.contains("acik")) return;
  m.classList.remove("acik");
  m.setAttribute("aria-hidden", "true");
  m.inert = true;
  $("#menuPerde").hidden = true;
  $("#menuAc").setAttribute("aria-expanded", "false");
  document.body.classList.remove("menu-acik");
  if (odakGeri) $("#menuAc").focus();
}
$("#menu").inert = true;
$("#menuAc").addEventListener("click", menuAc);
$("#menuKapat").addEventListener("click", () => menuKapat());
$("#menuPerde").addEventListener("click", () => menuKapat());
$("#menu").addEventListener("click", e => { if (e.target.closest("a")) menuKapat(false); });
document.addEventListener("keydown", e => {
  if (e.key === "Escape" && $("#menu").classList.contains("acik") && $("#perde").hidden) menuKapat();
});

/* =========================================================
   Oturum (personel girişi)
   ========================================================= */
let oturum = null;           // giriş yapan kullanıcının adı ya da null
let girisSonrasi = "#/yonetim/hayvanlar";

function oturumGuncelle(kullanici) {
  oturum = kullanici;
  $("#oturumAlani").hidden = !kullanici;
  $("#oturumKullanici").textContent = kullanici || "";
  $("#yonetimAltMenu").hidden = !kullanici;
  $("#yonetimLinkYazisi").textContent = kullanici ? "Barınak yönetimi" : "Personel girişi";
}
async function oturumKontrol() {
  try {
    const o = await al("oturum");
    oturumGuncelle(o.girisYapildi ? o.kullanici : null);
  } catch {
    oturumGuncelle(null);
  }
}

$("#girisFormu").addEventListener("submit", async e => {
  e.preventDefault();
  const f = e.target;
  const hata = $("#girisHata");
  hata.hidden = true;
  const dugme = $("button[type=submit]", f);
  try {
    zorunlulariKontrolEt(f);
    dugme.disabled = true;
    const s = await gonder("giris", { kullaniciAdi: f.kullaniciAdi.value.trim(), sifre: f.sifre.value });
    oturumGuncelle(s.kullanici);
    f.reset();
    bildir(s.mesaj);
    location.hash = girisSonrasi.startsWith("#/yonetim") ? girisSonrasi : "#/yonetim/hayvanlar";
  } catch (h) {
    hata.textContent = h.message;
    hata.hidden = false;
    f.sifre.value = "";
    f.sifre.focus();
  } finally {
    dugme.disabled = false;
  }
});

$("#cikisYap").addEventListener("click", async () => {
  try { await gonder("cikis", {}); } catch { /* yine de çık */ }
  oturumGuncelle(null);
  menuKapat(false);
  bildir("Çıkış yapıldı.");
  location.hash = "#/";
});

/* =========================================================
   Sayfa yönlendirme (#/sahiplen, #/yonetim/mama ...)
   ========================================================= */
async function yonlendir() {
  const parca = location.hash.replace(/^#\/?/, "").split("/");
  let ana = parca[0] || "";

  if (ana === "yonetim" && !oturum) {
    await oturumKontrol();
    if (!oturum) {
      girisSonrasi = location.hash;
      location.hash = "#/giris";
      return;
    }
  }
  if (ana === "giris" && oturum) {
    location.hash = "#/yonetim/hayvanlar";
    return;
  }

  $$(".gorunum").forEach(g => (g.hidden = true));
  const menuYolu = ana === "giris" ? "yonetim" : ana;
  $$("#menu a[data-yol]").forEach(a => a.classList.toggle("aktif", a.dataset.yol === menuYolu));
  $$(".ust-linkler a").forEach(a => a.classList.toggle("aktif", a.getAttribute("href") === "#/" + ana));
  $$("#menu a[data-sekme-link]").forEach(a => a.classList.toggle("aktif", ana === "yonetim" && a.dataset.sekmeLink === (parca[1] || "hayvanlar")));
  $("#ustBaslik").textContent = SAYFA_ADI[ana] || "";
  menuKapat(false);

  if (ana === "sahiplen") {
    $("#sahiplen").hidden = false;
    if (sahiplen.adim !== 2) sahiplenBasla();
    window.scrollTo(0, 0);
  } else if (ana === "ilan-ver") {
    $("#ilanver").hidden = false;
    window.scrollTo(0, 0);
    ilanVerAc().catch(h => bildir(h.message, true));
  } else if (ana === "ziyaret") {
    $("#ziyaret").hidden = false;
    window.scrollTo(0, 0);
    ziyaretYukle().catch(h => bildir(h.message, true));
  } else if (ana === "iade") {
    $("#iade").hidden = false;
    window.scrollTo(0, 0);
    $("#iadeFormu").cip.focus();
  } else if (ana === "yonetim") {
    $("#yonetim").hidden = false;
    sekmeAc(parca[1] || "hayvanlar");
    window.scrollTo(0, 0);
  } else if (ana === "giris") {
    $("#giris").hidden = false;
    window.scrollTo(0, 0);
    $("#girisFormu").kullaniciAdi.focus();
  } else {
    $("#anasayfa").hidden = false;
    vitrinYukle();
    if (ana === "hakkimizda" || ana === "iletisim") $("#" + ana).scrollIntoView();
    else window.scrollTo(0, 0);
  }
}

/* =========================================================
   ANA SAYFA
   ========================================================= */
let vitrinCizildi = false;
async function vitrinYukle() {
  if (!vitrinCizildi) {
    $("#sokak").innerHTML = TURLER.map(([k, a]) =>
      `<div class="ev" style="background:var(--${k})"><span class="kapi-no" data-tur="${k}"></span><img src="${SILUET[k]}" alt="${a}"></div>`).join("");
    vitrinCizildi = true;
  }
  try {
    const v = await al("vitrin");
    for (const [k] of TURLER) {
      const n = v.turler[k] || 0;
      const etiket = $(`.kapi-no[data-tur="${k}"]`);
      etiket.textContent = n;
      etiket.title = `${n} ${TUR_ADI[k].toLocaleLowerCase("tr")}`;
    }
    $("#vitrinYazisi").textContent = v.hayvanSayisi
      ? `Şu an ${v.hayvanSayisi} dostumuz yeni yuvasını bekliyor${v.ilanSayisi ? `, ${v.ilanSayisi} dostumuz da bağımsız ilanda` : ""}.`
      : "Şu an barınakta bekleyen hayvan yok.";
    $("#vitrinKisa").textContent = v.hayvanSayisi ? `${v.hayvanSayisi} dost yuva bekliyor` : "PatiNest Hayvan Barınağı";
    $("#sahiplendirmeSayaci").textContent = v.sahiplendirmeSayisi
      ? `Bugüne kadar ${v.sahiplendirmeSayisi} dostumuz PatiNest aracılığıyla yuvasına kavuştu.`
      : "";
  } catch {
    $("#vitrinYazisi").textContent = "";
  }
}

/* =========================================================
   ORTAK HAYVAN ALANLARI (personel formu + hayvanımı sahiplendir formu)
   ========================================================= */
/**
 * Formdaki [data-hayvan-alanlari] yerine ortak alanları koyar; türe özel alanları ve
 * cins listesini seçilen türe göre gösterir. h verilirse alanları doldurur (düzenleme).
 */
function hayvanAlanlariKur(form, h) {
  // İlk kurulumda yer tutucu, yeniden kurulumda eski alanlar değiştirilir
  const yer = $("[data-hayvan-alanlari]", form) || $(".hayvan-alanlari", form);
  yer.replaceWith($("#hayvanAlanSablonu").content.firstElementChild.cloneNode(true));
  form.tur.innerHTML = TURLER.map(([k, a]) => `<option value="${k}">${a}</option>`).join("");
  if (h) {
    for (const ad of ["tur", "ad", "yas", "yasAy", "cinsiyet", "kilo", "saglikDurumu", "gunlukIlgiSaati", "cocukUyumu"]) {
      if (h[ad] != null) form.elements[ad].value = h[ad];
    }
    if (h.boyut) form.boyut.value = h.boyut;
    if (h.kaplumbagaTuru) form.kaplumbagaTuru.value = h.kaplumbagaTuru;
    form.elleTutulmayaAlismis.checked = !!h.elleTutulmayaAlismis;
    form.kisirlastirildi.checked = !!h.kisirlastirildi;
    form.tur.disabled = true; // tür sonradan değiştirilemez
  }
  const turaGoreGoster = () => {
    $$(".tur-ozel", form).forEach(l => (l.hidden = l.dataset.tur !== form.tur.value));
    $(".kisir-secenek", form).hidden = !KISIR_TURLER.includes(form.tur.value);
    // Kaplumbağada kara ve su türlerinin cinsleri ayrıdır
    const anahtar = form.tur.value === "KAPLUMBAGA" ? `KAPLUMBAGA_${form.kaplumbagaTuru.value}` : form.tur.value;
    const cinsler = [...(cinsListesi[anahtar] || [])];
    const secili = form.cins.value || h?.cins || "";
    // Eski bir kayıtta listede olmayan cins varsa, değiştirilmeden kalabilsin diye eklenir
    if (h?.cins && !cinsler.includes(h.cins) && anahtar === (h.tur === "KAPLUMBAGA" ? `KAPLUMBAGA_${h.kaplumbagaTuru}` : h.tur)) {
      cinsler.push(h.cins);
    }
    form.cins.innerHTML = `<option value="">Cins seçin</option>` +
      cinsler.map(c => `<option value="${esc(c)}">${esc(c)}</option>`).join("");
    if (cinsler.includes(secili)) form.cins.value = secili;
  };
  form.tur.addEventListener("change", turaGoreGoster);
  form.kaplumbagaTuru.addEventListener("change", turaGoreGoster);
  turaGoreGoster();
}

function hayvanAlanVerisi(form) {
  const v = {};
  for (const ad of ["tur", "ad", "cins", "yas", "yasAy", "cinsiyet", "kilo", "gunlukIlgiSaati", "cocukUyumu",
    "boyut", "kaplumbagaTuru", "saglikDurumu"]) {
    v[ad] = String(form.elements[ad].value).trim();
  }
  v.elleTutulmayaAlismis = form.elleTutulmayaAlismis.checked;
  v.kisirlastirildi = KISIR_TURLER.includes(v.tur) && form.kisirlastirildi.checked;
  return v;
}

/* =========================================================
   SAHİPLENME
   ========================================================= */
const sahiplen = { adim: 0, basvuru: null, oneriler: [], filtre: new Set(), kaynak: "hepsi" };

function turSecimiKur(kap) {
  kap.innerHTML =
    `<label class="secenek"><input type="checkbox" data-bos checked> ${esc(kap.dataset.bos)}</label>` +
    TURLER.map(([k, a]) => `<label class="secenek"><input type="checkbox" value="${k}"> ${a}</label>`).join("");
  if (kap.dataset.kuruldu) return;
  kap.dataset.kuruldu = "1";
  // "Yok"/"Fark etmez" ile türler birlikte seçilemez
  kap.addEventListener("change", e => {
    const bosKutu = $("[data-bos]", kap);
    const turKutulari = $$("input[value]", kap);
    if (e.target === bosKutu) {
      if (bosKutu.checked) turKutulari.forEach(k => (k.checked = false));
      else if (!turKutulari.some(k => k.checked)) bosKutu.checked = true;
    } else {
      bosKutu.checked = !turKutulari.some(k => k.checked);
    }
  });
}
const turSecimiDegeri = grup => $$(`[data-grup="${grup}"] input[value]:checked`).map(k => k.value).join(",");

function adimGoster(n) {
  sahiplen.adim = n;
  $$("#sahiplen .adim-icerik").forEach(a => (a.hidden = Number(a.dataset.adim) !== n));
  $$("#sahiplen .adimlar li").forEach(li => {
    const a = Number(li.dataset.adim);
    li.classList.toggle("aktif", a === n);
    li.classList.toggle("bitti", a < n);
  });
  window.scrollTo(0, 0);
}

function sahiplenBasla() {
  if (sahiplen.adim === 3 || sahiplen.adim === 0) {
    const f = $("#basvuruFormu");
    f.reset();
    f.evdekiKisiSayisi.disabled = false;
    $$(".tur-secimi", f).forEach(turSecimiKur);
  }
  adimGoster(1);
}

function basvuruVerisi() {
  const f = $("#basvuruFormu");
  return {
    ad: f.ad.value.trim(),
    soyad: f.soyad.value.trim(),
    yas: f.yas.value,
    cinsiyet: f.cinsiyet.value,
    telefon: f.telefon.value.trim(),
    adres: f.adres.value.trim(),
    evdekiKisiSayisi: f.evdekiKisiSayisi.value,
    yasamAlani: f.yasamAlani.value,
    bosVakit: f.bosVakit.value,
    cocukVar: f.cocukVar.checked,
    evdeBaskaHayvan: f.evdeBaskaHayvan.checked,
    yalnizYasiyor: f.yalnizYasiyor.checked,
    tecrube: f.tecrube.value,
    alerji: turSecimiDegeri("alerji"),
    istenenTurler: turSecimiDegeri("istenenTurler"),
  };
}

// "Yalnız yaşıyor" ile "Küçük çocuk var" birlikte seçilemez; yalnız yaşayanın evinde 1 kişi vardır
$("#bireyler").addEventListener("change", e => {
  const f = $("#basvuruFormu");
  if (e.target === f.yalnizYasiyor && f.yalnizYasiyor.checked) f.cocukVar.checked = false;
  if (e.target === f.cocukVar && f.cocukVar.checked) f.yalnizYasiyor.checked = false;
  yalnizDurumu();
});
function yalnizDurumu() {
  const f = $("#basvuruFormu");
  if (f.yalnizYasiyor.checked) f.evdekiKisiSayisi.value = 1;
  else if (f.cocukVar.checked && Number(f.evdekiKisiSayisi.value) < 2) f.evdekiKisiSayisi.value = 2;
  f.evdekiKisiSayisi.disabled = f.yalnizYasiyor.checked;
}

$("#basvuruFormu").addEventListener("submit", async e => {
  e.preventDefault();
  const f = e.target;
  const dugme = $("button[type=submit]", f);
  try {
    zorunlulariKontrolEt(f);
    if (!f.cinsiyet.value) throw new Error("Lütfen cinsiyet seçin.");
    if (!f.yasamAlani.value) throw new Error("Lütfen yaşam alanınızı seçin.");
    if (!f.bosVakit.value) throw new Error("Lütfen günlük ayırabileceğiniz süreyi seçin.");
    if (!f.tecrube.value) throw new Error("Lütfen tecrübenizi seçin.");
    if (Number(f.yas.value) < 18) {
      f.yas.classList.add("hatali");
      throw new Error("Sahiplenmek için 18 yaşından büyük olmalısınız.");
    }
    dugme.disabled = true;
    const veri = basvuruVerisi();
    sahiplen.basvuru = veri;
    sahiplen.oneriler = await gonder("oneriler", veri);
    sahiplen.filtre = new Set(veri.istenenTurler ? veri.istenenTurler.split(",") : []);
    sahiplen.kaynak = "hepsi";
    filtreCiz();
    oneriListesiCiz();
    adimGoster(2);
  } catch (h) {
    bildir(h.message, true);
  } finally {
    dugme.disabled = false;
  }
});
$("#formaDon").addEventListener("click", () => adimGoster(1));

const kaynagaUyan = () => sahiplen.oneriler.filter(h => sahiplen.kaynak === "hepsi" || h.kaynak === sahiplen.kaynak);

function filtreCiz() {
  const k = sahiplen.kaynak;
  const kaynakSay = kod => sahiplen.oneriler.filter(h => h.kaynak === kod).length;
  $("#kaynakFiltresi").innerHTML = [
    ["hepsi", `Tümü (${sahiplen.oneriler.length})`],
    ["BARINAK", `Barınaktakiler (${kaynakSay("BARINAK")})`],
    ["ILAN", `Bağımsız ilanlar (${kaynakSay("ILAN")})`],
  ].map(([kod, yazi]) => `<button type="button" data-kaynak="${kod}" class="${k === kod ? "secili" : ""}" aria-pressed="${k === kod}">${yazi}</button>`).join("");

  const liste = kaynagaUyan();
  const say = tur => liste.filter(h => h.tur === tur).length;
  const f = sahiplen.filtre;
  $("#turFiltresi").innerHTML =
    `<button type="button" data-tur="" class="${f.size ? "" : "secili"}" aria-pressed="${!f.size}">Tüm türler (${liste.length})</button>` +
    TURLER.map(([kod, a]) =>
      `<button type="button" data-tur="${kod}" class="${f.has(kod) ? "secili" : ""}" aria-pressed="${f.has(kod)}">${a} (${say(kod)})</button>`).join("");
}
$("#kaynakFiltresi").addEventListener("click", e => {
  const b = e.target.closest("button");
  if (!b) return;
  sahiplen.kaynak = b.dataset.kaynak;
  filtreCiz();
  oneriListesiCiz();
});
$("#turFiltresi").addEventListener("click", e => {
  const b = e.target.closest("button");
  if (!b) return;
  const tur = b.dataset.tur;
  if (!tur) sahiplen.filtre.clear();
  else if (sahiplen.filtre.has(tur)) sahiplen.filtre.delete(tur);
  else sahiplen.filtre.add(tur);
  filtreCiz();
  oneriListesiCiz();
});

function oneriKarti(h) {
  const puanSinif = h.puan >= 70 ? "" : h.puan >= 50 ? "orta" : "dusuk";
  const ozel = hayvanOzelligi(h);
  const ilan = h.kaynak === "ILAN";
  const nedenler = h.nedenler.length
    ? `<ul class="nedenler">${h.nedenler.map(n => `<li>${esc(n)}</li>`).join("")}</ul>`
    : `<ul class="nedenler temiz"><li>Size çok uygun</li></ul>`;
  return `
  <article class="hayvan-karti ${h.onerilen ? "" : "gri"}">
    <div class="yuva-kap">
      ${yuva(h, "yuva", h.turAdi)}
      ${ilan ? `<span class="kaynak-rozeti">Bağımsız ilan</span>` : ""}
    </div>
    <div class="puan ${puanSinif}" title="Uygunluk puanı"><div>${h.puan}<small>puan</small></div></div>
    <div class="govde">
      <h3>${esc(h.ad)}</h3>
      <div class="etiketler">
        <span class="etiket">${esc(h.turAdi)}</span>
        <span class="etiket">${esc(h.cins)}</span>
        <span class="etiket">${yasYaz(h.yas, h.yasAy)}</span>
        <span class="etiket">${CINSIYET_ADI[h.cinsiyet] || ""}</span>
        ${ozel ? `<span class="etiket">${esc(ozel)}</span>` : ""}
        ${h.kisirlastirildi ? `<span class="etiket">Kısırlaştırılmış</span>` : ""}
      </div>
      ${nedenler}
      ${ilan ? `<p class="ilan-sahibi">İlan sahibi: <b>${esc(h.sahipKisaAd)}</b>${h.aciklama ? `<span>“${esc(h.aciklama)}”</span>` : ""}</p>` : ""}
      <p class="bakim">${esc(h.bakimBilgisi)}</p>
      <button type="button" class="dugme ${h.onerilen ? "birincil" : "bos"}" data-sahiplen="${h.anahtar}" aria-label="${esc(h.ad)} adlı dostu sahiplen">Sahiplen</button>
    </div>
  </article>`;
}

function oneriListesiCiz() {
  const f = sahiplen.filtre;
  const gorunen = kaynagaUyan().filter(h => !f.size || f.has(h.tur));
  const onerilen = gorunen.filter(h => h.onerilen);
  const gri = gorunen.filter(h => !h.onerilen);
  let html = "";
  if (!gorunen.length) {
    html = `<div class="bos-durum"><p>Bu seçimde hayvan yok. Yukarıdan başka bir tür ya da kaynak seçin.</p></div>`;
  } else {
    html += onerilen.length
      ? `<div class="hayvan-izgara">${onerilen.map(oneriKarti).join("")}</div>`
      : `<div class="bos-durum"><p>Bu seçimde size önerilen hayvan yok. Aşağıdakileri yine de seçebilirsiniz.</p></div>`;
    if (gri.length) {
      html += `<h2 class="bolum-basligi">Size önerilmeyenler (${gri.length})</h2>
               <div class="hayvan-izgara">${gri.map(oneriKarti).join("")}</div>`;
    }
  }
  $("#oneriListesi").innerHTML = html;
}

$("#oneriListesi").addEventListener("click", async e => {
  const b = e.target.closest("[data-sahiplen]");
  if (!b) return;
  const h = sahiplen.oneriler.find(x => x.anahtar === b.dataset.sahiplen);
  const ilan = h.kaynak === "ILAN";
  const ilanNotu = ilan
    ? `<p class="soluk">Bu dostumuz barınakta değil, sahibinin evinde. Sahiplenince belgenizde ilan sahibinin iletişim bilgileri yazar.</p>`
    : "";
  let html, evet;
  if (!h.onerilen) {
    html = `<p><b>${esc(h.ad)}</b> size önerilmiyor. Nedenleri:</p>
            <div class="uyari-kutusu"><ul>${h.nedenler.map(n => `<li>${esc(n)}</li>`).join("")}</ul></div>
            ${ilanNotu}<p>Yine de sahiplenmek istiyor musunuz?</p>`;
    evet = "Evet, sahiplen";
  } else {
    html = `<p><b>${esc(h.ad)}</b> (${esc(h.turAdi)}, ${esc(h.cins)}) adlı dostumuzu sahiplenmek üzeresiniz.</p>
            ${ilanNotu}<p class="soluk">${esc(h.bakimBilgisi)}</p><p>Onaylıyor musunuz?</p>`;
    evet = "Sahiplen";
  }
  if (!(await onayla("Sahiplendirme onayı", html, evet))) return;
  try {
    const kimlik = ilan ? { ilanId: h.ilanId } : { hayvanId: h.id };
    const s = await gonder("sahiplen", { ...sahiplen.basvuru, ...kimlik });
    sonucGoster(h, s.belge);
  } catch (hata) {
    bildir(hata.message, true);
  }
});

function sonucGoster(h, belge) {
  const ilan = belge.kaynak === "ILAN" && belge.oncekiSahip;
  $("#sonucIcerik").innerHTML = `
    ${yuva(h)}
    <h1>${esc(h.ad)} artık sizinle.</h1>
    <p class="soluk">Sahiplendirme kaydınız oluşturuldu. Belge numaranız: <b>${belge.id}</b></p>
    <div class="cip-kutusu">
      <span>Çip numarası</span>
      <b>${cipYaz(belge.hayvan.cipNo)}</b>
      <small>Bu numarayı saklayın. ${tarihYaz(belge.sonIadeGunu)} tarihine kadar menüdeki "İade et" bölümünden bu numarayla iade edebilirsiniz.</small>
    </div>
    ${ilan ? `<div class="uyari-kutusu">Dostunuzu teslim almak için ilan sahibiyle görüşün: <b>${esc(ilan.ad)} ${esc(ilan.soyad)}</b>, telefon <b>${esc(ilan.telefon)}</b>.</div>` : ""}
    <p class="soluk">${esc(h.bakimBilgisi)}</p>
    <div class="dugmeler">
      <button type="button" class="dugme birincil" id="sonucBelge">Belgeyi yazdır</button>
      <a class="dugme bos" href="#/">Ana sayfaya dön</a>
    </div>`;
  $("#sonucBelge").onclick = () => yazdir("Sahiplendirme belgesi", Promise.resolve(belgeHtml(belge)));
  adimGoster(3);
}

/* =========================================================
   HAYVANIMI SAHİPLENDİR (teslim / bağımsız ilan)
   ========================================================= */
let ilanFormuKuruldu = false;
async function ilanVerAc() {
  await cinsleriYukle();
  if (!ilanFormuKuruldu) {
    hayvanAlanlariKur($("#ilanFormu"), null);
    ilanFormuKuruldu = true;
  }
}

$("#ilanFormu").addEventListener("submit", async e => {
  e.preventDefault();
  const f = e.target;
  const dugme = $("button[type=submit]", f);
  try {
    zorunlulariKontrolEt(f);
    dugme.disabled = true;
    const veri = {
      tip: f.tip.value,
      sahipAd: f.sahipAd.value.trim(), sahipSoyad: f.sahipSoyad.value.trim(),
      sahipTelefon: f.sahipTelefon.value.trim(), sahipAdres: f.sahipAdres.value.trim(),
      aciklama: f.aciklama.value.trim(),
      cip: sadeceRakam(f.cip.value),
      ...hayvanAlanVerisi(f),
    };
    if (veri.cip && veri.cip.length !== 11) {
      f.cip.classList.add("hatali");
      f.cip.focus();
      throw new Error("Çip numarası 11 rakamdan oluşmalı. Çipi yoksa boş bırakın.");
    }
    const s = await gonder("ilan/gonder", veri);
    const teslim = veri.tip === "TESLIM";
    $("#ilanSonuc").innerHTML = `
      ${yuva(veri)}
      <h1>İsteğiniz alındı.</h1>
      <p>${esc(s.mesaj)}</p>
      <div class="cip-kutusu"><span>${veri.cip ? "Çip numarası" : "Hayvanınıza verilen çip numarası"}</span><b>${cipYaz(s.cipNo)}</b>
        <small>Bu numarayı saklayın. Bu numara ve telefonunuzla aşağıdan isteğinizin durumuna bakabilirsiniz.</small></div>
      <p class="soluk">${teslim
        ? `${esc(veri.ad)} onaydan sonra barınağımıza bu çip numarasıyla kaydedilir.`
        : `${esc(veri.ad)} için ilan onaylanınca sahiplenme listesinde "Bağımsız ilan" olarak görünür; biri sahiplenince kapanır.`}</p>
      <div class="dugmeler"><button type="button" class="dugme bos" id="yeniIlan">Yeni istek gönder</button>
        <a class="dugme birincil" href="#/">Ana sayfaya dön</a></div>`;
    f.hidden = true;
    $("#ilanSonuc").hidden = false;
    $("#ilanDurumFormu").cip.value = cipYaz(s.cipNo);
    $("#ilanDurumFormu").telefon.value = veri.sahipTelefon;
    $("#yeniIlan").onclick = () => {
      f.reset();
      hayvanAlanlariKur(f, null);
      f.hidden = false;
      $("#ilanSonuc").hidden = true;
      window.scrollTo(0, 0);
    };
    window.scrollTo(0, 0);
  } catch (h) {
    bildir(h.message, true);
  } finally {
    dugme.disabled = false;
  }
});

const ILAN_DURUM_SINIF = { BEKLIYOR: "sari", YAYINDA: "yesil", KABUL_EDILDI: "yesil", REDDEDILDI: "gri", SAHIPLENDIRILDI: "koyu" };
$("#ilanDurumFormu").addEventListener("submit", async e => {
  e.preventDefault();
  const f = e.target;
  const cevap = $("#ilanDurumCevap");
  try {
    zorunlulariKontrolEt(f);
    const d = await al("ilan/durum", { cip: sadeceRakam(f.cip.value), telefon: f.telefon.value.trim() });
    cevap.innerHTML = `<b>${esc(d.hayvanAd)}</b> için ${d.tip === "TESLIM" ? "teslim isteği" : "ilan"} (${tarihYaz(d.tarih)}):
      <span class="durum ${ILAN_DURUM_SINIF[d.durum]}">${esc(d.durumAdi)}</span>`;
    cevap.hidden = false;
  } catch (h) {
    cevap.hidden = true;
    bildir(h.message, true);
  }
});

/* =========================================================
   ZİYARET ET
   ========================================================= */
const ziyaret = { liste: [], filtre: "" };

async function ziyaretYukle() {
  ziyaret.liste = await al("ziyaret/hayvanlar");
  ziyaretCiz();
}
function ziyaretCiz() {
  const say = t => ziyaret.liste.filter(h => h.tur === t).length;
  $("#ziyaretFiltresi").innerHTML =
    `<button type="button" data-tur="" class="${ziyaret.filtre ? "" : "secili"}">Tümü (${ziyaret.liste.length})</button>` +
    TURLER.filter(([k]) => say(k)).map(([k, a]) =>
      `<button type="button" data-tur="${k}" class="${ziyaret.filtre === k ? "secili" : ""}">${a} (${say(k)})</button>`).join("");
  const liste = ziyaret.liste.filter(h => !ziyaret.filtre || h.tur === ziyaret.filtre);
  $("#ziyaretListesi").innerHTML = liste.length ? liste.map(h => `
    <article class="hayvan-karti ziyaret-karti ${h.ziyaretAcik ? "" : "gri"}">
      <div class="yuva-kap">${yuva(h, "yuva", h.turAdi)}
        ${h.ziyaretAcik ? "" : `<span class="kaynak-rozeti kirmizi">Yüksek Stres - Ziyarete Kapalı</span>`}</div>
      <div class="govde">
        <h3>${esc(h.ad)}</h3>
        <div class="etiketler">
          <span class="etiket">${esc(h.turAdi)}</span><span class="etiket">${esc(h.cins)}</span>
          <span class="etiket">${yasYaz(h.yas, h.yasAy)}</span><span class="etiket">${CINSIYET_ADI[h.cinsiyet] || ""}</span>
        </div>
        <div class="stres-satiri"><span>Stres</span>${stresCubugu(h.stres)}<b>${h.stres}</b></div>
        <button type="button" class="dugme ${h.ziyaretAcik ? "koyu" : "bos"}" data-ziyaret="${h.id}" ${h.ziyaretAcik ? "" : "disabled"}>
          ${h.ziyaretAcik ? "Ziyaret et" : "Şu an ziyarete kapalı"}</button>
      </div>
    </article>`).join("") : `<div class="bos-durum">Bu seçimde barınakta hayvan yok.</div>`;
}
$("#ziyaretFiltresi").addEventListener("click", e => {
  const b = e.target.closest("button");
  if (!b) return;
  ziyaret.filtre = b.dataset.tur;
  ziyaretCiz();
});
$("#ziyaretListesi").addEventListener("click", e => {
  const b = e.target.closest("[data-ziyaret]");
  if (b) ziyaretFormuAc(ziyaret.liste.find(h => h.id === Number(b.dataset.ziyaret)));
});

function ziyaretFormuAc(h) {
  const form = document.createElement("form");
  form.className = "hayvan-formu";
  form.noValidate = true;
  const ilkGun = (() => {
    // Bugünün saatleri geçtiyse yarından başla; pazartesi kapalı
    let g = new Date().getHours() >= 17 ? gunEkle(bugun(), 1) : bugun();
    if (gunAdi(g) === "Pazartesi") g = gunEkle(g, 1);
    return g;
  })();
  form.innerHTML = `
    <div class="ziyaret-ozet">${yuva(h, "mini-yuva")}<div><b>${esc(h.ad)}</b><span class="ikincil-satir">${esc(h.turAdi)}, ${esc(h.cins)}. Stres ${h.stres}/100</span></div></div>
    <div class="izgara uc">
      <label>Ad<input name="ad" required maxlength="50" autocomplete="given-name"></label>
      <label>Soyad<input name="soyad" required maxlength="50" autocomplete="family-name"></label>
      <label>Telefon<input name="telefon" required maxlength="15" inputmode="tel" autocomplete="tel" placeholder="05xx xxx xx xx"></label>
      <label>Tarih<input name="tarih" type="date" required min="${bugun()}" max="${gunEkle(bugun(), 14)}" value="${ilkGun}"></label>
      <label>Saat<select name="saat" required></select></label>
    </div>
    <p class="yer-bilgi soluk" id="saatBilgi"></p>`;
  const saatleriGetir = async () => {
    const bilgi = $("#saatBilgi", form);
    form.saat.innerHTML = "";
    if (!form.tarih.value) return;
    try {
      const s = await al("ziyaret/saatler", { hayvanId: h.id, tarih: form.tarih.value });
      form.saat.innerHTML = s.saatler.map(t => `<option>${t}</option>`).join("");
      form.saat.disabled = !s.saatler.length;
      bilgi.classList.toggle("hata", !s.saatler.length);
      bilgi.textContent = !s.gunAcik ? "Barınak pazartesi günleri ziyarete kapalıdır. Başka bir gün seçin."
        : !s.saatler.length ? "Bu gün için boş saat kalmadı. Başka bir gün seçin."
        : `${gunAdi(form.tarih.value)} günü ${s.saatler.length} boş saat var. Her ziyaret 1 saat sürer.`;
    } catch (hata) {
      bilgi.textContent = hata.message;
    }
  };
  form.tarih.addEventListener("change", saatleriGetir);
  saatleriGetir();
  pencere({
    baslik: `${h.ad} için ziyaret randevusu`,
    icerik: form,
    dugmeler: [
      { yazi: "Vazgeç", deger: false },
      {
        yazi: "Randevu al", sinif: "birincil",
        tik: async () => {
          zorunlulariKontrolEt(form);
          const veri = Object.fromEntries(new FormData(form));
          const s = await gonder("ziyaret/al", { ...veri, hayvanId: h.id });
          bildir(s.mesaj);
          ziyaretYukle().catch(() => {});
        },
      },
    ],
  });
}

/* =========================================================
   İADE ET
   ========================================================= */
$("#iadeFormu").addEventListener("submit", async e => {
  e.preventDefault();
  const f = e.target;
  const kutu = $("#iadeSonuc");
  try {
    zorunlulariKontrolEt(f);
    const cip = f.cip.value.replace(/\D/g, "");
    const s = await al("iade/sorgula", { cip });
    const barinak = s.kaynak === "BARINAK";
    kutu.innerHTML = `
      <div class="iade-hayvan">${yuva(s.hayvan, "mini-yuva buyuk-mini")}
        <div><h2>${esc(s.hayvan.ad)}</h2><span class="ikincil-satir">${esc(s.hayvan.turAdi)}, ${esc(s.hayvan.cins)}</span></div></div>
      <dl class="bilgi-listesi">
        <dt>Sahiplenme tarihi</dt><dd>${tarihYaz(s.tarih)}</dd>
        <dt>Son iade günü</dt><dd>${tarihYaz(s.sonIadeGunu)}</dd>
        <dt>Nereye döner?</dt><dd>${barinak ? "PatiNest barınağına" : "Eski sahibine (bağımsız ilan)"}</dd>
      </dl>
      ${s.engel ? `<div class="uyari-kutusu">${esc(s.engel)}</div>` : `
        <form id="iadeOnayFormu" novalidate>
          <label>İade nedeni (isteğe bağlı)<textarea name="neden" maxlength="255" rows="3" placeholder="Bize nedenini anlatırsanız sonraki eşleştirmeleri iyileştiririz."></textarea></label>
          <button type="submit" class="dugme tehlike">İade et</button>
        </form>`}`;
    kutu.hidden = false;
    const onayFormu = $("#iadeOnayFormu");
    if (onayFormu) {
      onayFormu.addEventListener("submit", async ev => {
        ev.preventDefault();
        if (!(await onayla("İade onayı", `<p><b>${esc(s.hayvan.ad)}</b> ${barinak ? "barınağa" : "eski sahibine"} iade edilecek. Bu işlem geri alınamaz.</p>`, "İade et", "tehlike"))) return;
        try {
          const r = await gonder("iade", { cip, neden: onayFormu.neden.value.trim() });
          kutu.innerHTML = `<div class="iade-tamam">${yuva(s.hayvan, "mini-yuva buyuk-mini")}<div><h2>İade alındı</h2><p>${esc(r.mesaj)}</p></div></div>`;
          f.reset();
        } catch (h) {
          bildir(h.message, true);
        }
      });
    }
  } catch (h) {
    kutu.hidden = true;
    bildir(h.message, true);
  }
});

/* =========================================================
   YÖNETİM
   ========================================================= */
const sekmeYukleyiciler = {
  hayvanlar: hayvanlariYukle,
  istekler: istekleriYukle,
  bakim: bakimYukle,
  kisirlastirma: kisirlastirmaYukle,
  ziyaretler: ziyaretleriYukle,
  mama: mamaYukle,
  asilar: asilariYukle,
  yerlestirme: yerleriYukle,
  yazdirma: sahiplendirmeleriYukle,
};

function sekmeAc(ad) {
  if (!sekmeYukleyiciler[ad]) ad = "hayvanlar";
  $$(".sekmeler a").forEach(a => {
    a.classList.toggle("aktif", a.dataset.sekme === ad);
    if (a.dataset.sekme === ad) a.setAttribute("aria-current", "page"); else a.removeAttribute("aria-current");
  });
  $$(".sekme-icerik").forEach(s => (s.hidden = s.dataset.sekme !== ad));
  $(".sekmeler a.aktif")?.scrollIntoView({ block: "nearest", inline: "nearest" });
  ozetYukle();
  sekmeYukleyiciler[ad]().catch(h => bildir(h.message, true));
}

function menuSayaci(sec, n) {
  const s = $(sec);
  s.hidden = !n;
  s.textContent = n;
}

async function ozetYukle() {
  try {
    const o = await al("ozet");
    const kart = (deger, yazi, uyari, link) =>
      `<a class="ozet-karti ${uyari ? "uyari" : ""}" href="${link}"><b>${deger}</b><span>${yazi}</span></a>`;
    $("#ozet").innerHTML =
      kart(o.hayvanSayisi, "Barınaktaki hayvan", false, "#/yonetim/hayvanlar") +
      kart(o.bosYer, `Boş yer, ${o.yerSayisi} barınma yerinde`, o.bosYer === 0, "#/yonetim/yerlestirme") +
      kart(o.bekleyenIstek, "Onay bekleyen istek", o.bekleyenIstek > 0, "#/yonetim/istekler") +
      kart(o.bakimBekleyen, "Bakım bekliyor", o.bakimBekleyen > 0, "#/yonetim/bakim") +
      kart(o.kisirlastirmaZamani, "Kısırlaştırma zamanı gelen", o.kisirlastirmaZamani > 0, "#/yonetim/kisirlastirma") +
      kart(o.yuksekStres, "Yüksek stres, ziyarete kapalı", o.yuksekStres > 0, "#/yonetim/ziyaretler") +
      kart(o.mamaUyari, "Mama uyarısı", o.mamaUyari > 0, "#/yonetim/mama") +
      kart(o.asiUyari, "Geciken veya yaklaşan aşı", o.asiUyari > 0, "#/yonetim/asilar") +
      kart(o.sahiplendirmeSayisi, "Sahiplendirme", false, "#/yonetim/yazdirma");
    menuSayaci("#menuIstekSayaci", o.bekleyenIstek);
    menuSayaci("#menuBakimSayaci", o.bakimBekleyen);
  } catch {
    $("#ozet").innerHTML = "";
  }
}

/* ---------------- Hayvanlar ---------------- */
let hayvanlar = [];

async function hayvanlariYukle() {
  hayvanlar = await al("hayvanlar", { ara: $("#hayvanAra").value });
  const tb = $("#hayvanTablosu");
  if (!hayvanlar.length) {
    tb.innerHTML = `<tr><td colspan="10" class="bos-satir">${$("#hayvanAra").value
      ? "Aramaya uyan hayvan yok."
      : "Henüz hayvan yok. Eklemek için “Yeni hayvan ekle” düğmesini kullanın."}</td></tr>`;
    return;
  }
  tb.innerHTML = hayvanlar.map(h => {
    const ozel = hayvanOzelligi(h);
    return `<tr>
      <td>${yuva(h, "mini-yuva")}</td>
      <td><b>${esc(h.ad)}</b><span class="ikincil-satir cip">${cipYaz(h.cipNo)}</span>${h.saglikDurumu ? `<span class="ikincil-satir">${esc(h.saglikDurumu)}</span>` : ""}</td>
      <td>${esc(h.turAdi)}${ozel ? ` <span class="soluk">(${esc(ozel)})</span>` : ""}<span class="ikincil-satir">${esc(h.cins)}</span></td>
      <td>${yasYaz(h.yas, h.yasAy)}</td>
      <td>${CINSIYET_ADI[h.cinsiyet] || ""}</td>
      <td>${sayi(h.kilo, 2)} kg</td>
      <td>${h.gunlukIlgiSaati} sa</td>
      <td>${h.cocukUyumu}/10</td>
      <td>${h.barinmaYeri ? esc(h.barinmaYeri) : `<span class="durum kirmizi">Yeri yok</span>`}</td>
      <td class="islemler">
        <button type="button" class="metin-dugme" data-duzenle="${h.id}">Düzenle</button>
        <button type="button" class="metin-dugme sil" data-sil="${h.id}">Sil</button>
      </td>
    </tr>`;
  }).join("");
}

$("#hayvanAra").addEventListener("input", geciktir(() => hayvanlariYukle().catch(h => bildir(h.message, true))));
$("#yeniHayvan").addEventListener("click", () => hayvanFormuAc(null));
$("#hayvanTablosu").addEventListener("click", async e => {
  const duzenle = e.target.closest("[data-duzenle]");
  const sil = e.target.closest("[data-sil]");
  if (duzenle) {
    hayvanFormuAc(hayvanlar.find(h => h.id === Number(duzenle.dataset.duzenle)));
  } else if (sil) {
    const h = hayvanlar.find(x => x.id === Number(sil.dataset.sil));
    const tamam = await onayla("Hayvanı sil",
      `<p><b>${esc(h.ad)}</b> kaydı, aşı, bakım ve ziyaret geçmişi silinecek. Bu işlem geri alınamaz.</p>`, "Hayvanı sil", "tehlike");
    if (!tamam) return;
    try {
      const s = await gonder("hayvan/sil", { id: h.id });
      bildir(s.mesaj);
      hayvanlariYukle();
      ozetYukle();
    } catch (hata) {
      bildir(hata.message, true);
    }
  }
});

async function hayvanFormuAc(h) {
  try {
    await cinsleriYukle();
  } catch (hata) {
    return bildir(hata.message, true);
  }
  const form = $("#hayvanFormSablonu").content.firstElementChild.cloneNode(true);
  hayvanAlanlariKur(form, h);
  form.gelisTarihi.value = h?.gelisTarihi || bugun();
  form.gelisTarihi.max = bugun();
  if (h) {
    form.elements.id.value = h.id;
    const cb = $(".cip-bilgi", form);
    cb.innerHTML = `Çip numarası: <b>${cipYaz(h.cipNo)}</b>`;
    cb.hidden = false;
  }

  const yerBilgi = $(".yer-bilgi", form);
  let sorguNo = 0;
  const kaydetDugmesi = () => $("#hayvanKaydet");

  // Kurallara uyan barınma yerlerini sunucudan ister
  const yerleriGetir = async () => {
    const no = ++sorguNo;
    if (!form.cins.value) {
      form.barinmaYeriId.innerHTML = "";
      form.barinmaYeriId.disabled = true;
      yerBilgi.classList.remove("hata");
      yerBilgi.textContent = "Uygun barınma yerlerini görmek için önce cins seçin.";
      return;
    }
    const p = {
      id: form.elements.id.value, tur: form.tur.value, cins: form.cins.value.trim(), cinsiyet: form.cinsiyet.value,
      boyut: form.boyut.value, kaplumbagaTuru: form.kaplumbagaTuru.value,
    };
    let yerler;
    try {
      yerler = await al("yer-oner", p);
    } catch (hata) {
      yerBilgi.textContent = hata.message;
      return;
    }
    if (no !== sorguNo) return; // daha yeni bir istek var
    const sec = form.barinmaYeriId;
    const onceki = sec.value || (h?.barinmaYeriId != null ? String(h.barinmaYeriId) : "");
    sec.innerHTML = yerler.map(y =>
      `<option value="${y.id}">${esc(y.ad)} (${y.doluluk}/${y.kapasite} dolu)${y.simdiki ? ", şu anki yeri" : ""}</option>`).join("");
    if (yerler.some(y => String(y.id) === onceki)) sec.value = onceki;
    const yok = yerler.length === 0;
    sec.disabled = yok;
    if (kaydetDugmesi()) kaydetDugmesi().disabled = yok;
    yerBilgi.classList.toggle("hata", yok);
    yerBilgi.textContent = yok
      ? "Barınakta yer yok: bu hayvan için kurallara uyan boş barınma yeri bulunmuyor. Kayıt yapılamaz."
      : `Önerilen yer: ${yerler[0].ad}. Kurallara uyan ${yerler.length} yer listelendi; isterseniz başka birini seçin.`;
  };

  for (const ad of ["tur", "cins", "cinsiyet", "boyut", "kaplumbagaTuru"]) form[ad].addEventListener("change", yerleriGetir);
  yerleriGetir();

  pencere({
    baslik: h ? `${h.ad} adlı hayvanı düzenle` : "Yeni hayvan ekle",
    icerik: form,
    dugmeler: [
      { yazi: "Vazgeç", deger: false },
      {
        yazi: h ? "Değişiklikleri kaydet" : "Hayvanı kaydet", sinif: "birincil", id: "hayvanKaydet",
        tik: async () => {
          zorunlulariKontrolEt(form);
          const veri = {
            ...hayvanAlanVerisi(form), id: form.elements.id.value,
            gelisTarihi: form.gelisTarihi.value, barinmaYeriId: form.barinmaYeriId.value,
          };
          const s = await gonder("hayvan/kaydet", veri);
          bildir(`${s.mesaj} Yeri: ${s.hayvan.barinmaYeri}.`);
          hayvanlariYukle();
          ozetYukle();
        },
      },
    ],
  });
}

/* ---------------- İstekler (teslim ve bağımsız ilan) ---------------- */
let istekler = [];
let istekFiltresi = "BEKLIYOR";

async function istekleriYukle() {
  istekler = await al("istekler");
  istekleriCiz();
}
function istekleriCiz() {
  const liste = istekler.filter(i => istekFiltresi === "hepsi" || i.durum === istekFiltresi);
  $("#istekListesi").innerHTML = liste.length ? liste.map(i => {
    const ozel = hayvanOzelligi(i);
    const satir = (k, v) => (v ? `<dt>${k}</dt><dd>${v}</dd>` : "");
    return `<article class="kart istek-karti">
      <div class="istek-ust">
        ${yuva(i, "mini-yuva buyuk-mini")}
        <div class="istek-baslik">
          <span class="istek-tip ${i.tip === "TESLIM" ? "teslim" : "ilan"}">${i.tip === "TESLIM" ? "Barınağa teslim" : "Bağımsız ilan"}</span>
          <h3>${esc(i.ad)}</h3>
          <span class="ikincil-satir">${esc(i.turAdi)}, ${esc(i.cins)}, ${yasYaz(i.yas, i.yasAy)}, ${CINSIYET_ADI[i.cinsiyet] || ""}${ozel ? ", " + esc(ozel) : ""}</span>
        </div>
        <span class="durum ${ILAN_DURUM_SINIF[i.durum]}">${esc(i.durumAdi)}</span>
      </div>
      <dl class="bilgi-listesi">
        ${satir("İstek no", `${i.ilanId}, ${tarihYaz(i.ilanTarihi)}`)}
        ${satir("Sahibi", `${esc(i.sahip.ad)} ${esc(i.sahip.soyad)}`)}
        ${satir("Telefon", `<a href="tel:${esc(i.sahip.telefon)}">${esc(i.sahip.telefon)}</a>`)}
        ${satir("Adres", esc(i.sahip.adres))}
        ${satir("Kilo, ilgi", `${sayi(i.kilo, 2)} kg, günde ${i.gunlukIlgiSaati} saat`)}
        ${satir("Çocuk uyumu", `${i.cocukUyumu}/10`)}
        ${satir("Kısırlaştırma", i.kisirlastirmaYasiAy == null ? "Uygulanmaz" : i.kisirlastirildi ? "Yapılmış" : "Yapılmamış")}
        ${satir("Sağlık", esc(i.saglikDurumu))}
        ${satir("Çip no", i.cipNo ? cipYaz(i.cipNo) : "")}
        ${satir("Açıklama", esc(i.aciklama))}
      </dl>
      ${i.durum === "BEKLIYOR" ? `<div class="istek-alt">
        <button type="button" class="metin-dugme sil" data-reddet="${i.ilanId}">Reddet</button>
        <button type="button" class="dugme birincil kucuk" data-onayla="${i.ilanId}">${i.tip === "TESLIM" ? "Onayla, barınağa al" : "Onayla, yayına al"}</button>
      </div>` : ""}
    </article>`;
  }).join("") : `<div class="bos-durum">${istekFiltresi === "BEKLIYOR" ? "Onay bekleyen istek yok." : "Bu filtrede istek yok."}</div>`;
}
$("#istekFiltresi").addEventListener("click", e => {
  const b = e.target.closest("button");
  if (!b) return;
  istekFiltresi = b.dataset.f;
  $$("#istekFiltresi button").forEach(x => x.classList.toggle("secili", x === b));
  istekleriCiz();
});
$("#istekListesi").addEventListener("click", async e => {
  const onay = e.target.closest("[data-onayla]");
  const red = e.target.closest("[data-reddet]");
  const i = istekler.find(x => x.ilanId === Number((onay || red)?.dataset.onayla || (onay || red)?.dataset.reddet));
  if (!i) return;
  const yenile = () => { istekleriYukle().catch(h => bildir(h.message, true)); ozetYukle(); };
  if (red) {
    if (!(await onayla("İsteği reddet", `<p><b>${esc(i.ad)}</b> için gelen istek reddedilecek.</p>`, "Reddet", "tehlike"))) return;
    try {
      bildir((await gonder("istek/reddet", { id: i.ilanId })).mesaj);
      yenile();
    } catch (h) { bildir(h.message, true); }
    return;
  }
  if (i.tip === "ILAN") {
    if (!(await onayla("İlanı yayına al", `<p><b>${esc(i.ad)}</b> için çip numarası verilecek ve ilan sahiplenme listesinde görünecek.</p>`, "Yayına al"))) return;
    try {
      bildir((await gonder("istek/onayla", { id: i.ilanId })).mesaj);
      yenile();
    } catch (h) { bildir(h.message, true); }
    return;
  }
  // Teslim: kurallara uyan barınma yeri seçtirilir
  let yerler;
  try {
    yerler = await al("yer-oner", { tur: i.tur, cins: i.cins, cinsiyet: i.cinsiyet, boyut: i.boyut || "", kaplumbagaTuru: i.kaplumbagaTuru || "" });
  } catch (h) { return bildir(h.message, true); }
  if (!yerler.length) {
    return uyar("Barınakta yer yok", `<p><b>${esc(i.ad)}</b> için kurallara uyan boş barınma yeri yok. Yerleştirme sekmesinden yer açtıktan sonra yeniden deneyin. İstek beklemede kalır.</p>`);
  }
  const form = document.createElement("form");
  form.innerHTML = `<p><b>${esc(i.ad)}</b> barınağa kaydedilecek ve çip numarası verilecek.</p>
    <label>Barınma yeri<select name="yer">${yerler.map(y => `<option value="${y.id}">${esc(y.ad)} (${y.doluluk}/${y.kapasite} dolu)</option>`).join("")}</select></label>`;
  pencere({
    baslik: "Teslimi onayla", icerik: form, dar: true,
    dugmeler: [{ yazi: "Vazgeç", deger: false }, {
      yazi: "Barınağa al", sinif: "birincil",
      tik: async () => {
        bildir((await gonder("istek/onayla", { id: i.ilanId, barinmaYeriId: form.yer.value })).mesaj);
        yenile();
      },
    }],
  });
});

/* ---------------- Periyodik bakım ---------------- */
async function bakimYukle() {
  const b = await al("bakimlar");
  $("#bakimPanosu").innerHTML = b.bekleyenler.length ? b.bekleyenler.map(x => {
    const geciken = x.bakimlar.some(m => m.gecikmeGun > 0);
    return `<article class="kart bakim-karti">
      <div class="bakim-ust">${yuva(x.hayvan, "mini-yuva buyuk-mini")}
        <div><h3>${esc(x.hayvan.ad)} - ${esc(veIleBagla(x.bakimlar.map(m => m.ad)))} ${geciken ? "gecikti" : "zamanı geldi"}</h3>
        <span class="ikincil-satir">${esc(x.hayvan.turAdi)}, ${esc(x.hayvan.cins)}</span></div></div>
      <ul class="bakim-listesi">${x.bakimlar.map(m => `<li>
        <div><b>${esc(m.ad)}</b><span class="ikincil-satir">${m.gecikmeGun ? `${m.gecikmeGun} gün gecikti` : "Bugün yapılmalı"}, ${m.aralikGun} günde bir${m.sonTarih ? `, son: ${tarihYaz(m.sonTarih)}` : ", hiç yapılmadı"}</span></div>
        <button type="button" class="dugme koyu kucuk" data-tamamla="${x.hayvan.id}" data-tur="${m.tur}">Bakımı tamamla</button>
      </li>`).join("")}</ul>
    </article>`;
  }).join("") : `<div class="kart bos-durum tebrik"><b>Bekleyen bakım yok.</b><span>Tüm dostlarımızın bakımları zamanında.</span></div>`;

  $("#bakimTakvimi").innerHTML = b.takvim.flatMap(x => x.bakimlar.map((m, n) => {
    const kalan = Math.round((new Date(m.sonrakiTarih) - new Date(bugun())) / 86400000);
    const durum = m.gecikmeGun > 0 ? `<span class="durum kirmizi">${m.gecikmeGun} gün gecikti</span>`
      : m.bekliyor ? `<span class="durum sari">Bugün</span>` : `<span class="durum yesil">${kalan} gün var</span>`;
    return `<tr class="${n === 0 ? "grup-basi" : ""}">
      <td>${n === 0 ? `<b>${esc(x.hayvan.ad)}</b><span class="ikincil-satir">${esc(x.hayvan.turAdi)}</span>` : ""}</td>
      <td>${esc(m.ad)}</td><td>${m.aralikGun} günde bir</td>
      <td>${m.sonTarih ? tarihYaz(m.sonTarih) : `<span class="soluk">Hiç yapılmadı</span>`}</td>
      <td>${tarihYaz(m.sonrakiTarih)}</td><td>${durum}</td>
      <td class="islemler"><button type="button" class="metin-dugme" data-tamamla="${x.hayvan.id}" data-tur="${m.tur}">Tamamla</button></td>
    </tr>`;
  })).join("") || `<tr><td colspan="7" class="bos-satir">Barınakta hayvan yok.</td></tr>`;

  $("#bakimGecmisi").innerHTML = b.gecmis.length ? b.gecmis.map(g => `<tr>
      <td>${tarihYaz(g.tarih)}</td><td><b>${esc(g.hayvanAd)}</b></td><td>${esc(g.ad)}</td><td>${esc(g.personel || "—")}</td>
    </tr>`).join("") : `<tr><td colspan="4" class="bos-satir">Henüz bakım kaydı yok.</td></tr>`;
}
$("[data-sekme=bakim].sekme-icerik").addEventListener("click", async e => {
  const b = e.target.closest("[data-tamamla]");
  if (!b) return;
  b.disabled = true;
  try {
    bildir((await gonder("bakim/tamamla", { hayvanId: b.dataset.tamamla, tur: b.dataset.tur })).mesaj);
    await bakimYukle();
    ozetYukle();
  } catch (h) {
    b.disabled = false;
    bildir(h.message, true);
  }
});

/* ---------------- Kısırlaştırma ---------------- */
let kisirListesi = [];
async function kisirlastirmaYukle() {
  kisirListesi = await al("kisirlastirma");
  $("#kisirTablosu").innerHTML = kisirListesi.length ? kisirListesi.map(h => {
    let durum;
    if (h.kisirlastirmaDurumu === "ZAMANI_GELDI") durum = `<span class="durum kirmizi">Zamanı geldi</span>`;
    else if (h.kisirlastirmaDurumu === "BEKLIYOR") durum = `<span class="durum gri">${h.kalanAy} ay sonra</span>`;
    else if (h.kisirlastirmaDurumu === "YAPILDI") durum = `<span class="durum yesil">Yapıldı${h.kisirlastirmaTarihi ? ", " + tarihYaz(h.kisirlastirmaTarihi) : ""}</span>`;
    else durum = `<span class="soluk">Uygulanmaz</span>`;
    const yapilabilir = h.kisirlastirmaDurumu === "ZAMANI_GELDI" || h.kisirlastirmaDurumu === "BEKLIYOR";
    return `<tr class="${h.kisirlastirmaDurumu === "ZAMANI_GELDI" ? "kirmizi" : ""}">
      <td>${yuva(h, "mini-yuva")}</td>
      <td><b>${esc(h.ad)}</b><span class="ikincil-satir">${esc(h.turAdi)}, ${esc(h.cins)}, ${CINSIYET_ADI[h.cinsiyet] || ""}${h.boyut ? ", " + BOYUT_ADI[h.boyut].toLocaleLowerCase("tr") + " boy" : ""}</span></td>
      <td>${yasAydanYaz(h.guncelYasAy)}</td>
      <td>${h.kisirlastirmaYasiAy == null ? "—" : h.kisirlastirmaYasiAy + " ay"}</td>
      <td>${durum}</td>
      <td class="islemler">${yapilabilir ? `<button type="button" class="metin-dugme" data-kisir="${h.id}">Kısırlaştır</button>` : ""}</td>
    </tr>`;
  }).join("") : `<tr><td colspan="6" class="bos-satir">Barınakta hayvan yok.</td></tr>`;
}
$("#kisirTablosu").addEventListener("click", e => {
  const b = e.target.closest("[data-kisir]");
  if (!b) return;
  const h = kisirListesi.find(x => x.id === Number(b.dataset.kisir));
  const form = document.createElement("form");
  form.innerHTML = `<p><b>${esc(h.ad)}</b> kısırlaştırıldı olarak kaydedilecek.</p>
    <label>Kısırlaştırma tarihi<input name="tarih" type="date" required value="${bugun()}" max="${bugun()}"></label>`;
  pencere({
    baslik: "Kısırlaştırma kaydı", icerik: form, dar: true,
    dugmeler: [{ yazi: "Vazgeç", deger: false }, {
      yazi: "Kaydet", sinif: "birincil",
      tik: async () => {
        zorunlulariKontrolEt(form);
        bildir((await gonder("kisirlastir", { id: h.id, tarih: form.tarih.value })).mesaj);
        kisirlastirmaYukle();
        ozetYukle();
      },
    }],
  });
});

/* ---------------- Ziyaretler (personel) ---------------- */
let randevular = [];
async function ziyaretleriYukle() {
  const z = await al("ziyaretler");
  randevular = z.randevular;
  $("#stresAciklama").textContent =
    `Bir haftada ${z.esik} ziyareti aşan her ziyaret stresi ${z.artis} artırır; sakin geçen her hafta ${z.artis} düşer. Stresi ${z.sinir}'i geçen hayvan ziyarete kapanır.`;
  $("#randevuTablosu").innerHTML = randevular.length ? randevular.map(r => `<tr>
      <td><b>${tarihYaz(r.tarih)}</b><span class="ikincil-satir">${gunAdi(r.tarih)}, ${r.saat}</span></td>
      <td><span class="sakin">${yuva(r, "mini-yuva")}${esc(r.hayvanAd)}</span></td>
      <td>${esc(r.ad)} ${esc(r.soyad)}</td>
      <td><a href="tel:${esc(r.telefon)}">${esc(r.telefon)}</a></td>
      <td class="islemler"><button type="button" class="metin-dugme sil" data-iptal="${r.id}">İptal et</button></td>
    </tr>`).join("") : `<tr><td colspan="5" class="bos-satir">Yaklaşan randevu yok.</td></tr>`;
  $("#stresListesi").innerHTML = z.stres.length ? z.stres.map(h => `<div class="stres-oge">
      ${yuva(h, "mini-yuva")}
      <div class="stres-ad"><b>${esc(h.ad)}</b>${h.ziyaretAcik ? "" : `<span class="durum kirmizi">Yüksek Stres - Ziyarete Kapalı</span>`}</div>
      ${stresCubugu(h.stres)}<b class="stres-deger">${h.stres}</b>
    </div>`).join("") : `<p class="bos-satir">Barınakta hayvan yok.</p>`;
}
$("#randevuTablosu").addEventListener("click", async e => {
  const b = e.target.closest("[data-iptal]");
  if (!b) return;
  const r = randevular.find(x => x.id === Number(b.dataset.iptal));
  if (!(await onayla("Randevuyu iptal et", `<p>${esc(r.ad)} ${esc(r.soyad)} adlı ziyaretçinin ${tarihYaz(r.tarih)} ${r.saat} randevusu (${esc(r.hayvanAd)}) iptal edilecek.</p>`, "İptal et", "tehlike"))) return;
  try {
    bildir((await gonder("ziyaret/sil", { id: r.id })).mesaj);
    ziyaretleriYukle();
    ozetYukle();
  } catch (h) {
    bildir(h.message, true);
  }
});

/* ---------------- Mama ---------------- */
async function mamaYukle() {
  const liste = await al("mama");
  $("#mamaKartlari").innerHTML = liste.map(m => {
    const kalan = m.kalanGun == null
      ? `<div class="kalan">—</div><span class="soluk">Bu türde hayvan yok</span>`
      : `<div class="kalan">${sayi(Math.floor(m.kalanGun))} <small>gün yeter</small></div>`;
    return `<div class="kart mama-karti ${m.uyari ? "uyari" : ""}">
      <div class="baslik">${yuva(m.tur, "mini-yuva")}<h3>${esc(m.turAdi)} maması</h3></div>
      ${kalan}
      ${m.uyari ? `<span class="durum kirmizi" style="align-self:flex-start">7 günden az kaldı</span>` : ""}
      <dl><dt>Stok</dt><dd>${gramYaz(m.stokGram)}</dd><dt>Günlük tüketim</dt><dd>${gramYaz(m.gunlukTuketim)}</dd></dl>
      <form data-tur="${m.tur}">
        <input type="number" name="gram" min="1" step="1" placeholder="Gram" aria-label="${esc(m.turAdi)} maması, eklenecek gram">
        <button class="dugme koyu kucuk" type="submit">Stoğa ekle</button>
      </form>
    </div>`;
  }).join("");
}
$("#mamaKartlari").addEventListener("submit", async e => {
  e.preventDefault();
  const f = e.target;
  const gram = Number(f.gram.value);
  if (!gram || gram <= 0) { f.gram.classList.add("hatali"); return bildir("Eklenecek miktarı gram olarak girin.", true); }
  try {
    const s = await gonder("mama/ekle", { tur: f.dataset.tur, gram: Math.round(gram) });
    bildir(s.mesaj);
    mamaYukle();
    ozetYukle();
  } catch (h) {
    bildir(h.message, true);
  }
});

/* ---------------- Aşılar ---------------- */
let asiHayvanlari = [];

async function asilariYukle() {
  const [liste, hayvanListesi, asiAdlari] = await Promise.all([al("asilar"), al("hayvanlar"), al("asi-adlari")]);
  asiHayvanlari = hayvanListesi;
  const f = $("#asiFormu");
  const seciliHayvan = f.hayvanId.value;
  const seciliAsi = f.asiAdi.value;
  f.hayvanId.innerHTML = hayvanListesi.length
    ? `<option value="">Hayvan seçin</option>` + hayvanListesi.map(h => `<option value="${h.id}">${esc(h.ad)} (${esc(h.turAdi)})</option>`).join("")
    : `<option value="">Önce hayvan ekleyin</option>`;
  f.hayvanId.value = seciliHayvan;
  f.asiAdi.innerHTML = `<option value="">Aşı seçin</option>` + asiAdlari.map(a => `<option>${esc(a)}</option>`).join("");
  f.asiAdi.value = seciliAsi;
  if (!f.yapilmaTarihi.value) f.yapilmaTarihi.value = bugun();
  asiIpucuGoster();

  $("#asiTablosu").innerHTML = liste.length ? liste.map(a => {
    let durum = `<span class="soluk">—</span>`;
    if (a.yenilendi) durum = `<span class="durum gri">Yenilendi</span>`;
    else if (a.gecmis) durum = `<span class="durum kirmizi">Gecikti</span>`;
    else if (a.uyari) durum = `<span class="durum kirmizi">7 gün içinde</span>`;
    else if (a.sonrakiTarih) durum = `<span class="durum yesil">Zamanı var</span>`;
    return `<tr class="${a.uyari ? "kirmizi" : ""}">
      <td><b>${esc(a.hayvanAd)}</b><span class="ikincil-satir">${esc(a.hayvanTur)}</span></td>
      <td>${esc(a.asiAdi)}</td>
      <td>${tarihYaz(a.yapilmaTarihi)}</td>
      <td>${tarihYaz(a.sonrakiTarih)}</td>
      <td>${durum}</td>
      <td class="islemler"><button type="button" class="metin-dugme sil" data-sil="${a.id}">Sil</button></td>
    </tr>`;
  }).join("") : `<tr><td colspan="6" class="bos-satir">Henüz aşı kaydı yok.</td></tr>`;
}

function asiIpucuGoster() {
  const h = asiHayvanlari.find(x => x.id === Number($("#asiFormu").hayvanId.value));
  $("#asiIpucu").textContent = h ? `${h.turAdi} için uygun aşılar: ${h.uygunAsilar.join(", ")}.` : "";
}
$("#asiFormu").hayvanId.addEventListener("change", asiIpucuGoster);

$("#asiFormu").addEventListener("submit", async e => {
  e.preventDefault();
  const f = e.target;
  try {
    zorunlulariKontrolEt(f);
    // Hayvanın türüne uymayan aşı seçildiyse uyar, kaydetme
    const h = asiHayvanlari.find(x => x.id === Number(f.hayvanId.value));
    if (h && !h.uygunAsilar.includes(f.asiAdi.value)) {
      f.asiAdi.classList.add("hatali");
      await uyar("Yanlış aşı seçildi",
        `<p><b>${esc(f.asiAdi.value)}</b> aşısı ${esc(h.turAdi.toLocaleLowerCase("tr"))} için uygun değil, bu yüzden kaydedilmedi.</p>
         <div class="uyari-kutusu">${esc(h.ad)} (${esc(h.turAdi)}) için uygun aşılar:
         <ul>${h.uygunAsilar.map(a => `<li>${esc(a)}</li>`).join("")}</ul></div>`);
      f.asiAdi.focus();
      return;
    }
    const s = await gonder("asi/ekle", Object.fromEntries(new FormData(f)));
    bildir(s.mesaj);
    $$(".hatali", f).forEach(a => a.classList.remove("hatali"));
    f.asiAdi.value = "";
    f.sonrakiTarih.value = "";
    asilariYukle();
    ozetYukle();
  } catch (h) {
    bildir(h.message, true);
  }
});
$("#asiTablosu").addEventListener("click", async e => {
  const b = e.target.closest("[data-sil]");
  if (!b || !(await onayla("Aşı kaydını sil", "<p>Bu aşı kaydı silinecek. Bu işlem geri alınamaz.</p>", "Aşı kaydını sil", "tehlike"))) return;
  try {
    await gonder("asi/sil", { id: b.dataset.sil });
    bildir("Aşı kaydı silindi.");
    asilariYukle();
    ozetYukle();
  } catch (h) {
    bildir(h.message, true);
  }
});

/* ---------------- Yerleştirme ---------------- */
let yerler = [];
let yerFiltresi = "hepsi";

async function yerleriYukle() {
  yerler = await al("yerler");
  yerleriCiz();
}
function yerleriCiz() {
  const liste = yerler.filter(y =>
    yerFiltresi === "hepsi" || (yerFiltresi === "bos" ? y.doluluk < y.kapasite : y.doluluk >= y.kapasite));
  $("#yerKartlari").innerHTML = liste.length ? liste.map(y => {
    const oran = Math.min(100, Math.round((y.doluluk / y.kapasite) * 100));
    const tam = y.doluluk >= y.kapasite;
    const durum = y.doluluk === 0 ? `<span class="durum yesil">Boş</span>`
      : tam ? `<span class="durum sari">Dolu</span>` : `<span class="durum yesil">Yer var</span>`;
    return `<div class="kart yer-karti">
      <div class="ust-satir">
        <div><h3>${esc(y.ad)}</h3><span class="ikincil-satir">${esc(y.tipAdi)}${y.boyut ? ", " + BOYUT_ADI[y.boyut].toLocaleLowerCase("tr") : ""}</span></div>
        ${durum}
      </div>
      <div class="doluluk ${tam ? "tam" : ""}" role="img" aria-label="${y.doluluk} / ${y.kapasite} dolu"><span style="width:${oran}%"></span></div>
      <span class="ikincil-satir">${y.doluluk} / ${y.kapasite} dolu</span>
      <div class="sakinler">${y.hayvanlar.map(h =>
        `<span class="sakin">${yuva({ ...h, tur: y.tur }, "mini-yuva")}${esc(h.ad)}</span>`).join("")
        || `<span class="ikincil-satir">İçinde hayvan yok</span>`}</div>
      <div class="sil-satiri"><button type="button" class="metin-dugme sil" data-sil="${y.id}">Sil</button></div>
    </div>`;
  }).join("") : `<div class="bos-durum">Bu filtrede barınma yeri yok.</div>`;
}
$("#yerFiltresi").addEventListener("click", e => {
  const b = e.target.closest("button");
  if (!b) return;
  yerFiltresi = b.dataset.f;
  $$("#yerFiltresi button").forEach(x => x.classList.toggle("secili", x === b));
  yerleriCiz();
});
$("#yerKartlari").addEventListener("click", async e => {
  const b = e.target.closest("[data-sil]");
  if (!b) return;
  const y = yerler.find(x => x.id === Number(b.dataset.sil));
  if (y.doluluk > 0) return bildir("Önce hayvanları başka yere taşıyın.", true);
  if (!(await onayla("Barınma yerini sil", `<p><b>${esc(y.ad)}</b> silinecek. Bu işlem geri alınamaz.</p>`, "Barınma yerini sil", "tehlike"))) return;
  try {
    const s = await gonder("yer/sil", { id: y.id });
    bildir(s.mesaj);
    yerleriYukle();
    ozetYukle();
  } catch (h) {
    bildir(h.message, true);
  }
});

function yerFormuKur() {
  const f = $("#yerFormu");
  f.alanTipi.innerHTML = YER_TIPLERI.map(([k, a]) => `<option value="${k}">${a}</option>`).join("");
  const tipDegisti = () => {
    const tip = YER_TIPLERI.find(t => t[0] === f.alanTipi.value);
    f.kapasite.value = tip[2];                              // tipe göre otomatik, değiştirilebilir
    f.boyut.disabled = tip[0] !== "KOPEK_KULUBESI";         // boyut sadece köpek kulübesinde
  };
  f.alanTipi.addEventListener("change", tipDegisti);
  tipDegisti();
  f.addEventListener("submit", async e => {
    e.preventDefault();
    try {
      zorunlulariKontrolEt(f);
      const veri = { ad: f.ad.value.trim(), alanTipi: f.alanTipi.value, kapasite: f.kapasite.value };
      if (!f.boyut.disabled) veri.boyut = f.boyut.value;
      const s = await gonder("yer/ekle", veri);
      bildir(s.mesaj);
      f.ad.value = "";
      yerleriYukle();
      ozetYukle();
    } catch (h) {
      bildir(h.message, true);
    }
  });
}

/* ---------------- Yazdırma ---------------- */
async function sahiplendirmeleriYukle() {
  const liste = await al("sahiplendirmeler");
  $("#sahiplendirmeTablosu").innerHTML = liste.length ? liste.map(s => {
    const iade = s.iadeTarihi
      ? `<span class="durum gri">İade edildi, ${tarihYaz(s.iadeTarihi)}</span>${s.iadeNedeni ? `<span class="ikincil-satir">${esc(s.iadeNedeni)}</span>` : ""}`
      : s.iadeEdilebilir ? `<span class="durum sari">${tarihYaz(s.sonIadeGunu)} tarihine kadar</span>`
      : `<span class="durum yesil">Kesinleşti</span>`;
    return `<tr>
      <td>${s.id}</td>
      <td>${tarihYaz(s.tarih)}</td>
      <td><b>${esc(s.hayvan?.ad)}</b><span class="ikincil-satir">${esc(s.hayvan?.turAdi)}, ${esc(s.hayvan?.cins)}${s.kaynak === "ILAN" ? ", bağımsız ilan" : ""}</span></td>
      <td>${esc(s.basvuran.ad)} ${esc(s.basvuran.soyad)}</td>
      <td>${esc(s.basvuran.telefon)}</td>
      <td>${iade}</td>
      <td class="islemler">
        <button type="button" class="metin-dugme" data-belge="${s.id}">Belgeyi yazdır</button>
        <button type="button" class="metin-dugme sil" data-sahiplendirme-sil="${s.id}">Sil</button>
      </td>
    </tr>`;
  }).join("") : `<tr><td colspan="7" class="bos-satir">Henüz sahiplendirme yok.</td></tr>`;
  sahiplendirmeListesi = liste;
}
let sahiplendirmeListesi = [];
$("#sahiplendirmeTablosu").addEventListener("click", async e => {
  const b = e.target.closest("[data-belge]");
  if (b) return yazdir("Sahiplendirme belgesi", al("sahiplendirme", { id: b.dataset.belge }).then(belgeHtml));
  const sil = e.target.closest("[data-sahiplendirme-sil]");
  if (!sil) return;
  const s = sahiplendirmeListesi.find(x => x.id === Number(sil.dataset.sahiplendirmeSil));
  const ad = esc(s.hayvan?.ad || "Hayvan");
  // İade edilmemiş barınak sahiplendirmesinde hayvan barınakta değildir; kaydı da silinir
  const hayvanDaSilinir = s.kaynak === "BARINAK" && !s.iadeTarihi;
  const html = `<p><b>${s.id}</b> numaralı sahiplendirme kaydı (${ad}, ${esc(s.basvuran.ad)} ${esc(s.basvuran.soyad)}) silinecek. Bu işlem geri alınamaz.</p>`
    + (hayvanDaSilinir
      ? `<div class="uyari-kutusu"><b>${ad}</b> iade edilmediği için barınakta değil. Bu kayıtla birlikte ${ad} adlı hayvanın barınak kaydı da (aşı, bakım ve ziyaret geçmişiyle) silinir.</div>`
      : "");
  if (!(await onayla("Sahiplendirme kaydını sil", html, "Kaydı sil", "tehlike"))) return;
  try {
    bildir((await gonder("sahiplendirme/sil", { id: s.id })).mesaj);
    sahiplendirmeleriYukle();
    ozetYukle();
  } catch (h) {
    bildir(h.message, true);
  }
});
$("#listeYazdir").addEventListener("click", () => {
  yazdir("Hayvan listesi", al("hayvanlar").then(liste => `
    <header><img src="resimler/logo.svg" alt=""><div><h1>Hayvan listesi</h1><p>PatiNest, ${tarihYaz(bugun())}. Toplam ${liste.length} hayvan.</p></div></header>
    <table>
      <thead><tr><th>#</th><th>Ad</th><th>Çip no</th><th>Tür</th><th>Cins</th><th>Yaş</th><th>Cinsiyet</th><th>Kilo</th><th>Kısırlaştırma</th><th>Sağlık</th><th>Geliş</th><th>Barınma yeri</th></tr></thead>
      <tbody>${liste.map((h, i) => `<tr>
        <td>${i + 1}</td><td><b>${esc(h.ad)}</b></td><td>${cipYaz(h.cipNo)}</td>
        <td>${esc(h.turAdi)}${hayvanOzelligi(h) ? " (" + esc(hayvanOzelligi(h)) + ")" : ""}</td>
        <td>${esc(h.cins)}</td><td>${yasYaz(h.yas, h.yasAy)}</td><td>${CINSIYET_ADI[h.cinsiyet] || ""}</td>
        <td>${sayi(h.kilo, 2)} kg</td><td>${esc(h.kisirlastirmaDurumuAdi)}</td><td>${esc(h.saglikDurumu || "—")}</td>
        <td>${tarihYaz(h.gelisTarihi)}</td><td>${esc(h.barinmaYeri || "—")}</td></tr>`).join("")
      || `<tr><td colspan="12">Barınakta hayvan yok.</td></tr>`}</tbody>
    </table>`));
});

function belgeHtml(s) {
  const h = s.hayvan, b = s.basvuran, onceki = s.oncekiSahip;
  const satir = (k, v) => `<tr><th>${k}</th><td>${esc(v)}</td></tr>`;
  return `
    <header><img src="resimler/logo.svg" alt=""><div><h1>Sahiplendirme belgesi</h1><p>PatiNest Hayvan Barınağı. Belge no ${s.id}, ${tarihYaz(s.tarih)}${s.kaynak === "ILAN" ? ". Barınaktan bağımsız ilan aracılığıyla" : ""}</p></div></header>
    <div class="cip">Çip numarası: <b>${cipYaz(h.cipNo)}</b></div>
    <div class="iki">
      <section>
        <h2>Hayvan</h2>
        <table>${satir("Ad", h.ad)}${satir("Tür", h.turAdi + (hayvanOzelligi(h) ? " (" + hayvanOzelligi(h) + ")" : ""))}
          ${satir("Cins", h.cins)}${satir("Yaş", yasYaz(h.yas, h.yasAy))}${satir("Cinsiyet", CINSIYET_ADI[h.cinsiyet] || "")}
          ${satir("Kilo", sayi(h.kilo, 2) + " kg")}${satir("Sağlık", h.saglikDurumu || "—")}
          ${satir("Kısırlaştırma", h.kisirlastirmaDurumuAdi + (h.kisirlastirmaTarihi ? ", " + tarihYaz(h.kisirlastirmaTarihi) : ""))}
          ${s.kaynak === "ILAN" ? satir("İlan tarihi", tarihYaz(h.gelisTarihi)) : satir("Barınağa geliş", tarihYaz(h.gelisTarihi))}</table>
      </section>
      <section>
        <h2>Sahiplenen</h2>
        <table>${satir("Ad soyad", b.ad + " " + b.soyad)}${satir("Yaş", b.yas || "—")}
          ${satir("Cinsiyet", KISI_CINSIYET_ADI[b.cinsiyet] || "—")}${satir("Telefon", b.telefon)}
          ${satir("Adres", b.adres || "—")}
          ${satir("Yaşam alanı", b.yasamAlaniAdi)}
          ${satir("Evde yaşayan", b.yalnizYasiyor ? "Yalnız yaşıyor" : b.evdekiKisiSayisi ? b.evdekiKisiSayisi + " kişi" : "—")}
          ${satir("Diğer bireyler", [b.cocukVar && "küçük çocuk", b.evdeBaskaHayvan && "başka evcil hayvan"].filter(Boolean).join(", ") || "—")}
          ${satir("Ayırabileceği süre", b.bosVakitAdi)}
          ${satir("Tecrübe", b.tecrubeli ? "Tecrübeli" : "İlk kez sahipleniyor")}</table>
        ${onceki ? `<h2>Önceki sahibi</h2><table>${satir("Ad soyad", onceki.ad + " " + onceki.soyad)}${satir("Telefon", onceki.telefon)}</table>` : ""}
      </section>
    </div>
    <h2>Bakım bilgisi</h2>
    <p>${esc(h.bakimBilgisi)}</p>
    <p class="taahhut">Sahiplenen kişi, yukarıda bilgileri yazılı hayvanın bakımını, beslenmesini ve sağlık
    kontrollerini üstlendiğini; hayvanı terk etmeyeceğini ve gerektiğinde barınakla iletişime geçeceğini kabul eder.
    Uyum sorunu olursa hayvan ${tarihYaz(s.sonIadeGunu)} tarihine kadar çip numarasıyla iade edilebilir;
    ${s.kaynak === "ILAN" ? "iade edilen hayvan eski sahibine geri verilir." : "iade edilen hayvan barınağa geri alınır."}</p>
    <div class="imzalar"><div>${s.kaynak === "ILAN" ? "Önceki sahibi" : "Barınak yetkilisi"}<br><small>Ad soyad, imza</small></div>
      <div>Sahiplenen<br><small>${esc(b.ad)} ${esc(b.soyad)}, imza</small></div></div>`;
}

const YAZDIRMA_STILI = `
  body { font-family: "Onest", "Segoe UI", Arial, sans-serif; color: #1e2a4a; margin: 32px; font-size: 13px; }
  header { display: flex; align-items: center; gap: 14px; border-bottom: 3px solid #ffc23d; margin-bottom: 20px; padding-bottom: 12px; }
  header img { width: 48px; height: 48px; }
  header h1 { margin: 0; font-size: 22px; } header p { margin: 2px 0 0; color: #5b6280; }
  h2 { font-size: 15px; margin: 18px 0 8px; }
  table { width: 100%; border-collapse: collapse; }
  th, td { border: 1px solid #d4d2e0; padding: 6px 8px; text-align: left; vertical-align: top; }
  thead th { background: #f0eff6; }
  .cip { display: inline-block; padding: 8px 14px; border: 2px solid #1e2a4a; border-radius: 8px; font-size: 14px; letter-spacing: .04em; }
  .iki { display: grid; grid-template-columns: 1fr 1fr; gap: 24px; }
  .iki th { width: 38%; background: #f8f7fb; font-weight: 600; }
  .taahhut { margin-top: 18px; padding: 10px; border: 1px dashed #8d92a8; }
  .imzalar { display: flex; justify-content: space-between; margin-top: 64px; }
  .imzalar div { width: 40%; text-align: center; border-top: 1px solid #1e2a4a; padding-top: 6px; font-weight: 600; }
  @page { margin: 14mm; }
`;

/* Yeni pencere hemen açılır (tarayıcı engellemesin diye), içerik gelince yazdırılır. */
async function yazdir(baslik, icerikSozu) {
  const w = window.open("", "_blank");
  if (!w) return bildir("Yazdırma penceresi açılamadı. Tarayıcının açılır pencere engelini kapatın.", true);
  w.document.write(`<p style="font-family:sans-serif">Hazırlanıyor…</p>`);
  try {
    const govde = await icerikSozu;
    w.document.open();
    w.document.write(`<!DOCTYPE html><html lang="tr"><head><meta charset="utf-8"><title>${esc(baslik)}</title>
      <base href="${location.origin}/"><style>${YAZDIRMA_STILI}</style></head>
      <body>${govde}<script>window.onload = () => window.print();<\/script></body></html>`);
    w.document.close();
  } catch (h) {
    w.close();
    bildir(h.message, true);
  }
}

/* =========================================================
   Başlangıç
   ========================================================= */
yerFormuKur();
window.addEventListener("hashchange", yonlendir);
oturumKontrol().then(yonlendir);
