# 🌦️ Weather App - Frontend UI

Modern və responsive weather application UI - Vanilla JavaScript, HTML5, CSS3

## 📸 Screenshots

![Weather App](screenshot.png)

## ✨ Features

### 🔐 Authentication
- ✅ Login page with modern design
- ✅ Registration form
- ✅ JWT token management
- ✅ Auto-login with localStorage

### 🌍 Weather Display
- ✅ Search weather by city name
- ✅ Beautiful weather cards
- ✅ Temperature, humidity, wind speed
- ✅ Cache/API source indicator
- ✅ Real-time data from OpenWeatherMap

### 🏙️ Saved Cities
- ✅ Save favorite cities
- ✅ Grid view with weather preview
- ✅ Quick access to city details
- ✅ Delete saved cities

### 🚨 Alert Rules
- ✅ Create custom alert rules
- ✅ 6 condition types:
  - Temperature Above/Below
  - Humidity Above/Below
  - Wind Speed Above
  - Rain Detected
- ✅ Activate/deactivate rules
- ✅ Delete rules

### 📋 Alert Logs
- ✅ View triggered alerts history
- ✅ Timestamp and details
- ✅ Last 10 alerts display

### 🎨 Design
- ✅ Modern gradient UI
- ✅ Smooth animations
- ✅ Responsive design (mobile-friendly)
- ✅ Toast notifications
- ✅ Loading spinner
- ✅ Modal dialogs
- ✅ Font Awesome icons
- ✅ Background cloud animation

## 🚀 Quick Start

### 1. Backend Services Running

Əmin olun ki, bütün mikroservislər işləyir:
```
✅ Eureka Server (8761)
✅ API Gateway (8080)
✅ User Service (8081)
✅ Weather Service (8082)
✅ Alert Service (8083)
```

### 2. CORS Configuration

API Gateway və ya servislərə CORS əlavə etmək lazımdır.

**API Gateway - application.yml:**
```yaml
spring:
  cloud:
    gateway:
      globalcors:
        corsConfigurations:
          '[/**]':
            allowedOrigins: "*"
            allowedMethods:
              - GET
              - POST
              - PUT
              - DELETE
              - OPTIONS
            allowedHeaders: "*"
            allowCredentials: false
```

**Və ya hər servisə SecurityConfig-də:**
```java
@Bean
public CorsConfigurationSource corsConfigurationSource() {
    CorsConfiguration configuration = new CorsConfiguration();
    configuration.setAllowedOrigins(Arrays.asList("*"));
    configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
    configuration.setAllowedHeaders(Arrays.asList("*"));
    
    UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
    source.registerCorsConfiguration("/**", configuration);
    return source;
}
```

### 3. Open UI

**Method 1: Double-click**
```
index.html faylına double-click edin
```

**Method 2: Live Server (VS Code)**
```bash
# VS Code-da Live Server extension quraşdırın
# index.html-ə sağ klik -> Open with Live Server
```

**Method 3: Python HTTP Server**
```bash
cd weather-ui
python -m http.server 8090
# Browser: http://localhost:8090
```

**Method 4: Node.js HTTP Server**
```bash
npm install -g http-server
cd weather-ui
http-server -p 8090
# Browser: http://localhost:8090
```

## 📱 Usage

### 1. Register / Login
1. İlk dəfə istifadə edəndə **Qeydiyyat** edin
2. Və ya mövcud hesabla **Daxil olun**
3. Test user: `test` / `test123`

### 2. Search Weather
1. Şəhər adını daxil edin (Baku, London, Tokyo...)
2. **Axtar** düyməsinə klikləyin
3. Hava məlumatı görünəcək

### 3. Save City
1. Hava məlumatını axtardıqdan sonra
2. **Şəhəri Saxla** düyməsinə klikləyin
3. Şəhər "Saxlanılmış Şəhərlər" bölməsinə əlavə olunacaq

### 4. Create Alert
1. **Yeni Qayda** düyməsinə klikləyin
2. Şəhər, şərt və həddi daxil edin
3. **Saxla** düyməsinə klikləyin
4. Scheduler hər 5 dəqiqədə qaydaları yoxlayacaq

### 5. View Logs
1. Scroll down to **Tetiklənmiş Xəbərdarlıqlar**
2. Triggered alerts tarixini görün

## 🎨 Customization

### Colors
`css/style.css` faylında rəngləri dəyişdirin:
```css
:root {
    --primary-color: #667eea;
    --secondary-color: #764ba2;
    --success-color: #48bb78;
    --warning-color: #ed8936;
    --danger-color: #f56565;
}
```

### API URLs
`js/app.js` faylında URL-ləri dəyişdirin:
```javascript
const API_BASE_URL = 'http://localhost:8080';
const USER_SERVICE = 'http://localhost:8081';
const WEATHER_SERVICE = 'http://localhost:8082';
const ALERT_SERVICE = 'http://localhost:8083';
```

## 📦 File Structure

```
weather-ui/
├── index.html          # Ana HTML fayl
├── css/
│   └── style.css       # Bütün CSS styles
├── js/
│   └── app.js          # JavaScript logic & API calls
├── assets/             # Images, icons (optional)
└── README.md           # This file
```

## 🌐 Browser Support

- ✅ Chrome (Recommended)
- ✅ Firefox
- ✅ Edge
- ✅ Safari
- ⚠️ IE11 (Limited support)

## 🐛 Troubleshooting

### CORS Error
```
Access to fetch at 'http://localhost:8081' from origin 'null' has been blocked by CORS policy
```
**Həll:** Backend-də CORS konfiqurasiyası əlavə edin (yuxarıda bax)

### 401 Unauthorized
```
Login failed: 401 Unauthorized
```
**Həll:** 
1. User Service işləyir?
2. Username/password düzgündür?
3. Database bağlantısı var?

### Network Error
```
Failed to fetch
```
**Həll:**
1. Backend servislər işləyirmi yoxlayın
2. URL-ləri düzgündür? (`js/app.js`)
3. Firewall blok etmir?

### No Data Displayed
```
Cities/Alerts boş görünür
```
**Həll:**
1. JWT token validdir?
2. Logout/Login edin
3. Browser console-da xətaları yoxlayın (F12)

## 🔄 Future Enhancements

- [ ] Dark mode toggle
- [ ] Multi-language support (EN/AZ/RU)
- [ ] Weather charts and graphs
- [ ] 5-day forecast
- [ ] Weather map integration
- [ ] Push notifications
- [ ] PWA (Progressive Web App)
- [ ] Offline mode
- [ ] Export data to CSV/PDF

## 👨‍💻 Development

### Prerequisites
- Modern browser (Chrome, Firefox, Edge)
- Text editor (VS Code, Sublime, etc.)
- Backend services running

### Local Development
```bash
# No build step required - pure HTML/CSS/JS
# Just open index.html or use a local server

# Optional: Watch for changes
npm install -g browser-sync
browser-sync start --server --files "**/*.html, **/*.css, **/*.js"
```

## 📄 License

Educational project - Java Final Project

## 🙏 Credits

- Weather data: OpenWeatherMap API
- Icons: Font Awesome
- Design inspiration: Modern UI trends
- Backend: Java Spring Boot Microservices

---

**Developed by Ayxan Aliyev | 2024**
