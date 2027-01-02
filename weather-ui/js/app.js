// Weather App - JavaScript
// Multi-page SPA (Home / Weather / Cities / Alerts / Profile)

// API Configuration
const USER_SERVICE = 'http://localhost:8081';
const WEATHER_SERVICE = 'http://localhost:8082';
const ALERT_SERVICE = 'http://localhost:8083';

// Global State
let authToken = localStorage.getItem('authToken');
let currentUser = JSON.parse(localStorage.getItem('currentUser') || '{}');

// Slider State
let currentSlide = 0;
let slideTimer = null;

// ===================================
// Init
// ===================================
document.addEventListener('DOMContentLoaded', () => {
    initSlider();
    initNavigation();
    initAuth();
    initWeatherActions();
    initAlertActions();
    updateAuthUI();

    // Refresh/websayt yeniden acilanda son sehifeni bərpa et
    restoreLastPage();
});

// ===================================
// Navigation (SPA Pages)
// ===================================
function showPage(page) {
    document.querySelectorAll('.page').forEach(p => p.classList.remove('active'));
    const target = document.getElementById(page + 'Page');
    if (target) target.classList.add('active');

    document.querySelectorAll('.nav-link').forEach(l => {
        l.classList.toggle('active', l.dataset.page === page);
    });

    window.scrollTo({ top: 0, behavior: 'smooth' });

    // URL hash-i yenile ki, refresh/birbaşa link ile sehife qorunsun
    if (('#' + page) !== window.location.hash) {
        history.replaceState(null, '', '#' + page);
    }
    // Son acilan sehifeni yadda saxla
    localStorage.setItem('currentPage', page);

    // Protected pages -> login required
    if (['weather', 'cities', 'alerts', 'profile'].includes(page)) {
        if (!authToken) {
            showToast('Bu səhifə üçün daxil olmalısınız', 'warning');
            openAuthModal('login');
            return;
        }
    }

    if (page === 'cities') loadSavedCities();
    if (page === 'alerts') { loadAlertRules(); loadAlertLogs(); }
    if (page === 'profile') loadProfile();
}

function restoreLastPage() {
    const validPages = ['home', 'weather', 'cities', 'alerts', 'about', 'profile'];
    const fromHash = window.location.hash.replace('#', '');
    const fromStorage = localStorage.getItem('currentPage');
    let page = validPages.includes(fromHash) ? fromHash
        : (validPages.includes(fromStorage) ? fromStorage : 'home');
    showPage(page);
}

window.showPage = showPage;

function scrollToWeather() {
    showPage('weather');
}

function initNavigation() {
    document.querySelectorAll('.nav-link').forEach(link => {
        link.addEventListener('click', (e) => {
            e.preventDefault();
            showPage(link.dataset.page);
        });
    });

    // Profile dropdown
    const profileBtn = document.getElementById('profileBtn');
    const dropdown = document.getElementById('profileDropdown');
    if (profileBtn && dropdown) {
        profileBtn.addEventListener('click', (e) => {
            e.stopPropagation();
            dropdown.classList.toggle('open');
        });
        document.addEventListener('click', () => dropdown.classList.remove('open'));
    }

    document.getElementById('myProfileBtn').addEventListener('click', (e) => {
        e.preventDefault();
        showPage('profile');
    });

    // Mobile menu
    const mobileBtn = document.getElementById('mobileMenuBtn');
    const navMenu = document.getElementById('navMenu');
    if (mobileBtn) {
        mobileBtn.addEventListener('click', () => navMenu.classList.toggle('mobile-open'));
    }
}

// ===================================
// Slider
// ===================================
function initSlider() {
    const slides = document.querySelectorAll('.slide');
    const dotsContainer = document.querySelector('.slider-dots');

    slides.forEach((_, i) => {
        const dot = document.createElement('span');
        dot.classList.add('dot');
        if (i === 0) dot.classList.add('active');
        dot.addEventListener('click', () => goToSlide(i));
        dotsContainer.appendChild(dot);
    });

    startSlideTimer();
}

