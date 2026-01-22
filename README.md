# Platformă pentru gestiunea evenimentelor

## 1. Descrierea proiectului

Această aplicație web simulează o platformă pentru gestionarea evenimentelor artistice.
Fiecare componentă a aplicației este încapsulată într-un serviciu web, respectând principiile arhitecturii orientate pe servicii (SOA).

### 1.1 Funcționalități principale

- Gestionarea evenimentelor, pachetelor de evenimente și a biletelor corespunzătoare.  
- Gestionarea datelor clienților, inclusiv biletele achiziționate.  
- Modul simplist de tip IDM (Identity Management) pentru utilizatori și roluri:
  - Administrator: gestionează conturile utilizatorilor.  
  - Owner-event: poate gestiona complet evenimentele/pachetele proprii.  
  - Client: poate vizualiza și achiziționa bilete, gestiona informațiile proprii.

### 1.2 Constrângeri și reguli de business

- Numărul de bilete vândute nu poate depăși capacitatea maximă a evenimentului sau pachetului.  
- Editarea numărului de bilete disponibile este permisă doar dacă nu există bilete vândute.  
- Pachetele sunt colecții de evenimente; numărul de bilete disponibile pentru un pachet nu poate fi mai mare decât minimul dintre evenimentele sale componente.  

### 1.3 Datele proiectului

#### Tabele SQL recomandate

**Evenimente (`EVENTS`)**

| Câmp       | Tip     | Constrângeri |
|------------|--------|-------------|
| ID         | int    | PK, Auto increment |
| ID_OWNER   | int    | NOT NULL (inițial dummy, completat după implementare IDM) |
| nume       | string | UK |
| locatie    | string | NULLABLE |
| descriere  | string | NULLABLE |
| numarLocuri| int    | NULLABLE |

**Pachete (`PACKAGES`)**

| Câmp       | Tip     | Constrângeri |
|------------|--------|-------------|
| ID         | int    | PK, Auto increment |
| ID_OWNER   | int    | NOT NULL |
| nume       | string | UK |
| locatie    | string | NULLABLE |
| descriere  | string | NULLABLE |

**Bilete (`TICKETS`)**
| Câmp       | Tip     | Constrângeri |
|------------|---------|--------------|
| code       | string  | PK  |
| PachetID   | int     | PK, FK references PACKAGES(ID) |
| EvenimentID| int     | PK, FK references EVENTS(ID)   |


**Pachete – Evenimente (`PACKAGE_EVENTS`)**

| Câmp       | Tip     | Constrângeri |
|------------|--------|-------------|
| PachetID   | int    | PK, FK references PACKAGES(ID) |
| EvenimentID| int    | PK, FK references EVENTS(ID) |
| numarLocuri| int    | NULLABLE |

**Clienți (`CLIENTS`)** – stocare document MongoDB  

- `email` – obligatoriu, folosit pentru autentificare.  
- `prenume` și `nume` – opțional.  
- `link-uri social media` – opțional.  
- `lista bilete` – biletele achiziționate de client.

**Utilizatori (`USERS`)**

| Câmp    | Tip    | Constrângeri |
|---------|-------|-------------|
| ID      | int   | PK, Auto increment |
| email   | string| UK |
| parola  | string| NOT NULL |
| rol     | enum  | NOT NULL (`admin`, `owner-event`, `client`) |

---

---
## 4. Structura proiectului
```plaintext
```

---

## 5. Tehnologii folosite

- **Java 21** – limbaj de programare principal
- **Spring Boot** – framework pentru dezvoltarea aplicațiilor web RESTful
- **Spring Data JPA / Hibernate** – gestionarea persistentei datelor și mapare obiect-relatională
- **MariaDB** – baza de date relațională SQL
- **ModelMapper** – transformări între DTO și Entity
- **Lombok** – generare automată de getter/setter, constructori și alte metode boilerplate
- **Docker** – containerizare și rulare izolat a aplicației
- **Postman** – testare API și verificare răspunsuri HTTP
- **Maven** – managementul dependențelor și build-ului aplicației
- **MongoDB**
- **gRPC**
- **Hateoas**
- **IDM**
- **React TypeScript** 

---


## Principii RESTful

- **GET**: preluare resurse → coduri uzuale: `200 OK`, `404 Not Found`  
- **POST**: creare resurse → coduri uzuale: `201 Created`, `409 Conflict`  
- **PUT**: creare sau înlocuire resurse → coduri uzuale: `201 Created`, `204 No Content`, `409 Conflict`  
- **PATCH**: actualizare parțială a resursei  
- **DELETE**: ștergere resurse → coduri uzuale: `200 OK`, `204 No Content`, `404 Not Found`  

Toate reprezentările de resurse respectă principiul **HATEOAS** cu legături `self` și `parent`.


