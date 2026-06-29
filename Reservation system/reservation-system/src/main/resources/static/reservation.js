/* =====================================================================
   RESERVATION WIDGET
   Connects the booking form in index.html to the Spring Boot backend
   (TableController + ReservationController). Fully self-contained:
   it does not touch or depend on script.js, and script.js does not
   depend on it either — drop it in or take it out independently.

   ---------------------------------------------------------------------
   HOW TO REUSE THIS WIDGET ON A DIFFERENT RESTAURANT WEBSITE
   ---------------------------------------------------------------------
   1. Copy 3 things into the new site:
        a) the <div class="reservation-widget" id="reservationWidget">
           ... </div> block from index.html
        b) the "Reservation Widget" CSS section from styles.css
        c) this file, reservation.js
   2. Set RESERVATION_CONFIG.apiBaseUrl below to wherever the backend
      is running (leave "" only if the new site is served by this same
      Spring Boot app).
   3. Update the backend's CorsConfig.java to allow the new site's
      domain (replace "*" with the real origin in production).
   4. Keep the element IDs used below (resDate, resTime, resGuests,
      resCheckBtn, resTables, resTableList, resContact, resName,
      resPhone, resEmail, resNotes, resSubmitBtn, resSearchMessage,
      resFormMessage, resConfirmation, resConfirmText, resNewBtn) —
      everything else (layout, classes, copy) can be restyled freely.
   5. Make sure at least one active table exists in the backend
      (POST /api/tables) — otherwise availability checks will always
      come back empty.
   See INTEGRATION_GUIDE.md for the full checklist and troubleshooting.
   ===================================================================== */

