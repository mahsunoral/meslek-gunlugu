(function () {
    'use strict';

    var SIMGELER = '/img/simgeler.svg#';
    var html = document.documentElement;
    var girisli = !!document.querySelector('meta[name="girisli"]');

    function $(secici, kok) { return (kok || document).querySelector(secici); }
    function $$(secici, kok) { return Array.prototype.slice.call((kok || document).querySelectorAll(secici)); }
    function kucuk(metin) { return (metin || '').toLocaleLowerCase('tr'); }

    function goster(el) { if (el) { el.classList.remove('hidden'); el.classList.add('flex'); } }
    function gizle(el) { if (el) { el.classList.add('hidden'); el.classList.remove('flex'); } }

    function istek(yontem, adres, govde) {
        var basliklar = { 'Accept': 'application/json' };
        var token = $('meta[name="_csrf"]');
        var baslik = $('meta[name="_csrf_header"]');
        if (token && baslik) basliklar[baslik.content] = token.content;
        if (govde !== undefined) basliklar['Content-Type'] = 'application/json';
        return fetch(adres, {
            method: yontem,
            headers: basliklar,
            credentials: 'same-origin',
            body: govde !== undefined ? JSON.stringify(govde) : undefined
        }).then(function (yanit) {
            if (yanit.redirected && yanit.url.indexOf('/giris') !== -1) {
                window.location.href = '/giris';
                throw new Error('oturum');
            }
            if (yanit.status === 204) return null;
            return yanit.json().then(function (g) {
                if (!yanit.ok) throw new Error((g && g.mesaj) || 'Bir hata oluştu');
                return g;
            });
        });
    }

    function parcaGetir(adres) {
        return fetch(adres, { credentials: 'same-origin' }).then(function (y) {
            if (!y.ok) throw new Error();
            return y.text();
        });
    }

    var uyariZamanlayici = null;

    function uyar(mesaj) {
        var kutu = $('[data-uyari]');
        if (!kutu || !mesaj) return;
        $('[data-uyari-metin]', kutu).textContent = mesaj;
        kutu.classList.remove('opacity-0', 'translate-y-2');
        clearTimeout(uyariZamanlayici);
        uyariZamanlayici = setTimeout(function () {
            kutu.classList.add('opacity-0', 'translate-y-2');
        }, 3200);
    }
    window.uyar = uyar;

    function temaGuncelle() {
        var koyu = html.classList.contains('dark');
        $$('[data-tema-simge]').forEach(function (u) {
            u.setAttribute('href', SIMGELER + (koyu ? 'light_mode' : 'dark_mode'));
        });
        $$('[data-tema-anahtar]').forEach(function (d) {
            d.setAttribute('aria-pressed', koyu ? 'true' : 'false');
            d.setAttribute('title', koyu ? 'Açık moda geç' : 'Karanlık moda geç');
        });
        var renk = $('meta[name="theme-color"]');
        if (renk) renk.content = koyu ? '#141513' : '#616A57';
    }

    function temaDegistir() {
        var koyu = html.classList.toggle('dark');
        try { localStorage.setItem('tema', koyu ? 'koyu' : 'acik'); } catch (e) {}
        temaGuncelle();
    }

    function kenar(ac) {
        document.body.classList.toggle('kenar-acik', !!ac);
    }

    function menuleriKapat(haric) {
        $$('[data-menu]').forEach(function (m) { if (m !== haric) m.classList.add('hidden'); });
    }

    function onayIste(baslik, metin, dugme, evet) {
        var p = $('[data-onay-penceresi]');
        if (!p) { if (window.confirm(metin || baslik)) evet(); return; }
        $('[data-onay-baslik]', p).textContent = baslik || 'Emin misin?';
        $('[data-onay-metin]', p).textContent = metin || '';
        $('[data-onay-metin]', p).classList.toggle('hidden', !metin);
        var evetDugme = $('[data-onay-evet]', p);
        evetDugme.textContent = dugme || 'Tamam';
        goster(p);
        evetDugme.onclick = function () { gizle(p); evet(); };
        $('[data-onay-hayir]', p).onclick = function () { gizle(p); };
    }

    var surenIslemler = {};

    function etkilesimUygula(gunlukId, e) {
        var durumlar = { 'takdir': e.takdirEdildi, 'yeniden-paylasim': e.yenidenPaylasildi, 'kayit': e.kaydedildi };
        var sayilar = { 'takdir': e.takdirSayisi, 'yeniden-paylasim': e.yenidenPaylasimSayisi, 'yorum': e.yorumSayisi };

        $$('[data-etkilesim][data-gunluk="' + gunlukId + '"]').forEach(function (d) {
            var tur = d.getAttribute('data-etkilesim');
            var aktif = !!durumlar[tur];
            d.setAttribute('data-aktif', aktif ? 'true' : 'false');
            var simge = d.querySelector('[data-simge]');
            if (tur === 'takdir') {
                d.classList.toggle('text-secondary', aktif);
                d.classList.toggle('hover:text-primary', !aktif);
                if (simge) simge.setAttribute('href', SIMGELER + (aktif ? 'takdir_dolu' : 'takdir'));
            } else if (tur === 'yeniden-paylasim') {
                d.classList.toggle('text-primary', aktif);
                d.classList.toggle('hover:text-primary', !aktif);
            } else if (tur === 'kayit') {
                d.classList.toggle('text-primary', aktif);
                d.classList.toggle('hover:text-primary', !aktif);
                if (simge) simge.setAttribute('href', SIMGELER + (aktif ? 'bookmark_dolu' : 'bookmark'));
            }
        });

        Object.keys(sayilar).forEach(function (tur) {
            $$('[data-gunluk-karti][data-gunluk="' + gunlukId + '"] [data-sayi="' + tur + '"]')
                .forEach(function (s) { s.textContent = sayilar[tur]; });
        });
    }

    function etkilesim(d) {
        var tur = d.getAttribute('data-etkilesim');
        var id = d.getAttribute('data-gunluk');
        var anahtar = tur + id;
        if (surenIslemler[anahtar]) return;
        surenIslemler[anahtar] = true;

        var aktif = d.getAttribute('data-aktif') === 'true';
        istek(aktif ? 'DELETE' : 'POST', '/islem/gunluk/' + id + '/' + tur)
            .then(function (e) {
                etkilesimUygula(id, e);
                if (tur === 'kayit') uyar(e.kaydedildi ? 'Kaydedilenlere eklendi' : 'Kaydedilenlerden çıkarıldı');
                if (tur === 'yeniden-paylasim' && e.yenidenPaylasildi) uyar('Takipçilerinin akışında paylaşıldı');
            })
            .catch(function (h) { if (h.message !== 'oturum') uyar(h.message); })
            .then(function () { delete surenIslemler[anahtar]; });
    }

    function metniYaz(p, icerik) {
        p.textContent = '';
        var iki = icerik.indexOf(':');
        var baslik = iki >= 2 && iki <= 80 ? icerik.substring(0, iki) : '';
        if (baslik && /\s/.test(icerik.charAt(iki + 1)) && baslik.indexOf('\n') === -1 && baslik.indexOf('http') === -1) {
            var g = document.createElement('strong');
            g.textContent = icerik.substring(0, iki + 1);
            p.appendChild(g);
            p.appendChild(document.createTextNode(icerik.substring(iki + 1)));
        } else {
            p.textContent = icerik;
        }
    }

    function metinleriKisalt(kok) {
        $$('article[data-gunluk-karti]', kok || document).forEach(function (kart) {
            if (kart.__kisaltildi) return;
            kart.__kisaltildi = true;
            var git = $('[data-gunluk-git]', kart);
            var p = $('[data-gunluk-metin]', kart);
            if (!git || !p || git.getAttribute('data-adres') === window.location.pathname) return;
            p.classList.add('metin-kisa');
            if (p.scrollHeight - p.clientHeight > 4) {
                var dugme = document.createElement('button');
                dugme.type = 'button';
                dugme.setAttribute('data-devamini-oku', '');
                dugme.className = 'vurgu text-body-sm self-start -mt-1.5 hover:underline';
                dugme.textContent = 'Devamını oku';
                p.insertAdjacentElement('afterend', dugme);
            } else {
                p.classList.remove('metin-kisa');
            }
        });
    }

    function devaminiOku(dugme) {
        var p = dugme.previousElementSibling;
        if (p) p.classList.remove('metin-kisa');
        dugme.remove();
    }

    function fotoGoster(kaynak) {
        var kutu = document.createElement('div');
        kutu.setAttribute('data-foto-goruntuleyici', '');
        kutu.setAttribute('role', 'dialog');
        kutu.setAttribute('aria-label', 'Fotoğraf');
        kutu.className = 'fixed inset-0 z-[80] bg-black/85 flex items-center justify-center p-4 md:p-10 cursor-zoom-out';
        kutu.innerHTML =
            '<img alt="Günlük fotoğrafı (büyük)" class="max-w-full max-h-full object-contain rounded-xl shadow-2xl">' +
            '<button type="button" data-foto-kapat aria-label="Kapat" class="absolute top-4 right-4 w-10 h-10 rounded-full bg-white/15 text-white text-[22px] leading-none hover:bg-white/25">×</button>';
        kutu.querySelector('img').src = kaynak;
        document.body.appendChild(kutu);
        document.documentElement.classList.add('overflow-hidden');
        kutu.querySelector('[data-foto-kapat]').focus();
    }

    function fotoKapat() {
        var kutu = $('[data-foto-goruntuleyici]');
        if (!kutu) return false;
        kutu.remove();
        document.documentElement.classList.remove('overflow-hidden');
        return true;
    }

    function ciftGonderimiEngelle() {
        function serbestBirak(kok) {
            $$('[data-gonderiliyor]', kok).forEach(function (b) {
                b.disabled = false;
                b.removeAttribute('data-gonderiliyor');
                b.removeAttribute('aria-busy');
            });
        }
        document.addEventListener('submit', function (olay) {
            var form = olay.target;
            if (olay.defaultPrevented) return;
            if (form.__gonderiliyor) { olay.preventDefault(); return; }
            form.__gonderiliyor = true;
            setTimeout(function () {
                $$('button[type="submit"], button:not([type])', form).forEach(function (b) {
                    if (b.disabled) return;
                    b.disabled = true;
                    b.setAttribute('data-gonderiliyor', '');
                    b.setAttribute('aria-busy', 'true');
                });
            }, 0);
            setTimeout(function () { form.__gonderiliyor = false; serbestBirak(form); }, 8000);
        });
        window.addEventListener('pageshow', function (olay) {
            if (!olay.persisted) return;
            $$('form').forEach(function (f) { f.__gonderiliyor = false; });
            serbestBirak(document);
        });
    }

    function duzenle(kart) {
        if (!kart || kart.querySelector('[data-satir-duzenleyici]')) return;
        var id = kart.getAttribute('data-gunluk');
        var git = $('[data-gunluk-git]', kart);
        var p = $('[data-gunluk-metin]', kart);
        var asil = p ? p.textContent : '';
        if (p) p.classList.remove('metin-kisa');
        var devam = $('[data-devamini-oku]', kart);
        if (devam) devam.remove();

        var duzenleyici = document.createElement('div');
        duzenleyici.setAttribute('data-satir-duzenleyici', 'true');
        duzenleyici.className = 'flex flex-col gap-2 my-1';
        duzenleyici.innerHTML =
            '<textarea rows="3" maxlength="5000" aria-label="Günlük metni" class="w-full rounded-xl border border-light-outline-variant bg-light-surface-container-low p-3 text-body-md focus:outline-none focus:border-primary"></textarea>' +
            '<div class="flex justify-end gap-2">' +
            '<button type="button" data-iptal class="px-3.5 py-1.5 rounded-full border border-light-outline-variant text-label-md hover:bg-light-surface-container-low">İptal</button>' +
            '<button type="button" data-kaydet class="px-3.5 py-1.5 rounded-full bg-primary text-on-primary text-label-md font-medium">Kaydet</button>' +
            '</div>';
        var alan = $('textarea', duzenleyici);
        alan.value = asil;
        if (p) p.style.display = 'none';
        git.insertBefore(duzenleyici, git.firstChild);
        alan.focus();

        function kapat() {
            duzenleyici.remove();
            if (p) p.style.display = '';
        }
        $('[data-iptal]', duzenleyici).addEventListener('click', kapat);
        $('[data-kaydet]', duzenleyici).addEventListener('click', function () {
            var yeni = alan.value.trim();
            var dugme = this;
            dugme.disabled = true;
            istek('POST', '/islem/gunluk/' + id + '/duzenle', { icerik: yeni })
                .then(function (y) {
                    if (!p && y.icerik) {
                        p = document.createElement('p');
                        p.setAttribute('data-gunluk-metin', '');
                        p.className = 'text-body-md leading-relaxed whitespace-pre-line';
                        git.insertBefore(p, duzenleyici.nextSibling);
                    }
                    if (p) {
                        if (y.icerik) metniYaz(p, y.icerik); else p.remove();
                    }
                    kapat();
                    var bilgi = $('[data-gunluk-bilgi]', kart);
                    if (y.duzenlendi && bilgi && !$('[data-duzenlendi]', bilgi)) {
                        var etiket = document.createElement('span');
                        etiket.setAttribute('data-duzenlendi', '');
                        etiket.className = 'text-light-on-surface-variant font-normal';
                        etiket.textContent = ' · Düzenlendi';
                        bilgi.appendChild(etiket);
                    }
                    uyar('Günlük güncellendi');
                })
                .catch(function (h) {
                    dugme.disabled = false;
                    if (h.message !== 'oturum') uyar(h.message);
                });
        });
    }

    var paylasilan = null;
    var paylasSecili = {};
    var paylasAramaZamanlayici = null;
    var paylasIstekNo = 0;

    function paylasPenceresi() { return $('[data-paylas-penceresi]'); }

    function paylas(d) {
        var adres = window.location.origin + d.getAttribute('data-paylas');
        var baslik = d.getAttribute('data-paylas-metin') || 'Meslek Günlüğü';
        var p = paylasPenceresi();
        if (p) { paylasAc(p, adres, baslik); return; }
        if (navigator.share) {
            navigator.share({ title: baslik, url: adres }).catch(function () {});
        } else {
            baglantiKopyala(adres);
        }
    }

    function baglantiKopyala(adres) {
        if (navigator.clipboard && window.isSecureContext) {
            navigator.clipboard.writeText(adres)
                .then(function () { uyar('Bağlantı kopyalandı'); })
                .catch(function () { window.prompt('Bağlantıyı kopyala:', adres); });
        } else {
            window.prompt('Bağlantıyı kopyala:', adres);
        }
    }

    function paylasAc(p, adres, baslik) {
        paylasilan = { adres: adres, baslik: baslik };
        paylasSecili = {};
        $('[data-paylas-ara]', p).value = '';
        $('[data-paylas-not]', p).value = '';
        paylasGonderAlani();
        goster(p);
        document.documentElement.classList.add('overflow-hidden');
        paylasKisileriYukle('');
        setTimeout(function () { $('[data-paylas-ara]', p).focus(); }, 30);
    }

    function paylasKapat() {
        var p = paylasPenceresi();
        if (!p || p.classList.contains('hidden')) return false;
        gizle(p);
        document.documentElement.classList.remove('overflow-hidden');
        paylasilan = null;
        return true;
    }

    function paylasKisileriYukle(ara) {
        var liste = $('[data-paylas-liste]');
        var no = ++paylasIstekNo;
        if (!liste.children.length) {
            liste.innerHTML = '<p class="py-10 text-center text-body-sm text-light-on-surface-variant">Yükleniyor...</p>';
        }
        parcaGetir('/paylas/kisiler?ara=' + encodeURIComponent(ara))
            .then(function (html) {
                if (no !== paylasIstekNo) return;
                liste.innerHTML = html;
                $$('[data-paylas-kisi]', liste).forEach(function (k) {
                    paylasKisiIsaretle(k, !!paylasSecili[k.getAttribute('data-kullanici')]);
                });
            })
            .catch(function () {
                if (no !== paylasIstekNo) return;
                liste.innerHTML = '<p class="py-10 text-center text-body-sm text-error">Kişiler yüklenemedi. Tekrar dene.</p>';
            });
    }

    function paylasKisiIsaretle(k, secili) {
        k.setAttribute('aria-pressed', secili ? 'true' : 'false');
        var isaret = $('[data-paylas-isaret]', k);
        isaret.classList.toggle('bg-primary', secili);
        isaret.classList.toggle('border-primary', secili);
        isaret.classList.toggle('border-light-outline', !secili);
        $('svg', isaret).classList.toggle('hidden', !secili);
    }

    function paylasKisiSec(k) {
        var kadi = k.getAttribute('data-kullanici');
        if (paylasSecili[kadi]) delete paylasSecili[kadi];
        else paylasSecili[kadi] = k.getAttribute('data-ad');
        paylasKisiIsaretle(k, !!paylasSecili[kadi]);
        paylasGonderAlani();
    }

    function paylasGonderAlani() {
        var sayi = Object.keys(paylasSecili).length;
        var alan = $('[data-paylas-gonder-alani]');
        if (sayi) goster(alan); else gizle(alan);
        $('[data-paylas-gonder-metin]').textContent = sayi > 1 ? 'Gönder (' + sayi + ')' : 'Gönder';
    }

    function gonderimYap(kadi, adres, not) {
        var yol = '/islem/mesajlar/' + encodeURIComponent(kadi);
        return istek('POST', yol, { icerik: adres }).then(function () {
            if (not) return istek('POST', yol, { icerik: not });
            return null;
        });
    }

    function paylasGonder(dugme) {
        var kisiler = Object.keys(paylasSecili);
        if (!kisiler.length || !paylasilan || dugme.disabled) return;
        var not = $('[data-paylas-not]').value.trim();
        var adres = paylasilan.adres;
        dugme.disabled = true;
        dugme.setAttribute('aria-busy', 'true');
        var gonderimler = [];
        for (var i = 0; i < kisiler.length; i++) {
            gonderimler.push(gonderimYap(kisiler[i], adres, not));
        }
        Promise.all(gonderimler).then(function () {
            var ilk = paylasSecili[kisiler[0]];
            paylasKapat();
            uyar(kisiler.length === 1 ? 'Günlük ' + ilk + ' kişisine gönderildi' : 'Günlük ' + kisiler.length + ' kişiye gönderildi');
        }).catch(function (h) {
            uyar(h && h.message && h.message !== 'oturum' ? h.message : 'Gönderilemedi, tekrar dene');
        }).then(function () {
            dugme.disabled = false;
            dugme.removeAttribute('aria-busy');
        });
    }

    function paylasPenceresiniHazirla() {
        var p = paylasPenceresi();
        if (!p) return;
        $('[data-paylas-ara]', p).addEventListener('input', function (o) {
            var metin = o.target.value.trim();
            clearTimeout(paylasAramaZamanlayici);
            paylasAramaZamanlayici = setTimeout(function () { paylasKisileriYukle(metin); }, 200);
        });
        $('[data-paylas-not]', p).addEventListener('keydown', function (o) {
            if (o.key === 'Enter') { o.preventDefault(); paylasGonder($('[data-paylas-gonder]', p)); }
        });
        p.addEventListener('click', function (o) {
            var h = o.target, d;
            if (h === p || h.closest('[data-paylas-kapat]')) { paylasKapat(); return; }
            if ((d = h.closest('[data-paylas-kisi]'))) { paylasKisiSec(d); return; }
            if ((d = h.closest('[data-paylas-gonder]'))) { paylasGonder(d); return; }
            if (h.closest('[data-paylas-kopyala]')) {
                var adres = paylasilan && paylasilan.adres;
                paylasKapat();
                if (adres) baglantiKopyala(adres);
            }
        });
    }

    function kisiOnerileri() {
        $$('[data-kullanici-oneri]').forEach(function (girdi) {
            var form = girdi.closest('form');
            var kutu = form && $('[data-oneri-kutusu]', form);
            if (!kutu) return;
            var zamanlayici = null, istekNo = 0, sonMetin = null;

            function kapat() {
                kutu.classList.remove('block');
                kutu.classList.add('hidden');
                girdi.setAttribute('aria-expanded', 'false');
            }
            function ac() {
                if (!kutu.children.length) return;
                kutu.classList.remove('hidden');
                kutu.classList.add('block');
                girdi.setAttribute('aria-expanded', 'true');
            }
            function secenekler() { return $$('[data-oneri]', kutu); }
            function isaretle(sira) {
                secenekler().forEach(function (o, i) {
                    var secili = i === sira;
                    o.classList.toggle('bg-light-surface-container-low', secili);
                    o.setAttribute('aria-selected', secili ? 'true' : 'false');
                    if (secili) o.scrollIntoView({ block: 'nearest' });
                });
            }
            function seciliSira() {
                return secenekler().findIndex(function (o) { return o.getAttribute('aria-selected') === 'true'; });
            }
            function yukle() {
                var metin = girdi.value.trim().replace(/^@/, '');
                if (!metin) { sonMetin = ''; kutu.innerHTML = ''; kapat(); return; }
                if (metin === sonMetin) { ac(); return; }
                var no = ++istekNo;
                parcaGetir('/arama/oneriler?q=' + encodeURIComponent(metin))
                    .then(function (html) {
                        if (no !== istekNo) return;
                        sonMetin = metin;
                        kutu.innerHTML = html;
                        if (document.activeElement === girdi) ac();
                    })
                    .catch(function () { if (no === istekNo) kapat(); });
            }

            girdi.addEventListener('input', function () {
                clearTimeout(zamanlayici);
                zamanlayici = setTimeout(yukle, 180);
            });
            girdi.addEventListener('focus', function () { if (girdi.value.trim()) yukle(); });
            girdi.addEventListener('keydown', function (o) {
                var acik = !kutu.classList.contains('hidden');
                var liste = secenekler();
                if (o.key === 'ArrowDown' || o.key === 'ArrowUp') {
                    if (!acik || !liste.length) return;
                    o.preventDefault();
                    var sira = seciliSira();
                    sira = o.key === 'ArrowDown' ? (sira + 1) % liste.length : (sira <= 0 ? liste.length - 1 : sira - 1);
                    isaretle(sira);
                } else if (o.key === 'Enter' && acik) {
                    var secili = liste[seciliSira()];
                    if (secili && secili.tagName === 'A') { o.preventDefault(); window.location.href = secili.href; }
                } else if (o.key === 'Escape' && acik) {
                    o.stopPropagation();
                    kapat();
                }
            });
            document.addEventListener('click', function (o) { if (!form.contains(o.target)) kapat(); });
            form.addEventListener('focusout', function () {
                setTimeout(function () { if (!form.contains(document.activeElement)) kapat(); }, 120);
            });
        });
    }

    function paylasilanGunlukId(icerik) {
        var e = /^\s*(?:https?:\/\/[^\s\/]+)?\/gunluk\/(\d{1,9})\/?\s*$/.exec(icerik || '');
        return e ? e[1] : null;
    }

    function mesajOzeti(icerik) {
        return paylasilanGunlukId(icerik) ? 'Paylaşılan günlük' : icerik;
    }

    function devam(d) {
        var kutu = d.closest('[data-devam-kutusu]');
        d.disabled = true;
        d.textContent = 'Yükleniyor...';
        parcaGetir(d.getAttribute('data-adres'))
            .then(function (metin) {
                var sablon = document.createElement('template');
                sablon.innerHTML = metin.trim();
                var liste = kutu.parentNode;
                kutu.replaceWith(sablon.content);
                metinleriKisalt(liste);
            })
            .catch(function () {
                d.disabled = false;
                d.textContent = 'Daha fazla göster';
                uyar('Yüklenemedi, tekrar dene');
            });
    }

    var SECILI_SINIF = 'p-4 rounded-2xl bg-primary text-on-primary font-headline text-label-lg text-left';
    var NORMAL_SINIF = 'p-4 rounded-2xl bg-light-surface border border-light-outline-variant font-headline text-label-lg text-left hover:border-primary';

    function meslekSec(kok, oge) {
        $$('[data-meslek-ogesi]', kok).forEach(function (o) {
            var secili = o === oge;
            o.className = secili ? SECILI_SINIF : NORMAL_SINIF;
            o.setAttribute('data-secili', secili ? 'true' : 'false');
            o.textContent = o.getAttribute('data-ad') + (secili ? ' ✓' : '');
        });
        var devamDugme = $('[data-meslek-devam]', kok);
        if (devamDugme) devamDugme.disabled = false;
        var girdi = kok.matches('form') ? $('[data-meslek-girdi]', kok) : null;
        if (girdi) girdi.value = oge.getAttribute('data-id');
    }

    function meslekSuz(kok, metin) {
        var aranan = kucuk(metin.trim());
        var gorunen = 0;
        $$('[data-meslek-ogesi]', kok).forEach(function (o) {
            var uygun = !aranan || kucuk(o.getAttribute('data-ad')).indexOf(aranan) !== -1;
            o.classList.toggle('hidden', !uygun);
            if (uygun) gorunen++;
        });
        var yok = $('[data-meslek-yok]', kok);
        if (yok) yok.classList.toggle('hidden', gorunen > 0);
    }

    function meslekPenceresi(ac) {
        var p = $('[data-meslek-penceresi]');
        if (!p) return;
        if (ac) {
            goster(p);
            var ara = $('[data-meslek-ara]', p);
            ara.value = '';
            meslekSuz(p, '');
            var secili = $('[data-meslek-ogesi][data-secili="true"]', p);
            if (secili) secili.scrollIntoView({ block: 'center' });
            setTimeout(function () { ara.focus(); }, 30);
        } else {
            gizle(p);
        }
    }

    function meslekOnayla() {
        var p = $('[data-meslek-penceresi]');
        var secili = $('[data-meslek-ogesi][data-secili="true"]', p);
        if (p.getAttribute('data-mod') === 'filtre') {
            var sayfa = $('[data-arama-sayfasi]');
            var adres = (sayfa ? sayfa.getAttribute('data-taban') : '/arama') + '?sekme=' +
                encodeURIComponent(sayfa ? sayfa.getAttribute('data-sekme') : 'populer');
            var q = sayfa ? sayfa.getAttribute('data-q') : '';
            if (q) adres += '&q=' + encodeURIComponent(q);
            adres += '&meslekId=' + (secili && secili.getAttribute('data-id') ? secili.getAttribute('data-id') : '0');
            window.location.href = adres;
            return;
        }
        if (secili) {
            var girdi = $('[data-meslek-girdi]');
            var etiket = $('[data-meslek-etiket]');
            if (girdi) girdi.value = secili.getAttribute('data-id');
            if (etiket) etiket.textContent = secili.getAttribute('data-ad');
        }
        meslekPenceresi(false);
    }

    function girisSekmesi(ad) {
        $$('[data-sekme-dugme]').forEach(function (d) {
            var aktif = d.getAttribute('data-sekme-dugme') === ad;
            d.className = 'py-2.5 rounded-xl text-label-lg ' + (aktif ? 'bg-primary text-on-primary' : 'text-light-on-surface-variant');
            d.setAttribute('aria-selected', aktif ? 'true' : 'false');
        });
        $$('[data-form]').forEach(function (f) {
            var aktif = f.getAttribute('data-form') === ad;
            f.classList.toggle('hidden', !aktif);
            f.classList.toggle('flex', aktif);
        });
    }

    function yazmaEkrani() {
        var form = $('[data-yaz-formu]');
        if (!form) return;
        var metin = $('[data-yaz-metin]', form);
        var sayac = $('[data-yaz-sayac]', form);
        var gonder = $('[data-yaz-gonder]', form);
        var fotoGirdi = $('[data-foto-girdi]', form);
        var onizleme = $('[data-foto-onizleme]', form);
        var resim = $('[data-foto-resim]', form);
        var kaldirGirdi = $('[data-foto-kaldir-girdi]', form);
        var pencere = $('[data-taslak-penceresi]');
        var ilkMetin = metin.value;
        var degisti = false;
        var gonderiliyor = false;
        var gidilecek = null;

        function fotoVar() {
            return (fotoGirdi.files && fotoGirdi.files.length > 0) || !onizleme.classList.contains('hidden');
        }
        function guncelle() {
            sayac.textContent = metin.value.length + ' / 5000';
            gonder.disabled = !metin.value.trim() && !fotoVar();
        }
        metin.addEventListener('input', function () { degisti = metin.value !== ilkMetin; guncelle(); });
        metin.addEventListener('keydown', function (olay) {
            if (olay.key === 'Enter' && (olay.ctrlKey || olay.metaKey) && !gonder.disabled) {
                olay.preventDefault();
                if (form.requestSubmit) form.requestSubmit(gonder); else gonder.click();
            }
        });
        fotoGirdi.addEventListener('change', function () {
            var dosya = fotoGirdi.files && fotoGirdi.files[0];
            if (dosya) {
                resim.src = URL.createObjectURL(dosya);
                onizleme.classList.remove('hidden');
                kaldirGirdi.value = 'false';
                degisti = true;
            }
            guncelle();
        });
        $('[data-foto-kaldir]', form).addEventListener('click', function () {
            fotoGirdi.value = '';
            resim.removeAttribute('src');
            onizleme.classList.add('hidden');
            kaldirGirdi.value = 'true';
            degisti = true;
            guncelle();
        });
        form.addEventListener('submit', function () { gonderiliyor = true; });

        document.addEventListener('click', function (olay) {
            var baglanti = olay.target.closest('a[href]');
            if (!baglanti || gonderiliyor || olay.defaultPrevented) return;
            if (!degisti || (!metin.value.trim() && !fotoVar())) return;
            if (baglanti.target === '_blank' || baglanti.getAttribute('href').charAt(0) === '#') return;
            olay.preventDefault();
            gidilecek = baglanti.href;
            goster(pencere);
        }, true);
        $('[data-taslak-evet]', pencere).addEventListener('click', function () {
            gonderiliyor = true;
            form.action = form.getAttribute('data-taslak-adresi');
            form.submit();
        });
        $('[data-taslak-vazgec]', pencere).addEventListener('click', function () {
            gonderiliyor = true;
            window.location.href = gidilecek || '/';
        });
        pencere.addEventListener('click', function (olay) { if (olay.target === pencere) gizle(pencere); });
        guncelle();
    }

    var aiGecmis = [];
    var AI_SAKLAMA = 'ai-gecmis';

    function aiBalon(rol, metin) {
        var kutu = $('[data-ai-mesajlar]');
        var b = document.createElement('div');
        b.className = rol === 'kullanici'
            ? 'self-end max-w-[85%] px-4 py-2.5 rounded-2xl rounded-tr-sm bg-primary text-on-primary text-body-md whitespace-pre-line break-words'
            : 'self-start max-w-[85%] px-4 py-2.5 rounded-2xl rounded-tl-sm bg-light-surface-container-low text-body-md whitespace-pre-line break-words';
        b.setAttribute('data-ai-balon', rol);
        b.textContent = metin;
        kutu.appendChild(b);
        kutu.scrollTop = kutu.scrollHeight;
        return b;
    }

    function aiYaziyor() {
        var b = aiBalon('asistan', '');
        b.classList.add('ai-yaziyor', 'text-light-on-surface-variant');
        b.setAttribute('aria-label', 'Yanıt yazılıyor');
        b.innerHTML = '<span></span><span></span><span></span>';
        return b;
    }

    function aiSakla() {
        try { sessionStorage.setItem(AI_SAKLAMA, JSON.stringify(aiGecmis.slice(-20))); } catch (e) {}
    }

    function aiDurum() {
        var panel = $('[data-ai-panel]');
        if (!panel) return;
        var dolu = $$('[data-ai-balon]', panel).length > 0;
        $$('[data-ai-oneri]', panel).forEach(function (d) { d.parentElement.classList.toggle('hidden', dolu); });
        var temizle = $('[data-ai-temizle]', panel);
        if (temizle) temizle.classList.toggle('hidden', !dolu);
    }

    function aiAcik() {
        var panel = $('[data-ai-panel]');
        return !!panel && !panel.classList.contains('hidden');
    }

    function aiPanel(ac) {
        var panel = $('[data-ai-panel]');
        var dugme = $('[data-ai-dugme]');
        if (!panel || !dugme) return;
        if (ac) goster(panel); else gizle(panel);
        dugme.setAttribute('aria-expanded', ac ? 'true' : 'false');
        dugme.setAttribute('aria-label', ac ? 'Asistanı kapat' : 'Meslek Günlüğü AI');
        var simge = $('[data-ai-dugme-simge]', dugme);
        if (simge) simge.setAttribute('href', SIMGELER + (ac ? 'expand_more' : 'auto_awesome'));
        dugme.classList.toggle('max-sm:hidden', ac);
        if (ac) {
            var kutu = $('[data-ai-mesajlar]', panel);
            kutu.scrollTop = kutu.scrollHeight;
            var girdi = $('[data-ai-girdi]', panel);
            if (!girdi.disabled) girdi.focus();
        }
    }

    function trendKutusu() {
        var dugme = $('[data-trend-daha]');
        if (!dugme) return;
        var ekler = $$('[data-trend-ogesi]').slice(5);
        dugme.addEventListener('click', function () {
            var ac = dugme.getAttribute('data-acik') !== 'true';
            ekler.forEach(function (o) { o.classList.toggle('hidden', !ac); });
            dugme.setAttribute('data-acik', ac ? 'true' : 'false');
            dugme.textContent = ac ? 'Daha az göster' : 'Daha fazla göster';
        });
    }

    function aiAsistan() {
        var dugme = $('[data-ai-dugme]');
        var panel = $('[data-ai-panel]');
        if (!dugme || !panel) return;
        var form = $('[data-ai-form]', panel);
        var girdi = $('[data-ai-girdi]', panel);
        var gonder = $('[data-ai-gonder]', panel);
        var bekliyor = false;

        try { aiGecmis = JSON.parse(sessionStorage.getItem(AI_SAKLAMA) || '[]'); } catch (e) { aiGecmis = []; }
        aiGecmis.forEach(function (m) { aiBalon(m.rol, m.icerik); });
        aiDurum();

        function girdiGuncelle() {
            gonder.disabled = bekliyor || !girdi.value.trim();
            if (!aiAcik()) return;
            girdi.style.height = 'auto';
            girdi.style.height = Math.min(girdi.scrollHeight + 2, 128) + 'px';
        }

        dugme.addEventListener('click', function () { aiPanel(!aiAcik()); girdiGuncelle(); });
        $('[data-ai-kapat]', panel).addEventListener('click', function () { aiPanel(false); dugme.focus(); });

        $('[data-ai-temizle]', panel).addEventListener('click', function () {
            aiGecmis = [];
            aiSakla();
            $$('[data-ai-balon]', panel).forEach(function (b) { b.remove(); });
            aiDurum();
            girdi.focus();
        });

        $$('[data-ai-oneri]', panel).forEach(function (o) {
            o.addEventListener('click', function () {
                girdi.value = o.textContent.trim();
                girdiGuncelle();
                form.requestSubmit ? form.requestSubmit() : form.dispatchEvent(new Event('submit', { cancelable: true }));
            });
        });

        girdi.addEventListener('input', girdiGuncelle);
        girdi.addEventListener('keydown', function (olay) {
            if (olay.key === 'Enter' && !olay.shiftKey && !olay.isComposing) {
                olay.preventDefault();
                if (!gonder.disabled) form.requestSubmit ? form.requestSubmit() : form.dispatchEvent(new Event('submit', { cancelable: true }));
            }
        });

        form.addEventListener('submit', function (olay) {
            olay.preventDefault();
            var metin = girdi.value.trim();
            if (!metin || bekliyor) return;
            girdi.value = '';
            aiBalon('kullanici', metin);
            aiDurum();
            if (panel.getAttribute('data-misafir') === 'true') {
                aiBalon('asistan', 'Asistanı kullanmak için giriş yapman gerekiyor.');
                girdiGuncelle();
                return;
            }
            aiGecmis.push({ rol: 'kullanici', icerik: metin });
            var yaziyor = aiYaziyor();
            bekliyor = true;
            girdiGuncelle();
            istek('POST', '/islem/yapay-zeka', { mesajlar: aiGecmis.slice(-20) })
                .then(function (y) {
                    yaziyor.remove();
                    aiBalon('asistan', y.yanit);
                    aiGecmis.push({ rol: 'asistan', icerik: y.yanit });
                    aiSakla();
                })
                .catch(function (h) {
                    yaziyor.remove();
                    aiGecmis.pop();
                    if (h.message !== 'oturum') aiBalon('asistan', h.message || 'Bir hata oluştu, tekrar dene.');
                })
                .then(function () {
                    bekliyor = false;
                    girdiGuncelle();
                    aiDurum();
                    girdi.focus();
                });
        });
        girdiGuncelle();
    }

    function mesajEkle(m) {
        var alan = $('[data-mesaj-alani]');
        if (!alan) return;
        var yok = $('[data-mesaj-yok]', alan);
        if (yok) yok.remove();
        var b = document.createElement('div');
        b.setAttribute('data-mesaj', '');
        var gid = paylasilanGunlukId(m.icerik);
        if (gid) {
            b.className = m.benden ? 'self-end' : 'self-start';
            alan.appendChild(b);
            parcaGetir('/mesajlar/paylasilan/' + gid)
                .then(function (html) { b.innerHTML = html; })
                .catch(function () {
                    var a = document.createElement('a');
                    a.href = '/gunluk/' + gid;
                    a.className = 'block p-3.5 rounded-2xl border border-light-outline-variant text-body-sm vurgu';
                    a.textContent = 'Paylaşılan günlüğü aç';
                    b.appendChild(a);
                })
                .then(function () { alan.scrollTop = alan.scrollHeight; });
            alan.scrollTop = alan.scrollHeight;
            return;
        }
        b.className = m.benden
            ? 'self-end max-w-xs p-3.5 rounded-2xl rounded-tr-sm bg-primary text-on-primary text-body-md'
            : 'self-start max-w-xs p-3.5 rounded-2xl rounded-tl-sm bg-light-surface-container-low border border-light-outline-variant/60 text-body-md';
        var s = document.createElement('span');
        s.className = 'whitespace-pre-line break-words';
        s.textContent = m.icerik;
        b.appendChild(s);
        alan.appendChild(b);
        alan.scrollTop = alan.scrollHeight;
    }

    function sohbetListesiniGuncelle(kisi, m, okunmamisArtir) {
        var liste = $('[data-sohbet-listesi]');
        var satir = liste ? $('[data-sohbet-kisi="' + kisi + '"]', liste) : null;
        if (!satir) return false;
        $('[data-sohbet-son]', satir).textContent = (m.benden ? 'Sen: ' : '') + mesajOzeti(m.icerik);
        var zaman = new Date(m.olusturmaZamani || Date.now());
        $('[data-sohbet-zaman]', satir).textContent =
            ('0' + zaman.getHours()).slice(-2) + ':' + ('0' + zaman.getMinutes()).slice(-2);
        if (okunmamisArtir) {
            var rozet = $('[data-sohbet-okunmamis]', satir);
            if (!rozet) {
                rozet = document.createElement('span');
                rozet.setAttribute('data-sohbet-okunmamis', '');
                rozet.className = 'min-w-[20px] h-5 px-1.5 rounded-full bg-secondary text-on-secondary text-label-sm flex items-center justify-center shrink-0';
                rozet.textContent = '0';
                $('[data-sohbet-son]', satir).parentNode.appendChild(rozet);
            }
            rozet.textContent = (parseInt(rozet.textContent, 10) || 0) + 1;
        }
        liste.insertBefore(satir, liste.firstChild);
        return true;
    }

    function sohbetEkrani() {
        var sohbet = $('[data-sohbet]');
        if (!sohbet) return;
        var alan = $('[data-mesaj-alani]', sohbet);
        alan.scrollTop = alan.scrollHeight;
        var form = $('[data-mesaj-formu]', sohbet);
        form.addEventListener('submit', function (olay) {
            var girdi = $('input[name=icerik]', form);
            var metin = girdi.value.trim();
            if (!metin) { olay.preventDefault(); return; }
            if (window.soketleGonder(sohbet.getAttribute('data-karsi'), metin)) {
                olay.preventDefault();
                girdi.value = '';
            }
        });
    }

    document.addEventListener('click', function (olay) {
        var h = olay.target;
        var d;

        if ((d = h.closest('[data-tema-anahtar]'))) { temaDegistir(); return; }
        if (h.closest('[data-kenar-ac]')) { kenar(true); return; }
        if (h.closest('[data-kenar-arka]')) { kenar(false); return; }

        if ((d = h.closest('[data-menu-dugme]'))) {
            var menu = d.parentNode.querySelector('[data-menu]');
            menuleriKapat(menu);
            menu.classList.toggle('hidden');
            return;
        }
        if (!h.closest('[data-menu]')) menuleriKapat();

        if ((d = h.closest('[data-duzenle]'))) {
            menuleriKapat();
            duzenle(d.closest('[data-gunluk-karti]'));
            return;
        }
        if ((d = h.closest('[data-etkilesim]'))) { etkilesim(d); return; }
        if ((d = h.closest('[data-paylas]'))) { olay.preventDefault(); paylas(d); return; }
        if ((d = h.closest('[data-devam]'))) { devam(d); return; }

        if (h.closest('[data-meslek-ac]')) { meslekPenceresi(true); return; }
        if (h.closest('[data-meslek-kapat]')) { meslekPenceresi(false); return; }
        if (h.matches('[data-meslek-penceresi]')) { meslekPenceresi(false); return; }
        if ((d = h.closest('[data-meslek-ogesi]'))) {
            meslekSec(d.closest('[data-meslek-penceresi], [data-meslek-sayfasi]'), d);
            return;
        }
        if (h.closest('[data-meslek-penceresi] [data-meslek-devam]')) { meslekOnayla(); return; }

        if ((d = h.closest('[data-pencere-ac]'))) { goster($('[data-pencere="' + d.getAttribute('data-pencere-ac') + '"]')); return; }
        if ((d = h.closest('[data-pencere-kapat]'))) { gizle(d.closest('[data-pencere]')); return; }
        if (h.matches('[data-pencere]')) { gizle(h); return; }
        if (h.matches('[data-onay-penceresi]')) { gizle(h); return; }

        if ((d = h.closest('[data-sekme-dugme]'))) { girisSekmesi(d.getAttribute('data-sekme-dugme')); return; }

        if ((d = h.closest('[data-devamini-oku]'))) { devaminiOku(d); return; }
        if ((d = h.closest('[data-foto-buyut]'))) { fotoGoster(d.getAttribute('src')); return; }
        if (h.closest('[data-foto-goruntuleyici]')) { fotoKapat(); return; }

        if ((d = h.closest('[data-gunluk-git]')) && !h.closest('a, button, textarea, [data-satir-duzenleyici]')) {
            var secim = window.getSelection && window.getSelection().toString();
            var adres = d.getAttribute('data-adres');
            if (!secim && adres && adres !== window.location.pathname) window.location.href = adres;
        }
    });

    document.addEventListener('submit', function (olay) {
        var form = olay.target;
        if (form.hasAttribute('data-onay') && !form.__onaylandi) {
            olay.preventDefault();
            onayIste(form.getAttribute('data-onay-baslik'), form.getAttribute('data-onay'),
                form.getAttribute('data-onay-dugme'), function () {
                    form.__onaylandi = true;
                    form.submit();
                });
        }
    });

    document.addEventListener('change', function (olay) {
        if (olay.target.matches('[data-otomatik]') || olay.target.closest('form[data-otomatik]')) {
            olay.target.form.submit();
        }
    });

    document.addEventListener('input', function (olay) {
        if (olay.target.matches('[data-meslek-ara]')) {
            meslekSuz(olay.target.closest('[data-meslek-penceresi], [data-meslek-sayfasi]'), olay.target.value);
        }
    });

    document.addEventListener('keydown', function (olay) {
        if (olay.key === 'Escape') {
            if (fotoKapat()) return;
            if (paylasKapat()) return;
            kenar(false);
            menuleriKapat();
            meslekPenceresi(false);
            gizle($('[data-onay-penceresi]'));
            $$('[data-pencere]').forEach(gizle);
            if (aiAcik()) aiPanel(false);
        }
    });

    function rozetArtir(tur) {
        $$('[data-rozet="' + tur + '"]').forEach(function (r) {
            var sayi = (parseInt(r.textContent, 10) || 0) + 1;
            r.textContent = sayi > 99 ? '99+' : sayi;
            r.classList.remove('hidden');
        });
    }

    var soket = null;

    function soketBaslat() {
        if (!window.StompJs || !girisli) return;
        var adres = (location.protocol === 'https:' ? 'wss://' : 'ws://') + location.host + '/ws';
        soket = new StompJs.Client({ brokerURL: adres, reconnectDelay: 5000, heartbeatIncoming: 0, heartbeatOutgoing: 0 });

        soket.onConnect = function () {
            soket.subscribe('/user/queue/mesajlar', function (ileti) {
                var m = JSON.parse(ileti.body);
                var sohbet = $('[data-sohbet]');
                var karsi = m.benden ? m.aliciKullaniciAdi : m.gonderen.kullaniciAdi;
                if (sohbet && sohbet.getAttribute('data-karsi') === karsi) {
                    mesajEkle(m);
                    sohbetListesiniGuncelle(karsi, m, false);
                    if (!m.benden) istek('POST', '/islem/mesajlar/' + encodeURIComponent(karsi) + '/okundu').catch(function () {});
                    return;
                }
                if (m.benden) return;
                rozetArtir('mesaj');
                sohbetListesiniGuncelle(karsi, m, true);
                if (m.bildirimGoster) uyar(m.gonderen.adSoyad + ': ' + mesajOzeti(m.icerik));
            });
            soket.subscribe('/user/queue/bildirimler', function () {
                rozetArtir('bildirim');
            });
            soket.subscribe('/user/queue/hatalar', function (ileti) {
                uyar(JSON.parse(ileti.body).mesaj);
            });
        };
        soket.activate();
    }

    window.soketleGonder = function (alici, icerik) {
        if (!soket || !soket.connected) return false;
        soket.publish({ destination: '/app/mesaj.gonder', body: JSON.stringify({ alici: alici, icerik: icerik }) });
        return true;
    };

    window.addEventListener('pageshow', function (olay) {
        if (!olay.persisted || !girisli) return;
        istek('GET', '/islem/sayilar').then(function (s) {
            [['bildirim', s.bildirim], ['mesaj', s.mesaj]].forEach(function (x) {
                $$('[data-rozet="' + x[0] + '"]').forEach(function (r) {
                    r.textContent = x[1] > 99 ? '99+' : x[1];
                    r.classList.toggle('hidden', !x[1]);
                });
            });
        }).catch(function () {});
    });

    temaGuncelle();
    var uyariKutusu = $('[data-uyari]');
    if (uyariKutusu && !$('[data-form-hata]')) uyar(uyariKutusu.getAttribute('data-ilk-hata') || uyariKutusu.getAttribute('data-ilk-bilgi'));
    var girisSayfasi = $('[data-giris-sayfasi]');
    if (girisSayfasi) girisSekmesi(girisSayfasi.getAttribute('data-kayit-sekmesi') === 'true' ? 'kayit' : 'giris');
    yazmaEkrani();
    sohbetEkrani();
    aiAsistan();
    trendKutusu();
    metinleriKisalt();
    ciftGonderimiEngelle();
    paylasPenceresiniHazirla();
    kisiOnerileri();
    soketBaslat();
})();
