const api = {
  departments: () => fetch('/api/departments').then(r => r.json()),
  officers: () => fetch('/api/officers').then(r => r.json()),
  trainings: () => fetch('/api/trainings').then(r => r.json()),
  training: (id) => fetch(`/api/trainings/${id}`).then(r => r.json()),
  createTraining: (body) => fetch('/api/trainings', {
    method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(body)
  }),
  importNominations: (trainingId, body) => fetch(`/api/trainings/${trainingId}/nominations/import`, {
    method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(body)
  }),
  nominations: (trainingId) => fetch(`/api/trainings/${trainingId}/nominations`).then(r => r.json()),
  waitlist: (trainingId) => fetch(`/api/trainings/${trainingId}/nominations/waitlist`).then(r => r.json()),
  duplicates: (trainingId) => fetch(`/api/trainings/${trainingId}/nominations/duplicates`).then(r => r.json()),
  cancelNomination: (trainingId, nominationId) => fetch(`/api/trainings/${trainingId}/nominations/${nominationId}`, {
    method: 'DELETE'
  }),
};

let state = {
  departments: [],
  officers: [],
  trainings: [],
  selectedTrainingId: null,
};

async function init() {
  const [departments, officers, trainings] = await Promise.all([
    api.departments(), api.officers(), api.trainings()
  ]);
  state.departments = departments;
  state.officers = officers;
  state.trainings = trainings;

  renderDepartmentSelect();
  renderTrainingSelect();
  renderOfficerChecklist();

  if (trainings.length > 0) {
    state.selectedTrainingId = trainings[0].id;
    document.getElementById('training-select').value = trainings[0].id;
    await refreshTrainingView();
  }
}

function renderDepartmentSelect() {
  const sel = document.getElementById('department-select');
  sel.innerHTML = state.departments.map(d => `<option value="${d.id}">${d.name}</option>`).join('');
}

function renderTrainingSelect() {
  const sel = document.getElementById('training-select');
  sel.innerHTML = state.trainings.map(t => `<option value="${t.id}">${t.title}</option>`).join('');
  sel.onchange = async () => {
    state.selectedTrainingId = Number(sel.value);
    await refreshTrainingView();
  };
}

function renderOfficerChecklist() {
  const container = document.getElementById('officer-checklist');
  container.innerHTML = state.officers.map(o => `
    <label>
      <input type="checkbox" value="${o.employeeNo}">
      ${o.fullName} <span class="officer-dept">${o.employeeNo} · ${o.homeDepartmentName || ''}</span>
    </label>
  `).join('');
}

async function refreshTrainingView() {
  if (!state.selectedTrainingId) return;
  const t = await api.training(state.selectedTrainingId);
  document.getElementById('training-capacity').textContent =
      `${t.confirmedCount} of ${t.maxParticipants} seats confirmed · ${t.waitlistCount} waiting · ${t.venue} · ${t.trainingDate}`;

  const noms = await api.nominations(state.selectedTrainingId);
  const nomBody = document.querySelector('#nominations-table tbody');
  nomBody.innerHTML = noms.map(n => `
    <tr>
      <td>${n.employeeNo}</td><td>${n.officerName}</td><td>${n.nominatingDepartment}</td>
      <td><span class="status-pill confirmed">${n.status}</span></td>
      <td><button class="btn-cancel" data-nomination-id="${n.nominationId}">Cancel</button></td>
    </tr>
  `).join('');
  document.getElementById('nom-count').textContent = noms.length;
  document.getElementById('nominations-empty').style.display = noms.length ? 'none' : 'block';

  const waitlist = await api.waitlist(state.selectedTrainingId);
  const waitBody = document.querySelector('#waitlist-table tbody');
  waitBody.innerHTML = waitlist.map(n => `
    <tr>
      <td>${n.waitlistPosition}</td><td>${n.employeeNo}</td><td>${n.officerName}</td><td>${n.nominatingDepartment}</td>
      <td><button class="btn-cancel" data-nomination-id="${n.nominationId}">Withdraw</button></td>
    </tr>
  `).join('');
  document.getElementById('waitlist-count').textContent = waitlist.length;
  document.getElementById('waitlist-empty').style.display = waitlist.length ? 'none' : 'block';

  const dups = await api.duplicates(state.selectedTrainingId);
  const dupBody = document.querySelector('#duplicates-table tbody');
  dupBody.innerHTML = dups.map(d => `
    <tr>
      <td>${d.officerName} (${d.employeeNo})</td>
      <td>${d.originalDepartment}</td>
      <td>${d.attemptingDepartment}</td>
      <td>${new Date(d.attemptedAt).toLocaleString()}</td>
    </tr>
  `).join('');
  document.getElementById('dup-count').textContent = dups.length;
  document.getElementById('duplicates-empty').style.display = dups.length ? 'none' : 'block';
}

