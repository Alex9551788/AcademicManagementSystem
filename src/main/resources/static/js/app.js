const state = {definitions: [], current: null, rows: [], editingId: null};
const $ = (selector) => document.querySelector(selector);

async function api(url, options = {}) {
    const response = await fetch(url, {
        ...options,
        headers: {'Content-Type': 'application/json', ...(options.headers || {})}
    });
    if (response.status === 401) {
        location.href = '/login';
        throw new Error('登录已失效');
    }
    const data = await response.json();
    if (!response.ok) throw new Error(data.message || '请求失败');
    return data;
}

function toast(message, error = false) {
    const node = $('#toast');
    node.textContent = message;
    node.style.background = error ? '#c74343' : '#1d8a62';
    node.classList.add('show');
    setTimeout(() => node.classList.remove('show'), 2200);
}

function switchView(name, title) {
    document.querySelectorAll('.view').forEach(node => node.classList.remove('active'));
    document.querySelectorAll('.nav-item').forEach(node => node.classList.remove('active'));
    $(`#view-${name}`).classList.add('active');
    document.querySelector(`.nav-item[data-view="${name}"]`).classList.add('active');
    $('#pageTitle').textContent = title;
    if (name === 'mqtt') loadMqtt();
}

async function loadDashboard() {
    const data = await api('/api/dashboard');
    const labels = {colleges: '学院', majors: '专业', teachers: '教师', students: '学生', courses: '课程'};
    $('#metricCards').innerHTML = Object.entries(data.counts)
        .map(([key, value]) => `<article class="metric"><span>${labels[key]}</span><strong>${value}</strong></article>`)
        .join('');
    $('#averageScore').textContent = Number(data.averageScore).toFixed(1);
    $('#passRate').textContent = `${Number(data.passRate).toFixed(1)}%`;
    drawChart(data.courseScores);
}

function drawChart(rows) {
    const canvas = $('#scoreChart');
    const ratio = window.devicePixelRatio || 1;
    const width = canvas.clientWidth || 800;
    const height = canvas.clientHeight || 330;
    canvas.width = width * ratio;
    canvas.height = height * ratio;
    const context = canvas.getContext('2d');
    context.scale(ratio, ratio);
    context.clearRect(0, 0, width, height);
    const padding = {left: 45, right: 20, top: 25, bottom: 65};
    const chartWidth = width - padding.left - padding.right;
    const chartHeight = height - padding.top - padding.bottom;
    context.strokeStyle = '#dfe6ef';
    context.fillStyle = '#7a8798';
    context.font = '12px Microsoft YaHei';
    for (let score = 0; score <= 100; score += 20) {
        const y = padding.top + chartHeight - chartHeight * score / 100;
        context.beginPath(); context.moveTo(padding.left, y); context.lineTo(width - padding.right, y); context.stroke();
        context.fillText(String(score), 12, y + 4);
    }
    if (!rows.length) {
        context.fillText('暂无成绩数据', width / 2 - 36, height / 2);
        return;
    }
    const slot = chartWidth / rows.length;
    rows.forEach((row, index) => {
        const value = Number(row.average_score);
        const barWidth = Math.min(58, slot * .62);
        const x = padding.left + index * slot + (slot - barWidth) / 2;
        const barHeight = chartHeight * value / 100;
        const gradient = context.createLinearGradient(0, padding.top, 0, padding.top + chartHeight);
        gradient.addColorStop(0, '#2878d0'); gradient.addColorStop(1, '#4cb8c4');
        context.fillStyle = gradient;
        context.fillRect(x, padding.top + chartHeight - barHeight, barWidth, barHeight);
        context.fillStyle = '#172033';
        context.fillText(value.toFixed(1), x + 6, padding.top + chartHeight - barHeight - 7);
        context.save();
        context.translate(x + barWidth / 2, height - 42);
        context.rotate(-0.28);
        context.fillText(String(row.name).slice(0, 10), -26, 0);
        context.restore();
    });
}

async function loadDefinitions() {
    state.definitions = await api('/api/entities');
    $('#entitySelect').innerHTML = state.definitions
        .map(item => `<option value="${item.name}">${item.title}</option>`).join('');
    state.current = state.definitions[0];
    await loadEntity();
}

async function loadEntity() {
    const name = $('#entitySelect').value;
    state.current = state.definitions.find(item => item.name === name);
    $('#entityTitle').textContent = state.current.title;
    const keyword = encodeURIComponent($('#keyword').value.trim());
    state.rows = await api(`/api/entities/${name}?keyword=${keyword}`);
    renderTable();
}

function canWrite() {
    const role = window.currentUser.role;
    const entity = state.current.name;
    return role === 'ADMIN'
        || (role === 'ACADEMIC' && entity !== 'users')
        || (role === 'TEACHER' && ['enrollments', 'course_teachers'].includes(entity));
}

