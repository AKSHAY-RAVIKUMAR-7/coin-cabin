const API = '/api/coins';

async function fetchCoins(q = '') {
  const url = q ? `${API}?q=${encodeURIComponent(q)}` : API;
  const res = await fetch(url);
  return await res.json();
}

function currency(n){ return '₹ ' + Number(n).toFixed(4); }

function renderTable(items) {
  const tbody = document.querySelector('#coins-table tbody');
  tbody.innerHTML = '';
  items.forEach(c => {
    const tr = document.createElement('tr');
    tr.innerHTML = `
      <td>${c.id}</td>
      <td>${escapeHtml(c.name)}</td>
      <td>${escapeHtml(c.symbol)}</td>
      <td>${currency(c.price)}</td>
      <td class="actions">
        <button class="edit" onclick="onEdit(${c.id})">Edit</button>
        <button class="del" onclick="onDelete(${c.id})">Delete</button>
      </td>
    `;
    tbody.appendChild(tr);
  });
  const total = items.reduce((s, it) => s + Number(it.price || 0), 0);
  document.getElementById('total').textContent = currency(total);
}

function escapeHtml(str){ return (str||'').toString().replace(/[&<>"'`=\/]/g, s => ({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;','/':'\\/','=':'&#61;','`':'&#96;'})[s]); }

async function loadAndRender(q='') {
  try {
    const items = await fetchCoins(q);
    renderTable(items);
  } catch (e) {
    alert('Could not load coins');
    console.error(e);
  }
}

document.getElementById('coin-form').addEventListener('submit', async (e)=>{
  e.preventDefault();
  const id = document.getElementById('coin-id').value;
  const name = document.getElementById('name').value.trim();
  const symbol = document.getElementById('symbol').value.trim();
  const price = parseFloat(document.getElementById('price').value);

  if (!name || !symbol || isNaN(price)) { alert('Fill all fields'); return; }

  const payload = { name, symbol, price };

  try {
    if (!id) {
      const res = await fetch(API, { method: 'POST', headers: {'Content-Type':'application/json'}, body: JSON.stringify(payload) });
      if (!res.ok) throw new Error('Create failed');
    } else {
      const res = await fetch(`${API}/${id}`, { method: 'PUT', headers: {'Content-Type':'application/json'}, body: JSON.stringify(payload) });
      if (!res.ok) throw new Error('Update failed');
    }
    document.getElementById('coin-form').reset();
    document.getElementById('coin-id').value = '';
    loadAndRender();
  } catch (err) {
    console.error(err); alert('Save failed');
  }
});

document.getElementById('cancel').addEventListener('click', ()=>{
  document.getElementById('coin-form').reset();
  document.getElementById('coin-id').value = '';
});

document.getElementById('search').addEventListener('input', (e)=>{
  const q = e.target.value;
  loadAndRender(q);
});

document.getElementById('refresh').addEventListener('click', ()=> loadAndRender());

async function onEdit(id) {
  try {
    const res = await fetch(`${API}/${id}`);
    if (!res.ok) { alert('Not found'); return; }
    const c = await res.json();
    document.getElementById('coin-id').value = c.id;
    document.getElementById('name').value = c.name;
    document.getElementById('symbol').value = c.symbol;
    document.getElementById('price').value = c.price;
    window.scrollTo({top:0, behavior:'smooth'});
  } catch (err) { console.error(err); alert('Could not fetch'); }
}

async function onDelete(id) {
  if (!confirm('Delete this coin?')) return;
  try {
    const res = await fetch(`${API}/${id}`, { method:'DELETE' });
    if (res.status === 204) loadAndRender();
    else alert('Delete failed');
  } catch (err) { console.error(err); alert('Delete error'); }
}

// initial load
loadAndRender();
