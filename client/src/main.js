import './style.css';
import {
  getServerUrl,
  setServerUrl,
  fetchInstruments,
  fetchRentals,
  createRental,
  returnRental,
} from './api.js';

const app = document.querySelector('#app');

app.innerHTML = `
  <h1>Прокат музыкальных инструментов</h1>
  <p><a href="./swagger/" target="_blank" rel="noopener">Документация API (Swagger UI)</a></p>
  <section class="panel">
    <label>Адрес сервера:
      <input id="server-url" placeholder="http://localhost:8080" />
    </label>
    <button id="save-url">Сохранить</button>
    <span id="status"></span>
  </section>
  <section class="panel">
    <h2>Инструменты</h2>
    <button id="refresh">Обновить</button>
    <div id="instruments"></div>
  </section>
  <section class="panel">
    <h2>Аренды</h2>
    <div id="rentals"></div>
  </section>
`;

const urlInput = document.querySelector('#server-url');
const statusEl = document.querySelector('#status');
urlInput.value = getServerUrl();

document.querySelector('#save-url').addEventListener('click', () => {
  const saved = setServerUrl(urlInput.value);
  urlInput.value = saved;
  statusEl.textContent = saved ? `Сохранено: ${saved}` : 'Очищено';
});

async function loadAll() {
  const instBox = document.querySelector('#instruments');
  const rentBox = document.querySelector('#rentals');
  if (!getServerUrl()) {
    instBox.innerHTML = '<p class="error">Сначала укажите адрес сервера</p>';
    rentBox.innerHTML = '';
    return;
  }
  try {
    const [instruments, rentals] = await Promise.all([fetchInstruments(), fetchRentals()]);
    instBox.innerHTML = instruments.map((i) => `
      <div class="card">
        <b>${i.name}</b> (${i.category}) — ${i.pricePerDay} ₽/день
        ${i.available !== false ? `<button data-rent="${i.id}">Арендовать</button>` : '<em>Занят</em>'}
      </div>
    `).join('') || '<p>Нет инструментов</p>';

    rentBox.innerHTML = rentals.map((r) => `
      <div class="card">
        Аренда #${r.id}: инструмент ${r.instrumentId}, ${r.customerName}, ${r.days} дн., ${r.totalPrice} ₽
        ${r.active ? `<button data-return="${r.id}">Вернуть</button>` : '<em>Закрыта</em>'}
      </div>
    `).join('') || '<p>Аренд нет</p>';

    instBox.querySelectorAll('[data-rent]').forEach((btn) => {
      btn.onclick = async () => {
        const instrumentId = Number(btn.dataset.rent);
        const customerName = prompt('Имя клиента:');
        const days = Number(prompt('На сколько дней?', '1'));
        if (!customerName || !days) return;
        try {
          await createRental({ instrumentId, customerName, days });
          await loadAll();
        } catch (e) {
          alert(e.message);
        }
      };
    });

    rentBox.querySelectorAll('[data-return]').forEach((btn) => {
      btn.onclick = async () => {
        try {
          await returnRental(Number(btn.dataset.return));
          await loadAll();
        } catch (e) {
          alert(e.message);
        }
      };
    });
  } catch (e) {
    instBox.innerHTML = `<p class="error">Не удалось подключиться: ${e.message}</p>`;
    rentBox.innerHTML = '';
  }
}

document.querySelector('#refresh').addEventListener('click', loadAll);
if (getServerUrl()) loadAll();