function renderTable() {
    const headers = ['ID', ...state.current.fields.map(field => field.label)];
    const keys = ['id', ...state.current.fields.map(field => field.name)];
    const actions = canWrite() ? '<th>操作</th>' : '';
    let html = `<thead><tr>${headers.map(value => `<th>${value}</th>`).join('')}${actions}</tr></thead><tbody>`;
    if (!state.rows.length) {
        html += `<tr><td colspan="${headers.length + 1}">暂无数据</td></tr>`;
    } else {
        html += state.rows.map(row => `<tr>
            ${keys.map(key => `<td>${escapeHtml(row[key] ?? '')}</td>`).join('')}
            ${canWrite() ? `<td class="actions">
                <button class="secondary" onclick="openEditor(${row.id})">修改</button>
                <button class="danger" onclick="deleteRow(${row.id})">删除</button>
            </td>` : ''}
        </tr>`).join('');
    }
    $('#entityTable').innerHTML = html + '</tbody>';
    $('#addEntity').style.display = canWrite() ? '' : 'none';
}

function openEditor(id = null) {
    state.editingId = id;
    const row = id == null ? {} : state.rows.find(item => Number(item.id) === Number(id));
    $('#dialogTitle').textContent = `${id == null ? '新增' : '修改'} - ${state.current.title}`;
    $('#editorError').textContent = '';
    $('#editorFields').innerHTML = state.current.fields.map(field => {
        const value = row[field.name] ?? '';
        if (field.type === 'role') {
            return `<label>${field.label}${field.required ? ' *' : ''}
                <select name="${field.name}">
                    ${['ADMIN','ACADEMIC','TEACHER','VIEWER'].map(role =>
                        `<option ${value === role ? 'selected' : ''}>${role}</option>`).join('')}
                </select></label>`;
        }
        return `<label>${field.label}${field.required ? ' *' : ''}
            <input name="${field.name}" type="${field.type === 'password' ? 'password' : field.type}"
                value="${field.type === 'password' ? '' : escapeHtml(value)}"
                ${field.required && !(field.type === 'password' && id != null) ? 'required' : ''}>
        </label>`;
    }).join('');
    $('#editorDialog').showModal();
}

async function saveEditor(event) {
    event.preventDefault();
    const payload = Object.fromEntries(new FormData(event.currentTarget).entries());
    const isUpdate = state.editingId != null;
    try {
        await api(`/api/entities/${state.current.name}${isUpdate ? `/${state.editingId}` : ''}`, {
            method: isUpdate ? 'PUT' : 'POST',
            body: JSON.stringify(payload)
        });
        $('#editorDialog').close();
        toast('保存成功，MQTT 事件已发布');
        await Promise.all([loadEntity(), loadDashboard()]);
    } catch (e) {
        $('#editorError').textContent = e.message;
    }
}

async function deleteRow(id) {
    if (!confirm(`确定删除 ID=${id} 的记录吗？`)) return;
    try {
        await api(`/api/entities/${state.current.name}/${id}`, {method: 'DELETE'});
        toast('删除成功，MQTT 事件已发布');
        await Promise.all([loadEntity(), loadDashboard()]);
    } catch (e) {
        toast(e.message, true);
    }
}

async function loadMqtt() {
    const data = await api('/api/mqtt/status');
    const badge = $('#mqttBadge');
    badge.textContent = data.connected ? 'MQTT 已连接' : 'MQTT 未连接';
    badge.className = `status ${data.connected ? 'ok' : 'error'}`;
    $('#mqttInfo').innerHTML = `<strong>${escapeHtml(data.broker)}</strong><br>
        订阅：<code>${escapeHtml(data.subscribeTopic)}</code><br>
        事件：<code>${escapeHtml(data.eventTopic)}</code>
        ${data.lastError ? `<br><span class="error-text">${escapeHtml(data.lastError)}</span>` : ''}`;
    $('#mqttMessages').innerHTML = data.messages.length
        ? data.messages.map(item => `<div class="message-item"><small>${escapeHtml(item.time)} · ${escapeHtml(item.topic)}</small><p>${escapeHtml(item.payload)}</p></div>`).join('')
        : '<p class="form-hint">暂未收到订阅消息</p>';
}

function escapeHtml(value) {
    return String(value).replace(/[&<>"']/g, char => ({
        '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#039;'
    })[char]);
}

document.querySelectorAll('.nav-item').forEach(button => button.addEventListener('click', () =>
    switchView(button.dataset.view, button.textContent)));
$('#logout').addEventListener('click', async () => {
    await api('/api/auth/logout', {method: 'POST'});
    location.href = '/login';
});
$('#refreshDashboard').addEventListener('click', loadDashboard);
$('#entitySelect').addEventListener('change', loadEntity);
$('#searchEntity').addEventListener('click', loadEntity);
$('#keyword').addEventListener('keydown', event => { if (event.key === 'Enter') loadEntity(); });
$('#addEntity').addEventListener('click', () => openEditor());
$('#editorForm').addEventListener('submit', saveEditor);
$('#closeDialog').addEventListener('click', () => $('#editorDialog').close());
$('#cancelDialog').addEventListener('click', () => $('#editorDialog').close());
$('#refreshMqtt').addEventListener('click', loadMqtt);
$('#mqttForm').addEventListener('submit', async event => {
    event.preventDefault();
    try {
        await api('/api/mqtt/publish', {
            method: 'POST',
            body: JSON.stringify({topic: $('#mqttTopic').value, message: $('#mqttMessage').value})
        });
        toast('MQTT 消息已发布');
        setTimeout(loadMqtt, 300);
    } catch (e) {
        toast(e.message, true);
    }
});
window.addEventListener('resize', () => loadDashboard().catch(() => {}));

Promise.all([loadDashboard(), loadDefinitions(), loadMqtt()])
    .catch(error => toast(error.message, true));
