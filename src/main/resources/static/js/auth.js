const TOKEN_KEY = 'meetbook_token';
const USER_KEY = 'meetbook_user';

function getToken() { return localStorage.getItem(TOKEN_KEY); }
function setToken(t) { localStorage.setItem(TOKEN_KEY, t); }
function removeToken() { localStorage.removeItem(TOKEN_KEY); localStorage.removeItem(USER_KEY); }
function getUser() { const u = localStorage.getItem(USER_KEY); return u ? JSON.parse(u) : null; }
function setUser(u) { localStorage.setItem(USER_KEY, JSON.stringify(u)); }
function isLoggedIn() { return !!getToken(); }

function requireAuth() {
    if (!isLoggedIn()) { window.location.href = '/login.html'; return false; }
    return true;
}

function logout() { removeToken(); window.location.href = '/login.html'; }
