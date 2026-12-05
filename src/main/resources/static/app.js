// STADION24 - Asosiy Frontend Skripti
const tg = window.Telegram?.WebApp;
if (tg) {
    try {
        tg.ready();
        tg.expand();
    } catch (e) {
        console.log("Telegram WebApp initialization:", e);
    }
}

// Modern Vuesax-Style SVG Icon Library
const VS_ICONS = {
    stadium: `<svg class="w-4 h-4 inline-block shrink-0" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M4 8C4 5.79 5.79 4 8 4H16C18.21 4 20 5.79 20 8V16C20 18.21 18.21 20 16 20H8C5.79 20 4 18.21 4 16V8Z"/><circle cx="12" cy="12" r="3.2"/><path d="M12 4V20"/><path d="M4 8.5C6 8.5 7.5 10 7.5 12C7.5 14 6 15.5 4 15.5"/><path d="M20 8.5C18 8.5 16.5 10 16.5 12C16.5 14 18 15.5 20 15.5"/></svg>`,
    ball: `<svg class="w-4 h-4 inline-block shrink-0" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="9.5"/><polygon points="12,7.5 15.5,10 14,14 10,14 8.5,10"/><path d="M12 2.5V7.5"/><path d="M21 9.5L15.5 10"/><path d="M18 19L14 14"/><path d="M6 19L10 14"/><path d="M3 9.5L8.5 10"/></svg>`,
    location: `<svg class="w-3.5 h-3.5 inline-block shrink-0" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M12 21.5C12 21.5 19 15.5 19 10C19 6.134 15.866 3 12 3C8.134 3 5 6.134 5 10C5 15.5 12 21.5 12 21.5Z"/><circle cx="12" cy="10" r="2.5"/></svg>`,
    clock: `<svg class="w-3.5 h-3.5 inline-block shrink-0" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="9.5"/><polyline points="12 6.5 12 12 16 14"/></svg>`,
    calendar: `<svg class="w-3.5 h-3.5 inline-block shrink-0" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><rect x="3.5" y="4.5" width="17" height="16.5" rx="3.5"/><line x1="16" y1="2.5" x2="16" y2="6.5"/><line x1="8" y1="2.5" x2="8" y2="6.5"/><line x1="3.5" y1="10" x2="20.5" y2="10"/></svg>`,
    snowflake: `<svg class="w-4 h-4 inline-block shrink-0" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M12 2.5V21.5"/><path d="M2.5 12H21.5"/><path d="M5.3 5.3L18.7 18.7"/><path d="M18.7 5.3L5.3 18.7"/><circle cx="12" cy="12" r="2.5"/></svg>`,
    card: `<svg class="w-4 h-4 inline-block shrink-0" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><rect x="2.5" y="5" width="19" height="14" rx="3.5"/><line x1="2.5" y1="10" x2="21.5" y2="10"/><circle cx="6.5" cy="14.5" r="1"/><line x1="10.5" y1="14.5" x2="14.5" y2="14.5"/></svg>`,
    tag: `<svg class="w-3.5 h-3.5 inline-block shrink-0" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M20.5 13.5L13.5 20.5C12.7 21.3 11.3 21.3 10.5 20.5L3.5 13.5C3.2 13.2 3 12.7 3 12.3V4.5C3 3.7 3.7 3 4.5 3H12.3C12.7 3 13.2 3.2 13.5 3.5L20.5 10.5C21.3 11.3 21.3 12.7 20.5 13.5Z"/><circle cx="8" cy="8" r="1.5"/></svg>`,
    trash: `<svg class="w-3.5 h-3.5 inline-block shrink-0" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M4 6.5H20"/><path d="M18 6.5V18.5C18 20 17 21 15.5 21H8.5C7 21 6 20 6 18.5V6.5"/><path d="M9 6.5V4.5C9 3.5 9.8 2.5 11 2.5H13C14.2 2.5 15 3.5 15 4.5V6.5"/><line x1="10" y1="10.5" x2="10" y2="16.5"/><line x1="14" y1="10.5" x2="14" y2="16.5"/></svg>`,
    edit: `<svg class="w-3.5 h-3.5 inline-block shrink-0" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M14 3.5L19.5 9L8 20.5H2.5V15L14 3.5Z"/><line x1="12.5" y1="5" x2="18" y2="10.5"/></svg>`,
    check: `<svg class="w-3.5 h-3.5 inline-block shrink-0" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round"><polyline points="20 6 9 17 4 12"/></svg>`,
    close: `<svg class="w-3.5 h-3.5 inline-block shrink-0" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round"><line x1="18" y1="6" x2="6" y2="18"/><line x1="6" y1="6" x2="18" y2="18"/></svg>`,
    star: `<svg class="w-3.5 h-3.5 inline-block shrink-0 text-amber-400" viewBox="0 0 24 24" fill="currentColor"><path d="M12 2.5L14.9 8.6L21.5 9.5L16.8 14.1L17.9 20.7L12 17.5L6.1 20.7L7.2 14.1L2.5 9.5L9.1 8.6L12 2.5Z"/></svg>`,
    user: `<svg class="w-3.5 h-3.5 inline-block shrink-0" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="7" r="4.2"/><path d="M5 20.2C5 16.8 8.1 14 12 14C15.9 14 19 16.8 19 20.2"/></svg>`,
    phone: `<svg class="w-3.5 h-3.5 inline-block shrink-0" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M21 16.5C21 19.5 18.5 21.5 15.5 21.5C9 21.5 2.5 15 2.5 8.5C2.5 5.5 4.5 3 7.5 3C8.5 3 9.3 3.7 9.5 4.7L10.3 8.3C10.5 9.1 10.1 10 9.4 10.5L8.5 11.2C9.5 13.5 11.5 15.5 13.8 16.5L14.5 15.6C15 14.9 15.9 14.5 16.7 14.7L20.3 15.5C21.3 15.7 21 16.5 21 16.5Z"/></svg>`,
    briefcase: `<svg class="w-4 h-4 inline-block shrink-0" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><rect x="3" y="6.5" width="18" height="14" rx="3.5"/><path d="M8 6.5V5C8 3.89 8.9 3 10 3H14C15.1 3 16 3.89 16 5V6.5"/><circle cx="12" cy="13.5" r="1.5"/></svg>`,
    shield: `<svg class="w-4 h-4 inline-block shrink-0" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M12 2.5L19.5 6V11.5C19.5 16.5 16.2 20.7 12 22C7.8 20.7 4.5 16.5 4.5 11.5V6L12 2.5Z"/><path d="M9 12L11 14L15 9.5"/></svg>`,
    alert: `<svg class="w-3.5 h-3.5 inline-block shrink-0" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M12 2.5L21.5 19.5C22 20.4 21.3 21.5 20.2 21.5H3.8C2.7 21.5 2 20.4 2.5 19.5L12 2.5Z"/><line x1="12" y1="9" x2="12" y2="14"/><circle cx="12" cy="17.5" r="0.75" fill="currentColor"/></svg>`,
    bell: `<svg class="w-4 h-4 inline-block shrink-0" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M18 9C18 5.7 15.3 3 12 3C8.7 3 6 5.7 6 9C6 15 3.5 16.5 3.5 16.5H20.5C20.5 16.5 18 15 18 9Z"/><path d="M13.7 20C13.5 20.6 12.8 21 12 21C11.2 21 10.5 20.6 10.3 20"/></svg>`,
    search: `<svg class="w-3.5 h-3.5 inline-block shrink-0" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="11" cy="11" r="7.5"/><line x1="20.5" y1="20.5" x2="16.5" y2="16.5"/></svg>`,
    refresh: `<svg class="w-3.5 h-3.5 inline-block shrink-0" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M21 3.5V8.5H16"/><path d="M3 20.5V15.5H8"/><path d="M20.5 14C19.8 17.5 16.5 20.5 12 20.5C7.3 20.5 3.5 16.7 3.5 12C3.5 9 5 6.5 7.5 5L3 8.5"/></svg>`,
    bolt: `<svg class="w-3.5 h-3.5 inline-block shrink-0" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><polygon points="13,2.5 3.5,14 12,14 11,21.5 20.5,10 12,10"/></svg>`
};

// Status va Rol tarjimalari (O'zbek tilida)
function formatRoleName(role) {
    if (role === 'ROLE_ADMIN') return 'admin';
    if (role === 'ROLE_STADIUM_OWNER') return 'Maydon egasi';
    return 'User';
}

function getStatusLabel(status) {
    if (!status) return '';
    const s = String(status).toUpperCase();
    switch (s) {
        case 'CONFIRMED':
            return 'Tasdiqlangan';
        case 'COMPLETED':
            return 'Tayyor';
        case 'CANCELLED':
        case 'EXPIRED':
            return 'Bekor qilingan';
        case 'PENDING':
            return 'Kutilmoqda';
        case 'HELD':
            return '10 min kutish';
        case 'FREE':
            return 'Bo\'sh';
        case 'CLOSED':
            return 'Yopilgan';
        case 'PAID':
            return 'To\'langan';
        case 'REJECTED':
            return 'Rad etilgan';
        case 'APPROVED':
            return 'Tasdiqlangan';
        default:
            return status;
    }
}

// Global State
let currentUser = {
    id: null,
    username: null,
    fullName: null,
    role: 'ROLE_USER',
    avatarUrl: null,
    token: null
};

let userCoords = {
    lat: parseFloat(localStorage.getItem('userLat')) || 41.2825,
    lon: parseFloat(localStorage.getItem('userLon')) || 69.2135,
    address: localStorage.getItem('userAddress') || 'Toshkent, Chilonzor'
};

let tempUserCoords = { lat: userCoords.lat, lon: userCoords.lon, address: userCoords.address };

let selectedStadium = null;
let selectedSlot = null;
let selectedDeposit = 0;
let myOwnedStadiums = [];

// Yandex Maps Instancelari
let yandexOwnerMap = null;
let yandexOwnerPlacemark = null;
let yandexUserMap = null;
let yandexUserPlacemark = null;

// ==========================================
// 1. DASTUR YUKLANISHI VA AUTENTIFIKATSIYA
// ==========================================
window.addEventListener('DOMContentLoaded', async () => {
    updateUserLocationHeaderDisplay();

    const todayStr = getTodayDateString();
    const datePicker = document.getElementById('slot-date-picker');
    if (datePicker) datePicker.value = todayStr;

    // Telegram orqali avtomatik kirish
    if (tg && tg.initData) {
        try {
            const res = await fetch('/api/v1/auth/telegram', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ initData: tg.initData })
            });

            if (res.ok) {
                const data = await res.json();
                saveAuthSession(data);
                initApp();
                return;
            }
        } catch (err) {
            console.error("Telegram auth failed:", err);
        }
    }

    // Saqlangan sessiya tekshiruvi
    const savedToken = localStorage.getItem('token');
    if (savedToken) {
        currentUser.token = savedToken;
        currentUser.id = localStorage.getItem('userId');
        currentUser.username = localStorage.getItem('username');
        currentUser.fullName = localStorage.getItem('fullName');
        currentUser.role = localStorage.getItem('role') || 'ROLE_USER';
        currentUser.avatarUrl = localStorage.getItem('avatarUrl') || null;
        initApp();
    } else {
        showAuthScreen();
    }
});

function saveAuthSession(data) {
    currentUser.token = data.token || data.accessToken;
    currentUser.id = data.id;
    currentUser.username = data.username;
    currentUser.fullName = data.fullName;
    currentUser.role = data.role || 'ROLE_USER';
    currentUser.avatarUrl = data.avatarUrl || null;

    localStorage.setItem('token', currentUser.token);
    localStorage.setItem('userId', currentUser.id);
    localStorage.setItem('username', currentUser.username);
    localStorage.setItem('fullName', currentUser.fullName);
    localStorage.setItem('role', currentUser.role);
    if (currentUser.avatarUrl) {
        localStorage.setItem('avatarUrl', currentUser.avatarUrl);
    } else {
        localStorage.removeItem('avatarUrl');
    }

    updateUserAvatarDisplay();
}

function getAuthHeaders() {
    const token = currentUser.token || localStorage.getItem('token');
    return token ? { 'Authorization': `Bearer ${token}`, 'Content-Type': 'application/json' } : { 'Content-Type': 'application/json' };
}

function updateUserAvatarDisplay() {
    const headerImg = document.getElementById('header-avatar-img');
    const headerFallback = document.getElementById('header-avatar-fallback');
    const profileImg = document.getElementById('profile-avatar-img');
    const profileFallback = document.getElementById('profile-avatar-fallback');

    const avatar = currentUser.avatarUrl || localStorage.getItem('avatarUrl');

    if (avatar && avatar.trim().length > 0) {
        if (headerImg) {
            headerImg.src = avatar;
            headerImg.classList.remove('hidden');
        }
        if (headerFallback) headerFallback.classList.add('hidden');

        if (profileImg) {
            profileImg.src = avatar;
            profileImg.classList.remove('hidden');
        }
        if (profileFallback) profileFallback.classList.add('hidden');
    } else {
        if (headerImg) headerImg.classList.add('hidden');
        if (headerFallback) headerFallback.classList.remove('hidden');

        if (profileImg) profileImg.classList.add('hidden');
        if (profileFallback) profileFallback.classList.remove('hidden');
    }
}

// Kirish / Ro'yxatdan o'tish formasi almashtirish
function setAuthMode(mode) {
    const loginForm = document.getElementById('login-form');
    const registerForm = document.getElementById('register-form');
    const tabLogin = document.getElementById('auth-tab-login');
    const tabRegister = document.getElementById('auth-tab-register');

    if (mode === 'login') {
        loginForm.classList.remove('hidden');
        registerForm.classList.add('hidden');
        tabLogin.className = 'flex-1 py-2 rounded-lg bg-emerald-500 text-slate-950 font-bold transition';
        tabRegister.className = 'flex-1 py-2 rounded-lg text-slate-400 hover:text-white transition';
    } else {
        loginForm.classList.add('hidden');
        registerForm.classList.remove('hidden');
        tabRegister.className = 'flex-1 py-2 rounded-lg bg-emerald-500 text-slate-950 font-bold transition';
        tabLogin.className = 'flex-1 py-2 rounded-lg text-slate-400 hover:text-white transition';
    }
}

async function uploadRegisterImageFile(event) {
    const file = event.target.files[0];
    if (!file) return;

    const preview = document.getElementById('reg-avatar-preview');
    const icon = document.getElementById('reg-avatar-icon');
    const status = document.getElementById('reg-avatar-status');
    const hidden = document.getElementById('reg-avatar');

    if (status) status.innerText = "Rasm yuklanmoqda...";

    try {
        const res = await uploadFileToServer(file);
        const url = (res && res.url) ? res.url : res;
        if (url && typeof url === 'string') {
            if (preview) {
                preview.src = url;
                preview.classList.remove('hidden');
            }
            if (icon) icon.classList.add('hidden');
            if (hidden) hidden.value = url;
            if (status) status.innerText = "✅ Rasm yuklandi";
        } else {
            if (status) status.innerText = "❌ Xatolik yuz berdi";
        }
    } catch (e) {
        if (status) status.innerText = "❌ Yuklab bo'lmadi";
    }
}

// Telegram orqali kontaktni olish va +998 tekshiruvi
function requestTelegramContactForRegistration() {
    if (window.Telegram && window.Telegram.WebApp && typeof window.Telegram.WebApp.requestContact === 'function') {
        window.Telegram.WebApp.requestContact((status, response) => {
            if (status) {
                let phone = null;
                if (response && response.responseUnsafe && response.responseUnsafe.contact) {
                    phone = response.responseUnsafe.contact.phone_number;
                } else if (response && response.contact) {
                    phone = response.contact.phone_number;
                } else if (response && typeof response === 'object' && response.phone_number) {
                    phone = response.phone_number;
                }

                if (!phone && window.Telegram.WebApp.initDataUnsafe && window.Telegram.WebApp.initDataUnsafe.user) {
                    phone = window.Telegram.WebApp.initDataUnsafe.user.phone_number;
                }

                if (!phone) {
                    alert("Telegram orqali kontaktni olib bo'lmadi. Iltimos, Telegram kontaktini ulashishga ruxsat bering.");
                    return;
                }

                validateAndApplyPhoneNumber(phone);
            } else {
                alert("Telefon raqamingizni ulashish rad etildi. Ro'yxatdan o'tish uchun raqamni ulashish majburiy.");
            }
        });
        return;
    }

    const testPhone = prompt(
        "Localhost / Browser sinov rejimi: Telefon raqamingizni kiriting (+998XXXXXXXXX):",
        "+998901234567"
    );
    if (testPhone !== null) {
        validateAndApplyPhoneNumber(testPhone);
    }
}

function validateAndApplyPhoneNumber(rawPhone) {
    if (!rawPhone) {
        handleNonUzbekOrInvalidPhone();
        return false;
    }

    let clean = rawPhone.toString().trim().replace(/[\s\-\(\)]/g, '');
    if (!clean.startsWith('+')) {
        clean = '+' + clean;
    }

    // Qat'iy tekshiruv: faqat O'zbekiston raqamlari (+998XXXXXXXXX)
    const uzbRegex = /^\+998[0-9]{9}$/;
    if (!uzbRegex.test(clean)) {
        handleNonUzbekOrInvalidPhone(clean);
        return false;
    }

    const phoneInput = document.getElementById('reg-phone');
    if (phoneInput) {
        phoneInput.value = clean;
        phoneInput.classList.remove('border-slate-700/80');
        phoneInput.classList.add('border-emerald-500', 'bg-emerald-950/20');
    }
    const usernameInput = document.getElementById('reg-username');
    if (usernameInput && !usernameInput.value.trim()) {
        usernameInput.value = clean;
    }
    const btnText = document.getElementById('btn-request-contact-text');
    if (btnText) {
        btnText.innerText = "✅ Telefon raqam ulashildi (" + clean + ")";
    }
    return true;
}

function handleNonUzbekOrInvalidPhone(phone) {
    const errorMsg = "‼️ Afsuski, botdan faqat O‘zbekiston (+998) telefon raqamlari orqali foydalanish mumkin.";

    const phoneInput = document.getElementById('reg-phone');
    if (phoneInput) phoneInput.value = '';

    if (window.Telegram && window.Telegram.WebApp && typeof window.Telegram.WebApp.showPopup === 'function') {
        window.Telegram.WebApp.showPopup({
            title: "Kirish taqiqlangan",
            message: errorMsg,
            buttons: [{ type: "close", text: "Dasturdan chiqish" }]
        }, () => {
            closeAppOrExit();
        });
    } else {
        alert(errorMsg);
    }

    if (window.Telegram && window.Telegram.WebApp && typeof window.Telegram.WebApp.close === 'function') {
        setTimeout(() => {
            window.Telegram.WebApp.close();
        }, 1200);
    }
}

function closeAppOrExit() {
    if (window.Telegram && window.Telegram.WebApp && typeof window.Telegram.WebApp.close === 'function') {
        window.Telegram.WebApp.close();
    }
}

async function handleLogin() {
    let username = document.getElementById('login-username').value.trim();
    const password = document.getElementById('login-password').value.trim();

    if (!username || !password) {
        alert("Iltimos, telefon raqami (yoki login) va parolni kiriting!");
        return;
    }

    if (username.startsWith('+998')) {
        username = username.replace(/\s+/g, '');
    }

    try {
        const res = await fetch('/api/v1/auth/login', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ username, password })
        });

        if (res.ok) {
            const data = await res.json();
            saveAuthSession(data);
            initApp();
        } else {
            alert('Telefon raqam yoki parol noto\'g\'ri!');
        }
    } catch (e) {
        alert('Server bilan bog\'lanishda xatolik!');
    }
}

async function handleRegister() {
    const fullName = document.getElementById('reg-fullname').value.trim();
    const usernameInput = document.getElementById('reg-username') ? document.getElementById('reg-username').value.trim() : '';
    let phone = document.getElementById('reg-phone').value.trim().replace(/\s+/g, '');
    const password = document.getElementById('reg-password').value.trim();
    const avatarUrl = document.getElementById('reg-avatar').value.trim();
    const role = 'ROLE_USER';

    if (!fullName) {
        alert("Iltimos, to'liq ism-familiyangizni kiriting!");
        return;
    }

    if (!usernameInput || usernameInput.length < 3) {
        alert("Iltimos, kamida 3 ta belgidan iborat login (foydalanuvchi nomi) kiriting!");
        return;
    }

    const phoneRegex = /^\+998[0-9]{9}$/;
    if (!phone || !phoneRegex.test(phone)) {
        alert("Iltimos, avval 'Telefon raqamni ulashish' tugmasini bosib, telefon raqamingizni tasdiqlang!");
        const reqBtn = document.getElementById('btn-request-contact');
        if (reqBtn) reqBtn.scrollIntoView({ behavior: 'smooth', block: 'center' });
        return;
    }

    if (!password || password.length < 4) {
        alert("Parol kamida 4 ta belgidan iborat bo'lishi kerak!");
        return;
    }

    try {
        const res = await fetch('/api/v1/auth/register', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({
                fullName,
                username: usernameInput,
                phoneNumber: phone,
                password,
                role,
                avatarUrl
            })
        });

        if (res.ok) {
            const data = await res.json();
            saveAuthSession(data);
            alert("✅ Ro'yxatdan muvaffaqiyatli o'tdingiz!");
            initApp();
        } else {
            let errMsg = 'Ro\'yxatdan o\'tishda xatolik yuz berdi!';
            try {
                const errData = await res.json();
                errMsg = errData.message || errData.error || errMsg;
            } catch (_) {
                const text = await res.text();
                if (text) errMsg = text;
            }
            alert(errMsg);
        }
    } catch (e) {
        alert('Server bilan bog\'lanishda xatolik!');
    }
}

