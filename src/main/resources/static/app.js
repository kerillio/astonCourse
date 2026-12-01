const API_URL = '/api/users';

// Привязываем обработчики к статическим элементам страницы
document.getElementById('save-btn').addEventListener('click', saveUser);
document.getElementById('cancel-btn').addEventListener('click', resetForm);
document.getElementById('search').addEventListener('input', loadUsers);

// 1. Загрузка и отрисовка списка пользователей
async function loadUsers() {
    const searchQuery = document.getElementById('search').value;
    const response = await fetch(`${API_URL}?search=${encodeURIComponent(searchQuery)}`);
    const users = await response.json();

    const tbody = document.getElementById('users-table');
    tbody.innerHTML = '';

    users.forEach(user => {
        const tr = document.createElement('tr');
        tr.innerHTML = `
            <td>${user.id}</td>
            <td></td>
            <td></td>
            <td><strong>${user.role || 'USER'}</strong></td>
            <td>
                <button class="btn-edit">Изменить</button>
                <button class="btn-delete">Удалить</button>
            </td>
        `;

        // Безопасная вставка текста (защита от XSS)
        tr.children[1].textContent = user.name;
        tr.children[2].textContent = user.email;

        tr.querySelector('.btn-edit').addEventListener('click', () => prepareEdit(user));
        tr.querySelector('.btn-delete').addEventListener('click', () => deleteUser(user.id));

        tbody.appendChild(tr);
    });
}

// 2. Создание или обновление пользователя
async function saveUser() {
    const id = document.getElementById('user-id').value;
    const userPayload = {
        name: document.getElementById('name').value.trim(),
        email: document.getElementById('email').value.trim(),
        role: document.getElementById('role').value
    };

    if (!userPayload.name || !userPayload.email) {
        showToast('❌ Заполните имя и email', '#dc2626');
        return;
    }

    const httpMethod = id ? 'PUT' : 'POST';
    const targetUrl = id ? `${API_URL}/${id}` : API_URL;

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
    document.getElementById('role').value = user.role || 'USER';
    document.getElementById('cancel-btn').classList.remove('hidden');
}

// 4. Удаление пользователя
async function deleteUser(id) {
    if (!confirm(`Вы уверены, что хотите удалить пользователя #${id}?`)) return;

    const response = await fetch(`${API_URL}/${id}`, { method: 'DELETE' });

    if (response.ok) {
        showToast('🗑️ Пользователь удален, письмо отправлено в Kafka', '#4b5563');
        loadUsers();
    } else {
        showToast('❌ Не удалось удалить пользователя', '#dc2626');
    }
}

// Сброс формы в исходное состояние
function resetForm() {
    document.getElementById('form-title').textContent = 'Создать пользователя';
    document.getElementById('user-id').value = '';
    document.getElementById('name').value = '';
    document.getElementById('email').value = '';
    document.getElementById('role').value = 'USER';
    document.getElementById('cancel-btn').classList.add('hidden');
}

function showToast(text, color) {
    const toast = document.getElementById('toast');
    toast.textContent = text;
    toast.style.color = color;
}

// Первичная загрузка таблицы при открытии страницы
loadUsers();
