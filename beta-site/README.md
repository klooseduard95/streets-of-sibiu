# Pagina beta Streets of Sibiu: pregătire și urcare pe hosting

Pagina are trei părți:
- **`index.php`:** descărcarea jocului, codul QR, instrucțiuni;
- **`feedback.php`:** formularul, pe care butonul Feedback din joc îl deschide completat cu versiunea, telefonul și versiunea de Android; cine intră direct de pe site le alege în formular (lista de versiuni vine din `version` din `config.php`);
- **`results.php`:** răspunsurile, cu parolă, plus export CSV/JSON.

Răspunsurile se salvează într-o bază de date **MySQL/MariaDB**, așa că mai multe persoane pot trimite feedback în același timp. Testat local cu 40 de trimiteri simultane: toate cele 40 au fost salvate, cu diacritice și emoji. Tabelele (`feedback`, `rate_limit`) se creează singure la prima folosire.

## Cerințe pentru hosting

- PHP 7.4 sau mai nou, **recomandat 8.2+** (7.4 nu mai primește actualizări de securitate; în cPanel: *MultiPHP Manager* sau *Select PHP Version*), cu extensia `pdo_mysql` (`mbstring` e folosită dacă există, dar nu e obligatorie).
- O bază de date MySQL sau MariaDB.
- **HTTPS obligatoriu** (în cPanel: SSL/TLS → Let's Encrypt, gratuit). Android blochează trimiterea automată a erorilor prin HTTP necriptat.

## Pașii, o singură dată (pe calculatorul vostru, în folderul proiectului)

1. **Baza de date**, în cPanel → *MySQL Databases*:
   - creați o bază (de ex. `cont_sosfeedback`);
   - creați un utilizator cu o parolă puternică;
   - la *Add User To Database* dați-i toate drepturile (*ALL PRIVILEGES*) pe baza respectivă.

   Numele complete (cu prefixul contului) le vedeți pe aceeași pagină.
2. **Config și parolă de admin:**
   ```
   php tools/beta/make_config.php
   ```
   Întreabă gazda (de obicei `localhost`), numele bazei, utilizatorul și parola bazei; parola nu se vede când o tastați. Scrie `beta-site/config.php` (nu intră în git) și afișează **o singură dată** parola pentru `results.php`. Notați-o.
3. **APK-ul beta**, cu adresa reală a formularului (înlocuiți domeniul):
   ```
   tools/beta/build_beta.sh https://mobile.klooseduard.ro/feedback.php
   ```
   Pune `streets-of-sibiu-1.0-beta1.apk` în `beta-site/`. Este semnat cu cheia de release.
4. **Codul QR** al paginii (o dată: `pip3 install qrcode pillow`):
   ```
   python3 tools/beta/make_qr.py https://mobile.klooseduard.ro/
   ```

## Urcarea

Adresa paginii: **https://mobile.klooseduard.ro/** (un subdomeniu, deci fișierele merg direct în folderul lui, nu într-un subfolder).

1. În cPanel → *Domains* (sau *Subdomains*): creați `mobile.klooseduard.ro`, dacă nu există. Notați **Document Root** (de ex. `public_html/mobile` sau `mobile.klooseduard.ro`).
2. Tot acolo, la *SSL/TLS Status*: rulați AutoSSL / Let's Encrypt pentru `mobile.klooseduard.ro` (HTTPS e obligatoriu).
3. Pe calculator, după pașii 1–4 de mai sus:
   ```
   tools/beta/package_site.sh
   ```
   Verifică să existe `config.php`, APK-ul și codul QR și face arhiva `dist/mobile-klooseduard-ro.zip`. Arhiva conține parolele bazei: nu o trimiteți nimănui și ștergeți-o după urcare.
4. În File Manager, deschideți Document Root-ul subdomeniului, urcați arhiva, apoi *Extract*. Fișierele trebuie să fie direct acolo (`index.php`, `feedback.php`, `.htaccess`, …), nu într-un folder în plus. Ștergeți arhiva de pe server după extragere.
5. Dacă urcați prin FTP în loc de arhivă, activați afișarea fișierelor ascunse ca să copiați și `.htaccess` (din rădăcină și din `data/`).

## Verificarea înainte de a trimite linkul

1. Deschideți `https://mobile.klooseduard.ro/` pe un telefon Android, descărcați și instalați jocul.
2. Din meniul jocului apăsați **Feedback**: formularul trebuie să apară cu versiunea și telefonul completate. Trimiteți un răspuns de test.
3. Deschideți `https://mobile.klooseduard.ro/results.php`, intrați cu parola și verificați răspunsul.
4. Deschideți `https://mobile.klooseduard.ro/config.php` în browser: pagina trebuie să fie **goală** sau „Forbidden” (datele de conectare sunt protejate).
5. Ștergeți răspunsurile de test: în cPanel → *phpMyAdmin* → baza voastră → tabelul `feedback` → *Empty* (sau SQL: `TRUNCATE feedback;`).

## O versiune nouă (de ex. beta2)

1. În `app/build.gradle.kts` creșteți `versionCode` și schimbați `versionName` (de ex. `3` și `"1.0-beta2"`).
2. Rulați din nou `tools/beta/build_beta.sh …` și urcați APK-ul nou.
3. În `config.php` de pe server schimbați `apk_file` și `version`.
4. Testerii instalează noul APK peste cel vechi; progresul nu se pierde, pentru că jocul nu salvează progres.

## Date personale

Formularul nu cere nume, e-mail sau alte date personale și nu salvează adresa IP. Pentru limitarea spam-ului (implicit 30 de trimiteri în 10 minute de pe același IP, ca o grupă întreagă de pe același Wi-Fi să poată trimite; reglabil cu `'rate_limit' => N` în `config.php`) se păstrează 10 minute doar o amprentă criptografică a IP-ului, în tabelul `rate_limit`. Câmpurile completate automat de joc sunt versiunea, modelul telefonului, versiunea de Android și, dacă jocul s-a închis neașteptat, primele rânduri ale erorii.

Rapoartele automate de eroare: dacă jocul se închide neașteptat, la următoarea pornire trimite o singură dată aceleași date tehnice la `crash.php`, care le salvează în tabelul `crashes` (secțiunea „Rapoarte automate de eroare” din `results.php`). Pagina de start le anunță testerilor. Nu se trimite nimic dacă jocul nu s-a închis neașteptat.

## Clasamentul

- `scores.php`: jocul trimite aici scorul (doar la apăsarea butonului „Submit score”) și citește top 10; `leaderboard.php`: pagina publică, primele 50 de porecle. Tabelul `scores` se creează singur.
- Se afișează cel mai bun scor al fiecărei porecle. Poreclele nu sunt protejate cu parolă: două persoane pot folosi aceeași poreclă.
- Serverul respinge scorurile imposibile (puncte care nu se potrivesc cu nivelul, inamicii și timpul), poreclele nepotrivite și prea multe trimiteri de pe același IP. Un scor fals, dar plauzibil, nu poate fi recunoscut.
- Ștergerea unui scor: phpMyAdmin → tabelul `scores` → ștergeți rândurile cu porecla respectivă.

## Dacă baza de date nu răspunde

Formularul se încarcă în continuare; la trimitere testerul vede „Serverul nu poate salva acum răspunsurile” și poate încerca din nou. Pagina `results.php` afișează „Baza de date nu răspunde”: verificați `db_dsn`, `db_user` și `db_pass` din `config.php`.

## Testare locală fără MySQL

Fără `db_dsn` în `config.php`, site-ul folosește SQLite în `data/feedback.sqlite`. E util doar pentru teste locale (`php -S 127.0.0.1:8080 -t beta-site`); pe hosting folosiți MySQL.