function goToSlide(index) {
    const slides = document.querySelectorAll('.slide');
    const dots = document.querySelectorAll('.dot');
    if (!slides.length) return;

    currentSlide = (index + slides.length) % slides.length;
    slides.forEach((s, i) => s.classList.toggle('active', i === currentSlide));
    dots.forEach((d, i) => d.classList.toggle('active', i === currentSlide));
    startSlideTimer();
}

function changeSlide(direction) {
    goToSlide(currentSlide + direction);
}
window.changeSlide = changeSlide;

function startSlideTimer() {
    clearInterval(slideTimer);
    slideTimer = setInterval(() => goToSlide(currentSlide + 1), 6000);
}

// ===================================
// Auth
// ===================================
function initAuth() {
    document.getElementById('showLoginBtn').addEventListener('click', () => openAuthModal('login'));
    document.getElementById('showRegisterBtn').addEventListener('click', () => openAuthModal('register'));
    document.getElementById('ctaRegisterBtn').addEventListener('click', () => openAuthModal('register'));
    document.getElementById('logoutBtn').addEventListener('click', (e) => { e.preventDefault(); handleLogout(); });

    document.querySelectorAll('.close-modal, .close').forEach(el => {
        el.addEventListener('click', () => closeAllModals());
    });

    document.querySelectorAll('.switch-link').forEach(link => {
        link.addEventListener('click', (e) => {
            e.preventDefault();
            switchAuthForm(link.dataset.target);
        });
    });

    document.getElementById('loginFormElement').addEventListener('submit', handleLogin);
    document.getElementById('registerFormElement').addEventListener('submit', handleRegister);
}

function openAuthModal(form) {
    document.getElementById('authModal').style.display = 'block';
    switchAuthForm(form || 'login');
}

function switchAuthForm(target) {
    document.getElementById('loginForm').classList.toggle('active', target === 'login');
    document.getElementById('registerForm').classList.toggle('active', target === 'register');
}

function closeAllModals() {
    document.getElementById('authModal').style.display = 'none';
    document.getElementById('alertModal').style.display = 'none';
}

async function handleLogin(e) {
    e.preventDefault();
    showLoading();
    try {
        const response = await fetch(`${USER_SERVICE}/api/v1/auth/login`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({
                username: document.getElementById('loginUsername').value,
                password: document.getElementById('loginPassword').value
            })
        });
        const data = await response.json();
        if (!response.ok) throw new Error(data.message || 'Login uğursuz');

        authToken = data.token;
        currentUser = { username: data.username, email: data.email };
        localStorage.setItem('authToken', authToken);
        localStorage.setItem('currentUser', JSON.stringify(currentUser));

        closeAllModals();
        updateAuthUI();
        showToast('Xoş gəldiniz, ' + data.username + '!', 'success');
        showPage('weather');
    } catch (error) {
        showToast(error.message, 'error');
    } finally {
        hideLoading();
    }
}

async function handleRegister(e) {
    e.preventDefault();
    showLoading();
    try {
        const response = await fetch(`${USER_SERVICE}/api/v1/auth/register`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({
                fullName: document.getElementById('registerFullName').value,
                email: document.getElementById('registerEmail').value,
                username: document.getElementById('registerUsername').value,
                password: document.getElementById('registerPassword').value
            })
        });
        const data = await response.json();
        if (!response.ok) throw new Error(data.message || 'Qeydiyyat uğursuz');

        authToken = data.token;
        currentUser = { username: data.username, email: data.email };
        localStorage.setItem('authToken', authToken);
        localStorage.setItem('currentUser', JSON.stringify(currentUser));

        closeAllModals();
        updateAuthUI();
        showToast('Qeydiyyat uğurlu! Xoş gəldiniz!', 'success');
        showPage('weather');
    } catch (error) {
        showToast(error.message, 'error');
    } finally {
        hideLoading();
    }
}

function handleLogout() {
    authToken = null;
    currentUser = {};
    localStorage.removeItem('authToken');
    localStorage.removeItem('currentUser');
    localStorage.removeItem('currentPage'); // cixisda son sehife yaddaşını da sil
    document.getElementById('profileDropdown').classList.remove('open');
    updateAuthUI();
    showToast('Çıxış edildi', 'success');
    showPage('home');
}

