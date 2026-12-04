const API_URL = '/api/users';

document.getElementById('save-btn').addEventListener('click', saveUser);
document.getElementById('cancel-btn').addEventListener('click', resetForm);
document.getElementById('search').addEventListener('input', loadUsers);

// 1. Загрузка и отрисовка списка пользователей
async function loadUsers() {
    const searchQuery = document.getElementById('search').value;
    const response = await fetch(`${API_URL}/search?query=${encodeURIComponent(searchQuery)}`, {
        headers: { 'Accept': 'application/hal+json' }
    });
    const data = await response.json();
    const users = data._embedded?.users ?? [];

    const tbody = document.getElementById('users-table');
    tbody.innerHTML = '';

    users.forEach(user => {
        const tr = document.createElement('tr');
        tr.innerHTML = `
            <td>${user.id}</td>
            <td></td>
            <td></td>
            <td></td>
            <td class="actions-cell"></td>
        `;

        // Заполняем колонки безопасным способом через textContent
        tr.children[1].textContent = user.name;
        tr.children[2].textContent = user.email;
        tr.children[3].textContent = user.age ?? '';

        const actionsCell = tr.querySelector('.actions-cell');
        const links = user._links ?? {};

        // 1. Кнопка "Изменить" появится ТОЛЬКО если сервер прислал ссылку "update"
        if (links.update) {
            const editBtn = document.createElement('button');
            editBtn.textContent = 'Изменить';
            editBtn.className = 'btn-edit';
            editBtn.addEventListener('click', () => prepareEdit(user, links.update.href));
            actionsCell.appendChild(editBtn);
        }

        // 2. Кнопка "Удалить" появится ТОЛЬКО если сервер прислал ссылку "delete"
        if (links.delete) {
            const deleteBtn = document.createElement('button');
            deleteBtn.textContent = 'Удалить';
            deleteBtn.className = 'btn-delete';
            deleteBtn.addEventListener('click', () => deleteUser(user.id, links.delete.href));
            actionsCell.appendChild(deleteBtn);
        }

        tr.querySelector('.btn-edit').addEventListener('click', () => prepareEdit(user));
        tr.querySelector('.btn-delete').addEventListener('click', () => deleteUser(user.id));

        tbody.appendChild(tr);
    });
}

// 2. Создание или обновление пользователя
async function saveUser() {
    const id = document.getElementById('user-id').value;
    const ageRaw = document.getElementById('age').value.trim();

    const userPayload = {
        name: document.getElementById('name').value.trim(),
        email: document.getElementById('email').value.trim(),
        age: ageRaw ? Number(ageRaw) : null
    };

    if (!userPayload.name || !userPayload.email || !userPayload.age || userPayload.age <= 0) {
        showToast('❌ Заполните имя, email и корректный возраст', '#dc2626');
        return;
    }

    const httpMethod = id ? 'PUT' : 'POST';
    const targetUrl = id ? `${API_URL}/id/${id}` : API_URL;

    const response = await fetch(targetUrl, {
        method: httpMethod,
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(userPayload)
    });

    if (response.ok) {
        const msg = id
            ? '✅ Пользователь обновлен, уведомление отправлено в Kafka'
            : '✅ Пользователь создан, письмо поставлено в очередь Kafka';
        showToast(msg, '#16a34a');
        resetForm();
        loadUsers();
    } else {
        const errorData = await response.json();
        showToast('❌ Ошибка: ' + (errorData.error || 'не удалось сохранить'), '#dc2626');
    }
}

// 3. Заполнение формы для редактирования
function prepareEdit(user) {
    document.getElementById('form-title').textContent = `Редактирование пользователя #${user.id}`;
    document.getElementById('user-id').value = user.id;
    document.getElementById('name').value = user.name;
    document.getElementById('email').value = user.email;
    document.getElementById('age').value = user.age ?? '';
    document.getElementById('cancel-btn').classList.remove('hidden');
}

// 4. Удаление пользователя
async function deleteUser(id) {
    if (!confirm(`Вы уверены, что хотите удалить пользователя #${id}?`)) return;

    const response = await fetch(`${API_URL}/id/${id}`, { method: 'DELETE' });

    if (response.ok) {
        showToast('🗑️ Пользователь удален, письмо отправлено в Kafka', '#4b5563');
        loadUsers();
    } else {
        showToast('❌ Не удалось удалить пользователя', '#dc2626');
    }
}

// Сброс формы
function resetForm() {
    document.getElementById('form-title').textContent = 'Создать пользователя';
    document.getElementById('user-id').value = '';
    document.getElementById('name').value = '';
    document.getElementById('email').value = '';
    document.getElementById('age').value = '';
    document.getElementById('cancel-btn').classList.add('hidden');
}

function showToast(text, color) {
    const toast = document.getElementById('toast');
    toast.textContent = text;
    toast.style.color = color;
}

loadUsers();