document.getElementById('training-form').addEventListener('submit', async (e) => {
  e.preventDefault();
  const body = {
    title: document.getElementById('t-title').value,
    trainingDate: document.getElementById('t-date').value,
    venue: document.getElementById('t-venue').value,
    trainerName: document.getElementById('t-trainer').value,
    maxParticipants: Number(document.getElementById('t-max').value),
  };
  const msg = document.getElementById('training-msg');
  const res = await api.createTraining(body);
  if (res.ok) {
    const created = await res.json();
    msg.textContent = `Created "${created.title}".`;
    msg.className = 'msg ok';
    e.target.reset();
    state.trainings = await api.trainings();
    renderTrainingSelect();
    state.selectedTrainingId = created.id;
    document.getElementById('training-select').value = created.id;
    await refreshTrainingView();
  } else {
    const err = await res.json();
    msg.textContent = err.message || 'Could not create training programme.';
    msg.className = 'msg err';
  }
});

document.getElementById('submit-nominations').addEventListener('click', async () => {
  if (!state.selectedTrainingId) {
    alert('Create or select a training programme first.');
    return;
  }
  const departmentId = Number(document.getElementById('department-select').value);
  const checked = Array.from(document.querySelectorAll('#officer-checklist input:checked')).map(c => c.value);

  if (checked.length === 0) {
    alert('Tick at least one officer to nominate.');
    return;
  }

  const res = await api.importNominations(state.selectedTrainingId, {
    departmentId, employeeNos: checked
  });

  const resultPanel = document.getElementById('result-panel');
  const confirmedDiv = document.getElementById('result-confirmed');
  const duplicatesDiv = document.getElementById('result-duplicates');

  if (res.ok) {
    const result = await res.json();
    resultPanel.hidden = false;

    confirmedDiv.innerHTML = result.confirmed.length
        ? `<div class="result-block"><h3>Confirmed (${result.confirmed.length})</h3>` +
        result.confirmed.map(c => `<div class="result-item confirmed">${c.officerName} (${c.employeeNo}) confirmed under ${c.nominatingDepartment}</div>`).join('') +
        `</div>`
        : '';

    const waitlistedDiv = document.getElementById('result-waitlisted');
    waitlistedDiv.innerHTML = result.waitlisted.length
        ? `<div class="result-block"><h3>Waitlisted (${result.waitlisted.length})</h3>` +
        result.waitlisted.map(w => `<div class="result-item waitlisted">${w.officerName} (${w.employeeNo}) added to the waiting list — capacity is full.</div>`).join('') +
        `</div>`
        : '';

    duplicatesDiv.innerHTML = result.duplicatesBlocked.length
        ? `<div class="result-block"><h3>Blocked as duplicates (${result.duplicatesBlocked.length})</h3>` +
        result.duplicatesBlocked.map(d => `<div class="result-item duplicate">${d.message}</div>`).join('') +
        `</div>`
        : '';

    await refreshTrainingView();
  } else {
    const err = await res.json();
    alert(err.message || 'Submission failed.');
  }
});

async function handleCancelClick(e) {
  const btn = e.target.closest('.btn-cancel');
  if (!btn) return;
  if (!state.selectedTrainingId) return;

  const nominationId = btn.dataset.nominationId;
  const res = await api.cancelNomination(state.selectedTrainingId, nominationId);

  if (res.ok) {
    const result = await res.json();
    if (result.promoted) {
      alert(`${result.message}`);
    }
    await refreshTrainingView();
  } else {
    const err = await res.json();
    alert(err.message || 'Could not cancel this nomination.');
  }
}

document.querySelector('#nominations-table tbody').addEventListener('click', handleCancelClick);
document.querySelector('#waitlist-table tbody').addEventListener('click', handleCancelClick);

init();