function updateAuthUI() {
    const logged = !!authToken;
    document.getElementById('authButtons').style.display = logged ? 'none' : 'flex';
    document.getElementById('userProfile').style.display = logged ? 'block' : 'none';
    if (logged) {
        document.getElementById('profileUsername').textContent = currentUser.username || 'user';
    }
}

// ===================================
// Weather
// ===================================
function initWeatherActions() {
    document.getElementById('searchBtn').addEventListener('click', searchWeather);
    document.getElementById('citySearch').addEventListener('keypress', (e) => {
        if (e.key === 'Enter') searchWeather();
    });
}

async function searchWeather() {
    const city = document.getElementById('citySearch').value.trim();
    if (!city) { showToast('Şəhər adı daxil edin', 'warning'); return; }
    if (!authToken) { openAuthModal('login'); return; }

    showLoading();
    try {
        const response = await fetch(`${WEATHER_SERVICE}/api/v1/weather?city=${encodeURIComponent(city)}`, {
            headers: { 'Authorization': `Bearer ${authToken}` }
        });
        const data = await response.json();
        if (!response.ok) throw new Error(data.message || 'Hava məlumatı alınamadı');
        renderWeatherCard(data);
    } catch (error) {
        showToast(error.message, 'error');
    } finally {
        hideLoading();
    }
}

// Hava veziyyetine gore effekt tipini mueyyenlesdir
function weatherTypeOf(description) {
    const d = (description || '').toLowerCase();
    if (/yağış|rain|drizzle|əfsus|shower/.test(d)) return 'rain';
    if (/fırtına|ildırım|thunder|storm|lightning/.test(d)) return 'storm';
    if (/qar|snow/.test(d)) return 'snow';
    if (/bulud|cloud|bulanıq|mist|duman|fog|haze/.test(d)) return 'cloud';
    return 'sun';
}

// Effekt tipine gore ikon klassi
function weatherIconFor(type) {
    return { rain: 'fa-cloud-rain', storm: 'fa-bolt', snow: 'fa-snowflake', cloud: 'fa-cloud', sun: 'fa-sun' }[type] || 'fa-sun';
}

// Karte ve esas hava kartina elave olunan animasiya layi (damci/qar/bulud/ildirim/ulek/yulduz)
function weatherFxMarkup(type) {
    if (type === 'rain' || type === 'storm') {
        let drops = '';
        const n = type === 'storm' ? 24 : 18;
        for (let i = 0; i < n; i++) {
            const x = (i * 37) % 96 + 2;
            const d = ((i * 13) % 7) / 7;
            const t = 0.7 + ((i * 29) % 50) / 100;
            drops += `<span class="drop" style="--x:${x}%;--d:${d.toFixed(2)}s;--t:${t.toFixed(2)}s"></span>`;
        }
        const flash = type === 'storm' ? '<span class="flash"></span>' : '';
        return drops + flash;
    }
    if (type === 'snow') {
        let flakes = '';
        for (let i = 0; i < 14; i++) {
            const x = (i * 43) % 94 + 3;
            const d = ((i * 11) % 6) / 6;
            const t = 3 + ((i * 17) % 40) / 10;
            flakes += `<span class="flake" style="--x:${x}%;--d:${d.toFixed(2)}s;--t:${t.toFixed(2)}s"></span>`;
        }
        return flakes;
    }
    if (type === 'cloud') {
        return '<span class="cfx c1"></span><span class="cfx c2"></span>';
    }
    if (type === 'sun') {
        return '<span class="sun-glow"></span><i class="fas fa-sun sun-spin"></i>';
    }
    return '';
}
window.weatherTypeOf = weatherTypeOf;

