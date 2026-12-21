# Pagina beta Streets of Sibiu: pregătire și urcare pe hosting

Pagina are trei părți:
- **`index.php`:** descărcarea jocului, codul QR, instrucțiuni;
- **`feedback.php`:** formularul, pe care butonul Feedback din joc îl deschide completat cu versiunea și telefonul;
- **`results.php`:** răspunsurile, cu parolă, plus export CSV/JSON.

Nu are nevoie de bază de date: răspunsurile se salvează în `data/responses.php`.

## Cerințe pentru hosting

- PHP 8.0 sau mai nou, cu extensia `mbstring` (standard pe aproape orice hosting).
- Folderul `data/` trebuie să poată fi scris de PHP (permisiuni 755 sau 775).
- HTTPS recomandat (în cPanel: SSL/TLS → Let's Encrypt, gratuit).

## Pașii, o singură dată (pe calculatorul vostru, în folderul proiectului)

1. **Config și parolă:**
   ```
   php tools/beta/make_config.php
   ```
   Scrie `beta-site/config.php` (nu intră în git) și afișează **o singură dată** parola pentru `results.php`. Notați-o.
2. **APK-ul beta**, cu adresa reală a formularului (înlocuiți domeniul):
   ```
   tools/beta/build_beta.sh https://DOMENIUL-VOSTRU/streets-of-sibiu/feedback.php
   ```
   Pune `streets-of-sibiu-1.0-beta1.apk` în `beta-site/`. Este semnat cu cheia de release.
3. **Codul QR** al paginii (o dată: `pip3 install qrcode pillow`):
   ```
   python3 tools/beta/make_qr.py https://DOMENIUL-VOSTRU/streets-of-sibiu/
   ```

## Urcarea

Cu File Manager din cPanel sau prin FTP, copiați **tot conținutul** folderului `beta-site/` în `public_html/streets-of-sibiu/`. Includeți și fișierele ascunse `.htaccess` (din rădăcină și din `data/`), `config.php` și APK-ul. `README.md` nu e necesar.

## Verificarea înainte de a trimite linkul

1. Deschideți `https://DOMENIUL-VOSTRU/streets-of-sibiu/` pe un telefon Android, descărcați și instalați jocul.
2. Din meniul jocului apăsați **Feedback**: formularul trebuie să apară cu versiunea și telefonul completate. Trimiteți un răspuns de test.
3. Deschideți `.../results.php`, intrați cu parola și verificați răspunsul.
4. Deschideți `.../data/responses.php` în browser: pagina trebuie să fie **goală** (datele sunt protejate).
5. Ștergeți răspunsurile de test: în File Manager ștergeți `data/responses.php` (se recreează la primul răspuns real).

## O versiune nouă (de ex. beta2)

1. În `app/build.gradle.kts` creșteți `versionCode` și schimbați `versionName` (de ex. `3` și `"1.0-beta2"`).
2. Rulați din nou `tools/beta/build_beta.sh …` și urcați APK-ul nou.
3. În `config.php` de pe server schimbați `apk_file` și `version`.
4. Testerii instalează noul APK peste cel vechi; progresul nu se pierde, pentru că jocul nu salvează progres.

## Date personale

Formularul nu cere nume, e-mail sau alte date personale și nu salvează adresa IP. Pentru limitarea spam-ului se păstrează câteva minute doar o amprentă criptografică a IP-ului, în `data/rate.php`. Câmpurile completate automat de joc sunt versiunea, modelul telefonului, versiunea de Android și, dacă jocul s-a închis neașteptat, primele rânduri ale erorii.