function handleLogout() {
    if (confirm("Haqiqatan ham hisobingizdan chiqmoqchimisiz?")) {
        localStorage.clear();
        currentUser = { id: null, username: null, fullName: null, role: 'ROLE_USER', avatarUrl: null, token: null };
        showAuthScreen();
    }
}

function showAuthScreen() {
    document.getElementById('auth-section')?.classList.remove('hidden');
    document.getElementById('user-stadiums-section')?.classList.add('hidden');
    document.getElementById('my-games-section')?.classList.add('hidden');
    document.getElementById('profile-section')?.classList.add('hidden');
    document.getElementById('owner-section')?.classList.add('hidden');
    document.getElementById('admin-section')?.classList.add('hidden');
    document.getElementById('bottom-nav')?.classList.add('hidden');
    document.getElementById('header-logout-btn')?.classList.add('hidden');
    document.getElementById('user-display').innerText = "Xush kelibsiz!";
    document.getElementById('role-badge').innerText = "User";
    updateUserAvatarDisplay();
}

function initApp() {
    document.getElementById('auth-section')?.classList.add('hidden');
    document.getElementById('bottom-nav')?.classList.remove('hidden');
    document.getElementById('header-logout-btn')?.classList.remove('hidden');

    document.getElementById('user-display').innerText = currentUser.fullName || currentUser.username || "Foydalanuvchi";
    updateUserAvatarDisplay();

    const navOwner = document.getElementById('nav-owner');
    const navAdmin = document.getElementById('nav-admin');
    const roleBadge = document.getElementById('role-badge');

    if (currentUser.role === 'ROLE_STADIUM_OWNER') {
        navOwner?.classList.remove('hidden');
        navAdmin?.classList.add('hidden');
        roleBadge.innerText = "Maydon egasi";
        roleBadge.className = "px-2.5 py-1 text-[10px] font-bold tracking-wider uppercase rounded-full bg-amber-500/10 text-amber-400 border border-amber-500/30";
        switchMainTab('owner');
    } else if (currentUser.role === 'ROLE_ADMIN') {
        navOwner?.classList.remove('hidden');
        navAdmin?.classList.remove('hidden');
        roleBadge.innerText = "admin";
        roleBadge.className = "px-2.5 py-1 text-[10px] font-bold tracking-wider uppercase rounded-full bg-rose-500/10 text-rose-400 border border-rose-500/30";
        switchMainTab('admin');
    } else {
        navOwner?.classList.add('hidden');
        navAdmin?.classList.add('hidden');
        roleBadge.innerText = "User";
        roleBadge.className = "px-2.5 py-1 text-[10px] font-bold tracking-wider uppercase rounded-full bg-emerald-500/10 text-emerald-400 border border-emerald-500/30";
        switchMainTab('stadiums');
    }
}

// ==========================================
// 2. NAVIGATSIYA VA TABLARNI BOSHQARISH
// ==========================================
function switchMainTab(tab) {
    const secStadiums = document.getElementById('user-stadiums-section');
    const secMyGames = document.getElementById('my-games-section');
    const secProfile = document.getElementById('profile-section');
    const secOwner = document.getElementById('owner-section');
    const secAdmin = document.getElementById('admin-section');

    const navStadiums = document.getElementById('nav-stadiums');
    const navMyGames = document.getElementById('nav-my-games');
    const navProfile = document.getElementById('nav-profile');
    const navOwner = document.getElementById('nav-owner');
    const navAdmin = document.getElementById('nav-admin');

    [secStadiums, secMyGames, secProfile, secOwner, secAdmin].forEach(s => s?.classList.add('hidden'));
    [navStadiums, navMyGames, navProfile, navOwner, navAdmin].forEach(n => {
        n?.classList.remove('text-emerald-400', 'scale-105');
        n?.classList.add('text-slate-400');
    });

    const activeNavMap = {
        'stadiums': navStadiums,
        'my-games': navMyGames,
        'profile': navProfile,
        'owner': navOwner,
        'admin': navAdmin
    };

    const targetNav = activeNavMap[tab];
    if (targetNav) {
        targetNav.classList.remove('text-slate-400');
        targetNav.classList.add('text-emerald-400', 'scale-105');
    }

    if (tab === 'stadiums') {
        secStadiums?.classList.remove('hidden');
        loadNearbyStadiums();
    } else if (tab === 'my-games') {
        secMyGames?.classList.remove('hidden');
        loadMyGames();
    } else if (tab === 'profile') {
        secProfile?.classList.remove('hidden');
        loadUserProfile();
    } else if (tab === 'owner') {
        secOwner?.classList.remove('hidden');
        loadOwnerPanel();
    } else if (tab === 'admin') {
        secAdmin?.classList.remove('hidden');
        loadAdminPanel();
    }
}

// ==========================================
// 3. MIJOZ: JOYLASHUVNI BOSHQARISH & XARITA
// ==========================================
function updateUserLocationHeaderDisplay() {
    const label = document.getElementById('user-location-label');
    if (label) {
        label.innerText = userCoords.address || `${userCoords.lat.toFixed(4)}, ${userCoords.lon.toFixed(4)}`;
    }
}

function selectQuickLocation(lat, lon, name) {
    userCoords.lat = lat;
    userCoords.lon = lon;
    userCoords.address = name;

    localStorage.setItem('userLat', lat);
    localStorage.setItem('userLon', lon);
    localStorage.setItem('userAddress', name);

    updateUserLocationHeaderDisplay();
    loadNearbyStadiums();
}

function requestUserLocation() {
    const label = document.getElementById('user-location-label');
    if (navigator.geolocation) {
        if (label) label.innerText = "GPS orqali aniqlanmoqda...";
        navigator.geolocation.getCurrentPosition(
            (pos) => {
                userCoords.lat = pos.coords.latitude;
                userCoords.lon = pos.coords.longitude;
                userCoords.address = "Mening GPS joylashuvim";

                localStorage.setItem('userLat', userCoords.lat);
                localStorage.setItem('userLon', userCoords.lon);
                localStorage.setItem('userAddress', userCoords.address);

                if (typeof ymaps !== 'undefined') {
                    ymaps.ready(() => {
                        ymaps.geocode([userCoords.lat, userCoords.lon]).then(res => {
                            const firstObj = res.geoObjects.get(0);
                            if (firstObj) {
                                userCoords.address = firstObj.getAddressLine();
                                localStorage.setItem('userAddress', userCoords.address);
                                updateUserLocationHeaderDisplay();
                            }
                        });
                    });
                }

                updateUserLocationHeaderDisplay();
                loadNearbyStadiums();
            },
            (err) => {
                console.log("GPS ruxsat berilmadi yoki xatolik:", err.message);
                alert("GPS aniqlanmadi. Xaritadan o'zingiz joyni belgilashingiz mumkin!");
                updateUserLocationHeaderDisplay();
                loadNearbyStadiums();
            },
            { timeout: 6000 }
        );
    } else {
        alert("Brauzeringiz geolokatsiyani qo'llab-quvvatlamaydi!");
    }
}

function openUserLocationModal() {
    tempUserCoords = { lat: userCoords.lat, lon: userCoords.lon, address: userCoords.address };
    document.getElementById('user-location-modal').classList.remove('hidden');

    updateUserModalLocationText(tempUserCoords.lat, tempUserCoords.lon, tempUserCoords.address);

    setTimeout(() => {
        initUserLocationMap();
    }, 150);
}

function closeUserLocationModal() {
    document.getElementById('user-location-modal').classList.add('hidden');
}

function initUserLocationMap() {
    if (typeof ymaps === 'undefined') return;

    ymaps.ready(() => {
        const mapContainer = document.getElementById('user-location-map');
        if (!mapContainer) return;

        const currentLat = tempUserCoords.lat || 41.2825;
        const currentLon = tempUserCoords.lon || 69.2135;

        if (!yandexUserMap) {
            yandexUserMap = new ymaps.Map("user-location-map", {
                center: [currentLat, currentLon],
                zoom: 14,
                controls: ['zoomControl', 'geolocationControl']
            });

            yandexUserPlacemark = new ymaps.Placemark([currentLat, currentLon], {
                hintContent: 'Sizning joyingiz',
                balloonContent: 'Mening hozirgi manzilim'
            }, {
                draggable: true,
                preset: 'islands#blueCircleDotIconWithCaption'
            });

            yandexUserMap.geoObjects.add(yandexUserPlacemark);

            yandexUserPlacemark.events.add('dragend', () => {
                const coords = yandexUserPlacemark.geometry.getCoordinates();
                onUserMapCoordsChanged(coords[0], coords[1]);
            });

            yandexUserMap.events.add('click', (e) => {
                const coords = e.get('coords');
                yandexUserPlacemark.geometry.setCoordinates(coords);
                onUserMapCoordsChanged(coords[0], coords[1]);
            });
        } else {
            yandexUserMap.setCenter([currentLat, currentLon], 14);
            yandexUserPlacemark.geometry.setCoordinates([currentLat, currentLon]);
        }
    });
}

function onUserMapCoordsChanged(lat, lon) {
    tempUserCoords.lat = lat;
    tempUserCoords.lon = lon;

    updateUserModalLocationText(lat, lon, "Manzil aniqlanmoqda...");

    if (typeof ymaps !== 'undefined') {
        ymaps.geocode([lat, lon]).then(res => {
            const first = res.geoObjects.get(0);
            const address = first ? first.getAddressLine() : `${lat.toFixed(4)}, ${lon.toFixed(4)}`;
            tempUserCoords.address = address;
            updateUserModalLocationText(lat, lon, address);
        }).catch(() => {
            tempUserCoords.address = `${lat.toFixed(4)}, ${lon.toFixed(4)}`;
            updateUserModalLocationText(lat, lon, tempUserCoords.address);
        });
    }
}

function updateUserModalLocationText(lat, lon, address) {
    const addrEl = document.getElementById('user-modal-address-text');
    const coordsEl = document.getElementById('user-modal-coords-text');
    if (addrEl) addrEl.innerText = address;
    if (coordsEl) coordsEl.innerText = `${lat.toFixed(4)}, ${lon.toFixed(4)}`;
}

function searchUserAddressOnMap() {
    const query = document.getElementById('user-map-search-input').value.trim();
    if (!query) return;

    if (typeof ymaps !== 'undefined') {
        ymaps.geocode(query).then(res => {
            const firstObj = res.geoObjects.get(0);
            if (firstObj) {
                const coords = firstObj.geometry.getCoordinates();
                if (yandexUserMap && yandexUserPlacemark) {
                    yandexUserMap.setCenter(coords, 14);
                    yandexUserPlacemark.geometry.setCoordinates(coords);
                }
                onUserMapCoordsChanged(coords[0], coords[1]);
            } else {
                alert("Kiritilgan manzil topilmadi. Xaritadan to'g'ridan-to'g'ri tanlang!");
            }
        });
    }
}

function detectAndPinGPS() {
    if (navigator.geolocation) {
        navigator.geolocation.getCurrentPosition(
            (pos) => {
                const lat = pos.coords.latitude;
                const lon = pos.coords.longitude;
                if (yandexUserMap && yandexUserPlacemark) {
                    yandexUserMap.setCenter([lat, lon], 15);
                    yandexUserPlacemark.geometry.setCoordinates([lat, lon]);
                }
                onUserMapCoordsChanged(lat, lon);
            },
            () => alert("GPS aniqlanmadi!")
        );
    }
}

function applyUserChosenLocation() {
    userCoords.lat = tempUserCoords.lat;
    userCoords.lon = tempUserCoords.lon;
    userCoords.address = tempUserCoords.address;

    localStorage.setItem('userLat', userCoords.lat);
    localStorage.setItem('userLon', userCoords.lon);
    localStorage.setItem('userAddress', userCoords.address);

    updateUserLocationHeaderDisplay();
    closeUserLocationModal();

    loadNearbyStadiums();
}

// ==========================================
// 4. STADIONLARNI YUKLASH VA SARALASH
// ==========================================
async function loadNearbyStadiums() {
    const list = document.getElementById('stadiums-list');
    if (!list) return;
    list.innerHTML = '<div class="text-center py-6 text-slate-400 text-xs animate-pulse">Eng yaqin maydonlar hisoblanmoqda...</div>';

    try {
        const res = await fetch(`/api/v1/stadiums/nearby?lat=${userCoords.lat}&lon=${userCoords.lon}`);
        const stadiums = await res.json();
        list.innerHTML = '';

        if (!stadiums || stadiums.length === 0) {
            list.innerHTML = '<div class="text-center py-8 text-slate-500 text-xs bg-slate-900/60 rounded-2xl border border-slate-800">Hozircha faol maydonlar topilmadi.</div>';
            return;
        }

        stadiums.forEach(s => {
            const card = document.createElement('div');
            card.className = 'glass-card p-3.5 rounded-3xl border border-slate-700/80 hover:border-emerald-500/60 cursor-pointer transition transform active:scale-[0.98] space-y-3';
            card.onclick = () => selectStadiumForBooking(s);

            const distanceBadge = s.distanceKm !== null
                ? `<span class="px-2.5 py-1 text-[11px] font-bold rounded-xl bg-slate-900/90 text-slate-200 border border-slate-700/80 flex items-center space-x-1 shrink-0 backdrop-blur-md">
                     ${VS_ICONS.location}
                     <span>${s.distanceKm} km</span>
                   </span>`
                : '';

            const imageSrc = s.imageUrl && s.imageUrl.trim().length > 0
                ? s.imageUrl
                : 'https://images.unsplash.com/photo-1529900245534-5e117498260a?w=600&auto=format&fit=crop&q=80';

            card.innerHTML = `
                <div class="relative h-40 w-full rounded-2xl overflow-hidden bg-slate-900 group">
                    <img src="${imageSrc}" alt="${s.name}" class="w-full h-full object-cover transition-transform duration-300 group-hover:scale-105" onerror="this.src='https://images.unsplash.com/photo-1529900245534-5e117498260a?w=600&auto=format&fit=crop&q=80'"/>
                    <div class="absolute inset-0 bg-gradient-to-t from-slate-950/95 via-slate-950/40 to-transparent"></div>
                    <div class="absolute top-2.5 right-2.5">
                        ${distanceBadge}
                    </div>
                    <div class="absolute bottom-3 left-3.5 right-3.5 flex justify-between items-end">
                        <div class="min-w-0 pr-2">
                            <h4 class="font-extrabold text-white text-base leading-tight drop-shadow-md truncate">${s.name}</h4>
                            <p class="text-[11px] text-slate-300 mt-1 flex items-center space-x-1.5 truncate">
                                ${VS_ICONS.location}
                                <span class="truncate">${s.address}</span>
                            </p>
                        </div>
                    </div>
                </div>
                <div class="flex justify-between items-center pt-0.5">
                    <div class="flex items-center space-x-2 min-w-0">
                        <span class="text-xs font-black text-emerald-400 bg-emerald-500/10 px-2.5 py-1 rounded-xl border border-emerald-500/20 flex items-center space-x-1 truncate">
                            ${VS_ICONS.tag}
                            <span class="truncate">${Number(s.hourlyPrice).toLocaleString()} so'm/soat</span>
                        </span>
                        <span class="text-[10px] text-slate-400 font-bold shrink-0">
                            Zaklad: ${s.depositPercent || 30}%
                        </span>
                    </div>
                    <span class="text-[11px] font-extrabold text-emerald-400 flex items-center space-x-1 bg-slate-800/80 hover:bg-emerald-500/10 px-2.5 py-1 rounded-xl border border-slate-700/80 transition">
                        <span>Band qilish</span>
                        <svg class="w-3 h-3 inline" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5"><path d="M5 12h14"/><path d="m12 5 7 7-7 7"/></svg>
                    </span>
                </div>
            `;
            list.appendChild(card);
        });
    } catch (e) {
        list.innerHTML = '<div class="text-center py-6 text-red-400 text-xs">Stadionlarni yuklashda xatolik yuz berdi.</div>';
    }
}

// 5. SLOTLAR VA BRON QILISH
function selectStadiumForBooking(stadium) {
    selectedStadium = stadium;
    const container = document.getElementById('slots-container');
    container.classList.remove('hidden');
    document.getElementById('selected-stadium-title').innerText = stadium.name;

    container.scrollIntoView({ behavior: 'smooth' });
    loadStadiumSlots();
}

function closeSlotsView() {
    document.getElementById('slots-container').classList.add('hidden');
    selectedStadium = null;
}

function onDateChanged() {
    if (selectedStadium) {
        loadStadiumSlots();
    }
}

async function loadStadiumSlots() {
    if (!selectedStadium) return;
    const dateInput = document.getElementById('slot-date-picker').value || getTodayDateString();
    const grid = document.getElementById('slots-grid');
    grid.innerHTML = '<div class="col-span-2 text-center py-6 text-slate-400 text-xs animate-pulse">Bo\'sh vaqtlar tekshirilmoqda...</div>';

    try {
        const res = await fetch(`/api/v1/stadiums/${selectedStadium.id}/slots?date=${dateInput}`);
        const slots = await res.json();
        grid.innerHTML = '';

        if (!slots || slots.length === 0) {
            grid.innerHTML = '<div class="col-span-2 text-center py-6 text-slate-400 text-xs bg-slate-900/60 rounded-2xl border border-slate-800">Ushbu sanaga slotlar ochilmagan.</div>';
            return;
        }

        slots.forEach(slot => {
            const start = slot.startTime.substring(11, 16);
            const end = slot.endTime.substring(11, 16);
            const slotStartTime = new Date(slot.startTime);
            const isPast = slotStartTime <= new Date();
            const isFree = slot.status === 'FREE' && !isPast;
            const isHeld = slot.status === 'HELD' && !isPast;
            const isClosed = slot.status === 'CLOSED' || isPast;

            const btn = document.createElement('button');
            btn.disabled = !isFree;
            btn.className = `p-3 rounded-2xl text-center border transition transform active:scale-95 ${
                isFree
                    ? 'bg-slate-800/90 border-slate-700 hover:border-emerald-500 hover:bg-slate-800 text-white shadow-md'
                    : (isHeld
                        ? 'bg-rose-950/30 border-rose-500/40 text-rose-400 cursor-not-allowed'
                        : (isClosed
                            ? 'bg-slate-950/40 border-slate-900 text-slate-600 cursor-not-allowed opacity-60'
                            : 'bg-slate-950/60 border-slate-900 text-slate-500 cursor-not-allowed'))
            }`;

            const statusLabel = isFree
                ? `<span class="text-[10px] uppercase tracking-wider font-extrabold text-emerald-400 flex items-center justify-center space-x-1"><span class="w-1.5 h-1.5 rounded-full bg-emerald-400 inline-block"></span><span>${getStatusLabel(slot.status)}</span></span>`
                : (isHeld
                    ? `<span class="text-[10px] uppercase tracking-wider font-extrabold text-rose-400 flex items-center justify-center space-x-1 animate-pulse"><span class="w-1.5 h-1.5 rounded-full bg-rose-400 inline-block"></span><span>10 min kutish</span></span>`
                    : (isClosed
                        ? `<span class="text-[10px] uppercase tracking-wider font-extrabold text-slate-500 flex items-center justify-center space-x-1"><span class="w-1.5 h-1.5 rounded-full bg-slate-600 inline-block"></span><span>Yopilgan</span></span>`
                        : `<span class="text-[10px] uppercase tracking-wider font-extrabold text-slate-500 flex items-center justify-center space-x-1"><span class="w-1.5 h-1.5 rounded-full bg-slate-600 inline-block"></span><span>${getStatusLabel(slot.status)}</span></span>`));

            btn.innerHTML = `
                <div class="text-sm font-black flex items-center justify-center space-x-1.5">
                    ${VS_ICONS.clock}
                    <span>${start} - ${end}</span>
                </div>
                <div class="mt-1">${statusLabel}</div>
            `;

            if (isFree) {
                btn.onclick = () => openBookingConfirmModal(slot, `${start} - ${end}`);
            }
            grid.appendChild(btn);
        });
    } catch (e) {
        grid.innerHTML = '<div class="col-span-2 text-center py-6 text-red-400 text-xs">Slotlarni yuklashda xatolik.</div>';
    }
}