function renderWeatherCard(data) {
    const type = weatherTypeOf(data.description);
    const icon = weatherIconFor(type);
    const container = document.getElementById('weatherDisplay');
    container.style.display = 'block';
    container.innerHTML = `
        <div class="weather-card main-weather wx-${type}">
            <div class="fx">${weatherFxMarkup(type)}</div>
            <div class="weather-header">
                <h2>${data.cityName}${data.countryCode ? ', ' + data.countryCode : ''}</h2>
                <p>${new Date().toLocaleDateString('az-AZ', { weekday: 'long', year: 'numeric', month: 'long', day: 'numeric' })}</p>
            </div>
            <div class="weather-body">
                <div class="weather-temp">
                    <i class="fas ${icon} weather-icon-main"></i>
                    <span>${Math.round(data.temperature)}</span>°C
                </div>
                <div class="weather-desc">
                    <p>${data.description || '-'}</p>
                </div>
            </div>
            <div class="weather-details">
                <div class="detail-item">
                    <i class="fas fa-thermometer-half"></i>
                    <span>Hiss Olunur</span>
                    <strong>${Math.round(data.feelsLike ?? 0)}</strong>°C
                </div>
                <div class="detail-item">
                    <i class="fas fa-tint"></i>
                    <span>Rütubət</span>
                    <strong>${data.humidity ?? '-'}</strong>%
                </div>
                <div class="detail-item">
                    <i class="fas fa-wind"></i>
                    <span>Külək</span>
                    <strong>${data.windSpeed ?? '-'}</strong> m/s
                </div>
                <div class="detail-item">
                    <i class="fas fa-database"></i>
                    <span>Mənbə</span>
                    <strong>${data.fromCache ? 'Cache' : 'API'}</strong>
                </div>
            </div>
            <div class="weather-actions">
                <button class="btn btn-warning" onclick="openAlertModalForCity('${data.cityName}')">
                    <i class="fas fa-bell"></i> Bu şəhər üçün xəbərdarlıq yarat
                </button>
            </div>
        </div>
    `;
    loadWeatherHistory(data.cityName);
    loadForecast(data.cityName);
}

async function loadForecast(cityName) {
    const section = document.getElementById('forecastSection');
    const grid = document.getElementById('forecastDays');
    try {
        const response = await fetch(`${WEATHER_SERVICE}/api/v1/weather/forecast?city=${encodeURIComponent(cityName)}`, {
            headers: { 'Authorization': `Bearer ${authToken}` }
        });
        const forecast = await response.json();
        if (!response.ok || !forecast.days || forecast.days.length === 0) {
            section.style.display = 'none';
            return;
        }
        section.style.display = 'block';
        grid.innerHTML = forecast.days.map(d => {
            const type = weatherTypeOf(d.description);
            const icon = weatherIconFor(type);
            const dayName = d.date
                ? new Date(d.date).toLocaleDateString('az-AZ', { weekday: 'short', day: 'numeric', month: 'short' })
                : '';
            return `
                <div class="forecast-day wx-${type}">
                    <div class="fx">${weatherFxMarkup(type)}</div>
                    <div class="f-day">${dayName}</div>
                    <i class="fas ${icon} f-icon"></i>
                    <div class="f-desc">${d.description || ''}</div>
                    <div class="f-temps">
                        <span class="f-max">${Math.round(d.tempMax ?? 0)}°</span>
                        <span class="f-min">${Math.round(d.tempMin ?? 0)}°</span>
                    </div>
                    <div class="f-meta">
                        <span><i class="fas fa-tint"></i> ${d.humidity ?? '-'}%</span>
                        <span><i class="fas fa-wind"></i> ${d.windSpeed ?? '-'} m/s</span>
                    </div>
                </div>
            `;
        }).join('');
    } catch {
        section.style.display = 'none';
    }
}

async function loadWeatherHistory(cityName) {
    const section = document.getElementById('weatherHistorySection');
    const list = document.getElementById('weatherHistoryList');
    try {
        const url = cityName
            ? `${WEATHER_SERVICE}/api/v1/weather/history?city=${encodeURIComponent(cityName)}&limit=10`
            : `${WEATHER_SERVICE}/api/v1/weather/history?limit=10`;
        const response = await fetch(url, {
            headers: { 'Authorization': `Bearer ${authToken}` }
        });
        const snapshots = await response.json();
        if (!Array.isArray(snapshots) || snapshots.length === 0) {
            section.style.display = 'none';
            return;
        }
        section.style.display = 'block';
        list.innerHTML = snapshots.map(s => `
            <div class="log-item">
                <div class="log-icon"><i class="fas fa-temperature-low"></i></div>
                <div class="log-content">
                    <h4>${s.cityName}: ${Math.round(s.temperature)}°C — ${s.description || ''}</h4>
                    <p>Rütubət: ${s.humidity ?? '-'}% | Külək: ${s.windSpeed ?? '-'} m/s | Hiss: ${Math.round(s.feelsLike ?? 0)}°C</p>
                </div>
                <div class="log-time">${s.fetchedAt ? new Date(s.fetchedAt).toLocaleString('az-AZ') : ''}</div>
            </div>
        `).join('');
    } catch {
        section.style.display = 'none';
    }
}

