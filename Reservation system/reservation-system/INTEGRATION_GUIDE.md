# Reservation Widget — Integration Guide

This explains what was added to wire your UI to the existing Spring Boot
backend, and exactly what to do to drop the same booking widget into a
**different** restaurant website later.

## 1. What changed

Your backend (`TableController`, `ReservationController`, services, DTOs)
was already complete and untouched — the problem was simply that the
frontend had no booking form, only a "Call now" link. Three files were
added/edited under `src/main/resources/static/`:

| File | What it does |
|---|---|
| `index.html` | Added a `<div class="reservation-widget">` block inside the existing `#reservation` section (theme, fonts, copy all left as they were). |
| `styles.css` | Appended a new "Reservation Widget" section at the bottom. All new classes are prefixed `res-` so they can't collide with your existing rules, and every color falls back to a default if a CSS variable isn't defined. |
| `reservation.js` | New, **self-contained** script (an IIFE, no globals leaked) that calls your API and drives the form. It does not modify or depend on `script.js`. |

Nothing in `script.js` was changed except adding translation strings for
the new widget's static labels (`resWidgetTitle`, `resLabelDate`, etc.) so
the existing DE/EN switcher keeps working.

## 2. How the widget works (UI ↔ API mapping)

1. Guest picks date, time, party size → clicks "Check availability".
   → `GET /api/tables/available?dateTime=...&guests=...&duration=120`
2. Available tables are rendered as selectable cards from the response
   (`AvailableTableResponse[]`).
3. Guest selects a table → name/phone/email/notes fields appear.
4. Guest submits → `POST /api/reservations` with:
   ```json
   {
     "customerName": "...",
     "customerPhone": "...",
     "customerEmail": "... or null",
     "reservationTime": "2026-07-04T19:30:00",
     "durationMinutes": 120,
     "guestCount": 4,
     "tableId": 3,
     "specialRequests": "... or null"
   }
   ```
5. On success (`201 Created`, a `ReservationResponse`), a confirmation
   message is shown with the table name, time and status (`PENDING`).
6. On any error, the backend's `GlobalExceptionHandler` JSON
   (`{ message, details? }`) is read and shown inline — no generic
   "something went wrong" black box.

## 3. Reusing this widget on another restaurant website

You don't need to touch the backend's Java code at all — the same
backend can serve any number of frontends. To reuse it elsewhere:

1. **Copy three things** into the new site:
   - the `<div class="reservation-widget" id="reservationWidget">…</div>`
     block from `index.html`
   - the "Reservation Widget" CSS block from the bottom of `styles.css`
   - `reservation.js`, unmodified (or with only the config block edited)
2. **Set the API location.** Open `reservation.js` and edit the top of
   the file:
   ```js
   const RESERVATION_CONFIG = {
     apiBaseUrl: '',   // <-- change this
     ...
   };
   ```
   - Leave it as `''` only if the new site is served *from this same
     Spring Boot app* (e.g. you replace these static files in-place).
   - Otherwise set it to the backend's real URL, e.g.
     `'https://api.your-restaurant.com'`.
3. **Allow the new domain in CORS.** Edit
   `CorsConfig.java` and replace the wildcard with the real origin(s)
   before going live:
   ```java
   .allowedOrigins("https://www.your-new-restaurant-site.com")
   ```
   (Wildcard `"*"` is fine for local testing only.)
4. **Keep the element IDs.** `reservation.js` finds everything by ID
   (`resDate`, `resTime`, `resGuests`, `resCheckBtn`, `resTables`,
   `resTableList`, `resContact`, `resName`, `resPhone`, `resEmail`,
   `resNotes`, `resSubmitBtn`, `resSearchMessage`, `resFormMessage`,
   `resConfirmation`, `resConfirmText`, `resNewBtn`). You can restyle,
   reorder, or relabel everything around those IDs freely — just don't
   rename the IDs themselves (or update the matching `$('...')` calls
   in `reservation.js` if you do).
5. **Seed at least one active table** in the new restaurant's database,
   or availability checks will always return empty:
   ```
   POST /api/tables
   { "name": "Table 1", "capacity": 4, "location": "indoor" }
   ```
6. **Translate the static labels** in the copied HTML block (or wire
   them into the new site's own i18n system if it has one — the
   `data-i18n` attributes are optional, only used by *this* site's
   `script.js`). The dynamic status messages inside `reservation.js`
   (loading/error/confirmation text) already support German and
   English out of the box, switching based on `document.documentElement.lang`;
   add more entries to the `MESSAGES` object at the top of the file for
   other languages.
7. **Re-check the design tokens.** If the new site defines its own
   `--gold`, `--cream`, `--espresso`, `--font-display`, etc. CSS
   variables, the widget will automatically pick up that site's palette
   and fonts. If it doesn't define them, the fallback values baked into
   the CSS (e.g. `var(--gold, #C9A24B)`) keep the widget looking
   reasonable on its own.

## 4. Things to double-check before going live (on any site)

- **CORS**: lock `allowedOrigins` down to your real domain(s).
- **HTTPS**: serve the booking page and the API over HTTPS, or browsers
  will block the request as mixed content.
- **Database**: `application.yml` currently points at a local
  PostgreSQL instance with placeholder credentials — update
  `spring.datasource.username` / `password` / `url` per environment,
  and consider `ddl-auto: validate` instead of `update` once your schema
  is stable.
- **Confirmation emails/SMS**: the backend currently just stores the
  reservation as `PENDING` — it does not send any notification. If you
  want guests/staff to be emailed automatically, that's a separate
  feature to add to `ReservationService.createReservation(...)`.
- **Duplicate validation**: the widget repeats the backend's validation
  rules client-side (future date/time, lead time, required fields) only
  to give faster feedback — the backend's `@Valid` annotations remain
  the real source of truth and will still reject bad data even if the
  widget's checks are bypassed.

## 5. Quick troubleshooting

| Symptom | Likely cause |
|---|---|
| "No tables are free" for every search | No tables seeded yet, or all tables `active: false` |
| Browser console shows a CORS error | `CorsConfig.allowedOrigins` doesn't include the page's origin |
| 400 Bad Request on submit | A required field is missing/blank, or the date/time is not in the future — check the `details` map in the response |
| Widget does nothing at all | `reservation.js` couldn't find `#reservationForm` on the page — check the widget HTML block was copied in full |
