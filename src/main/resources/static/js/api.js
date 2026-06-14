async function api(path, options = {}) {
    const headers = { 'Content-Type': 'application/json', ...options.headers };
    const token = getToken();
    if (token) headers['Authorization'] = 'Bearer ' + token;

    const resp = await fetch(path, { ...options, headers });
    const body = await resp.json();

    if (resp.status === 401) { removeToken(); window.location.href = '/login.html'; throw new Error('未登录'); }
    if (!resp.ok) throw new Error(body.message || '请求失败');
    return body;
}

const API = {
    login: (data) => api('/api/auth/login', { method: 'POST', body: JSON.stringify(data) }),
    register: (data) => api('/api/auth/register', { method: 'POST', body: JSON.stringify(data) }),
    getRooms: () => api('/api/rooms'),
    getRoom: (id) => api('/api/rooms/' + id),
    getBookings: (params = {}) => { const qs = new URLSearchParams(params).toString(); return api('/api/bookings' + (qs ? '?' + qs : '')); },
    getMyBookings: () => api('/api/bookings/my'),
    createBooking: (data) => api('/api/bookings', { method: 'POST', body: JSON.stringify(data) }),
    cancelBooking: (id) => api('/api/bookings/' + id, { method: 'DELETE' }),
    getCurrentUser: () => api('/api/users/current'),
};
