const STORAGE_KEY = 'music_rental_server_url';

export function getServerUrl() {
  return localStorage.getItem(STORAGE_KEY) || '';
}

export function setServerUrl(url) {
  const cleaned = url.trim().replace(/\/+$/, '');
  if (cleaned) {
    localStorage.setItem(STORAGE_KEY, cleaned);
  } else {
    localStorage.removeItem(STORAGE_KEY);
  }
  return cleaned;
}

export async function fetchInstruments(baseUrl = getServerUrl()) {
  const res = await fetch(`${baseUrl}/instruments`);
  if (!res.ok) throw new Error(`HTTP ${res.status}`);
  return res.json();
}

export async function fetchRentals(baseUrl = getServerUrl()) {
  const res = await fetch(`${baseUrl}/rentals`);
  if (!res.ok) throw new Error(`HTTP ${res.status}`);
  return res.json();
}

export async function createRental(payload, baseUrl = getServerUrl()) {
  const res = await fetch(`${baseUrl}/rentals`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(payload),
  });
  if (!res.ok) {
    const err = await res.json().catch(() => ({ message: 'Ошибка' }));
    throw new Error(err.message || `HTTP ${res.status}`);
  }
  return res.json();
}

export async function returnRental(id, baseUrl = getServerUrl()) {
  const res = await fetch(`${baseUrl}/rentals/${id}/return`, { method: 'POST' });
  if (!res.ok) throw new Error(`HTTP ${res.status}`);
  return res.json();
}