// ==========================================
// 6. BAND QILISH (10 DAQIQA MUZLATISH & TO'LOV)
// ==========================================
let pendingHoldSlot = null;
let pendingHoldTimeStr = '';
let activeHoldBooking = null;
let holdTimerInterval = null;
let holdSecondsLeft = 600;

function openBookingConfirmModal(slot, timeStr) {
    const token = currentUser.token || localStorage.getItem('token');
    if (!token) {
        alert("Maydonni band qilish uchun avval tizimga kiring!");
        showAuthScreen();
        return;
    }

    pendingHoldSlot = slot;
    pendingHoldTimeStr = timeStr;
    const depositPercent = selectedStadium.depositPercent || 30;
    selectedDeposit = Math.round(Number(selectedStadium.hourlyPrice) * (depositPercent / 100));

    document.getElementById('confirm-modal-stadium').innerText = selectedStadium.name;
    document.getElementById('confirm-modal-time').innerText = `${timeStr} (${document.getElementById('slot-date-picker').value})`;
    document.getElementById('confirm-modal-deposit').innerText = `${Number(selectedDeposit).toLocaleString()} so'm (${depositPercent}%)`;

    document.getElementById('booking-confirm-modal').classList.remove('hidden');
}

function closeBookingConfirmModal() {
    document.getElementById('booking-confirm-modal').classList.add('hidden');
}

let myGamesHoldInterval = null;

async function confirmAndHoldSlot() {
    if (!pendingHoldSlot || !selectedStadium) {
        alert("Slot yoki stadion tanlanmagan!");
        return;
    }

    const currentSlot = pendingHoldSlot;
    const currentStadium = selectedStadium;
    const currentTimeStr = pendingHoldTimeStr;
    const currentDeposit = selectedDeposit;

    const userId = currentUser.id || localStorage.getItem('userId');
    if (!userId) {
        alert("Maydonni band qilish uchun avval tizimga kiring!");
        showAuthScreen();
        return;
    }

    closeBookingConfirmModal();
    pendingHoldSlot = null;

    try {
        const reserveRes = await fetch(`/api/v1/bookings/reserve?userId=${userId}&slotId=${currentSlot.id}`, {
            method: 'POST',
            headers: getAuthHeaders()
        });

        if (!reserveRes.ok) {
            let errMsg = "Band qilishda xatolik yuz berdi.";
            try {
                const errJson = await reserveRes.json();
                errMsg = errJson.message || errJson.error || errMsg;
            } catch (_) {
                const text = await reserveRes.text();
                if (text) errMsg = text;
            }
            alert(errMsg);
            loadStadiumSlots();
            return;
        }

        activeHoldBooking = await reserveRes.json();
        selectedSlot = currentSlot;

        const expiresAt = Date.now() + 600 * 1000;
        const holdData = {
            id: activeHoldBooking.id,
            slotId: currentSlot.id,
            stadiumId: currentStadium.id,
            stadiumName: currentStadium.name,
            stadiumAddress: currentStadium.address,
            stadiumImage: currentStadium.imageUrl || 'https://images.unsplash.com/photo-1529900245534-5e117498260a?w=600&auto=format&fit=crop&q=80',
            timeStr: `${currentTimeStr} (${document.getElementById('slot-date-picker').value})`,
            depositAmount: currentDeposit,
            expiresAt: expiresAt
        };
        localStorage.setItem('activeHoldBooking', JSON.stringify(holdData));

        document.getElementById('modal-stadium-name').innerText = currentStadium.name;
        document.getElementById('modal-slot-time').innerText = holdData.timeStr;
        document.getElementById('modal-deposit-amount').innerText = `${Number(currentDeposit).toLocaleString()} so'm`;
        updateBookingModalPaymentMethods();

        document.getElementById('booking-modal').classList.remove('hidden');
        startHoldCountdown(600); // 10 daqiqa
        loadStadiumSlots();
    } catch (e) {
        console.error("Hold reserve error:", e);
        alert("Server bilan bog'lanishda xatolik: " + (e.message || e));
    }
}

function updateBookingModalPaymentMethods() {
    const isPrivileged = currentUser.role === 'ROLE_ADMIN' || currentUser.role === 'ROLE_STADIUM_OWNER';
    const cashBtn = document.getElementById('modal-cash-btn');
    if (cashBtn) {
        if (isPrivileged) {
            cashBtn.classList.remove('hidden');
        } else {
            cashBtn.classList.add('hidden');
        }
    }
}

function startHoldCountdown(seconds) {
    clearInterval(holdTimerInterval);
    holdSecondsLeft = seconds;
    updateTimerDisplay();

    holdTimerInterval = setInterval(() => {
        holdSecondsLeft--;
        if (holdSecondsLeft <= 0) {
            clearInterval(holdTimerInterval);
            cancelAndReleaseHold(true);
        } else {
            updateTimerDisplay();
        }
    }, 1000);
}

function updateTimerDisplay() {
    const timerEl = document.getElementById('booking-timer-display');
    if (!timerEl) return;
    const minutes = Math.floor(holdSecondsLeft / 60);
    const secs = holdSecondsLeft % 60;
    timerEl.innerText = `${minutes.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}`;
}

function closeModalWithoutCancel() {
    document.getElementById('booking-modal').classList.add('hidden');
    loadStadiumSlots();
}

function closeModal() {
    closeModalWithoutCancel();
}

function reopenHoldPaymentModal() {
    const holdDataRaw = localStorage.getItem('activeHoldBooking');
    if (!holdDataRaw) {
        alert("Muzlatilgan buyurtma topilmadi yoki muddati tugagan.");
        return;
    }
    try {
        const holdData = JSON.parse(holdDataRaw);
        const secondsLeft = Math.floor((holdData.expiresAt - Date.now()) / 1000);
        if (secondsLeft <= 0) {
            cancelAndReleaseHold(true);
            return;
        }

        activeHoldBooking = { id: holdData.id, slotId: holdData.slotId, stadiumId: holdData.stadiumId };
        document.getElementById('modal-stadium-name').innerText = holdData.stadiumName;
        document.getElementById('modal-slot-time').innerText = holdData.timeStr;
        document.getElementById('modal-deposit-amount').innerText = `${Number(holdData.depositAmount).toLocaleString()} so'm`;
        updateBookingModalPaymentMethods();

        document.getElementById('booking-modal').classList.remove('hidden');
        startHoldCountdown(secondsLeft);
    } catch (e) {
        console.error("Reopen modal error:", e);
    }
}

async function cancelAndReleaseHold(isExpired = false) {
    clearInterval(holdTimerInterval);
    clearInterval(myGamesHoldInterval);
    document.getElementById('booking-modal').classList.add('hidden');

    let bookingId = activeHoldBooking ? activeHoldBooking.id : null;
    const holdDataRaw = localStorage.getItem('activeHoldBooking');
    if (!bookingId && holdDataRaw) {
        try {
            const parsed = JSON.parse(holdDataRaw);
            bookingId = parsed.id;
        } catch (_) {}
    }

    if (bookingId) {
        try {
            await fetch(`/api/v1/bookings/${bookingId}/cancel`, {
                method: 'POST',
                headers: getAuthHeaders()
            });
        } catch (e) {
            console.error("Hold cancel error:", e);
        }
    }

    activeHoldBooking = null;
    localStorage.removeItem('activeHoldBooking');

    if (isExpired) {
        alert("⏰ To'lov uchun ajratilgan 10 daqiqa tugadi. Slot muzlatilgan holatdan chiqarildi!");
    } else {
        alert("Slot muzlatishdan chiqarildi.");
    }

    loadStadiumSlots();
    if (!document.getElementById('my-games-section').classList.contains('hidden')) {
        loadMyGames();
    }
}

async function confirmBookingWithProvider(provider) {
    let bookingId = activeHoldBooking ? activeHoldBooking.id : null;
    if (!bookingId) {
        const holdDataRaw = localStorage.getItem('activeHoldBooking');
        if (holdDataRaw) {
            try {
                bookingId = JSON.parse(holdDataRaw).id;
            } catch (_) {}
        }
    }

    if (!bookingId) {
        alert("Faol buyurtma topilmadi!");
        return;
    }

    try {
        const initRes = await fetch('/api/v1/payments/init', {
            method: 'POST',
            headers: getAuthHeaders(),
            body: JSON.stringify({ bookingId: bookingId, provider: provider })
        });

        if (initRes.ok) {
            const initData = await initRes.json();
            if (provider === 'CASH' || initData.paymentUrl === 'CASH_SUCCESS' || !initData.paymentUrl) {
                clearInterval(holdTimerInterval);
                clearInterval(myGamesHoldInterval);
                localStorage.removeItem('activeHoldBooking');
                document.getElementById('booking-modal').classList.add('hidden');
                activeHoldBooking = null;
                alert("✅ Buyurtma naqd to'lov orqali muvaffaqiyatli tasdiqlandi!");
                loadStadiumSlots();
                if (typeof loadMyGames === 'function') loadMyGames();
                if (typeof loadOwnerBookings === 'function') loadOwnerBookings();
                if (typeof loadOwnerWallet === 'function') loadOwnerWallet();
                if (typeof loadAdminOwnerGames === 'function') loadAdminOwnerGames();
                return;
            }

            if (initData.paymentUrl) {
                if (tg && typeof tg.openLink === 'function') {
                    tg.openLink(initData.paymentUrl);
                } else {
                    window.location.href = initData.paymentUrl;
                }
            } else {
                alert("To'lov havolasi topilmadi!");
            }
        } else {
            let errMsg = "To'lovni boshlashda xatolik yuz berdi.";
            try {
                const errData = await initRes.json();
                errMsg = errData.error || errData.message || errMsg;
            } catch (_) {}
            alert(errMsg);
        }
    } catch (e) {
        alert("To'lov tizimi bilan bog'lanishda xatolik yuz berdi!");
    }
}

// ==========================================
// 6.5. USER: MENING O'YINLARIM VA POST-GAME FEEDBACK
// ==========================================
let myBookingsCache = [];
let feedbackSelectedRatings = {};

async function loadMyGames() {
    const container = document.getElementById('my-games-list');
    if (!container) return;
    clearInterval(myGamesHoldInterval);
    container.innerHTML = '<div class="text-center py-6 text-slate-500 text-xs animate-pulse">O\'yinlar yuklanmoqda...</div>';

    try {
        const res = await fetch('/api/v1/bookings/my', { headers: getAuthHeaders() });
        if (!res.ok) {
            container.innerHTML = '<div class="text-center py-6 text-red-400 text-xs">O\'yinlarni yuklab bo\'lmadi.</div>';
            return;
        }

        const bookings = await res.json();
        myBookingsCache = bookings || [];
        container.innerHTML = '';

        let holdData = null;
        const holdRaw = localStorage.getItem('activeHoldBooking');
        if (holdRaw) {
            try {
                const parsed = JSON.parse(holdRaw);
                if (parsed.expiresAt && parsed.expiresAt > Date.now()) {
                    holdData = parsed;
                } else {
                    localStorage.removeItem('activeHoldBooking');
                }
            } catch (_) {}
        }

        if (!holdData && bookings && bookings.length > 0) {
            const pendingBooking = bookings.find(b => b.status === 'PENDING');
            if (pendingBooking && pendingBooking.createdAt) {
                const createdTime = new Date(pendingBooking.createdAt).getTime();
                const expiresAt = createdTime + 600 * 1000;
                if (expiresAt > Date.now()) {
                    const startStr = pendingBooking.startTime ? pendingBooking.startTime.replace('T', ' ').substring(0, 16) : '';
                    const endStr = pendingBooking.endTime ? pendingBooking.endTime.substring(11, 16) : '';
                    holdData = {
                        id: pendingBooking.id,
                        slotId: pendingBooking.slotId,
                        stadiumId: pendingBooking.stadiumId,
                        stadiumName: pendingBooking.stadiumName || 'Stadion',
                        stadiumAddress: pendingBooking.stadiumAddress || '',
                        stadiumImage: pendingBooking.stadiumImage || 'https://images.unsplash.com/photo-1529900245534-5e117498260a?w=600&auto=format&fit=crop&q=80',
                        timeStr: `${startStr} - ${endStr}`,
                        depositAmount: pendingBooking.depositAmount || 0,
                        expiresAt: expiresAt
                    };
                    localStorage.setItem('activeHoldBooking', JSON.stringify(holdData));
                }
            }
        }

        if (holdData) {
            const heldCard = document.createElement('div');
            heldCard.id = 'my-games-held-card';
            heldCard.className = 'relative overflow-hidden rounded-3xl p-4 bg-gradient-to-br from-slate-900 via-rose-950/20 to-slate-900 border-2 border-rose-500/70 shadow-2xl shadow-rose-950/40 space-y-3.5 animate-in fade-in slide-in-from-top-3 duration-300';

            const remainingSec = Math.max(0, Math.floor((holdData.expiresAt - Date.now()) / 1000));
            const formatTimerStr = (sec) => {
                const m = Math.floor(sec / 60);
                const s = sec % 60;
                return `${m.toString().padStart(2, '0')}:${s.toString().padStart(2, '0')}`;
            };

            heldCard.innerHTML = `
                <div class="flex items-start justify-between gap-3">
                    <div class="flex items-center space-x-3 min-w-0">
                        <div class="relative w-16 h-16 rounded-2xl overflow-hidden flex-shrink-0 border-2 border-rose-500/60 shadow-lg">
                            <img src="${holdData.stadiumImage}" class="w-full h-full object-cover" />
                            <span class="absolute top-1 left-1 bg-rose-600/90 text-white text-[9px] font-black px-1.5 py-0.5 rounded-md shadow flex items-center space-x-1">
                                ${VS_ICONS.snowflake}
                                <span>MUZLATILGAN</span>
                            </span>
                        </div>
                        <div class="min-w-0">
                            <h4 class="font-black text-white text-sm truncate">${holdData.stadiumName}</h4>
                            <p class="text-[11px] text-slate-400 truncate flex items-center space-x-1 mt-0.5">
                                ${VS_ICONS.location}
                                <span class="truncate">${holdData.stadiumAddress || 'Maydon'}</span>
                            </p>
                            <p class="text-[11px] font-semibold text-rose-300 mt-0.5 flex items-center space-x-1">
                                ${VS_ICONS.clock}
                                <span>${holdData.timeStr}</span>
                            </p>
                        </div>
                    </div>
                    <span class="px-2.5 py-1 rounded-xl text-[10px] font-extrabold uppercase bg-rose-500/20 text-rose-400 border border-rose-500/40 whitespace-nowrap shadow-sm animate-pulse">
                        10 min kutish
                    </span>
                </div>

                <div class="p-3.5 bg-rose-950/40 rounded-2xl border border-rose-500/40 flex items-center justify-between shadow-inner">
                    <div class="flex items-center space-x-2.5">
                        <span class="w-2.5 h-2.5 rounded-full bg-rose-500 animate-ping inline-block"></span>
                        <div>
                            <div class="text-[10px] uppercase tracking-wider font-extrabold text-rose-400">To'lov uchun qolgan vaqt:</div>
                            <div id="held-card-live-timer" class="font-mono text-xl font-black text-rose-500 tracking-wider">
                                ${formatTimerStr(remainingSec)}
                            </div>
                        </div>
                    </div>
                    <div class="text-right">
                        <div class="text-[10px] text-slate-400 font-medium">To'lanadigan zaklad:</div>
                        <div class="text-xs font-black text-emerald-400">${Number(holdData.depositAmount || 0).toLocaleString()} so'm</div>
                    </div>
                </div>

                <div class="grid grid-cols-2 gap-2 pt-1">
                    <button type="button" onclick="cancelAndReleaseHold(false)" class="py-2.5 px-3 rounded-2xl bg-slate-800 hover:bg-rose-500/20 text-rose-300 border border-rose-500/30 text-xs font-bold transition flex items-center justify-center space-x-1.5 btn-press">
                        ${VS_ICONS.close}
                        <span>Bekor qilish</span>
                    </button>
                    <button type="button" onclick="reopenHoldPaymentModal()" class="py-2.5 px-3 rounded-2xl bg-gradient-to-r from-rose-500 via-pink-600 to-emerald-500 hover:opacity-95 text-white text-xs font-black shadow-lg shadow-rose-500/30 transition transform active:scale-95 flex items-center justify-center space-x-1.5 btn-press">
                        ${VS_ICONS.card}
                        <span>To'lov qilish</span>
                    </button>
                </div>
            `;
            container.appendChild(heldCard);

            myGamesHoldInterval = setInterval(() => {
                const currentSec = Math.max(0, Math.floor((holdData.expiresAt - Date.now()) / 1000));
                const timerDisplay = document.getElementById('held-card-live-timer');
                if (timerDisplay) {
                    timerDisplay.innerText = formatTimerStr(currentSec);
                }
                if (currentSec <= 0) {
                    clearInterval(myGamesHoldInterval);
                    cancelAndReleaseHold(true);
                }
            }, 1000);
        }

        const otherBookings = (bookings || []).filter(b => !holdData || b.id !== holdData.id);

        if (!holdData && otherBookings.length === 0) {
            container.innerHTML = '<div class="p-6 bg-slate-900/60 rounded-3xl border border-slate-800 text-center text-xs text-slate-400">Hozircha hech qanday o\'yin band qilinmagan.</div>';
            return;
        }

        otherBookings.reverse().forEach(b => {
            const item = document.createElement('div');
            item.id = `game-card-${b.id}`;
            item.className = 'glass-card p-4 rounded-3xl border border-slate-700/80 shadow-xl space-y-3';

            const start = b.startTime ? b.startTime.replace('T', ' ').substring(0, 16) : '';
            const end = b.endTime ? b.endTime.substring(11, 16) : '';
            const isConfirmed = b.status === 'CONFIRMED' || b.status === 'COMPLETED';
            const showFeedbackPrompt = isConfirmed && !b.feedbackSubmitted;

            let statusBadge = `<span class="px-2.5 py-1 rounded-xl text-[10px] font-extrabold ${
                isConfirmed ? 'bg-emerald-500/10 text-emerald-400 border border-emerald-500/20' :
                    (b.status === 'PENDING' ? 'bg-amber-500/10 text-amber-400 border border-amber-500/20' : 'bg-rose-500/10 text-rose-400 border border-rose-500/20')
            }">${getStatusLabel(b.status)}</span>`;

            item.innerHTML = `
                <div class="flex items-start justify-between gap-2">
                    <div class="flex items-center space-x-3 min-w-0">
                        <img src="${b.stadiumImage || 'https://images.unsplash.com/photo-1529900245534-5e117498260a?w=200'}" class="w-12 h-12 rounded-2xl object-cover border border-slate-700 shadow-md shrink-0" />
                        <div class="min-w-0">
                            <h4 class="font-extrabold text-white text-sm truncate">${b.stadiumName || 'Stadion'}</h4>
                            <p class="text-[11px] text-slate-400 flex items-center space-x-1 truncate mt-0.5">
                                ${VS_ICONS.location}
                                <span class="truncate">${b.stadiumAddress || ''}</span>
                            </p>
                            <p class="text-[11px] font-semibold text-emerald-400 mt-0.5 flex items-center space-x-1">
                                ${VS_ICONS.clock}
                                <span>${start} - ${end}</span>
                            </p>
                        </div>
                    </div>
                    <div class="shrink-0">${statusBadge}</div>
                </div>

                <div class="p-2.5 bg-slate-950/80 rounded-2xl border border-slate-800 flex justify-between items-center text-xs">
                    <span class="text-slate-400">To'langan zaklad:</span>
                    <span class="font-black text-white">${Number(b.depositAmount || 0).toLocaleString()} so'm</span>
                </div>

                ${showFeedbackPrompt ? `
                <div id="feedback-box-${b.id}" class="p-4 bg-gradient-to-br from-emerald-950/40 via-slate-900 to-teal-950/30 rounded-2xl border border-emerald-500/40 space-y-3 animate-in fade-in duration-300">
                    <div class="flex items-center space-x-2">
                        <span class="text-emerald-400">${VS_ICONS.bell}</span>
                        <div class="text-xs font-black text-white">O'yin muvaffaqiyatli tugadimi?</div>
                    </div>

                    <div id="feedback-choice-btns-${b.id}" class="grid grid-cols-2 gap-2">
                        <button onclick="selectFeedbackAnswer(${b.id}, true)" class="py-2.5 px-3 rounded-xl bg-emerald-500/20 hover:bg-emerald-500/30 border border-emerald-500/50 text-emerald-300 font-bold text-xs flex items-center justify-center space-x-1.5 transition btn-press">
                            ${VS_ICONS.check}
                            <span>Ha</span>
                        </button>
                        <button onclick="selectFeedbackAnswer(${b.id}, false)" class="py-2.5 px-3 rounded-xl bg-rose-500/20 hover:bg-rose-500/30 border border-rose-500/50 text-rose-300 font-bold text-xs flex items-center justify-center space-x-1.5 transition btn-press">
                            ${VS_ICONS.close}
                            <span>Yo'q</span>
                        </button>
                    </div>

                    <div id="feedback-form-yes-${b.id}" class="hidden space-y-2.5 pt-1">
                        <div class="p-2 bg-emerald-500/10 rounded-xl border border-emerald-500/20 text-[11px] text-emerald-400 font-semibold flex items-center space-x-1.5">
                            ${VS_ICONS.star}
                            <span>O'yin uchun rahmat! Bizni baholang:</span>
                        </div>
                        <div class="flex items-center justify-center space-x-2 py-1 text-2xl" id="stars-container-${b.id}">
                            <button type="button" onclick="setFeedbackStarRating(${b.id}, 1)" id="star-${b.id}-1" class="text-amber-400 transition hover:scale-125">★</button>
                            <button type="button" onclick="setFeedbackStarRating(${b.id}, 2)" id="star-${b.id}-2" class="text-amber-400 transition hover:scale-125">★</button>
                            <button type="button" onclick="setFeedbackStarRating(${b.id}, 3)" id="star-${b.id}-3" class="text-amber-400 transition hover:scale-125">★</button>
                            <button type="button" onclick="setFeedbackStarRating(${b.id}, 4)" id="star-${b.id}-4" class="text-amber-400 transition hover:scale-125">★</button>
                            <button type="button" onclick="setFeedbackStarRating(${b.id}, 5)" id="star-${b.id}-5" class="text-amber-400 transition hover:scale-125">★</button>
                        </div>
                        <textarea id="feedback-comment-yes-${b.id}" rows="2" placeholder="Fikr yoki taklifingiz (ixtiyoriy)..." class="w-full p-2.5 bg-slate-950 border border-slate-700 rounded-xl text-xs text-white placeholder-slate-500 focus:outline-none focus:border-emerald-500"></textarea>
                        <button onclick="submitGameFeedback(${b.id}, true)" class="w-full py-2.5 bg-emerald-500 hover:bg-emerald-400 text-slate-950 font-black rounded-xl text-xs transition shadow-lg shadow-emerald-500/20 btn-press">
                            Yuborish
                        </button>
                    </div>

                    <div id="feedback-form-no-${b.id}" class="hidden space-y-2.5 pt-1">
                        <div class="p-2 bg-rose-500/10 rounded-xl border border-rose-500/20 text-[11px] text-rose-300 font-semibold flex items-center space-x-1.5">
                            ${VS_ICONS.alert}
                            <span>Qanday muammo yuz berdi? Batafsil yozing:</span>
                        </div>
                        <textarea id="feedback-comment-no-${b.id}" rows="2" placeholder="Muammoni yozing..." required class="w-full p-2.5 bg-slate-950 border border-slate-700 rounded-xl text-xs text-white placeholder-slate-500 focus:outline-none focus:border-rose-500"></textarea>
                        <div>
                            <label class="text-[10px] text-slate-400 block mb-1 font-semibold">Aloqa uchun telefon raqamingiz (majburiy):</label>
                            <input id="feedback-phone-no-${b.id}" type="tel" value="${currentUser.username && currentUser.username.startsWith('+998') ? currentUser.username : '+998'}" placeholder="+998901234567" required class="w-full px-3 py-2 bg-slate-950 border border-slate-700 rounded-xl text-xs text-white font-medium focus:outline-none focus:border-rose-500" />
                        </div>
                        <button onclick="submitGameFeedback(${b.id}, false)" class="w-full py-2.5 bg-rose-500 hover:bg-rose-600 text-white font-black rounded-xl text-xs transition shadow-lg shadow-rose-500/20 btn-press">
                            Yuborish
                        </button>
                    </div>

                    <div id="feedback-success-msg-${b.id}" class="hidden p-4 rounded-xl bg-slate-950 border border-emerald-500/30 text-center space-y-2">
                        <div class="text-emerald-400">${VS_ICONS.check}</div>
                        <h5 class="text-xs font-black text-emerald-400">Biz sizga yaqin orada aloqaga chiqamiz</h5>
                        <p class="text-[10px] text-slate-400">Murojaatingiz va fikringiz uchun rahmat!</p>
                        <button onclick="returnToMenuAfterFeedback(${b.id})" class="mt-2 w-full py-2 bg-slate-800 hover:bg-slate-700 text-white font-bold text-xs rounded-xl border border-slate-700 transition btn-press">
                            Menuga qaytish
                        </button>
                    </div>
                </div>
                ` : (b.feedbackSubmitted ? `
                <div class="p-2 bg-slate-950/60 rounded-xl text-[10px] text-emerald-400 font-semibold text-center border border-slate-800 flex items-center justify-center space-x-1.5">
                    ${VS_ICONS.check}
                    <span>Ushbu o'yin bo'yicha fikr qoldirilgan</span>
                </div>
                ` : '')}
            `;

            container.appendChild(item);
        });
    } catch (e) {
        container.innerHTML = '<div class="text-center py-6 text-red-400 text-xs">Server bilan aloqa yo\'q.</div>';
    }
}