(function () {
  'use strict';

  // ---- The only block you typically need to edit when reusing this ----
  const RESERVATION_CONFIG = {
    // Base URL of the backend API. Leave empty string when this page is
    // served by the same Spring Boot app as the API (the normal case
    // for this project). Set to something like
    // "https://api.your-restaurant.com" when embedding this widget on a
    // separate site/domain than the backend.
    apiBaseUrl: '',

    // Must match (or be sent as) the table-hold duration your backend
    // expects. The backend default is 120 minutes.
    defaultDurationMinutes: 120,

    // How far in the future a booking must start. Mirrors the backend's
    // @Future validation with a safety buffer for the time the request
    // takes to reach the server.
    minLeadMinutes: 30,

    // How many guests the date picker should offer as a default value.
    defaultGuests: 2,
  };
  // -----------------------------------------------------------------------

  const MESSAGES = {
    de: {
      selectDateTime: 'Bitte Datum und Uhrzeit auswählen.',
      leadTime: 'Bitte eine Uhrzeit mindestens 30 Minuten in der Zukunft wählen.',
      selectGuests: 'Bitte Personenzahl angeben.',
      checking: 'Verfügbare Tische werden geprüft …',
      noTables: 'Für diesen Zeitpunkt sind leider keine Tische frei. Bitte eine andere Zeit versuchen oder anrufen.',
      loadError: 'Tische konnten nicht geladen werden.',
      chooseTable: 'Bitte zuerst einen Tisch auswählen.',
      nameAndPhone: 'Bitte Name und Telefonnummer angeben.',
      sending: 'Reservierung wird gesendet …',
      sendError: 'Reservierung konnte nicht gesendet werden.',
      seats: 'Plätze',
      confirmText: (r, dateStr, timeStr) =>
        `Tisch "${r.table.name}" für ${r.guestCount} Personen am ${dateStr} um ${timeStr} Uhr — Status: ${r.status}. Wir melden uns, sobald die Reservierung bestätigt ist.`,
      genericError: (status) => `Fehler (${status})`,
    },
    en: {
      selectDateTime: 'Please select a date and time.',
      leadTime: 'Please choose a time at least 30 minutes from now.',
      selectGuests: 'Please enter the number of guests.',
      checking: 'Checking available tables …',
      noTables: 'No tables are free at that time. Please try another time or call us.',
      loadError: 'Could not load available tables.',
      chooseTable: 'Please select a table first.',
      nameAndPhone: 'Please provide your name and phone number.',
      sending: 'Sending your reservation …',
      sendError: 'Could not send the reservation.',
      seats: 'seats',
      confirmText: (r, dateStr, timeStr) =>
        `Table "${r.table.name}" for ${r.guestCount} guests on ${dateStr} at ${timeStr} — status: ${r.status}. We'll confirm shortly.`,
      genericError: (status) => `Error (${status})`,
    },
  };

  // Reuses the host page's <html lang="..."> if present (this project's
  // script.js sets it when the DE/EN switch is used). Falls back to 'de'.
  const lang = () => (document.documentElement.lang === 'en' ? 'en' : 'de');
  const t = (key) => MESSAGES[lang()][key];

  const $ = (id) => document.getElementById(id);

  const form = $('reservationForm');
  if (!form) return; // widget markup isn't on this page — nothing to do

  const dateInput    = $('resDate');
  const timeInput    = $('resTime');
  const guestsInput  = $('resGuests');
  const checkBtn     = $('resCheckBtn');
  const searchMsg    = $('resSearchMessage');
  const tablesWrap   = $('resTables');
  const tableList    = $('resTableList');
  const contact      = $('resContact');
  const nameInput    = $('resName');
  const phoneInput   = $('resPhone');
  const emailInput   = $('resEmail');
  const notesInput   = $('resNotes');
  const submitBtn    = $('resSubmitBtn');
  const formMsg      = $('resFormMessage');
  const confirmation = $('resConfirmation');
  const confirmText  = $('resConfirmText');
  const newBtn       = $('resNewBtn');

  let selectedTableId = null;

  if (guestsInput && !guestsInput.value) {
    guestsInput.value = String(RESERVATION_CONFIG.defaultGuests);
  }

  // ---- helpers ----
  const apiUrl = (path) => `${RESERVATION_CONFIG.apiBaseUrl}${path}`;

  const setMessage = (el, text, type) => {
    if (!el) return;
    el.textContent = text || '';
    el.classList.remove('is-error', 'is-success');
    if (type) el.classList.add(type);
  };

  const todayISO = () => new Date().toISOString().slice(0, 10);
  if (dateInput) dateInput.min = todayISO();

  // Builds the LocalDateTime string the backend expects, e.g. "2026-07-04T19:30:00"
  const buildDateTime = () => {
    if (!dateInput.value || !timeInput.value) return null;
    return `${dateInput.value}T${timeInput.value}:00`;
  };

  const isFarEnoughInFuture = (isoDateTime) => {
    const target = new Date(isoDateTime);
    const minAllowed = new Date(Date.now() + RESERVATION_CONFIG.minLeadMinutes * 60000);
    return target.getTime() > minAllowed.getTime();
  };

  async function describeError(res) {
    try {
      const data = await res.json();
      if (data && data.details) {
        return Object.values(data.details).join(' ');
      }
      return (data && data.message) || t('genericError')(res.status);
    } catch {
      return t('genericError')(res.status);
    }
  }

  function resetTableSelection() {
    selectedTableId = null;
    tablesWrap.hidden = true;
    tableList.innerHTML = '';
    contact.hidden = true;
    contact.disabled = true;
  }

  // ---- Step 1: search availability ----
  checkBtn.addEventListener('click', async () => {
    setMessage(formMsg, '');
    resetTableSelection();

    const dateTime = buildDateTime();
    const guests = parseInt(guestsInput.value, 10);

    if (!dateTime) {
      setMessage(searchMsg, t('selectDateTime'), 'is-error');
      return;
    }
    if (!isFarEnoughInFuture(dateTime)) {
      setMessage(searchMsg, t('leadTime'), 'is-error');
      return;
    }
    if (!guests || guests < 1) {
      setMessage(searchMsg, t('selectGuests'), 'is-error');
      return;
    }

    setMessage(searchMsg, t('checking'));
    checkBtn.disabled = true;

    try {
      const params = new URLSearchParams({
        dateTime,
        guests: String(guests),
        duration: String(RESERVATION_CONFIG.defaultDurationMinutes),
      });
      const res = await fetch(apiUrl(`/api/tables/available?${params.toString()}`));
      if (!res.ok) throw new Error(await describeError(res));

      const tables = await res.json();

      if (!tables.length) {
        setMessage(searchMsg, t('noTables'), 'is-error');
        return;
      }

      setMessage(searchMsg, '');
      renderTables(tables);
      tablesWrap.hidden = false;
    } catch (err) {
      setMessage(searchMsg, err.message || t('loadError'), 'is-error');
    } finally {
      checkBtn.disabled = false;
    }
  });

  function renderTables(tables) {
    tableList.innerHTML = '';
    tables.forEach((table) => {
      const option = document.createElement('label');
      option.className = 'res-table-option';

      const meta = table.location
        ? `${table.capacity} ${t('seats')} · ${table.location}`
        : `${table.capacity} ${t('seats')}`;

      option.innerHTML = `
        <input type="radio" name="resTable" value="${table.id}">
        <span class="res-table-card">
          <span class="res-table-name"></span>
          <span class="res-table-meta"></span>
        </span>`;
      option.querySelector('.res-table-name').textContent = table.name;
      option.querySelector('.res-table-meta').textContent = meta;

      const radio = option.querySelector('input');
      radio.addEventListener('change', () => {
        selectedTableId = table.id;
        contact.hidden = false;
        contact.disabled = false;
        nameInput.focus();
      });

      tableList.appendChild(option);
    });
  }

  // ---- Step 2: submit the reservation ----
  form.addEventListener('submit', async (e) => {
    e.preventDefault();
    setMessage(formMsg, '');

    if (!selectedTableId) {
      setMessage(formMsg, t('chooseTable'), 'is-error');
      return;
    }
    if (!nameInput.value.trim() || !phoneInput.value.trim()) {
      setMessage(formMsg, t('nameAndPhone'), 'is-error');
      return;
    }

    const payload = {
      customerName: nameInput.value.trim(),
      customerPhone: phoneInput.value.trim(),
      customerEmail: emailInput.value.trim() || null,
      reservationTime: buildDateTime(),
      durationMinutes: RESERVATION_CONFIG.defaultDurationMinutes,
      guestCount: parseInt(guestsInput.value, 10),
      tableId: selectedTableId,
      specialRequests: notesInput.value.trim() || null,
    };

    submitBtn.disabled = true;
    setMessage(formMsg, t('sending'));

    try {
      const res = await fetch(apiUrl('/api/reservations'), {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(payload),
      });
      if (!res.ok) throw new Error(await describeError(res));

      const reservation = await res.json();
      showConfirmation(reservation);
    } catch (err) {
      setMessage(formMsg, err.message || t('sendError'), 'is-error');
    } finally {
      submitBtn.disabled = false;
    }
  });

  function showConfirmation(reservation) {
    form.hidden = true;
    confirmation.hidden = false;

    const dt = new Date(reservation.reservationTime);
    const locale = lang() === 'en' ? 'en-GB' : 'de-DE';
    const dateStr = dt.toLocaleDateString(locale, { day: '2-digit', month: '2-digit', year: 'numeric' });
    const timeStr = dt.toLocaleTimeString(locale, { hour: '2-digit', minute: '2-digit' });

    confirmText.textContent = t('confirmText')(reservation, dateStr, timeStr);
  }

  newBtn.addEventListener('click', () => {
    form.reset();
    form.hidden = false;
    confirmation.hidden = true;
    resetTableSelection();
    setMessage(searchMsg, '');
    setMessage(formMsg, '');
    if (guestsInput) guestsInput.value = String(RESERVATION_CONFIG.defaultGuests);
    if (dateInput) dateInput.min = todayISO();
  });
})();
