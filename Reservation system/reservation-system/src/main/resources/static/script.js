/* ===========================================================
   RISTORANTE RISOTTO — interactions
=========================================================== */
document.addEventListener('DOMContentLoaded', () => {

  /* ---------- Mobile nav toggle ---------- */
  const navToggle = document.getElementById('navToggle');
  const mainNav   = document.getElementById('mainNav');

  navToggle.addEventListener('click', () => {
    const isOpen = mainNav.classList.toggle('is-open');
    navToggle.setAttribute('aria-expanded', isOpen);
    navToggle.setAttribute('aria-label', isOpen ? 'Menü schließen' : 'Menü öffnen');
  });

  // Close mobile nav when a link inside it is clicked
  mainNav.querySelectorAll('a').forEach(link => {
    link.addEventListener('click', () => {
      mainNav.classList.remove('is-open');
      navToggle.setAttribute('aria-expanded', 'false');
    });
  });

  /* ---------- i18n language switch ---------- */
  const langButtons = document.querySelectorAll('.lang-btn');
  const i18nElements = document.querySelectorAll('[data-i18n]');

  const translations = {
    de: {
      navRistorante: 'Ristorante',
      navStory: 'Unsere Geschichte',
      navKitchen: 'Die Küche',
      navLocation: 'Lage &amp; Terrasse',
      navMenu: 'Speisekarte',
      navWine: 'Weinkarte',
      navReservation: 'Reservierung',
      heroHeading: 'Risotto, gerührt<br>mit Geduld &amp; Geduld allein.',
      heroWelcome: 'Benvenuti! Wir freuen uns auf Sie &mdash;',
      reserveButton: 'Tisch reservieren',
      welcomeHeading: 'Ein Stück Sizilien,<br>mitten in Nymphenburg.',
      welcomeLead1: 'Seit jeher mischen wir die Sonne des Südens mit der Gelassenheit Bayerns: drinnen warmes, italienisches Licht &mdash; draußen eine begrünte Terrasse im Schatten alter Bäume, gleich neben Schloss Nymphenburg.',
      welcomeLead2: 'Jedes Risotto wird einzeln gerührt, nie vorgekocht. Das ist langsamer &mdash; und genau deshalb richtig.',
      discoverKitchen: 'Unsere Küche entdecken →',
      menuHeading: 'Speisekarte',
      menuTabRisotti: 'Risotti',
      menuTabAntipasti: 'Antipasti',
      menuTabPasta: 'Pasta',
      menuTabDalMare: 'Dal Mare',
      menuTabPizza: 'Pizza',
      galleryHeading: 'Mehr Eindrücke',
      galleryLead: 'Ein paar echte Räume und Details aus dem Ristorante Risotto, damit Besucher das Ambiente besser spüren können.',
      quoteHeading: 'Weinkeller &amp; Tafel',
      quoteText: 'Ein gutes Risotto verlangt Geduld &mdash; ein guter Wein verlangt nur die richtige Gesellschaft. Beides finden Sie bei uns, auf unserer begrünten Terrasse, unter Münchner Himmel.',
      quoteAuthor: '&mdash; Die Küche, Ristorante Risotto',
      reservationHeading: 'Reservierung',
      reservationLead1: 'Ob zu zweit auf der Terrasse oder mit der ganzen Familie im Innenraum &mdash; rufen Sie uns an oder schreiben Sie uns, wir richten Ihnen gerne einen Tisch.',
      reservationLead2: 'Für Gruppen ab <strong>10&nbsp;Personen</strong> bitten wir um Reservierung ausschließlich per E-Mail oder Telefon.',
      dayMonTue: 'Montag &ndash; Dienstag',
      dayWed: 'Mittwoch',
      dayThuFri: 'Donnerstag &ndash; Freitag',
      daySat: 'Samstag',
      daySun: 'Sonntag',
      callNow: 'Jetzt anrufen',
      mapCaption: 'Direkt am Schlosspark Nymphenburg, mit Parkmöglichkeiten in unmittelbarer Nähe.',
      footerMenu: 'Speisekarte',
      footerWine: 'Weinkeller',
      footerReservation: 'Reservierung',
      footerStory: 'Unsere Geschichte',
      footerImprint: 'Impressum',
      footerPrivacy: 'Datenschutz',
      footerRights: 'Alle Rechte vorbehalten.',
      menuOpen: 'Menü öffnen',
      menuClose: 'Menü schließen',
      resWidgetTitle: 'Jetzt online reservieren',
      resWidgetLead: 'Wählen Sie Datum, Uhrzeit und Personenzahl &mdash; wir zeigen Ihnen sofort, welche Tische frei sind.',
      resLabelDate: 'Datum',
      resLabelTime: 'Uhrzeit',
      resLabelGuests: 'Personen',
      resCheckButton: 'Tische prüfen',
      resChooseTable: 'Verfügbare Tische &mdash; bitte auswählen:',
      resLabelName: 'Name',
      resLabelPhone: 'Telefon',
      resLabelEmail: 'E&#8209;Mail (optional)',
      resLabelNotes: 'Anmerkungen (optional)',
      resSubmitButton: 'Reservierung anfragen',
      resConfirmTitle: 'Reservierung erhalten!',
      resNewButton: 'Neue Reservierung',
    },
    en: {
      navRistorante: 'Ristorante',
      navStory: 'Our Story',
      navKitchen: 'Our Kitchen',
      navLocation: 'Location & Terrace',
      navMenu: 'Menu',
      navWine: 'Wine List',
      navReservation: 'Reservation',
      heroHeading: 'Risotto, stirred<br>with patience &nbsp;and only patience.',
      heroWelcome: 'Welcome! We look forward to serving you &mdash;',
      reserveButton: 'Reserve a table',
      welcomeHeading: 'A taste of Sicily,<br>in the heart of Nymphenburg.',
      welcomeLead1: 'We blend southern sun with Bavarian calm: warm Italian light inside — a green terrace outside, shaded by old trees near Nymphenburg Palace.',
      welcomeLead2: 'Each risotto is stirred individually, never pre-cooked. It takes longer — and that is exactly why it is right.',
      discoverKitchen: 'Discover our kitchen →',
      menuHeading: 'Menu',
      menuTabRisotti: 'Risotti',
      menuTabAntipasti: 'Antipasti',
      menuTabPasta: 'Pasta',
      menuTabDalMare: 'Dal Mare',
      menuTabPizza: 'Pizza',
      galleryHeading: 'Gallery',
      galleryLead: 'A few real spaces and details from Ristorante Risotto so guests can feel the atmosphere better.',
      quoteHeading: 'Wine Cellar & Table',
      quoteText: 'A good risotto requires patience — a good wine only needs the right company. Both are found here, on our green terrace under Munich skies.',
      quoteAuthor: '&mdash; The kitchen, Ristorante Risotto',
      reservationHeading: 'Reservation',
      reservationLead1: 'Whether for two on the terrace or the whole family inside — call or write to us, and we will gladly reserve a table for you.',
      reservationLead2: 'For groups of <strong>10 people</strong> or more, please reserve exclusively by email or phone.',
      dayMonTue: 'Monday – Tuesday',
      dayWed: 'Wednesday',
      dayThuFri: 'Thursday – Friday',
      daySat: 'Saturday',
      daySun: 'Sunday',
      callNow: 'Call now',
      mapCaption: 'Right by Nymphenburg Palace Park, with parking options nearby.',
      footerMenu: 'Menu',
      footerWine: 'Wine List',
      footerReservation: 'Reservation',
      footerStory: 'Our Story',
      footerImprint: 'Imprint',
      footerPrivacy: 'Privacy',
      footerRights: 'All rights reserved.',
      menuOpen: 'Open menu',
      menuClose: 'Close menu',
      resWidgetTitle: 'Book a table online',
      resWidgetLead: 'Choose a date, time and party size &mdash; we\u2019ll show you which tables are free right away.',
      resLabelDate: 'Date',
      resLabelTime: 'Time',
      resLabelGuests: 'Guests',
      resCheckButton: 'Check availability',
      resChooseTable: 'Available tables &mdash; please choose one:',
      resLabelName: 'Name',
      resLabelPhone: 'Phone',
      resLabelEmail: 'Email (optional)',
      resLabelNotes: 'Notes (optional)',
      resSubmitButton: 'Request reservation',
      resConfirmTitle: 'Reservation received!',
      resNewButton: 'New reservation',
    }
  };

  const setLanguage = (lang) => {
    document.documentElement.lang = lang;
    i18nElements.forEach(el => {
      const key = el.dataset.i18n;
      const translation = translations[lang] && translations[lang][key];
      if (translation) {
        el.innerHTML = translation;
      }
    });
    langButtons.forEach(btn => btn.classList.toggle('is-active', btn.dataset.lang === lang));
    const open = mainNav.classList.contains('is-open');
    navToggle.setAttribute('aria-label', open ? translations[lang].menuClose : translations[lang].menuOpen);
  };

  langButtons.forEach(button => {
    button.addEventListener('click', () => {
      setLanguage(button.dataset.lang);
    });
  });

  setLanguage('de');

  /* ---------- Dropdown ("Ristorante") ---------- */
  document.querySelectorAll('.has-dropdown').forEach(item => {
    const trigger = item.querySelector('.dropdown-trigger');
    trigger.addEventListener('click', (e) => {
      e.stopPropagation();
      const isOpen = item.getAttribute('data-open') === 'true';
      // close any other open dropdowns
      document.querySelectorAll('.has-dropdown').forEach(other => other.removeAttribute('data-open'));
      if (!isOpen) {
        item.setAttribute('data-open', 'true');
        trigger.setAttribute('aria-expanded', 'true');
      } else {
        trigger.setAttribute('aria-expanded', 'false');
      }
    });
  });

  document.addEventListener('click', () => {
    document.querySelectorAll('.has-dropdown').forEach(item => {
      item.removeAttribute('data-open');
      item.querySelector('.dropdown-trigger').setAttribute('aria-expanded', 'false');
    });
  });

  /* ---------- Menu tabs ---------- */
  const tabs   = document.querySelectorAll('.menu-tab');
  const panels = document.querySelectorAll('.menu-panel');

  tabs.forEach((tab, index) => {
    tab.addEventListener('click', () => {
      tabs.forEach(t => { t.classList.remove('is-active'); t.setAttribute('aria-selected', 'false'); });
      panels.forEach(p => { p.classList.remove('is-active'); p.hidden = true; });

      tab.classList.add('is-active');
      tab.setAttribute('aria-selected', 'true');
      panels[index].classList.add('is-active');
      panels[index].hidden = false;
    });
  });

  /* ---------- Opening hours: highlight today + open/closed status ---------- */
  const hoursRows  = document.querySelectorAll('.hours-table tr');
  const statusEl   = document.getElementById('openStatus');
  const now        = new Date();
  const todayIndex = now.getDay(); // 0 = Sunday

  // Map of day -> [openHour, openMinute, closeHour, closeMinute] (24h, closeHour may roll past midnight)
  const schedule = {
    0: [11, 30, 23, 0],
    1: [11, 30, 23, 0],
    2: [11, 30, 23, 0],
    3: null, // closed
    4: [11, 30, 23, 0],
    5: [11, 30, 23, 0],
    6: [17, 0, 24, 0],
  };

  hoursRows.forEach(row => {
    const dayAttr = row.getAttribute('data-day');
    if (dayAttr === null) return;
    // data-day may list a single day even though label spans a range; only mark exact match
    if (parseInt(dayAttr, 10) === todayIndex) {
      row.classList.add('is-today');
    }
  });

  if (statusEl) {
    const todaySchedule = schedule[todayIndex];
    if (!todaySchedule) {
      statusEl.textContent = 'Heute Ruhetag.';
    } else {
      const [oh, om, ch, cm] = todaySchedule;
      const minutesNow   = now.getHours() * 60 + now.getMinutes();
      const openMinutes  = oh * 60 + om;
      const closeMinutes = ch * 60 + cm;
      const isOpenNow = minutesNow >= openMinutes && minutesNow < closeMinutes;
      statusEl.textContent = isOpenNow
        ? `Jetzt geöffnet, bis ${String(ch % 24).padStart(2, '0')}:${String(cm).padStart(2, '0')} Uhr.`
        : 'Heute aktuell geschlossen.';
    }
  }

  /* ---------- Scroll reveal ---------- */
  const revealTargets = document.querySelectorAll(
    '.section-head, .grid-2, .kitchen-grid, .menu-tabs, .menu-panels, .quote-wrap, .image-strip'
  );
  revealTargets.forEach(el => el.classList.add('reveal'));

  if ('IntersectionObserver' in window) {
    const observer = new IntersectionObserver((entries) => {
      entries.forEach(entry => {
        if (entry.isIntersecting) {
          entry.target.classList.add('is-visible');
          observer.unobserve(entry.target);
        }
      });
    }, { threshold: 0.15 });

    revealTargets.forEach(el => observer.observe(el));
  } else {
    revealTargets.forEach(el => el.classList.add('is-visible'));
  }

  /* ---------- Back to top ---------- */
  const backToTop = document.getElementById('backToTop');
  backToTop.addEventListener('click', () => {
    window.scrollTo({ top: 0, behavior: 'smooth' });
  });

  /* ---------- Header shadow on scroll ---------- */
  const header = document.getElementById('siteHeader');
  const onScroll = () => {
    header.style.boxShadow = window.scrollY > 12 ? '0 4px 14px rgba(0,0,0,.08)' : 'none';

    // back to top visibility
    backToTop.classList.toggle('is-visible', window.scrollY > 500);
  };
  document.addEventListener('scroll', onScroll, { passive: true });
  onScroll();

  /* ---------- Footer year ---------- */
  document.getElementById('year').textContent = new Date().getFullYear();

});