async function getWeatherForCity(cityName) {
    try {
        const response = await fetch(`${WEATHER_SERVICE}/api/v1/weather?city=${encodeURIComponent(cityName)}`, {
            headers: { 'Authorization': `Bearer ${authToken}` }
        });
        if (!response.ok) return null;
        return await response.json();
    } catch { return null; }
}

async function loadSavedCities() {
    const list = document.getElementById('citiesList');
    try {
        const response = await fetch(`${WEATHER_SERVICE}/api/v1/cities`, {
            headers: { 'Authorization': `Bearer ${authToken}` }
        });
        const cities = await response.json();

        if (!Array.isArray(cities) || cities.length === 0) {
            list.innerHTML = '<p class="empty-state">Hələ şəhər əlavə edilməyib. "Hava" səhifəsindən şəhər axtarıb saxlayın.</p>';
            return;
        }

        list.innerHTML = '';
        for (const city of cities) {
            const w = await getWeatherForCity(city.cityName);
            const type = weatherTypeOf(w ? w.description : '');
            const icon = weatherIconFor(type);
            const div = document.createElement('div');
            div.className = `city-card wx-${type}`;
            div.innerHTML = `
                <div class="fx">${weatherFxMarkup(type)}</div>
                <button class="delete-btn" onclick="deleteCity(${city.id})"><i class="fas fa-times"></i></button>
                <div class="city-top">
                    <i class="fas ${icon} city-wicon"></i>
                    <h3>${city.cityName}</h3>
                </div>
                ${w ? `
                    <div class="city-temp">${Math.round(w.temperature)}°C</div>
                    <div class="city-desc">${w.description || ''}</div>
                    <div class="city-meta">
                        <span><i class="fas fa-tint"></i> ${w.humidity ?? '-'}%</span>
                        <span><i class="fas fa-wind"></i> ${w.windSpeed ?? '-'} m/s</span>
                        <span><i class="fas fa-thermometer-half"></i> ${Math.round(w.feelsLike ?? 0)}°C</span>
                    </div>
                    <button class="btn btn-white btn-sm" onclick="viewCityDetails('${city.cityName}')">
                        <i class="fas fa-eye"></i> Detallar
                    </button>
                ` : '<div class="city-desc">Məlumat yoxdur</div>'}
            `;
            list.appendChild(div);
        }
    } catch (error) {
        list.innerHTML = '<p class="empty-state">Şəhərlər yüklənə bilmədi</p>';
    }
}

async function deleteCity(id) {
    if (!confirm('Şəhəri silmək istədiyinizdən əminsiniz?')) return;
    showLoading();
    try {
        const response = await fetch(`${WEATHER_SERVICE}/api/v1/cities/${id}`, {
            method: 'DELETE',
            headers: { 'Authorization': `Bearer ${authToken}` }
        });
        if (!response.ok) throw new Error('Şəhər silinə bilmədi');
        showToast('Şəhər silindi', 'success');
        loadSavedCities();
    } catch (error) {
        showToast(error.message, 'error');
    } finally {
        hideLoading();
    }
}
window.deleteCity = deleteCity;

function viewCityDetails(cityName) {
    showPage('weather');
    document.getElementById('citySearch').value = cityName;
    searchWeather();
}
window.viewCityDetails = viewCityDetails;