function selectFeedbackAnswer(bookingId, isSuccess) {
    const btns = document.getElementById(`feedback-choice-btns-${bookingId}`);
    const yesForm = document.getElementById(`feedback-form-yes-${bookingId}`);
    const noForm = document.getElementById(`feedback-form-no-${bookingId}`);

    btns?.classList.add('hidden');
    if (isSuccess) {
        yesForm?.classList.remove('hidden');
        feedbackSelectedRatings[bookingId] = 5;
        setFeedbackStarRating(bookingId, 5);
    } else {
        noForm?.classList.remove('hidden');
    }
}

function setFeedbackStarRating(bookingId, stars) {
    feedbackSelectedRatings[bookingId] = stars;
    for (let i = 1; i <= 5; i++) {
        const starBtn = document.getElementById(`star-${bookingId}-${i}`);
        if (starBtn) {
            starBtn.className = i <= stars ? 'text-amber-400 transition hover:scale-125' : 'text-slate-600 transition hover:scale-125';
        }
    }
}

async function submitGameFeedback(bookingId, isSuccess) {
    let rating = isSuccess ? (feedbackSelectedRatings[bookingId] || 5) : 1;
    let comment = '';
    let contactPhone = '';

    if (isSuccess) {
        comment = document.getElementById(`feedback-comment-yes-${bookingId}`)?.value.trim() || "O'yin yaxshi o'tdi";
    } else {
        comment = document.getElementById(`feedback-comment-no-${bookingId}`)?.value.trim() || '';
        contactPhone = document.getElementById(`feedback-phone-no-${bookingId}`)?.value.trim().replace(/\s+/g, '') || '';

        if (!comment) {
            alert("Iltimos, qanday muammo yuz berganini yozing!");
            return;
        }

        const phoneRegex = /^\+998[0-9]{9}$/;
        if (!phoneRegex.test(contactPhone)) {
            alert("Aloqa uchun telefon raqamingizni to'g'ri kiriting (+998... 9 ta raqam bilan)!");
            return;
        }
    }

    try {
        const res = await fetch('/api/v1/feedbacks', {
            method: 'POST',
            headers: getAuthHeaders(),
            body: JSON.stringify({
                bookingId: bookingId,
                isSuccessful: isSuccess,
                rating: rating,
                comment: comment,
                contactPhone: contactPhone
            })
        });

        if (res.ok) {
            document.getElementById(`feedback-form-yes-${bookingId}`)?.classList.add('hidden');
            document.getElementById(`feedback-form-no-${bookingId}`)?.classList.add('hidden');
            document.getElementById(`feedback-success-msg-${bookingId}`)?.classList.remove('hidden');
        } else {
            const err = await res.text();
            alert("Fikr yuborishda xatolik: " + err);
        }
    } catch (e) {
        alert("Server bilan bog'lanishda xatolik!");
    }
}

function returnToMenuAfterFeedback(bookingId) {
    const card = document.getElementById(`game-card-${bookingId}`);
    if (card) {
        card.remove();
    }
    switchMainTab('stadiums');
}

// ==========================================
// 7. PROFIL VA AVATARNI BOSHQARISH (TELEFON XOTIRASIDAN RASM YUKLASH)
// ==========================================
async function compressImageIfNeeded(file) {
    if (!file || !file.type.startsWith('image/')) return file;
    // 1.5MB dan kichik bo'lsa to'g'ridan-to'g'ri jo'natiladi
    if (file.size <= 1.5 * 1024 * 1024) return file;

    return new Promise((resolve) => {
        const reader = new FileReader();
        reader.onload = (e) => {
            const img = new Image();
            img.onload = () => {
                const maxDimension = 1600;
                let width = img.width;
                let height = img.height;

                if (width > maxDimension || height > maxDimension) {
                    if (width > height) {
                        height = Math.round((height * maxDimension) / width);
                        width = maxDimension;
                    } else {
                        width = Math.round((width * maxDimension) / height);
                        height = maxDimension;
                    }
                }

                const canvas = document.createElement('canvas');
                canvas.width = width;
                canvas.height = height;
                const ctx = canvas.getContext('2d');
                ctx.drawImage(img, 0, 0, width, height);

                canvas.toBlob((blob) => {
                    if (blob) {
                        const compressedFile = new File([blob], file.name.replace(/\.[^/.]+$/, "") + ".jpg", {
                            type: 'image/jpeg',
                            lastModified: Date.now()
                        });
                        resolve(compressedFile);
                    } else {
                        resolve(file);
                    }
                }, 'image/jpeg', 0.85);
            };
            img.onerror = () => resolve(file);
            img.src = e.target.result;
        };
        reader.onerror = () => resolve(file);
        reader.readAsDataURL(file);
    });
}

async function uploadFileToServer(file) {
    const processedFile = await compressImageIfNeeded(file);
    const formData = new FormData();
    formData.append('file', processedFile);
    const res = await fetch('/api/v1/files/upload', {
        method: 'POST',
        body: formData
    });
    if (!res.ok) {
        const err = await res.json().catch(() => ({ error: "Yuklashda xatolik!" }));
        throw new Error(err.error || err.message || "Yuklashda xatolik!");
    }
    return await res.json();
}

async function uploadProfileImageFile(event) {
    const file = event.target.files[0];
    if (!file) return;

    const statusEl = document.getElementById('profile-upload-status');
    const previewEl = document.getElementById('profile-edit-preview');
    const inputEl = document.getElementById('profile-edit-avatar-url');

    if (statusEl) statusEl.innerText = '⏳ Rasm yuklanmoqda...';

    try {
        const data = await uploadFileToServer(file);
        if (inputEl) inputEl.value = data.url;
        if (previewEl) previewEl.src = data.url;
        if (statusEl) statusEl.innerText = '✅ Telefoningizdan rasm muvaffaqiyatli yuklandi!';
    } catch (err) {
        alert("Rasm yuklashda xatolik: " + err.message);
        if (statusEl) statusEl.innerText = '❌ Xatolik yuz berdi';
    }
}

// Profil sozlamalari (Ism, rasm, parol) boshqaruvi
function uploadProfileSettingsImageFile(event) {
    const file = event.target.files[0];
    if (!file) return;
    const statusEl = document.getElementById('profile-settings-avatar-status');
    if (statusEl) statusEl.innerText = 'Rasm yuklanmoqda...';

    const formData = new FormData();
    formData.append('file', file);

    fetch('/api/v1/files/upload', {
        method: 'POST',
        body: formData
    })
    .then(r => r.json())
    .then(data => {
        if (data && data.url) {
            document.getElementById('profile-settings-avatar-url').value = data.url;
            document.getElementById('profile-settings-avatar-preview').src = data.url;
            if (statusEl) statusEl.innerText = '✅ Rasm muvaffaqiyatli yuklandi';
        } else {
            if (statusEl) statusEl.innerText = '❌ Xatolik yuz berdi';
        }
    })
    .catch(err => {
        if (statusEl) statusEl.innerText = '❌ Xatolik: ' + err.message;
    });
}

function selectSettingsPresetAvatar(url) {}
function selectPresetAvatar(url) {}

async function saveProfileSettings() {
    const userId = currentUser.id || localStorage.getItem('userId');
    if (!userId) return;

    const fullName = document.getElementById('profile-settings-name').value.trim();
    const avatarUrl = document.getElementById('profile-settings-avatar-url').value.trim();
    const oldPassword = document.getElementById('profile-settings-old-password').value.trim();
    const newPassword = document.getElementById('profile-settings-new-password').value.trim();

    if (!fullName) {
        alert("Iltimos, to'liq ism-familiyangizni kiriting!");
        return;
    }

    if (newPassword && newPassword.length < 4) {
        alert("Yangi parol kamida 4 ta belgidan iborat bo'lishi shart!");
        return;
    }

    try {
        const payload = { fullName, avatarUrl };
        if (newPassword) {
            payload.oldPassword = oldPassword;
            payload.newPassword = newPassword;
        }

        const res = await fetch(`/api/v1/auth/profile/${userId}`, {
            method: 'PUT',
            headers: getAuthHeaders(),
            body: JSON.stringify(payload)
        });

        if (res.ok) {
            const updated = await res.json();
            saveAuthSession(updated);
            loadUserProfile();
            alert("✅ Profil sozlamalari muvaffaqiyatli saqlandi!");
        } else {
            const err = await res.json().catch(() => ({}));
            alert(err.error || err.message || "Sozlamalarni saqlashda xatolik yuz berdi!");
        }
    } catch (e) {
        alert("Server bilan aloqa yo'q!");
    }
}

// Modal fallbacklar
function openProfilePhotoModal() {
    const editName = document.getElementById('profile-edit-name');
    const editAvatar = document.getElementById('profile-edit-avatar-url');
    const previewEl = document.getElementById('profile-edit-preview');
    const statusEl = document.getElementById('profile-upload-status');

    if (editName) editName.value = currentUser.fullName || currentUser.username || '';
    if (editAvatar) editAvatar.value = currentUser.avatarUrl || '';
    if (previewEl) previewEl.src = currentUser.avatarUrl || '';
    if (statusEl) statusEl.innerText = 'Telefoningiz xotirasidan yangi rasm tanlang';

    const modal = document.getElementById('profile-photo-modal');
    if (modal) modal.classList.remove('hidden');
}

function closeProfilePhotoModal() {
    const modal = document.getElementById('profile-photo-modal');
    if (modal) modal.classList.add('hidden');
}

async function saveProfileChanges() {
    const userId = currentUser.id || localStorage.getItem('userId');
    if (!userId) return;

    const fullName = document.getElementById('profile-edit-name')?.value.trim();
    const avatarUrl = document.getElementById('profile-edit-avatar-url')?.value.trim() || '';

    if (!fullName) {
        alert("Iltimos, to'liq ismingizni kiriting!");
        return;
    }

    try {
        const payload = { fullName, avatarUrl };
        const res = await fetch(`/api/v1/auth/profile/${userId}`, {
            method: 'PUT',
            headers: getAuthHeaders(),
            body: JSON.stringify(payload)
        });

        if (res.ok) {
            const updated = await res.json();
            saveAuthSession(updated);
            loadUserProfile();
            closeProfilePhotoModal();
            alert("✅ Profil ma'lumotlari muvaffaqiyatli saqlandi!");
        } else {
            const err = await res.json().catch(() => ({}));
            alert(err.error || err.message || "Xatolik yuz berdi!");
        }
    } catch (e) {
        alert("Server bilan aloqa yo'q!");
    }
}

