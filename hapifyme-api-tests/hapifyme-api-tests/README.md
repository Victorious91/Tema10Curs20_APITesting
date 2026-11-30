# hapifyMe API Tests — REST Assured + Awaitility

Tema Capitolul 4: test E2E pe ciclul de viață al unui utilizator hapifyMe.

## Rulare

```bash
mvn clean test
```
Din IntelliJ: click dreapta pe `testng.xml` → Run.

## Flux testat (`UserLifecycleTest`)

| Pas | Request | Auth | Validare |
|---|---|---|---|
| 1 | `POST /user/register.php` | — | 201, extrage `api_key`, `user_id`, `username` |
| 2 | `GET /user/retrieve_token.php?username_or_email=` (**Awaitility**) | ApiKey | așteaptă `confirmation_token` |
| 3 | `GET /user/confirm_email.php?token=` | — | 200, `status=success` |
| 4 | `POST /user/login.php` (cu **username**, nu email) | — | 200, extrage JWT `token` |
| 5 | `GET /user/get_profile.php?user_id=` | ApiKey | email, nume, prenume = cele de la register |
| 6 | `PUT /user/update_profile.php` | ApiKey | 200 + prenumele chiar s-a salvat |
| 7 | `DELETE /user/delete_profile.php?user_id=` | Bearer | 200 |
| 8 | `GET /user/get_profile.php` din nou | ApiKey | **HTTP 200** cu `status=error`, `"User not found."` |
| 9 | `POST /user/login.php` din nou | — | 401 |

## Particularități ale API-ului (aflate din Swagger și testare)

- **Două scheme de autentificare, ambele pe headerul `Authorization`:**
  - *ApiKeyAuth*: `Authorization: <api_key>`, **fără** prefixul „Bearer”
  - *bearerAuth*: `Authorization: Bearer <jwt>`, token-ul de la login
- **Username-ul e generat de server** din `first_name` + `last_name` (ex: `ion_pop`) și se citește din răspunsul de la register.
- **`update_profile` cere obligatoriu** `first_name`, `last_name` și `email`, chiar dacă modifici doar unul.
- **API-ul răspunde cu HTTP 200 și la unele erori** (ex: „User not found.”, câmpuri lipsă la update), deci testul validează mereu și câmpul `status` din body, nu doar status code-ul.

## Observație / bug găsit

După `update_profile`, câmpul `profile_pic` se schimbă din `"default_profile_pic.png"` în `""`, deși update-ul nu l-a atins. Update-ul suprascrie câmpurile netrimise.

## Structură

```
src/test/java/com/hapifyme/api
├── client/UserApiClient.java     // toate request-urile + autentificarea, într-un singur loc
├── models/                       // POJO-uri (Jackson)
│   ├── ApiResponse.java          //   status + message, comune tuturor răspunsurilor
│   ├── RegisterRequest/Response, LoginRequest/Response
│   ├── TokenResponse, ProfileResponse, UpdateProfileRequest
├── tests/UserLifecycleTest.java  // testul E2E, pași înlănțuiți cu dependsOnMethods
└── utils/
    ├── ApiPoller.java            // wrapper Awaitility (polling în loc de Thread.sleep)
    ├── ConfigManager.java        // citește config.properties (suprascriere cu -Dcheie=valoare)
    └── DataGenerator.java        // email unic per rulare, nume random (Datafaker)
src/test/resources/config.properties
```

## Principii aplicate

- **Stabil:** Awaitility așteaptă token-ul în loc de pauze fixe.
- **Curat:** URL-urile sunt în config, request-urile în client, iar datele JSON sunt mapate pe POJO-uri.
- **Independent:** fiecare rulare își creează userul (email unic) și îl șterge la final. `@AfterClass(alwaysRun = true)` îl șterge chiar dacă testul pică la jumătate.