// ===================================
// Alerts
// ===================================
function initAlertActions() {
    document.getElementById('showAlertModal').addEventListener('click', () => openAlertModalForCity(''));
    document.getElementById('alertForm').addEventListener('submit', handleCreateAlert);
    window.addEventListener('click', (e) => {
        const alertModal = document.getElementById('alertModal');
        if (e.target === alertModal) closeAllModals();
        const authModal = document.getElementById('authModal');
        if (e.target === authModal) closeAllModals();
    });
}

function openAlertModalForCity(cityName) {
    document.getElementById('alertModal').style.display = 'block';
    populateCitySelect(cityName || '');
}
window.openAlertModalForCity = openAlertModalForCity;

/**
 * Modal acilanda sheher sahesini hazirlayir:
 * - bazadaki saxlanmis sheherlerle <select> doldurur
 * - sheher secilib gelibse (hava kartindan) hemin sheheri secir,
 *   listde yoxdusa ona xususi option elave edir
 * - baza bos/xeta vershe serbest metn inputuna qayidir
 */
async function populateCitySelect(preselect) {
    const wrap = document.getElementById('alertCity');
    if (!wrap) return;

    const makeSelect = () => {
        if (document.getElementById('alertCity') &&
            document.getElementById('alertCity').tagName === 'SELECT') {
            return document.getElementById('alertCity');
        }
        const select = document.createElement('select');
        select.id = 'alertCity';
        select.required = true;
        document.getElementById('alertCity').replaceWith(select);
        return select;
    };

    const makeInput = (value) => {
        const input = document.createElement('input');
        input.type = 'text';
        input.id = 'alertCity';
        input.required = true;
        input.placeholder = 'Baku';
        input.value = value || '';
        document.getElementById('alertCity').replaceWith(input);
        return input;
    };

    try {
        const response = await fetch(`${WEATHER_SERVICE}/api/v1/cities`, {
            headers: { 'Authorization': `Bearer ${authToken}` }
        });
        const cities = await response.json();

        if (!Array.isArray(cities) || cities.length === 0) {
            makeInput(preselect);
            showToast('Saxlanmış şəhər yoxdur — adını əl ilə yazın', 'warning');
            return;
        }

        const select = makeSelect();
        select.innerHTML = '<option value="">Şəhər seçin...</option>' +
            cities.map(c =>
                `<option value="${c.cityName}">${c.cityName}${c.countryCode ? ' (' + c.countryCode + ')' : ''}</option>`
            ).join('');

        if (preselect) {
            if (![...select.options].some(o => o.value === preselect)) {
                select.insertAdjacentHTML('beforeend',
                    `<option value="${preselect}">${preselect}</option>`);
            }
            select.value = preselect;
        }
    } catch (error) {
        makeInput(preselect);
        showToast('Şəhərlər yüklənə bilmədi — adını əl ilə yazın', 'warning');
    }
}