async function loadUserProfile() {
    const userId = currentUser.id || localStorage.getItem('userId');
    if (!userId) return;

    document.getElementById('profile-name').innerText = currentUser.fullName || currentUser.username || "Foydalanuvchi";
    document.getElementById('profile-username').innerText = `@${currentUser.username || 'user'}`;
    document.getElementById('profile-role-tag').innerText = formatRoleName(currentUser.role);
    updateUserAvatarDisplay();

    // Sozlamalar formasini to'ldirish
    const sName = document.getElementById('profile-settings-name');
    const sAvatarUrl = document.getElementById('profile-settings-avatar-url');
    const sAvatarPreview = document.getElementById('profile-settings-avatar-preview');
    const sOldPwd = document.getElementById('profile-settings-old-password');
    const sNewPwd = document.getElementById('profile-settings-new-password');

    if (sName) sName.value = currentUser.fullName || currentUser.username || '';
    if (sAvatarUrl) sAvatarUrl.value = currentUser.avatarUrl || '';
    if (sAvatarPreview) sAvatarPreview.src = currentUser.avatarUrl || 'https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=200&auto=format&fit=crop&q=80';
    if (sOldPwd) sOldPwd.value = '';
    if (sNewPwd) sNewPwd.value = '';

    const container = document.getElementById('my-bookings-list');
    if (!container) return;
    container.innerHTML = '<div class="text-center py-6 text-slate-500 text-xs animate-pulse">Bronlar yuklanmoqda...</div>';

    try {
        const res = await fetch(`/api/v1/bookings/my?userId=${userId}`, {
            headers: getAuthHeaders()
        });

        if (res.ok) {
            const bookings = await res.json();
            container.innerHTML = '';

            if (!bookings || bookings.length === 0) {
                container.innerHTML = '<div class="text-center py-6 text-slate-500 text-xs bg-slate-900/60 rounded-2xl">Sizda hali hech qanday bron mavjud emas.</div>';
                return;
            }

            bookings.reverse().forEach(b => {
                const item = document.createElement('div');
                item.className = 'p-4 bg-slate-900/90 border border-slate-700/80 rounded-2xl space-y-2 text-xs shadow-lg';

                const isConfirmed = b.status === 'CONFIRMED' || b.status === 'PAID';
                const isCompleted = b.status === 'COMPLETED';
                const isPending = b.status === 'PENDING';
                const isCancelled = b.status === 'CANCELLED' || b.status === 'EXPIRED';

                let statusBadge = '<span class="px-2 py-0.5 rounded-lg text-[10px] font-bold bg-amber-500/10 text-amber-400 border border-amber-500/20">10 min kutish</span>';
                if (isConfirmed) statusBadge = '<span class="px-2 py-0.5 rounded-lg text-[10px] font-bold bg-emerald-500/10 text-emerald-400 border border-emerald-500/20">Tasdiqlangan</span>';
                if (isCompleted) statusBadge = '<span class="px-2 py-0.5 rounded-lg text-[10px] font-bold bg-blue-500/10 text-blue-400 border border-blue-500/20">Tayyor</span>';
                if (isCancelled) statusBadge = '<span class="px-2 py-0.5 rounded-lg text-[10px] font-bold bg-rose-500/10 text-rose-400 border border-rose-500/20">Bekor qilingan</span>';

                item.innerHTML = `
                    <div class="flex justify-between items-start">
                        <div>
                            <span class="font-extrabold text-white text-sm">Bron #${b.id}</span>
                            <div class="text-[11px] text-emerald-400 font-semibold mt-0.5">
                                Zaklad: ${Number(b.depositAmount || 0).toLocaleString()} so'm
                            </div>
                        </div>
                        ${statusBadge}
                    </div>
                    <div class="flex justify-between items-center border-t border-slate-800 pt-2">
                        <span class="text-[10px] text-slate-500">${b.createdAt ? b.createdAt.substring(0, 16).replace('T', ' ') : ''}</span>
                        <div class="flex space-x-2">
                            ${isPending ? `<button onclick="payPendingBooking(${b.id})" class="px-3 py-1.5 bg-emerald-500 text-slate-950 font-bold rounded-lg text-xs">To'lash</button>` : ''}
                            ${!isCancelled && !isCompleted ? `<button onclick="cancelUserBooking(${b.id})" class="px-2.5 py-1.5 bg-rose-500/10 hover:bg-rose-500/20 text-rose-400 border border-rose-500/30 font-semibold rounded-lg text-xs">Bekor qilish</button>` : ''}
                        </div>
                    </div>
                `;
                container.appendChild(item);
            });
        }
    } catch (e) {
        container.innerHTML = '<div class="text-center py-6 text-red-400 text-xs">Bronlarni yuklashda xatolik.</div>';
    }
}

async function payPendingBooking(bookingId) {
    const choice = prompt("To'lov tizimini tanlang:\n1 - Payme\n2 - Click", "1");
    if (!choice) return;

    const provider = (choice.trim() === "2" || choice.toUpperCase().includes("CLICK")) ? "CLICK" : "PAYME";

    try {
        const initRes = await fetch('/api/v1/payments/init', {
            method: 'POST',
            headers: getAuthHeaders(),
            body: JSON.stringify({ bookingId: bookingId, provider: provider })
        });

        if (initRes.ok) {
            const initData = await initRes.json();
            if (initData.paymentUrl) {
                if (tg && typeof tg.openLink === 'function') {
                    tg.openLink(initData.paymentUrl);
                } else {
                    window.location.href = initData.paymentUrl;
                }
            } else {
                alert("To'lov havolasi topilmadi!");
            }
        } else {
            let errMsg = "To'lovni boshlashda xatolik yuz berdi.";
            try {
                const errData = await initRes.json();
                errMsg = errData.error || errData.message || errMsg;
            } catch (_) {}
            alert(errMsg);
        }
    } catch (e) {
        alert("To'lov tizimi bilan bog'lanishda xatolik yuz berdi!");
    }
}

async function cancelUserBooking(bookingId) {
    if (!confirm("Haqiqatan ham ushbu bronni bekor qilmoqchimisiz?")) return;
    try {
        const res = await fetch(`/api/v1/bookings/${bookingId}/cancel`, {
            method: 'POST',
            headers: getAuthHeaders()
        });
        if (res.ok) {
            alert("Bron bekor qilindi va slot bo'shatildi.");
            loadUserProfile();
        }
    } catch (e) {
        alert("Xatolik!");
    }
}

// ==========================================
// 8. OWNER: HAMYON, O'YINLAR, SLOTLAR & RASM
// ==========================================
function switchOwnerSubTab(subTab) {
    const viewStadiums = document.getElementById('owner-stadiums-view');
    const viewBookings = document.getElementById('owner-bookings-view');
    const viewSlots = document.getElementById('owner-slots-view');
    const viewAdd = document.getElementById('owner-add-view');

    const tabStadiums = document.getElementById('owner-tab-stadiums');
    const tabBookings = document.getElementById('owner-tab-bookings');
    const tabSlots = document.getElementById('owner-tab-slots');
    const tabAdd = document.getElementById('owner-tab-add');

    [viewStadiums, viewBookings, viewSlots, viewAdd].forEach(v => v?.classList.add('hidden'));
    [tabStadiums, tabBookings, tabSlots, tabAdd].forEach(t => {
        t.className = 'flex-1 py-2 px-2.5 rounded-lg text-slate-400 hover:text-white whitespace-nowrap transition';
    });

    if (subTab === 'stadiums') {
        viewStadiums?.classList.remove('hidden');
        tabStadiums.className = 'flex-1 py-2 px-2.5 rounded-lg bg-emerald-500 text-slate-950 font-bold whitespace-nowrap transition';
        loadOwnerStadiums();
    } else if (subTab === 'bookings') {
        viewBookings?.classList.remove('hidden');
        tabBookings.className = 'flex-1 py-2 px-2.5 rounded-lg bg-emerald-500 text-slate-950 font-bold whitespace-nowrap transition';
        loadOwnerBookings();
    } else if (subTab === 'slots') {
        viewSlots?.classList.remove('hidden');
        tabSlots.className = 'flex-1 py-2 px-2.5 rounded-lg bg-emerald-500 text-slate-950 font-bold whitespace-nowrap transition';
        loadOwnerStadiumsForSlots();
    } else if (subTab === 'add') {
        viewAdd?.classList.remove('hidden');
        tabAdd.className = 'flex-1 py-2 px-2.5 rounded-lg bg-emerald-500 text-slate-950 font-bold whitespace-nowrap transition';
        setTimeout(() => {
            initOwnerYandexMap();
        }, 150);
    }
}

async function loadOwnerPanel() {
    loadOwnerWallet();
    switchOwnerSubTab('stadiums');
}

async function loadOwnerWallet() {
    const ownerId = currentUser.id || localStorage.getItem('userId');
    if (!ownerId) return;

    try {
        const res = await fetch(`/api/v1/owner/wallet?ownerId=${ownerId}`, {
            headers: getAuthHeaders()
        });
        if (res.ok) {
            const wallet = await res.json();
            const balanceEl = document.getElementById('owner-balance');
            const frozenEl = document.getElementById('owner-frozen-balance');
            const modalBalEl = document.getElementById('payout-available-balance');

            const balanceFormatted = `${Number(wallet.balance || 0).toLocaleString()} so'm`;
            const frozenFormatted = `${Number(wallet.frozenBalance || 0).toLocaleString()} so'm`;
            const cashFormatted = `${Number(wallet.cashIncome || 0).toLocaleString()} so'm`;

            if (balanceEl) balanceEl.innerText = balanceFormatted;
            if (frozenEl) frozenEl.innerText = frozenFormatted;
            const cashIncomeEl = document.getElementById('owner-cash-income');
            if (cashIncomeEl) cashIncomeEl.innerText = cashFormatted;
            if (modalBalEl) modalBalEl.innerText = balanceFormatted;
        }
    } catch (e) {
        console.error("Owner wallet error:", e);
    }
}

async function loadOwnerStadiums() {
    const ownerId = currentUser.id || localStorage.getItem('userId');
    const container = document.getElementById('owner-stadiums-list');
    container.innerHTML = '<div class="text-center py-6 text-slate-500 text-xs animate-pulse">Maydonlar yuklanmoqda...</div>';

    try {
        const res = await fetch(`/api/v1/owner/stadiums?ownerId=${ownerId}`, {
            headers: getAuthHeaders()
        });
        if (res.ok) {
            myOwnedStadiums = await res.json();
            container.innerHTML = '';

            if (!myOwnedStadiums || myOwnedStadiums.length === 0) {
                container.innerHTML = '<div class="text-center py-6 text-slate-500 text-xs bg-slate-900/60 rounded-2xl">Sizda hozircha stadion mavjud emas. Yangi maydon qo\'shing!</div>';
                return;
            }

            myOwnedStadiums.forEach(s => {
                const card = document.createElement('div');
                card.className = 'glass-card p-4 rounded-3xl border border-slate-700/80 space-y-3';

                const imageSrc = s.imageUrl && s.imageUrl.trim().length > 0
                    ? s.imageUrl
                    : 'https://images.unsplash.com/photo-1529900245534-5e117498260a?w=600&auto=format&fit=crop&q=80';

                card.innerHTML = `
                    <div class="relative h-36 w-full rounded-2xl overflow-hidden bg-slate-800">
                        <img src="${imageSrc}" alt="${s.name}" class="w-full h-full object-cover" onerror="this.src='https://images.unsplash.com/photo-1529900245534-5e117498260a?w=600&auto=format&fit=crop&q=80'"/>
                        <div class="absolute inset-0 bg-gradient-to-t from-slate-950/95 via-slate-950/40 to-transparent"></div>
                        <div class="absolute bottom-3 left-3.5 right-3.5 flex justify-between items-end">
                            <div class="min-w-0 pr-2">
                                <h4 class="font-extrabold text-white text-base leading-tight truncate">${s.name}</h4>
                                <p class="text-[11px] text-slate-300 mt-1 flex items-center space-x-1.5 truncate">
                                    ${VS_ICONS.location}
                                    <span class="truncate">${s.address}</span>
                                </p>
                            </div>
                            <span class="px-2.5 py-0.5 rounded-full text-[10px] font-black ${s.isActive ? 'bg-emerald-500/20 text-emerald-400 border border-emerald-500/40' : 'bg-amber-500/20 text-amber-400 border border-amber-500/40'}">
                                ${s.isActive ? 'Faol' : 'Kutilmoqda'}
                            </span>
                        </div>
                    </div>
                    <div class="flex justify-between items-center text-xs pt-1">
                        <div>
                            <span class="font-black text-emerald-400">${Number(s.hourlyPrice).toLocaleString()} so'm/soat</span>
                            <span class="text-[10px] text-slate-400 ml-1 font-semibold">(Zaklad: ${s.depositPercent || 30}%)</span>
                        </div>
                        <div class="flex space-x-1.5">
                            <button onclick="openOwnerStadiumEditModal(${JSON.stringify(s).replace(/"/g, '&quot;')})" class="px-3 py-1.5 bg-slate-800/90 hover:bg-slate-700 text-slate-200 border border-slate-700 font-bold rounded-xl text-xs flex items-center space-x-1.5 transition btn-press">
                                ${VS_ICONS.edit}
                                <span>Tahrirlash</span>
                            </button>
                        </div>
                    </div>
                `;
                container.appendChild(card);
            });
        }
    } catch (e) {
        container.innerHTML = '<div class="text-center py-6 text-red-400 text-xs">Maydonlarni yuklashda xatolik.</div>';
    }
}

// Owner Stadium Edit Modal & Phone Storage Upload
async function uploadStadiumEditImageFile(event) {
    const file = event.target.files[0];
    if (!file) return;

    const statusEl = document.getElementById('edit-stadium-upload-status');
    const previewEl = document.getElementById('edit-stadium-preview');
    const inputEl = document.getElementById('edit-stadium-image');

    if (statusEl) statusEl.innerText = '⏳ Rasm yuklanmoqda...';

    try {
        const data = await uploadFileToServer(file);
        if (inputEl) inputEl.value = data.url;
        if (previewEl) previewEl.src = data.url;
        if (statusEl) statusEl.innerText = '✅ Telefoningizdan stadion rasmi yuklandi!';
    } catch (err) {
        alert("Rasm yuklashda xatolik: " + err.message);
        if (statusEl) statusEl.innerText = '❌ Xatolik yuz berdi';
    }
}

async function uploadNewStadiumImageFile(event) {
    const file = event.target.files[0];
    if (!file) return;

    const previewEl = document.getElementById('new-stadium-preview');
    const inputEl = document.getElementById('new-stadium-image');

    try {
        const data = await uploadFileToServer(file);
        if (inputEl) inputEl.value = data.url;
        if (previewEl) previewEl.src = data.url;
        alert("✅ Stadion rasmi telefoningizdan muvaffaqiyatli yuklandi!");
    } catch (err) {
        alert("Rasm yuklashda xatolik: " + err.message);
    }
}

function openOwnerStadiumEditModal(stadium) {
    document.getElementById('edit-stadium-id').value = stadium.id;
    document.getElementById('edit-stadium-name').value = stadium.name;
    document.getElementById('edit-stadium-price').value = stadium.hourlyPrice;
    document.getElementById('edit-stadium-deposit').value = stadium.depositPercent || 30;
    document.getElementById('edit-stadium-image').value = stadium.imageUrl || '';

    const preview = document.getElementById('edit-stadium-preview');
    if (preview) preview.src = stadium.imageUrl || 'https://images.unsplash.com/photo-1529900245534-5e117498260a?w=600&auto=format&fit=crop&q=80';
    const statusEl = document.getElementById('edit-stadium-upload-status');
    if (statusEl) statusEl.innerText = 'Telefoningizdan yangi rasm yuklashingiz mumkin';

    document.getElementById('owner-stadium-edit-modal').classList.remove('hidden');
}

function closeOwnerStadiumEditModal() {
    document.getElementById('owner-stadium-edit-modal').classList.add('hidden');
}

function selectPresetStadiumImage(url) {
    const input = document.getElementById('edit-stadium-image');
    const preview = document.getElementById('edit-stadium-preview');
    if (input) input.value = url;
    if (preview) preview.src = url;
}

async function saveOwnerStadiumEdit() {
    const ownerId = currentUser.id || localStorage.getItem('userId');
    const stadiumId = document.getElementById('edit-stadium-id').value;
    const name = document.getElementById('edit-stadium-name').value.trim();
    const hourlyPrice = document.getElementById('edit-stadium-price').value;
    const depositPercent = document.getElementById('edit-stadium-deposit').value;
    const imageUrl = document.getElementById('edit-stadium-image').value.trim();

    try {
        const res = await fetch(`/api/v1/owner/stadiums/${stadiumId}?ownerId=${ownerId}`, {
            method: 'PUT',
            headers: getAuthHeaders(),
            body: JSON.stringify({ name, hourlyPrice, depositPercent, imageUrl })
        });

        if (res.ok) {
            alert("✅ Stadion ma'lumotlari va rasmi muvaffaqiyatli yangilandi!");
            closeOwnerStadiumEditModal();
            loadOwnerStadiums();
        } else {
            alert("Tahrirlashda xatolik yuz berdi!");
        }
    } catch (e) {
        alert("Server bilan aloqa yo'q!");
    }
}

// Owner Slot Generator & Manager
function switchOwnerSlotMode(mode) {
    const bulkForm = document.getElementById('owner-slot-bulk-form');
    const singleForm = document.getElementById('owner-slot-single-form');
    const bulkBtn = document.getElementById('owner-slot-mode-bulk-btn');
    const singleBtn = document.getElementById('owner-slot-mode-single-btn');

    if (mode === 'bulk') {
        bulkForm?.classList.remove('hidden');
        singleForm?.classList.add('hidden');
        bulkBtn?.classList.add('bg-emerald-500', 'text-slate-950');
        bulkBtn?.classList.remove('text-slate-400');
        singleBtn?.classList.remove('bg-emerald-500', 'text-slate-950');
        singleBtn?.classList.add('text-slate-400');
    } else {
        bulkForm?.classList.add('hidden');
        singleForm?.classList.remove('hidden');
        singleBtn?.classList.add('bg-emerald-500', 'text-slate-950');
        singleBtn?.classList.remove('text-slate-400');
        bulkBtn?.classList.remove('bg-emerald-500', 'text-slate-950');
        bulkBtn?.classList.add('text-slate-400');
    }
}

async function loadOwnerStadiumsForSlots() {
    const select = document.getElementById('owner-slot-stadium-select');
    const dateInput = document.getElementById('owner-slot-date');
    const singleDateInput = document.getElementById('owner-single-slot-date');
    if (dateInput) dateInput.value = getTodayDateString();
    if (singleDateInput) singleDateInput.value = getTodayDateString();

    const ownerId = currentUser.id || localStorage.getItem('userId');
    try {
        const res = await fetch(`/api/v1/owner/stadiums?ownerId=${ownerId}`, { headers: getAuthHeaders() });
        if (res.ok) {
            const stadiums = await res.json();
            select.innerHTML = '';
            if (!stadiums || stadiums.length === 0) {
                select.innerHTML = '<option value="">Avval stadion qo\'shing</option>';
                return;
            }
            stadiums.forEach(s => {
                const opt = document.createElement('option');
                opt.value = s.id;
                opt.innerText = `${s.name} (${s.address})`;
                select.appendChild(opt);
            });
            loadOwnerCurrentSlotsList();
        }
    } catch (e) {
        console.error(e);
    }
}

async function createOwnerDailySlots() {
    const ownerId = currentUser.id || localStorage.getItem('userId');
    const stadiumId = document.getElementById('owner-slot-stadium-select').value;
    const date = document.getElementById('owner-slot-date').value;
    const startTime = document.getElementById('owner-slot-start-time').value || "09:00";
    const endTime = document.getElementById('owner-slot-end-time').value || "23:59";
    let durationMinutes = document.getElementById('owner-slot-duration').value || 60;

    if (!stadiumId || !date) {
        alert("Stadion va sanani tanlang!");
        return;
    }

    if (durationMinutes === 'all') {
        const [sh, sm] = startTime.split(':').map(Number);
        const [eh, em] = endTime.split(':').map(Number);
        const totalMinutes = (eh * 60 + em) - (sh * 60 + sm);
        durationMinutes = totalMinutes > 0 ? totalMinutes : 99999;
    }

    try {
        const res = await fetch(`/api/v1/owner/stadiums/${stadiumId}/generate-slots?date=${date}&startTime=${encodeURIComponent(startTime)}&endTime=${encodeURIComponent(endTime)}&durationMinutes=${durationMinutes}&ownerId=${ownerId}`, {
            method: 'POST',
            headers: getAuthHeaders()
        });

        if (res.ok) {
            const msg = await res.text();
            alert("✅ " + msg);
            loadOwnerCurrentSlotsList();
        } else {
            const err = await res.text();
            alert("Xatolik: " + err);
        }
    } catch (e) {
        alert("Server bilan aloqa yo'q!");
    }
}

async function createOwnerSingleSlot() {
    const ownerId = currentUser.id || localStorage.getItem('userId');
    const stadiumId = document.getElementById('owner-slot-stadium-select').value;
    const date = document.getElementById('owner-single-slot-date').value || document.getElementById('owner-slot-date').value;
    const startTime = document.getElementById('owner-single-slot-start').value || "22:30";
    const endTime = document.getElementById('owner-single-slot-end').value || "23:59";

    if (!stadiumId || !date) {
        alert("Stadion va sanani tanlang!");
        return;
    }

    try {
        const res = await fetch(`/api/v1/owner/stadiums/${stadiumId}/generate-slots?date=${date}&startTime=${encodeURIComponent(startTime)}&endTime=${encodeURIComponent(endTime)}&durationMinutes=99999&ownerId=${ownerId}`, {
            method: 'POST',
            headers: getAuthHeaders()
        });

        if (res.ok) {
            const msg = await res.text();
            alert("✅ " + msg);
            loadOwnerCurrentSlotsList();
        } else {
            const err = await res.text();
            alert("Xatolik: " + err);
        }
    } catch (e) {
        alert("Server bilan aloqa yo'q!");
    }
}

async function loadOwnerCurrentSlotsList() {
    const stadiumId = document.getElementById('owner-slot-stadium-select')?.value;
    const date = document.getElementById('owner-slot-date')?.value || getTodayDateString();
    const container = document.getElementById('owner-current-slots-container');
    if (!container || !stadiumId) return;

    container.innerHTML = '<div class="text-center py-6 text-slate-500 text-xs animate-pulse">Slotlar yuklanmoqda...</div>';

    try {
        const res = await fetch(`/api/v1/stadiums/${stadiumId}/slots?date=${date}`);
        if (res.ok) {
            const slots = await res.json();
            container.innerHTML = '';

            if (!slots || slots.length === 0) {
                container.innerHTML = '<div class="p-6 bg-slate-900/60 rounded-2xl border border-slate-800 text-center text-xs text-slate-400">Ushbu sanada hozircha slotlar ochilmagan. Yuqoridagi bo\'lim orqali slotlarni ochishingiz mumkin.</div>';
                return;
            }

            slots.forEach(s => {
                const startStr = s.startTime.substring(11, 16);
                const endStr = s.endTime.substring(11, 16);
                const slotStartTime = new Date(s.startTime);
                const isPast = slotStartTime <= new Date();
                const isFree = s.status === 'FREE' && !isPast;
                const isClosed = s.status === 'CLOSED' || isPast;
                const isBooked = s.status === 'BOOKED';

                const card = document.createElement('div');
                card.className = `p-3 sm:p-3.5 rounded-2xl border transition-all duration-200 flex flex-col sm:flex-row sm:items-center justify-between gap-2.5 ${
                    isFree 
                        ? 'bg-gradient-to-r from-slate-900/95 to-slate-900/75 border-slate-700/80 shadow-md hover:border-emerald-500/40' 
                        : isBooked 
                            ? 'bg-blue-950/20 border-blue-900/30 text-slate-400' 
                            : 'bg-slate-900/40 border-slate-800/80 text-slate-500'
                }`;

                let statusBadge = '';
                if (isFree) {
                    statusBadge = `<span class="px-2.5 py-0.5 rounded-lg text-[10px] font-black bg-emerald-500/15 text-emerald-400 border border-emerald-500/30">BO'SH</span>`;
                } else if (isClosed) {
                    statusBadge = `<span class="px-2.5 py-0.5 rounded-lg text-[10px] font-black bg-slate-800 text-slate-400 border border-slate-700/50">YOPILGAN</span>`;
                } else if (isBooked) {
                    statusBadge = `<span class="px-2.5 py-0.5 rounded-lg text-[10px] font-black bg-blue-500/15 text-blue-400 border border-blue-500/30">BAND</span>`;
                } else {
                    statusBadge = `<span class="px-2.5 py-0.5 rounded-lg text-[10px] font-black bg-amber-500/15 text-amber-400 border border-amber-500/30">${s.status}</span>`;
                }

                card.innerHTML = `
                    <div class="flex items-center space-x-3 min-w-0">
                        <div class="w-10 h-10 rounded-xl flex items-center justify-center shrink-0 ${
                            isFree ? 'bg-emerald-500/15 text-emerald-400 border border-emerald-500/30' : 'bg-slate-800 text-slate-500 border border-slate-700/50'
                        }">
                            <svg class="w-5 h-5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
                                <circle cx="12" cy="12" r="10"/>
                                <polyline points="12 6 12 12 16 14"/>
                            </svg>
                        </div>
                        <div class="min-w-0">
                            <div class="flex items-center space-x-2 flex-wrap">
                                <span class="font-black text-sm ${isFree ? 'text-white' : 'text-slate-400'} font-mono">${startStr} — ${endStr}</span>
                                ${statusBadge}
                            </div>
                            <div class="text-[10px] text-slate-400 mt-0.5">
                                ${isFree ? 'Mijozlar buyurtma bera oladi' : isBooked ? 'Mijoz tomonidan band qilingan' : 'O\'yin vaqti o\'tgan'}
                            </div>
                        </div>
                    </div>
                    <div class="flex items-center space-x-2 shrink-0 self-end sm:self-center">
                        ${isFree ? `
                            <button onclick="bookSlotForOwnerCash(${s.id}, '${startStr} - ${endStr}')" 
                                    title="Naqd to'lov orqali band qilish" 
                                    class="px-3.5 py-2 bg-emerald-500 hover:bg-emerald-400 text-slate-950 font-black rounded-xl text-xs transition flex items-center space-x-1.5 shadow-md shadow-emerald-500/20 btn-press">
                                <svg class="w-4 h-4" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><rect x="2" y="6" width="20" height="12" rx="2.5"/><circle cx="12" cy="12" r="2.5"/></svg>
                                <span>Naqd band</span>
                            </button>
                            <button onclick="deleteOwnerSlot(${s.id})" 
                                    title="Slotni o'chirish" 
                                    class="p-2 hover:bg-rose-500/20 text-rose-400 rounded-xl border border-rose-500/20 hover:border-rose-500/40 transition btn-press">
                                ${VS_ICONS.trash}
                            </button>
                        ` : ''}
                    </div>
                `;
                container.appendChild(card);
            });
        }
    } catch (e) {
        console.error(e);
    }
}

async function bookSlotForOwnerCash(slotId, timeStr) {
    if (!confirm(`Ushbu vaqtni (${timeStr}) naqd to'lov orqali mijoz nomiga band qilishni tasdiqlaysizmi?`)) return;
    const userId = currentUser.id || localStorage.getItem('userId');

    try {
        const res = await fetch(`/api/v1/bookings/reserve?userId=${userId}&slotId=${slotId}`, {
            method: 'POST',
            headers: getAuthHeaders()
        });

        if (!res.ok) {
            let msg = "Band qilishda xatolik yuz berdi.";
            try {
                const err = await res.json();
                msg = err.message || msg;
            } catch (_) {
                const text = await res.text();
                if (text) msg = text;
            }
            alert(msg);
            loadOwnerCurrentSlotsList();
            return;
        }

        const booking = await res.json();

        // Darhol CASH to'lov bilan tasdiqlash
        const payRes = await fetch('/api/v1/payments/init', {
            method: 'POST',
            headers: getAuthHeaders(),
            body: JSON.stringify({ bookingId: booking.id, provider: 'CASH' })
        });

        if (payRes.ok) {
            alert(`✅ Slot (${timeStr}) naqd to'lov orqali muvaffaqiyatli band qilindi!`);
            loadOwnerCurrentSlotsList();
            if (typeof loadOwnerBookings === 'function') loadOwnerBookings();
            if (typeof loadOwnerWallet === 'function') loadOwnerWallet();
        } else {
            alert("Naqd to'lovni qayd etishda xatolik!");
            loadOwnerCurrentSlotsList();
        }
    } catch (e) {
        alert("Server bilan aloqa yo'q!");
    }
}

async function deleteOwnerSlot(slotId) {
    if (!confirm("Haqiqatan ham ushbu bo'sh slotni o'chirmoqchimisiz?")) return;
    const ownerId = currentUser.id || localStorage.getItem('userId');

    try {
        const res = await fetch(`/api/v1/owner/slots/${slotId}?ownerId=${ownerId}`, {
            method: 'DELETE',
            headers: getAuthHeaders()
        });

        if (res.ok) {
            loadOwnerCurrentSlotsList();
        } else {
            const err = await res.text();
            alert("O'chirishda xatolik: " + err);
        }
    } catch (e) {
        alert("Server bilan aloqa yo'q!");
    }
}

async function loadOwnerBookings() {
    const ownerId = currentUser.id || localStorage.getItem('userId');
    const container = document.getElementById('owner-bookings-list');
    container.innerHTML = '<div class="text-center py-6 text-slate-500 text-xs animate-pulse">Buyurtmalar yuklanmoqda...</div>';

    try {
        const res = await fetch(`/api/v1/owner/bookings?ownerId=${ownerId}`, {
            headers: getAuthHeaders()
        });
        if (res.ok) {
            const bookings = await res.json();
            container.innerHTML = '';

            if (!bookings || bookings.length === 0) {
                container.innerHTML = '<div class="text-center py-6 text-slate-500 text-xs bg-slate-900/60 rounded-2xl">Foydalanuvchilar buyurtmalari topilmadi.</div>';
                return;
            }

            bookings.reverse().forEach(b => {
                const item = document.createElement('div');
                item.className = 'p-4 bg-slate-950/85 border border-slate-700/80 rounded-2xl space-y-2.5 text-xs shadow-lg';

                const isConfirmed = b.status === 'CONFIRMED' || b.status === 'PAID';
                const isCompleted = b.status === 'COMPLETED';

                item.innerHTML = `
                    <div class="flex justify-between items-start">
                        <div>
                            <span class="font-extrabold text-white text-sm">Bron #${b.id}</span>
                            <div class="text-[11px] text-amber-400 font-bold mt-0.5">
                                Zaklad to'langan: ${Number(b.depositAmount || 0).toLocaleString()} so'm
                            </div>
                        </div>
                        <span class="px-2.5 py-1 rounded-xl text-[10px] font-extrabold ${isConfirmed ? 'bg-emerald-500/10 text-emerald-400 border border-emerald-500/20' : (isCompleted ? 'bg-blue-500/10 text-blue-400 border border-blue-500/20' : 'bg-slate-800 text-slate-400')}">
                            ${getStatusLabel(b.status)}
                        </span>
                    </div>
                    <div class="flex justify-between items-center pt-2.5 border-t border-slate-800 text-xs">
                        <span class="text-[10px] text-slate-400 font-medium">Komissiya: 30 000 so'm</span>
                        ${isConfirmed
                    ? `<button onclick="completeOwnerGame(${b.id})" class="px-3.5 py-1.5 bg-emerald-500 hover:bg-emerald-400 text-slate-950 font-black rounded-xl text-xs transition shadow-md shadow-emerald-500/20 flex items-center space-x-1.5 btn-press">
                                 ${VS_ICONS.check}
                                 <span>O'yin yakunlandi (Split)</span>
                               </button>`
                    : (isCompleted ? '<span class="text-[10px] text-emerald-400 font-bold flex items-center space-x-1">' + VS_ICONS.check + '<span>Hisob-kitob o\'tkazilgan</span></span>' : '')
                }
                    </div>
                `;
                container.appendChild(item);
            });
        }
    } catch (e) {
        container.innerHTML = '<div class="text-center py-6 text-red-400 text-xs">Buyurtmalarni yuklashda xatolik.</div>';
    }
}

async function completeOwnerGame(bookingId) {
    if (!confirm("O'yin yakunlanganini tasdiqlaysizmi?\n\n30 000 so'm platforma komissiyasi ushlab qolinadi, qolgan qismi yechib olish mumkin bo'lgan balansingizga o'tadi.")) return;

    try {
        const res = await fetch(`/api/v1/owner/bookings/${bookingId}/complete-game`, {
            method: 'POST',
            headers: getAuthHeaders()
        });

        if (res.ok) {
            const msg = await res.text();
            alert("✅ " + msg);
            loadOwnerWallet();
            loadOwnerBookings();
        } else {
            alert("O'yinni yakunlashda xatolik!");
        }
    } catch (e) {
        alert("Server bilan aloqa yo'q!");
    }
}

function openPayoutModal() {
    document.getElementById('payout-modal').classList.remove('hidden');
}

function closePayoutModal() {
    document.getElementById('payout-modal').classList.add('hidden');
}

async function submitPayoutRequest() {
    const ownerId = currentUser.id || localStorage.getItem('userId');
    const cardNumber = document.getElementById('payout-card-number').value.replace(/\s+/g, '');
    const amount = document.getElementById('payout-amount').value;

    try {
        const res = await fetch('/api/v1/owner/payout-request', {
            method: 'POST',
            headers: getAuthHeaders(),
            body: JSON.stringify({ ownerId, cardNumber, amount })
        });

        if (res.ok) {
            alert("✅ Pulni yechish so'rovi yuborildi! Admin tasdiqlagach mablag' kartangizga tushadi.");
            closePayoutModal();
            loadOwnerWallet();
        } else {
            const err = await res.text();
            alert("Xatolik: " + err);
        }
    } catch (e) {
        alert("Server bilan bog'lanishda xatolik!");
    }
}

function initOwnerYandexMap() {
    if (typeof ymaps === 'undefined') return;

    ymaps.ready(() => {
        const mapContainer = document.getElementById('yandex-map');
        if (!mapContainer || yandexOwnerMap) return;

        const initialLat = userCoords.lat || 41.2825;
        const initialLon = userCoords.lon || 69.2135;

        yandexOwnerMap = new ymaps.Map("yandex-map", {
            center: [initialLat, initialLon],
            zoom: 13,
            controls: ['zoomControl', 'geolocationControl']
        });

        yandexOwnerPlacemark = new ymaps.Placemark([initialLat, initialLon], {
            hintContent: 'Maydon joylashuvi',
            balloonContent: 'Stadion shu yerga joylashtiriladi'
        }, {
            draggable: true,
            preset: 'islands#emeraldDotIconWithCaption'
        });

        yandexOwnerMap.geoObjects.add(yandexOwnerPlacemark);

        yandexOwnerPlacemark.events.add('dragend', () => {
            const coords = yandexOwnerPlacemark.geometry.getCoordinates();
            updateOwnerSelectedMapCoords(coords[0], coords[1]);
        });

        yandexOwnerMap.events.add('click', (e) => {
            const coords = e.get('coords');
            yandexOwnerPlacemark.geometry.setCoordinates(coords);
            updateOwnerSelectedMapCoords(coords[0], coords[1]);
        });
    });
}

function updateOwnerSelectedMapCoords(lat, lon) {
    document.getElementById('new-stadium-lat').value = lat;
    document.getElementById('new-stadium-lon').value = lon;
    document.getElementById('map-coords-text').innerText = `${lat.toFixed(4)}, ${lon.toFixed(4)}`;
}

function detectOwnerGPS() {
    const btnText = document.getElementById('owner-gps-btn-text');
    const origText = btnText ? btnText.innerText : 'GPS orqali';

    if (!navigator.geolocation) {
        alert("Brauzeringiz geolokatsiyani qo'llab-quvvatlamaydi!");
        return;
    }

    if (btnText) btnText.innerText = 'Aniqlanmoqda...';

    navigator.geolocation.getCurrentPosition(
        (pos) => {
            const lat = pos.coords.latitude;
            const lon = pos.coords.longitude;

            if (btnText) btnText.innerText = origText;

            // Xaritani markazga keltirish
            if (yandexOwnerMap && yandexOwnerPlacemark) {
                yandexOwnerMap.setCenter([lat, lon], 15);
                yandexOwnerPlacemark.geometry.setCoordinates([lat, lon]);
            }
            updateOwnerSelectedMapCoords(lat, lon);

            // Geocode orqali manzilni stadion manziliga taklif qilish
            if (typeof ymaps !== 'undefined') {
                ymaps.geocode([lat, lon]).then(res => {
                    const firstObj = res.geoObjects.get(0);
                    if (firstObj) {
                        const address = firstObj.getAddressLine();
                        const addressInput = document.getElementById('new-stadium-address');
                        if (addressInput && (!addressInput.value.trim() || confirm(`Aniqlangan manzil:\n"${address}"\n\nStadion manziliga kiritilsinmi?`))) {
                            addressInput.value = address;
                        }
                    }
                }).catch(e => console.warn("Geocode xatosi:", e));
            }
        },
        (err) => {
            if (btnText) btnText.innerText = origText;
            console.warn("GPS aniqlanmadi:", err);
            alert("GPS orqali joylashuvni aniqlab bo'lmadi. Geolokatsiya ruxsatini yoqing yoki xaritadan tanlang!");
        },
        { enableHighAccuracy: true, timeout: 8000 }
    );
}

async function handleAddStadium() {
    const ownerId = currentUser.id || localStorage.getItem('userId');
    const name = document.getElementById('new-stadium-name').value.trim();
    const address = document.getElementById('new-stadium-address').value.trim();
    const hourlyPrice = document.getElementById('new-stadium-price').value;
    const depositPercent = document.getElementById('new-stadium-deposit').value;
    const imageUrl = document.getElementById('new-stadium-image').value.trim();
    const latitude = parseFloat(document.getElementById('new-stadium-lat').value);
    const longitude = parseFloat(document.getElementById('new-stadium-lon').value);

    try {
        const res = await fetch('/api/v1/owner/stadiums', {
            method: 'POST',
            headers: getAuthHeaders(),
            body: JSON.stringify({
                ownerId,
                name,
                address,
                hourlyPrice,
                depositPercent,
                imageUrl,
                latitude,
                longitude
            })
        });

        if (res.ok) {
            alert("✅ Yangi maydon muvaffaqiyatli qo'shildi!");
            document.getElementById('add-stadium-form').reset();
            switchOwnerSubTab('stadiums');
        } else {
            alert("Maydonni qo'shishda xatolik!");
        }
    } catch (e) {
        alert("Server bilan bog'lanishda xatolik!");
    }
}

// ==========================================
// 9. ADMIN: MONITORING VA TASDIQLASH
// ==========================================
function switchAdminSubTab(subTab) {
    const viewPayouts = document.getElementById('admin-payouts-view');
    const viewFeedbacks = document.getElementById('admin-feedbacks-view');
    const viewRatings = document.getElementById('admin-ratings-view');
    const viewUsers = document.getElementById('admin-users-view');
    const viewOwners = document.getElementById('admin-owners-view');
    const viewOwnerGames = document.getElementById('admin-owner-games-view');
    const viewStadiums = document.getElementById('admin-stadiums-view');
    const viewSlots = document.getElementById('admin-slots-view');

    const tabPayouts = document.getElementById('admin-tab-payouts');
    const tabFeedbacks = document.getElementById('admin-tab-feedbacks');
    const tabRatings = document.getElementById('admin-tab-ratings');
    const tabUsers = document.getElementById('admin-tab-users');
    const tabOwners = document.getElementById('admin-tab-owners');
    const tabOwnerGames = document.getElementById('admin-tab-owner-games');
    const tabStadiums = document.getElementById('admin-tab-stadiums');
    const tabSlots = document.getElementById('admin-tab-slots');

    const allViews = [viewPayouts, viewFeedbacks, viewRatings, viewUsers, viewOwners, viewOwnerGames, viewStadiums, viewSlots];
    const allTabs = [tabPayouts, tabFeedbacks, tabRatings, tabUsers, tabOwners, tabOwnerGames, tabStadiums, tabSlots];

    allViews.forEach(v => v?.classList.add('hidden'));
    allTabs.forEach(t => {
        if (t) t.className = 'py-2 px-3 rounded-lg text-slate-400 hover:text-white whitespace-nowrap transition';
    });

    if (subTab === 'payouts') {
        viewPayouts?.classList.remove('hidden');
        if (tabPayouts) tabPayouts.className = 'py-2 px-3 rounded-lg bg-emerald-500 text-slate-950 font-bold whitespace-nowrap transition';
        loadAdminPayouts();
    } else if (subTab === 'feedbacks') {
        viewFeedbacks?.classList.remove('hidden');
        if (tabFeedbacks) tabFeedbacks.className = 'py-2 px-3 rounded-lg bg-emerald-500 text-slate-950 font-bold whitespace-nowrap transition';
        loadAdminFeedbacks();
    } else if (subTab === 'ratings') {
        viewRatings?.classList.remove('hidden');
        if (tabRatings) tabRatings.className = 'py-2 px-3 rounded-lg bg-emerald-500 text-slate-950 font-bold whitespace-nowrap transition';
        loadAdminRatings();
    } else if (subTab === 'users') {
        viewUsers?.classList.remove('hidden');
        if (tabUsers) tabUsers.className = 'py-2 px-3 rounded-lg bg-emerald-500 text-slate-950 font-bold whitespace-nowrap transition';
        loadAdminUsers();
    } else if (subTab === 'owners') {
        viewOwners?.classList.remove('hidden');
        if (tabOwners) tabOwners.className = 'py-2 px-3 rounded-lg bg-emerald-500 text-slate-950 font-bold whitespace-nowrap transition';
        loadAdminOwners();
    } else if (subTab === 'owner-games') {
        viewOwnerGames?.classList.remove('hidden');
        if (tabOwnerGames) tabOwnerGames.className = 'py-2 px-3 rounded-lg bg-emerald-500 text-slate-950 font-bold whitespace-nowrap transition';
        loadAdminOwnerGames();
    } else if (subTab === 'stadiums') {
        viewStadiums?.classList.remove('hidden');
        if (tabStadiums) tabStadiums.className = 'py-2 px-3 rounded-lg bg-emerald-500 text-slate-950 font-bold whitespace-nowrap transition';
        loadAdminStadiums();
    } else if (subTab === 'slots') {
        viewSlots?.classList.remove('hidden');
        if (tabSlots) tabSlots.className = 'py-2 px-3 rounded-lg bg-emerald-500 text-slate-950 font-bold whitespace-nowrap transition';
        loadAdminStadiumsForSlots();
    }
}

async function loadAdminFeedbacks() {
    const container = document.getElementById('admin-feedbacks-list');
    if (!container) return;
    container.innerHTML = '<div class="text-center py-6 text-slate-500 text-xs animate-pulse">Izohlar yuklanmoqda...</div>';

    try {
        const res = await fetch('/api/v1/admin/feedbacks', { headers: getAuthHeaders() });
        if (!res.ok) {
            container.innerHTML = '<div class="text-center py-6 text-red-400 text-xs">Izohlarni yuklab bo\'lmadi.</div>';
            return;
        }

        const feedbacks = await res.json();
        container.innerHTML = '';

        if (!feedbacks || feedbacks.length === 0) {
            container.innerHTML = '<div class="p-6 bg-slate-900/60 rounded-2xl border border-slate-800 text-center text-xs text-slate-400">Hozircha hech qanday izoh yo\'q.</div>';
            return;
        }

        feedbacks.forEach(f => {
            const item = document.createElement('div');
            item.className = 'p-4 bg-slate-950/80 border border-slate-700/80 rounded-2xl space-y-2.5 text-xs shadow-lg';

            const isSuccess = f.isSuccessful;
            const statusBadge = isSuccess
                ? `<span class="px-2.5 py-1 rounded-xl text-[10px] font-bold bg-emerald-500/10 text-emerald-400 border border-emerald-500/20 flex items-center space-x-1">${VS_ICONS.check}<span>Muvaffaqiyatli</span></span>`
                : `<span class="px-2.5 py-1 rounded-xl text-[10px] font-bold bg-rose-500/10 text-rose-400 border border-rose-500/20 flex items-center space-x-1">${VS_ICONS.alert}<span>Shikoyat / Muammo</span></span>`;

            const stars = f.rating ? '★'.repeat(f.rating) + '☆'.repeat(5 - f.rating) : '';
            const dateStr = f.createdAt ? f.createdAt.replace('T', ' ').substring(0, 16) : '';

            item.innerHTML = `
                <div class="flex justify-between items-start gap-2">
                    <div>
                        <div class="font-extrabold text-white text-sm flex items-center space-x-1.5">
                            ${VS_ICONS.user}
                            <span>${f.userName || 'Foydalanuvchi'}</span>
                            <span class="text-[10px] text-slate-400 font-mono font-normal">#User ${f.userId}</span>
                        </div>
                        <div class="text-[11px] text-emerald-400 font-semibold mt-1 flex items-center space-x-1">
                            ${VS_ICONS.stadium}
                            <span>${f.stadiumName || 'Stadion'}</span>
                        </div>
                        ${f.contactPhone ? `<div class="text-[11px] text-amber-400 font-mono mt-1 flex items-center space-x-1">${VS_ICONS.phone}<span>Aloqa: <b>${f.contactPhone}</b></span></div>` : ''}
                    </div>
                    <div class="text-right space-y-1 shrink-0">
                        ${statusBadge}
                        ${stars ? `<div class="text-amber-400 text-xs font-bold">${stars}</div>` : ''}
                    </div>
                </div>
                <div class="p-3 bg-slate-900/90 rounded-xl border border-slate-800 text-slate-300 text-xs italic">
                    "${f.comment || 'Izoh qoldirilmagan'}"
                </div>
                <div class="text-[10px] text-slate-500 text-right">${dateStr}</div>
            `;

            container.appendChild(item);
        });
    } catch (e) {
        container.innerHTML = '<div class="text-center py-6 text-red-400 text-xs">Server bilan bog\'lanishda xatolik.</div>';
    }
}

async function loadAdminRatings() {
    const container = document.getElementById('admin-ratings-list');
    if (!container) return;
    container.innerHTML = '<div class="text-center py-6 text-slate-500 text-xs animate-pulse">Baholar yuklanmoqda...</div>';

    try {
        const res = await fetch('/api/v1/admin/ratings', { headers: getAuthHeaders() });
        if (!res.ok) {
            container.innerHTML = '<div class="text-center py-6 text-red-400 text-xs">Baholarni yuklab bo\'lmadi.</div>';
            return;
        }

        const data = await res.json();
        const reviews = data.items || [];
        const avgScore = data.averageRating || 5.0;
        const totalCount = data.totalRatings || reviews.length;

        const avgEl = document.getElementById('admin-avg-score');
        const countEl = document.getElementById('admin-total-reviews');
        if (avgEl) avgEl.innerText = Number(avgScore).toFixed(1);
        if (countEl) countEl.innerText = `Jami baholar: ${totalCount} ta`;

        container.innerHTML = '';

        if (!reviews || reviews.length === 0) {
            container.innerHTML = '<div class="p-6 bg-slate-900/60 rounded-2xl border border-slate-800 text-center text-xs text-slate-400">Hozircha baholar mavjud emas.</div>';
            return;
        }

        reviews.forEach(r => {
            const item = document.createElement('div');
            item.className = 'p-3.5 bg-slate-950/80 border border-slate-700/80 rounded-2xl flex justify-between items-center text-xs shadow-md';
            const stars = '★'.repeat(r.rating || 5) + '☆'.repeat(5 - (r.rating || 5));
            item.innerHTML = `
                <div>
                    <div class="font-extrabold text-white text-xs flex items-center space-x-1">
                        ${VS_ICONS.user}
                        <span>Foydalanuvchi #${r.userId || ''}</span>
                    </div>
                    <div class="text-amber-400 font-bold text-xs mt-0.5">${stars} (${r.rating}/5)</div>
                    ${r.comment ? `<div class="text-[11px] text-slate-400 mt-1 italic">"${r.comment}"</div>` : ''}
                    ${r.contactPhone ? `<div class="text-[10px] text-slate-500 font-mono mt-0.5 flex items-center space-x-1">${VS_ICONS.phone}<span>${r.contactPhone}</span></div>` : ''}
                </div>
                <div class="text-[10px] text-slate-500 text-right">
                    ${r.createdAt ? r.createdAt.substring(0, 10) : ''}
                </div>
            `;
            container.appendChild(item);
        });
    } catch (e) {
        container.innerHTML = '<div class="text-center py-6 text-red-400 text-xs">Server bilan aloqa yo\'q.</div>';
    }
}

async function loadAdminUsers() {
    const container = document.getElementById('admin-users-list');
    if (!container) return;
    container.innerHTML = '<div class="text-center py-6 text-slate-500 text-xs animate-pulse">Foydalanuvchilar yuklanmoqda...</div>';

    try {
        const res = await fetch('/api/v1/admin/users', { headers: getAuthHeaders() });
        if (!res.ok) {
            container.innerHTML = '<div class="text-center py-6 text-red-400 text-xs">Foydalanuvchilarni yuklab bo\'lmadi.</div>';
            return;
        }

        const users = await res.json();
        container.innerHTML = '';

        if (!users || users.length === 0) {
            container.innerHTML = '<div class="p-6 bg-slate-900/60 rounded-2xl border border-slate-800 text-center text-xs text-slate-400">Foydalanuvchilar topilmadi.</div>';
            return;
        }

        users.forEach(u => {
            const item = document.createElement('div');
            item.className = 'p-3.5 bg-slate-950/80 border border-slate-700/80 rounded-2xl flex justify-between items-center text-xs shadow-md';
            item.innerHTML = `
                <div class="flex items-center space-x-3">
                    <div class="w-10 h-10 rounded-2xl bg-emerald-500/15 border border-emerald-500/30 flex items-center justify-center font-black text-emerald-400">
                        #${u.id}
                    </div>
                    <div>
                        <div class="font-extrabold text-white text-sm">${u.fullName || u.username}</div>
                        <div class="text-emerald-400 font-mono text-xs font-semibold mt-0.5 flex items-center space-x-1">
                            ${VS_ICONS.phone}
                            <span>${u.phoneNumber || u.username}</span>
                        </div>
                    </div>
                </div>
                <div class="text-right">
                    <span class="px-2.5 py-1 rounded-xl text-[10px] font-bold bg-slate-800 text-slate-300 border border-slate-700">
                        ID: #${u.id}
                    </span>
                    <div class="text-[10px] text-slate-500 mt-1">${u.createdAt ? u.createdAt.substring(0, 10) : ''}</div>
                </div>
            `;
            container.appendChild(item);
        });
    } catch (e) {
        container.innerHTML = '<div class="text-center py-6 text-red-400 text-xs">Server bilan aloqa yo\'q.</div>';
    }
}

async function loadAdminOwners() {
    const container = document.getElementById('admin-owners-list');
    if (!container) return;
    container.innerHTML = '<div class="text-center py-6 text-slate-500 text-xs animate-pulse">Maydon egalari va hamyonlar yuklanmoqda...</div>';

    try {
        const res = await fetch('/api/v1/admin/owners', { headers: getAuthHeaders() });
        if (!res.ok) {
            container.innerHTML = '<div class="text-center py-6 text-red-400 text-xs">Maydon egalarini yuklab bo\'lmadi.</div>';
            return;
        }

        const owners = await res.json();
        container.innerHTML = '';

        if (!owners || owners.length === 0) {
            container.innerHTML = '<div class="p-6 bg-slate-900/60 rounded-2xl border border-slate-800 text-center text-xs text-slate-400">Maydon egalari topilmadi.</div>';
            return;
        }

        owners.forEach(o => {
            const card = document.createElement('div');
            const isFrozen = Boolean(o.isWalletFrozen);
            const balanceNum = Number(o.walletBalance || 0);
            const cashIncomeNum = Number(o.walletCashIncome || 0);
            const frozenNum = Number(o.walletFrozenBalance || 0);

            card.className = `p-4 rounded-3xl border ${isFrozen ? 'bg-slate-950/90 border-rose-500/40 shadow-rose-950/20' : 'glass-card border-slate-700/80'} shadow-xl space-y-3.5 transition`;

            card.innerHTML = `
                <!-- Yuqori qism: Maydon egasi info & Hamyon holati -->
                <div class="flex items-start justify-between border-b border-slate-800/80 pb-3 gap-2">
                    <div class="flex items-center space-x-3 min-w-0">
                        <div class="w-11 h-11 rounded-2xl ${isFrozen ? 'bg-rose-500/20 text-rose-400 border border-rose-500/30' : 'bg-amber-500/15 text-amber-400 border border-amber-500/30'} flex items-center justify-center font-black text-sm shrink-0">
                            #${o.id}
                        </div>
                        <div class="min-w-0">
                            <h4 class="font-extrabold text-white text-sm truncate">${o.fullName || o.username}</h4>
                            <div class="text-amber-400 font-mono text-xs font-semibold mt-0.5 flex items-center space-x-1 truncate">
                                ${VS_ICONS.phone}
                                <span>${o.phoneNumber || 'Tel kiritilmagan'}</span>
                            </div>
                            <div class="text-[11px] text-slate-400 mt-0.5 flex items-center space-x-1.5 truncate">
                                <span>Login: <b class="text-emerald-400 font-mono">@${o.username}</b></span>
                            </div>
                        </div>
                    </div>
                    <div class="text-right shrink-0">
                        ${isFrozen 
                            ? `<span class="px-2.5 py-1 rounded-xl text-[10px] font-black bg-rose-500/20 text-rose-400 border border-rose-500/40 animate-pulse inline-flex items-center space-x-1">
                                <span>❄️ MUZLATILGAN</span>
                               </span>`
                            : `<span class="px-2.5 py-1 rounded-xl text-[10px] font-black bg-emerald-500/15 text-emerald-400 border border-emerald-500/30 inline-flex items-center space-x-1">
                                <span>✅ HAMYON FAOL</span>
                               </span>`
                        }
                    </div>
                </div>

                <!-- 4 ta Hamyon Statistikasi Kartochkalari (2x2 Grid) -->
                <div class="grid grid-cols-2 gap-2">
                    <!-- 1. Online Balans (Click/Payme) -->
                    <div class="p-2.5 rounded-2xl bg-slate-900/90 border border-emerald-500/30 glow-emerald">
                        <span class="text-[9px] font-black uppercase tracking-wider text-emerald-400 block flex items-center space-x-1">
                            <span>💳 Online Balans</span>
                        </span>
                        <div class="text-sm font-black text-emerald-300 mt-1">${balanceNum.toLocaleString()} so'm</div>
                        <span class="text-[9px] text-slate-400 block mt-0.5">Click & Payme tushumlari</span>
                    </div>

                    <!-- 2. Naqd Pul Tushumi (Alohida) -->
                    <div class="p-2.5 rounded-2xl bg-slate-900/90 border border-amber-500/30">
                        <span class="text-[9px] font-black uppercase tracking-wider text-amber-400 block flex items-center space-x-1">
                            <span>💵 Naqd Tushum</span>
                        </span>
                        <div class="text-sm font-black text-amber-300 mt-1">${cashIncomeNum.toLocaleString()} so'm</div>
                        <span class="text-[9px] text-slate-400 block mt-0.5">Alohida (hamyonga qo'shilmaydi)</span>
                    </div>

                    <!-- 3. Muzlatilgan Zakladlar -->
                    <div class="p-2.5 rounded-2xl bg-slate-900/90 border border-blue-500/30">
                        <span class="text-[9px] font-black uppercase tracking-wider text-blue-400 block flex items-center space-x-1">
                            <span>🔒 Zakladlar</span>
                        </span>
                        <div class="text-sm font-black text-blue-300 mt-1">${frozenNum.toLocaleString()} so'm</div>
                        <span class="text-[9px] text-slate-400 block mt-0.5">O'yin tugashini kutayotgan</span>
                    </div>

                    <!-- 4. Maydonlar Soni -->
                    <div class="p-2.5 rounded-2xl bg-slate-900/90 border border-purple-500/30">
                        <span class="text-[9px] font-black uppercase tracking-wider text-purple-400 block flex items-center space-x-1">
                            <span>🏟️ Stadionlar</span>
                        </span>
                        <div class="text-sm font-black text-purple-300 mt-1">${o.stadiumsCount || 0} ta</div>
                        <span class="text-[9px] text-slate-400 block mt-0.5">Ro'yxatdan o'tgan</span>
                    </div>
                </div>

                <!-- Boshqaruv tugmalari (Pul yechish, Pul qo'yish, Muzlatish) -->
                <div class="flex items-center space-x-2 pt-1">
                    <button type="button" onclick="openAdminOwnerWalletModal(${o.id}, 'withdraw', '${encodeURIComponent(o.fullName || o.username)}', ${balanceNum})"
                            class="flex-1 py-2 px-2 rounded-xl bg-slate-800 hover:bg-slate-700 text-amber-400 border border-amber-500/30 font-extrabold text-[11px] flex items-center justify-center space-x-1 transition btn-press shadow-sm">
                        <span>💸 Pul yechish</span>
                    </button>
                    <button type="button" onclick="openAdminOwnerWalletModal(${o.id}, 'deposit', '${encodeURIComponent(o.fullName || o.username)}', ${balanceNum})"
                            class="flex-1 py-2 px-2 rounded-xl bg-emerald-500/10 hover:bg-emerald-500/20 text-emerald-400 border border-emerald-500/30 font-extrabold text-[11px] flex items-center justify-center space-x-1 transition btn-press shadow-sm">
                        <span>💰 Pul qo'yish</span>
                    </button>
                    <button type="button" onclick="toggleOwnerWalletFreeze(${o.id}, ${!isFrozen})"
                            class="py-2 px-2.5 rounded-xl ${isFrozen ? 'bg-emerald-500 text-slate-950 hover:bg-emerald-400 font-black' : 'bg-rose-500/15 hover:bg-rose-500/25 text-rose-400 border border-rose-500/30 font-extrabold'} text-[11px] flex items-center justify-center space-x-1 transition btn-press">
                        <span>${isFrozen ? '🔥 Faollashtirish' : '❄️ Muzlatish'}</span>
                    </button>
                </div>
            `;
            container.appendChild(card);
        });
    } catch (e) {
        container.innerHTML = '<div class="text-center py-6 text-red-400 text-xs">Server bilan aloqa yo\'q.</div>';
    }
}

function openAdminOwnerWalletModal(ownerId, actionType, ownerNameEncoded, currentBalance) {
    const ownerName = decodeURIComponent(ownerNameEncoded || '');
    const modal = document.getElementById('admin-owner-wallet-modal');
    if (!modal) return;

    document.getElementById('admin-owner-wallet-action-owner-id').value = ownerId;
    document.getElementById('admin-owner-wallet-action-type').value = actionType;
    document.getElementById('admin-owner-wallet-modal-owner-name').innerText = ownerName || `#${ownerId}`;
    document.getElementById('admin-owner-wallet-modal-current-balance').innerText = `${Number(currentBalance || 0).toLocaleString()} so'm`;
    document.getElementById('admin-owner-wallet-amount').value = '';
    document.getElementById('admin-owner-wallet-note').value = '';

    const titleEl = document.getElementById('admin-owner-wallet-modal-title');
    const subTitleEl = document.getElementById('admin-owner-wallet-modal-subtitle');
    const submitBtn = document.getElementById('admin-owner-wallet-submit-btn');

    if (actionType === 'withdraw') {
        titleEl.innerText = "Maydon egasi hamyonidan pul yechish";
        subTitleEl.innerText = "Maydon egasiga kartasiga to'lab berilganda balansdan chegirish";
        submitBtn.className = "flex-1 py-3 bg-amber-500 hover:bg-amber-600 text-slate-950 font-black rounded-2xl text-xs transition btn-press shadow-lg shadow-amber-500/20";
        submitBtn.innerText = "Pulni yechishni tasdiqlash";
    } else {
        titleEl.innerText = "Maydon egasi hamyoniga pul qo'yish";
        subTitleEl.innerText = "Kompensatsiya yoki hisobni to'ldirish";
        submitBtn.className = "flex-1 py-3 bg-emerald-500 hover:bg-emerald-600 text-slate-950 font-black rounded-2xl text-xs transition btn-press shadow-lg shadow-emerald-500/20";
        submitBtn.innerText = "Pul qo'shishni tasdiqlash";
    }

    modal.classList.remove('hidden');
}

function closeAdminOwnerWalletModal() {
    const modal = document.getElementById('admin-owner-wallet-modal');
    if (modal) modal.classList.add('hidden');
}

async function submitAdminOwnerWalletAction() {
    const ownerId = document.getElementById('admin-owner-wallet-action-owner-id').value;
    const actionType = document.getElementById('admin-owner-wallet-action-type').value;
    const amountVal = document.getElementById('admin-owner-wallet-amount').value;
    const noteVal = document.getElementById('admin-owner-wallet-note').value;
    const amount = Number(amountVal);

    if (!amount || amount <= 0) {
        showToast("Summani to'g'ri kiriting", "error");
        return;
    }

    const endpoint = actionType === 'withdraw' 
        ? `/api/v1/admin/owners/${ownerId}/wallet/withdraw`
        : `/api/v1/admin/owners/${ownerId}/wallet/deposit`;

    try {
        const res = await fetch(endpoint, {
            method: 'POST',
            headers: {
                ...getAuthHeaders(),
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({
                amount: amount,
                note: noteVal || (actionType === 'withdraw' ? 'Admin tomonidan yechildi' : 'Admin tomonidan qo\'shildi')
            })
        });
        const data = await res.json();
        if (res.ok && data.success) {
            showToast(data.message || "Operatsiya muvaffaqiyatli bajarildi!", "success");
            closeAdminOwnerWalletModal();
            await loadAdminOwners();
        } else {
            showToast(data.message || "Xatolik yuz berdi", "error");
        }
    } catch (e) {
        showToast("Server bilan bog'lanishda xatolik", "error");
    }
}

async function toggleOwnerWalletFreeze(ownerId, freeze) {
    const confirmMsg = freeze 
        ? "Haqiqatdan ham ushbu maydon egasining hamyonini muzlatmoqchimisiz? Muzlatilgan hamyondan payout so'rovi berib bo'lmaydi."
        : "Hamyonni faollashtirmoqchimisiz?";

    if (!confirm(confirmMsg)) return;

    try {
        const res = await fetch(`/api/v1/admin/owners/${ownerId}/wallet/toggle-freeze`, {
            method: 'POST',
            headers: {
                ...getAuthHeaders(),
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({ freeze: freeze })
        });
        const data = await res.json();
        if (res.ok && data.success) {
            showToast(data.message || "Hamyon holati o'zgartirildi!", "success");
            await loadAdminOwners();
        } else {
            showToast(data.message || "Xatolik yuz berdi", "error");
        }
    } catch (e) {
        showToast("Server bilan bog'lanishda xatolik", "error");
    }
}

// Admin: Yangi Maydon egasi (Owner) yaratish modali
function openCreateOwnerModal() {
    document.getElementById('admin-new-owner-name').value = '';
    document.getElementById('admin-new-owner-phone').value = '';
    document.getElementById('admin-new-owner-username').value = '';
    document.getElementById('admin-new-owner-password').value = '';
    document.getElementById('admin-create-owner-modal').classList.remove('hidden');
}

function closeCreateOwnerModal() {
    document.getElementById('admin-create-owner-modal').classList.add('hidden');
}

async function submitCreateOwnerByAdmin() {
    const fullName = document.getElementById('admin-new-owner-name').value.trim();
    const phoneNumber = document.getElementById('admin-new-owner-phone').value.trim();
    const username = document.getElementById('admin-new-owner-username').value.trim();
    const password = document.getElementById('admin-new-owner-password').value.trim();

    if (!fullName || !username || !password) {
        alert("Iltimos, ism, login va parolni kiriting!");
        return;
    }

    if (password.length < 4) {
        alert("Parol kamida 4 ta belgidan iborat bo'lishi shart!");
        return;
    }

    try {
        const res = await fetch('/api/v1/admin/owners', {
            method: 'POST',
            headers: getAuthHeaders(),
            body: JSON.stringify({ fullName, phoneNumber, username, password })
        });

        const data = await res.json();
        if (res.ok) {
            alert("✅ Maydon egasi muvaffaqiyatli yaratildi!\n\nLogin: " + username + "\nParol: " + password);
            closeCreateOwnerModal();
            loadAdminOwners();
        } else {
            alert(data.error || data.message || "Maydon egasini yaratishda xatolik yuz berdi!");
        }
    } catch (e) {
        alert("Server bilan aloqa yo'q!");
    }
}

let adminOwnerGamesData = [];
let adminSelectedGamesFilter = 'all';

async function loadAdminOwnerGames() {
    const container = document.getElementById('admin-owner-games-list');
    if (!container) return;
    container.innerHTML = '<div class="text-center py-8 text-slate-500 text-xs animate-pulse">O\'yinlar yuklanmoqda...</div>';

    try {
        const res = await fetch('/api/v1/admin/owner-games', { headers: getAuthHeaders() });
        if (!res.ok) {
            container.innerHTML = '<div class="text-center py-6 text-red-400 text-xs">Ma\'lumotlarni yuklab bo\'lmadi.</div>';
            return;
        }

        adminOwnerGamesData = await res.json() || [];
        renderAdminOwnerGames();
    } catch (e) {
        container.innerHTML = '<div class="text-center py-6 text-red-400 text-xs">Server bilan aloqa yo\'q.</div>';
    }
}

function setAdminGamesQuickFilter(type) {
    adminSelectedGamesFilter = type;
    const dateInput = document.getElementById('admin-games-date-filter');
    const todayStr = getTodayDateString();

    const btnToday = document.getElementById('btn-filter-today');
    const btnAll = document.getElementById('btn-filter-all');

    if (btnToday) btnToday.className = 'px-3 py-2 bg-slate-800 hover:bg-slate-700 text-slate-300 rounded-xl text-xs font-bold transition btn-press';
    if (btnAll) btnAll.className = 'px-3 py-2 bg-slate-800 hover:bg-slate-700 text-slate-300 rounded-xl text-xs font-bold transition btn-press';

    if (type === 'today') {
        if (dateInput) dateInput.value = todayStr;
        if (btnToday) btnToday.className = 'px-3 py-2 bg-emerald-500 text-slate-950 rounded-xl text-xs font-bold transition btn-press';
    } else {
        if (dateInput) dateInput.value = '';
        if (btnAll) btnAll.className = 'px-3 py-2 bg-emerald-500 text-slate-950 rounded-xl text-xs font-bold transition btn-press';
    }
    renderAdminOwnerGames();
}

function filterAdminGamesByDate(val) {
    if (!val) {
        setAdminGamesQuickFilter('all');
        return;
    }
    adminSelectedGamesFilter = val;
    const btnToday = document.getElementById('btn-filter-today');
    const btnAll = document.getElementById('btn-filter-all');
    if (btnToday) btnToday.className = 'px-3 py-2 bg-slate-800 text-slate-300 rounded-xl text-xs font-bold';
    if (btnAll) btnAll.className = 'px-3 py-2 bg-slate-800 text-slate-300 rounded-xl text-xs font-bold';
    renderAdminOwnerGames();
}

function formatBookingCreatedAt(isoStr) {
    if (!isoStr) return "Noma'lum";
    try {
        let s = String(isoStr).trim();
        let dt;
        if (s.endsWith('Z') || s.includes('+')) {
            dt = new Date(s);
        } else {
            dt = new Date(s + '+05:00');
        }
        if (isNaN(dt.getTime())) return s.replace('T', ' ').substring(0, 16);
        const formatter = new Intl.DateTimeFormat('uz-UZ', {
            timeZone: 'Asia/Tashkent',
            year: 'numeric',
            month: '2-digit',
            day: '2-digit',
            hour: '2-digit',
            minute: '2-digit',
            hour12: false
        });
        const parts = formatter.formatToParts(dt);
        const getPart = (t) => parts.find(p => p.type === t)?.value || '';
        return `${getPart('hour')}:${getPart('minute')} (${getPart('day')}.${getPart('month')}.${getPart('year')})`;
    } catch (_) {
        return isoStr;
    }
}

function renderAdminOwnerGames() {
    const container = document.getElementById('admin-owner-games-list');
    const countBadge = document.getElementById('admin-games-count-badge');
    if (!container) return;

    let filtered = adminOwnerGamesData || [];
    const dateInput = document.getElementById('admin-games-date-filter');
    const targetDate = dateInput ? dateInput.value : '';

    if (targetDate) {
        filtered = filtered.filter(item => item.startTime && item.startTime.startsWith(targetDate));
    }

    if (countBadge) countBadge.innerText = `${filtered.length} ta o'yin`;

    container.innerHTML = '';

    if (filtered.length === 0) {
        container.innerHTML = `
            <div class="p-8 bg-slate-900/60 rounded-3xl border border-slate-800 text-center space-y-2">
                <div class="w-12 h-12 rounded-2xl bg-slate-800 flex items-center justify-center mx-auto text-slate-500">
                    <svg class="w-6 h-6" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8"><rect x="3" y="4" width="18" height="18" rx="2" ry="2"/><line x1="16" y1="2" x2="16" y2="6"/><line x1="8" y1="2" x2="8" y2="6"/><line x1="3" y1="10" x2="21" y2="10"/></svg>
                </div>
                <div class="text-xs font-bold text-white">Ushbu sana bo'yicha hech qanday o'yin topilmadi</div>
                <div class="text-[11px] text-slate-500">Boshqa sanani tanlang yoki "Barchasi" tugmasini bosing</div>
            </div>
        `;
        return;
    }

    // Guruhlangan sana bo'yicha chiroyli tartib
    let currentGroupDate = null;

    filtered.forEach(item => {
        const gameDate = item.startTime ? item.startTime.substring(0, 10) : 'Noma\'lum sana';

        if (!targetDate && gameDate !== currentGroupDate) {
            currentGroupDate = gameDate;
            const divider = document.createElement('div');
            divider.className = 'pt-2 pb-1 flex items-center space-x-2';
            divider.innerHTML = `
                <div class="h-px bg-slate-800 flex-1"></div>
                <span class="px-3 py-1 rounded-xl bg-slate-800/90 border border-slate-700/60 text-slate-200 text-[11px] font-bold flex items-center space-x-1.5 shadow-sm">
                    <svg class="w-3.5 h-3.5 text-emerald-400" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><rect x="3" y="4" width="18" height="18" rx="2"/><line x1="16" y1="2" x2="16" y2="6"/><line x1="8" y1="2" x2="8" y2="6"/><line x1="3" y1="10" x2="21" y2="10"/></svg>
                    <span>${gameDate}</span>
                </span>
                <div class="h-px bg-slate-800 flex-1"></div>
            `;
            container.appendChild(divider);
        }

        const start = item.startTime ? item.startTime.replace('T', ' ').substring(0, 16) : '';
        const end = item.endTime ? item.endTime.substring(11, 16) : '';
        const isConfirmed = item.status === 'CONFIRMED' || item.status === 'COMPLETED';
        const createdInfo = formatBookingCreatedAt(item.createdAt);

        const statusBadge = `<span class="px-2.5 py-1 rounded-xl text-[10px] font-black ${
            isConfirmed ? 'bg-emerald-500/15 text-emerald-400 border border-emerald-500/30' : 'bg-slate-800 text-slate-400 border border-slate-700/50'
        }">${getStatusLabel(item.status)}</span>`;

        const card = document.createElement('div');
        card.className = 'glass-card p-4 rounded-3xl border border-slate-700/80 shadow-xl space-y-3 relative overflow-hidden transition hover:border-slate-600';

        card.innerHTML = `
            <!-- Kartochka yuqori qismi: Owner va Bron kelgan vaqti -->
            <div class="flex items-start justify-between border-b border-slate-800/90 pb-3 gap-2">
                <div class="flex items-center space-x-3 min-w-0">
                    <div class="w-10 h-10 rounded-2xl bg-amber-500/15 border border-amber-500/30 flex items-center justify-center text-amber-400 shrink-0 shadow-sm">
                        ${VS_ICONS.briefcase}
                    </div>
                    <div class="min-w-0">
                        <h4 class="font-extrabold text-white text-sm truncate">${item.ownerName || 'Maydon egasi'} (ID: #${item.ownerId})</h4>
                        <div class="text-amber-400 font-mono text-xs font-semibold mt-0.5 flex items-center space-x-1 truncate">
                            ${VS_ICONS.phone}
                            <span>Maydon egasi tel: <b>${item.ownerPhone || 'Kiritilmagan'}</b></span>
                        </div>
                    </div>
                </div>
                <div class="flex flex-col items-end space-y-1.5 shrink-0">
                    ${statusBadge}
                    <!-- 🕒 Soat nechida info kelgani haqida xabar -->
                    <div class="text-[10px] text-slate-400 bg-slate-900/90 px-2.5 py-1 rounded-xl border border-slate-800 flex items-center space-x-1" title="Buyurtma kelgan vaqti">
                        <svg class="w-3 h-3 text-sky-400 shrink-0" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="12" cy="12" r="10"/><polyline points="12 6 12 12 16 14"/></svg>
                        <span>Kelgan: <b class="text-sky-300 font-mono">${createdInfo}</b></span>
                    </div>
                </div>
            </div>

            <!-- Kartochka ma'lumotlari -->
            <div class="p-3 bg-slate-950/70 rounded-2xl border border-slate-800/80 space-y-2.5 text-xs">
                <div class="flex justify-between items-center">
                    <span class="text-slate-400 flex items-center space-x-1.5">${VS_ICONS.stadium}<span>Stadion:</span></span>
                    <span class="font-bold text-white">${item.stadiumName || 'Stadion'}</span>
                </div>
                <div class="flex justify-between items-center">
                    <span class="text-slate-400 flex items-center space-x-1.5">${VS_ICONS.location}<span>Manzil:</span></span>
                    <span class="text-slate-300">${item.stadiumAddress || 'Manzil ko\'rsatilmagan'}</span>
                </div>
                <div class="flex justify-between items-center">
                    <span class="text-slate-400 flex items-center space-x-1.5">${VS_ICONS.clock}<span>O'yin vaqti:</span></span>
                    <span class="font-bold text-emerald-400 bg-emerald-500/10 px-2.5 py-0.5 rounded-lg border border-emerald-500/20 font-mono">${start} - ${end}</span>
                </div>

                <!-- 1) User: olib tashlanib, Login: va Tel: alohida qo'shildi -->
                <div class="border-t border-slate-800/90 pt-2 space-y-1.5">
                    <div class="flex justify-between items-center">
                        <span class="text-slate-400 flex items-center space-x-1.5 font-medium">
                            <svg class="w-3.5 h-3.5 text-emerald-400" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="12" cy="12" r="4"/><path d="M16 8v5a3 3 0 0 0 6 0v-1a10 10 0 1 0-3.92 7.94"/></svg>
                            <span>Login:</span>
                        </span>
                        <span class="font-bold text-sky-400 font-mono">@${item.clientUsername || (item.clientName ? item.clientName.toLowerCase().replace(/\s+/g, '_') : 'user')}</span>
                    </div>
                    <div class="flex justify-between items-center">
                        <span class="text-slate-400 flex items-center space-x-1.5 font-medium">
                            ${VS_ICONS.phone}
                            <span>Tel:</span>
                        </span>
                        <span class="font-bold text-white font-mono">${item.clientPhone || 'Kiritilmagan'}</span>
                    </div>
                </div>

                <div class="flex justify-between items-center border-t border-slate-800/90 pt-2">
                    <span class="text-slate-400 flex items-center space-x-1.5">${VS_ICONS.card}<span>Zaklad summasi:</span></span>
                    <span class="font-black text-emerald-400 text-sm">${Number(item.depositAmount || 0).toLocaleString()} so'm</span>
                </div>
            </div>
        `;
        container.appendChild(card);
    });
}

async function loadAdminPanel() {
    loadAdminStats();
    switchAdminSubTab('payouts');
}

let currentPlatformCommissionStats = {
    total: 0,
    withdrawn: 0,
    available: 0
};

async function loadAdminStats() {
    try {
        const res = await fetch('/api/v1/admin/stats', { headers: getAuthHeaders() });
        if (res.ok) {
            const stats = await res.json();
            const stadiumsEl = document.getElementById('admin-stat-stadiums');
            if (stadiumsEl) stadiumsEl.innerText = stats.totalStadiums || 0;

            const totalComm = Number(stats.totalPlatformCommission || 0);
            const withdrawnComm = Number(stats.withdrawnCommission || 0);
            const availComm = Number(stats.availableCommission != null ? stats.availableCommission : (totalComm - withdrawnComm));

            currentPlatformCommissionStats = {
                total: totalComm,
                withdrawn: withdrawnComm,
                available: availComm
            };

            const availEl = document.getElementById('admin-stat-commission-available');
            const totalEl = document.getElementById('admin-stat-commission-total');
            const withEl = document.getElementById('admin-stat-commission-withdrawn');

            if (availEl) availEl.innerText = `${availComm.toLocaleString()} so'm`;
            if (totalEl) totalEl.innerText = `${totalComm.toLocaleString()} so'm`;
            if (withEl) withEl.innerText = `${withdrawnComm.toLocaleString()} so'm`;
        }
    } catch (e) {
        console.error("Admin stats error:", e);
    }
}

function openPlatformCommissionModal() {
    const modal = document.getElementById('admin-commission-withdraw-modal');
    if (!modal) return;
    const availEl = document.getElementById('admin-commission-modal-available');
    if (availEl) availEl.innerText = `${currentPlatformCommissionStats.available.toLocaleString()} so'm`;
    document.getElementById('admin-commission-withdraw-amount').value = '';
    document.getElementById('admin-commission-withdraw-note').value = '';
    modal.classList.remove('hidden');
}

function closePlatformCommissionModal() {
    const modal = document.getElementById('admin-commission-withdraw-modal');
    if (modal) modal.classList.add('hidden');
}

async function submitPlatformCommissionWithdraw() {
    const amountVal = document.getElementById('admin-commission-withdraw-amount').value;
    const noteVal = document.getElementById('admin-commission-withdraw-note').value;
    const amount = Number(amountVal);

    if (!amount || amount <= 0) {
        showToast("Summani to'g'ri kiriting", "error");
        return;
    }
    if (amount > currentPlatformCommissionStats.available) {
        showToast(`Mavjud qoldiq yetarli emas. Qoldiq: ${currentPlatformCommissionStats.available.toLocaleString()} so'm`, "error");
        return;
    }

    try {
        const res = await fetch('/api/v1/admin/commission/withdraw', {
            method: 'POST',
            headers: {
                ...getAuthHeaders(),
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({
                amount: amount,
                note: noteVal || 'Platforma komissiyasidan yechib olindi'
            })
        });
        const data = await res.json();
        if (res.ok && data.success) {
            showToast("Komissiya muvaffaqiyatli yechib olindi!", "success");
            closePlatformCommissionModal();
            await loadAdminStats();
        } else {
            showToast(data.message || "Pul yechishda xatolik yuz berdi", "error");
        }
    } catch (e) {
        showToast("Server bilan bog'lanishda xatolik", "error");
    }
}

async function loadAdminPayouts() {
    const container = document.getElementById('admin-payouts-list');
    container.innerHTML = '<div class="text-center py-6 text-slate-500 text-xs animate-pulse">So\'rovlar yuklanmoqda...</div>';

    try {
        const res = await fetch('/api/v1/admin/payouts', { headers: getAuthHeaders() });
        if (res.ok) {
            const payouts = await res.json();
            container.innerHTML = '';

            if (!payouts || payouts.length === 0) {
                container.innerHTML = '<div class="text-center py-6 text-slate-500 text-xs bg-slate-900/60 rounded-2xl">Hech qanday payout so\'rovi yo\'q.</div>';
                return;
            }

            payouts.reverse().forEach(p => {
                const item = document.createElement('div');
                item.className = 'p-3.5 bg-slate-900/90 border border-slate-700/80 rounded-2xl space-y-2 text-xs shadow-lg';

                const isPending = p.status === 'PENDING';
                const isApproved = p.status === 'APPROVED';

                item.innerHTML = `
                    <div class="flex justify-between items-start">
                        <div>
                            <span class="font-extrabold text-white text-sm">So'rov #${p.id} (Owner #${p.ownerId})</span>
                            <div class="text-emerald-400 font-bold text-xs mt-0.5">${Number(p.amount).toLocaleString()} so'm</div>
                            <div class="text-[11px] text-slate-400 font-mono mt-0.5">Karta: ${p.cardNumber}</div>
                        </div>
                        <span class="px-2 py-0.5 rounded-lg text-[10px] font-bold ${isApproved ? 'bg-emerald-500/10 text-emerald-400 border border-emerald-500/20' : (isPending ? 'bg-amber-500/10 text-amber-400 border border-amber-500/20' : 'bg-rose-500/10 text-rose-400')}">
                            ${p.status}
                        </span>
                    </div>
                    ${isPending ? `
                    <div class="flex justify-end space-x-2 pt-2 border-t border-slate-800">
                        <button onclick="approveAdminPayout(${p.id})" class="px-3 py-1.5 bg-emerald-500 hover:bg-emerald-600 text-slate-950 font-bold rounded-xl text-xs transition">
                            ✅ To'landi (Tasdiqlash)
                        </button>
                        <button onclick="rejectAdminPayout(${p.id})" class="px-2.5 py-1.5 bg-rose-500/10 hover:bg-rose-500/20 text-rose-400 border border-rose-500/30 font-semibold rounded-xl text-xs transition">
                            Rad etish
                        </button>
                    </div>` : ''}
                `;
                container.appendChild(item);
            });
        }
    } catch (e) {
        container.innerHTML = '<div class="text-center py-6 text-red-400 text-xs">Payout so\'rovlarini yuklashda xatolik.</div>';
    }
}

async function approveAdminPayout(payoutId) {
    if (!confirm("Bank ilovasi orqali to'lov amalga oshirilganini va 'To'landi' deb belgilashni tasdiqlaysizmi?")) return;

    try {
        const res = await fetch(`/api/v1/admin/payouts/${payoutId}/approve`, {
            method: 'POST',
            headers: getAuthHeaders()
        });
        if (res.ok) {
            alert("✅ Payout so'rovi muvaffaqiyatli tasdiqlandi!");
            loadAdminPayouts();
            loadAdminStats();
        }
    } catch (e) {
        alert("Xatolik!");
    }
}

async function rejectAdminPayout(payoutId) {
    if (!confirm("So'rovni rad etib, mablag'ni Owner balansiga qaytarmoqchimisiz?")) return;

    try {
        const res = await fetch(`/api/v1/admin/payouts/${payoutId}/reject`, {
            method: 'POST',
            headers: getAuthHeaders()
        });
        if (res.ok) {
            alert("So'rov rad etildi va pul egasining balansiga qaytarildi.");
            loadAdminPayouts();
        }
    } catch (e) {
        alert("Xatolik!");
    }
}

async function loadAdminStadiums() {
    const container = document.getElementById('admin-stadiums-list');
    container.innerHTML = '<div class="text-center py-6 text-slate-500 text-xs animate-pulse">Stadionlar yuklanmoqda...</div>';

    try {
        const res = await fetch('/api/v1/admin/stadiums', { headers: getAuthHeaders() });
        if (res.ok) {
            const stadiums = await res.json();
            container.innerHTML = '';

            stadiums.forEach(s => {
                const item = document.createElement('div');
                item.className = 'p-3.5 bg-slate-950/80 border border-slate-700/80 rounded-2xl flex justify-between items-center text-xs shadow-md';
                item.innerHTML = `
                    <div class="min-w-0 pr-2">
                        <h5 class="font-extrabold text-white text-sm truncate flex items-center space-x-1.5">
                            ${VS_ICONS.stadium}
                            <span class="truncate">${s.name}</span>
                        </h5>
                        <p class="text-[11px] text-slate-400 truncate mt-0.5">Owner ID: #${s.ownerId} | ${s.address}</p>
                    </div>
                    <button onclick="toggleStadiumActiveStatus(${s.id}, ${!s.isActive})" class="px-3.5 py-2 rounded-xl font-bold text-xs transition shrink-0 btn-press ${s.isActive ? 'bg-rose-500/10 text-rose-400 border border-rose-500/30 hover:bg-rose-500/20' : 'bg-emerald-500 hover:bg-emerald-400 text-slate-950'}">
                        ${s.isActive ? 'Nofaol qilish' : 'Tasdiqlash (Aktiv)'}
                    </button>
                `;
                container.appendChild(item);
            });
        }
    } catch (e) {
        container.innerHTML = '<div class="text-center py-6 text-red-400 text-xs">Yuklashda xatolik.</div>';
    }
}

async function toggleStadiumActiveStatus(stadiumId, active) {
    try {
        const res = await fetch(`/api/v1/admin/stadiums/${stadiumId}/activate?active=${active}`, {
            method: 'POST',
            headers: getAuthHeaders()
        });
        if (res.ok) {
            loadAdminStadiums();
            loadAdminStats();
        }
    } catch (e) {
        alert("Xatolik!");
    }
}

async function loadAdminStadiumsForSlots() {
    const select = document.getElementById('admin-slot-stadium-select');
    const dateInput = document.getElementById('admin-slot-date');
    if (dateInput) dateInput.value = getTodayDateString();

    try {
        const res = await fetch('/api/v1/admin/stadiums', { headers: getAuthHeaders() });
        if (res.ok) {
            const stadiums = await res.json();
            select.innerHTML = '';
            stadiums.forEach(s => {
                const opt = document.createElement('option');
                opt.value = s.id;
                opt.innerText = `${s.name} (#${s.id})`;
                select.appendChild(opt);
            });
        }
    } catch (e) {
        console.error(e);
    }
}

async function createDailySlots() {
    const stadiumId = document.getElementById('admin-slot-stadium-select').value;
    const date = document.getElementById('admin-slot-date').value;
    const startHour = document.getElementById('admin-slot-start').value;
    const endHour = document.getElementById('admin-slot-end').value;

    if (!stadiumId || !date) {
        alert("Stadion va sanani tanlang!");
        return;
    }

    try {
        const res = await fetch(`/api/v1/admin/stadiums/${stadiumId}/generate-slots?date=${date}&startHour=${startHour}&endHour=${endHour}`, {
            method: 'POST',
            headers: getAuthHeaders()
        });

        if (res.ok) {
            const msg = await res.text();
            alert("✅ " + msg);
        } else {
            alert("Slotlarni ochishda xatolik yuz berdi!");
        }
    } catch (e) {
        alert("Server bilan aloqa yo'q!");
    }
}

function getTodayDateString() {
    const now = new Date();
    const formatter = new Intl.DateTimeFormat('en-CA', {
        timeZone: 'Asia/Tashkent',
        year: 'numeric',
        month: '2-digit',
        day: '2-digit'
    });
    return formatter.format(now); // YYYY-MM-DD
}