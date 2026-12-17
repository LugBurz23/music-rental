import { describe, it, expect, beforeEach, vi } from 'vitest';
import { getServerUrl, setServerUrl, fetchInstruments } from './api.js';

beforeEach(() => {
  localStorage.clear();
  vi.restoreAllMocks();
});

describe('api', () => {
  it('сохраняет и читает адрес сервера', () => {
    setServerUrl('http://localhost:8080/');
    expect(getServerUrl()).toBe('http://localhost:8080');
  });

  it('возвращает пустую строку, если адрес не задан', () => {
    expect(getServerUrl()).toBe('');
  });

  it('загружает инструменты через fetch', async () => {
    setServerUrl('http://localhost:8080');
    vi.stubGlobal('fetch', vi.fn().mockResolvedValue({
      ok: true,
      json: async () => [{ id: 1, name: 'Guitar' }],
    }));
    const data = await fetchInstruments();
    expect(data).toHaveLength(1);
    expect(fetch).toHaveBeenCalledWith('http://localhost:8080/instruments');
  });
});