async function handleCreateAlert(e) {
    e.preventDefault();
    const cityField = document.getElementById('alertCity');
    const cityName = cityField ? cityField.value.trim() : '';
    if (!cityName) { showToast('Şəhər seçin', 'warning'); return; }
    showLoading();
    try {
        const response = await fetch(`${ALERT_SERVICE}/api/v1/alert-rules`, {
            method: 'POST',
            headers: {
                'Authorization': `Bearer ${authToken}`,
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({
                cityName: cityName,
                conditionType: document.getElementById('alertCondition').value,
                thresholdValue: parseFloat(document.getElementById('alertThreshold').value),
                active: document.getElementById('alertActive').checked
            })
        });
        if (!response.ok) throw new Error('Xəbərdarlıq yaradıla bilmədi');
        showToast('Xəbərdarlıq qaydası yaradıldı!', 'success');
        closeAllModals();
        document.getElementById('alertForm').reset();
        loadAlertRules();
    } catch (error) {
        showToast(error.message, 'error');
    } finally {
        hideLoading();
    }
}

function conditionMeta(condition) {
    const map = {
        'TEMPERATURE_ABOVE': { icon: 'fa-temperature-arrow-up', label: 'Temperatur ↑', unit: '°C', cls: 'cond-hot' },
        'TEMPERATURE_BELOW': { icon: 'fa-temperature-arrow-down', label: 'Temperatur ↓', unit: '°C', cls: 'cond-cold' },
        'HUMIDITY_ABOVE':    { icon: 'fa-droplet', label: 'Rütubət ↑', unit: '%', cls: 'cond-humid' },
        'HUMIDITY_BELOW':    { icon: 'fa-droplet-slash', label: 'Rütubət ↓', unit: '%', cls: 'cond-dry' },
        'WIND_SPEED_ABOVE':  { icon: 'fa-wind', label: 'Külək ↑', unit: ' m/s', cls: 'cond-wind' },
        'RAIN_DETECTED':     { icon: 'fa-cloud-rain', label: 'Yağış', unit: '', cls: 'cond-rain' }
    };
    return map[condition] || { icon: 'fa-bell', label: condition, unit: '', cls: '' };
}

async function loadAlertRules() {
    const list = document.getElementById('alertsList');
    try {
        const response = await fetch(`${ALERT_SERVICE}/api/v1/alert-rules`, {
            headers: { 'Authorization': `Bearer ${authToken}` }
        });
        const alerts = await response.json();

        if (!Array.isArray(alerts) || alerts.length === 0) {
            list.innerHTML = '<p class="empty-state">Hələ xəbərdarlıq qaydası yoxdur — “Yeni Qayda” ilə ilk qaydanı yaradın</p>';
            return;
        }

        list.innerHTML = alerts.map(a => {
            const meta = conditionMeta(a.conditionType);
            const active = !!a.active;
            return `
                <div class="rule-card ${active ? '' : 'paused'} ${meta.cls}">
                    <div class="rule-top">
                        <span class="cond-chip"><i class="fas ${meta.icon}"></i> ${meta.label}</span>
                        <span class="status-badge ${active ? 'on' : 'off'}">
                            <i class="fas ${active ? 'fa-circle-check' : 'fa-circle-pause'}"></i>
                            ${active ? 'Aktiv' : 'Dayandırılıb'}
                        </span>
                    </div>
                    <div class="rule-city"><i class="fas fa-location-dot"></i> ${a.cityName}</div>
                    <div class="rule-threshold">
                        ${meta.label.includes('Yağış')
                            ? 'Şərt: yağış aşkarlanarsa'
                            : `Hədd: <strong>${a.thresholdValue}${meta.unit}</strong>`}
                    </div>
                    <div class="rule-actions">
                        <button class="btn btn-sm ${active ? 'btn-outline' : 'btn-success'}"
                                onclick='toggleRule(${JSON.stringify({ id: a.id, cityName: a.cityName, conditionType: a.conditionType, thresholdValue: a.thresholdValue, active: active })})'>
                            <i class="fas ${active ? 'fa-pause' : 'fa-play'}"></i>
                            ${active ? 'Dayandır' : 'Aktivləşdir'}
                        </button>
                        <button class="btn btn-sm btn-danger" onclick="deleteAlert(${a.id})">
                            <i class="fas fa-trash"></i> Sil
                        </button>
                    </div>
                </div>
            `;
        }).join('');
    } catch (error) {
        list.innerHTML = '<p class="empty-state">Xəbərdarlıqlar yüklənə bilmədi</p>';
    }
}

async function toggleRule(rule) {
    showLoading();
    try {
        const response = await fetch(`${ALERT_SERVICE}/api/v1/alert-rules/${rule.id}`, {
            method: 'PUT',
            headers: {
                'Authorization': `Bearer ${authToken}`,
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({
                cityName: rule.cityName,
                conditionType: rule.conditionType,
                thresholdValue: rule.thresholdValue,
                active: !rule.active
            })
        });
        if (!response.ok) throw new Error('Qayda yenilənə bilmədi');
        showToast(rule.active ? 'Qayda dayandırıldı' : 'Qayda aktivləşdirildi', 'success');
        loadAlertRules();
    } catch (error) {
        showToast(error.message, 'error');
    } finally {
        hideLoading();
    }
}
window.toggleRule = toggleRule;

async function deleteAlert(id) {
    if (!confirm('Xəbərdarlığı silmək istədiyinizdən əminsiniz?')) return;
    showLoading();
    try {
        const response = await fetch(`${ALERT_SERVICE}/api/v1/alert-rules/${id}`, {
            method: 'DELETE',
            headers: { 'Authorization': `Bearer ${authToken}` }
        });
        if (!response.ok) throw new Error('Xəbərdarlıq silinə bilmədi');
        showToast('Xəbərdarlıq silindi', 'success');
        loadAlertRules();
    } catch (error) {
        showToast(error.message, 'error');
    } finally {
        hideLoading();
    }
}
window.deleteAlert = deleteAlert;

async function loadAlertLogs() {
    const list = document.getElementById('logsList');
    try {
        const response = await fetch(`${ALERT_SERVICE}/api/v1/alert-logs`, {
            headers: { 'Authorization': `Bearer ${authToken}` }
        });
        const logs = await response.json();

        if (!Array.isArray(logs) || logs.length === 0) {
            list.innerHTML = '<p class="empty-state">Hələ tetiklənmiş xəbərdarlıq yoxdur (scheduler hər 5 dəqiqədə yoxlayır)</p>';
            return;
        }

        list.innerHTML = logs.slice(0, 10).map(log => {
            const meta = conditionMeta(log.conditionType);
            return `
            <div class="log-item">
                <div class="log-icon ${meta.cls}"><i class="fas ${meta.icon}"></i></div>
                <div class="log-content">
                    <h4><i class="fas fa-location-dot"></i> ${log.cityName} — ${meta.label}${log.thresholdValue != null ? ' / ' + log.thresholdValue : ''}</h4>
                    <p>${log.message || 'Xəbərdarlıq şərti ödəndi'}</p>
                </div>
                <div class="log-time">
                    <i class="fas fa-clock"></i>
                    ${log.triggeredAt ? new Date(log.triggeredAt).toLocaleString('az-AZ') : ''}
                </div>
            </div>
            `;
        }).join('');
    } catch (error) {
        list.innerHTML = '<p class="empty-state">Loglar yüklənə bilmədi</p>';
    }
}

// ===================================
// Profile
// ===================================
async function loadProfile() {
    document.getElementById('profileFullName').textContent =
        currentUser.username ? currentUser.username : '-';
    document.getElementById('profileEmail').textContent =
        currentUser.email ? currentUser.email : '-';

    let citiesCount = 0, alertsCount = 0;
    try {
        const cRes = await fetch(`${WEATHER_SERVICE}/api/v1/cities`, {
            headers: { 'Authorization': `Bearer ${authToken}` }
        });
        if (cRes.ok) { const c = await cRes.json(); citiesCount = Array.isArray(c) ? c.length : 0; }
    } catch { /* ignore */ }

    try {
        const aRes = await fetch(`${ALERT_SERVICE}/api/v1/alert-rules`, {
            headers: { 'Authorization': `Bearer ${authToken}` }
        });
        if (aRes.ok) { const a = await aRes.json(); alertsCount = Array.isArray(a) ? a.length : 0; }
    } catch { /* ignore */ }

    document.getElementById('profileCitiesCount').textContent = citiesCount;
    document.getElementById('profileAlertsCount').textContent = alertsCount;
}

// ===================================
// UI Helpers
// ===================================
function showLoading() { document.getElementById('loadingSpinner').style.display = 'flex'; }
function hideLoading() { document.getElementById('loadingSpinner').style.display = 'none'; }

function showToast(message, type = 'info') {
    const toast = document.getElementById('toast');
    toast.textContent = message;
    toast.className = `toast ${type}`;
    toast.style.display = 'block';
    setTimeout(() => { toast.style.display = 'none'; }, 3000);
}

function formatCondition(condition) {
    const map = {
        'TEMPERATURE_ABOVE': 'Temperatura Yuxarı',
        'TEMPERATURE_BELOW': 'Temperatura Aşağı',
        'HUMIDITY_ABOVE': 'Rütubət Yuxarı',
        'HUMIDITY_BELOW': 'Rütubət Aşağı',
        'WIND_SPEED_ABOVE': 'Külək Yuxarı',
        'RAIN_DETECTED': 'Yağış'
    };
    return map[condition] || condition;
}
