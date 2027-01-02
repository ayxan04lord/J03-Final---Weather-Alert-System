package az.ayxan.weather.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * OpenWeatherMap API-den getirilen hava melumatlarinin bazada kalici saxlanmasi.
 * Her muveffeqiyetli API chaqirishindan sonra yeni snapshot yazilir.
 */
@Entity
@Table(name = "weather_snapshots", indexes = {
        @Index(name = "idx_weather_snapshots_city", columnList = "cityName")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WeatherSnapshot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String cityName;

    @Column(length = 10)
    private String countryCode;

    @Column(nullable = false)
    private Double temperature;

    private Double feelsLike;

    private Integer humidity;

    private Double windSpeed;

    @Column(length = 255)
    private String description;

    @Column(nullable = false, updatable = false)
    private LocalDateTime fetchedAt;

    @PrePersist
    protected void onCreate() {
        if (this.fetchedAt == null) {
            this.fetchedAt = LocalDateTime.now();
        }
    }
}
