# Pagina beta Streets of Sibiu: pregătire și urcare pe hosting

Pagina are trei părți:
- **`index.php`:** descărcarea jocului, codul QR, instrucțiuni;
- **`feedback.php`:** formularul, pe care butonul Feedback din joc îl deschide completat cu versiunea și telefonul;
- **`results.php`:** răspunsurile, cu parolă, plus export CSV/JSON.

Răspunsurile se salvează într-o bază de date **MySQL/MariaDB**, așa că mai multe persoane pot trimite feedback în același timp. Testat local cu 40 de trimiteri simultane: toate cele 40 au fost salvate, cu diacritice și emoji. Tabelele (`feedback`, `rate_limit`) se creează singure la prima folosire.

## Cerințe pentru hosting

- PHP 8.0 sau mai nou, cu extensiile `pdo_mysql` și `mbstring` (standard pe aproape orice hosting cPanel).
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
   tools/beta/build_beta.sh https://DOMENIUL-VOSTRU/streets-of-sibiu/feedback.php
   ```
   Pune `streets-of-sibiu-1.0-beta1.apk` în `beta-site/`. Este semnat cu cheia de release.
4. **Codul QR** al paginii (o dată: `pip3 install qrcode pillow`):
   ```
   python3 tools/beta/make_qr.py https://DOMENIUL-VOSTRU/streets-of-sibiu/
   ```

## Urcarea

Cu File Manager din cPanel sau prin FTP, copiați **tot conținutul** folderului `beta-site/` în `public_html/streets-of-sibiu/`. Includeți și fișierele ascunse `.htaccess` (din rădăcină și din `data/`), `config.php` și APK-ul. `README.md` nu e necesar.

## Verificarea înainte de a trimite linkul

1. Deschideți `https://DOMENIUL-VOSTRU/streets-of-sibiu/` pe un telefon Android, descărcați și instalați jocul.
2. Din meniul jocului apăsați **Feedback**: formularul trebuie să apară cu versiunea și telefonul completate. Trimiteți un răspuns de test.
3. Deschideți `.../results.php`, intrați cu parola și verificați răspunsul.
4. Deschideți `.../config.php` în browser: pagina trebuie să fie **goală** sau „Forbidden” (datele de conectare sunt protejate).
5. Ștergeți răspunsurile de test: în cPanel → *phpMyAdmin* → baza voastră → tabelul `feedback` → *Empty* (sau SQL: `TRUNCATE feedback;`).

## O versiune nouă (de ex. beta2)

1. În `app/build.gradle.kts` creșteți `versionCode` și schimbați `versionName` (de ex. `3` și `"1.0-beta2"`).
2. Rulați din nou `tools/beta/build_beta.sh …` și urcați APK-ul nou.
3. În `config.php` de pe server schimbați `apk_file` și `version`.
4. Testerii instalează noul APK peste cel vechi; progresul nu se pierde, pentru că jocul nu salvează progres.

## Date personale

Formularul nu cere nume, e-mail sau alte date personale și nu salvează adresa IP. Pentru limitarea spam-ului (implicit 30 de trimiteri în 10 minute de pe același IP, ca o grupă întreagă de pe același Wi-Fi să poată trimite; reglabil cu `'rate_limit' => N` în `config.php`) se păstrează 10 minute doar o amprentă criptografică a IP-ului, în tabelul `rate_limit`. Câmpurile completate automat de joc sunt versiunea, modelul telefonului, versiunea de Android și, dacă jocul s-a închis neașteptat, primele rânduri ale erorii.

Rapoartele automate de eroare: dacă jocul se închide neașteptat, la următoarea pornire trimite o singură dată aceleași date tehnice la `crash.php`, care le salvează în tabelul `crashes` (secțiunea „Rapoarte automate de eroare” din `results.php`). Pagina de start le anunță testerilor. Nu se trimite nimic dacă jocul nu s-a închis neașteptat.

## Dacă baza de date nu răspunde

Formularul se încarcă în continuare; la trimitere testerul vede „Serverul nu poate salva acum răspunsurile” și poate încerca din nou. Pagina `results.php` afișează „Baza de date nu răspunde”: verificați `db_dsn`, `db_user` și `db_pass` din `config.php`.

## Testare locală fără MySQL

Fără `db_dsn` în `config.php`, site-ul folosește SQLite în `data/feedback.sqlite`. E util doar pentru teste locale (`php -S 127.0.0.1:8080 -t beta-site`); pe hosting folosiți MySQL.
