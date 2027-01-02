package az.ayxan.alert.entity;

/**
 * Xəbərdarlıq şərt növləri
 *
 * TEMPERATURE_ABOVE - temperatur həddən yuxarı (məs: 35°C-dən çox)
 * TEMPERATURE_BELOW - temperatur həddən aşağı (məs: 0°C-dən az)
 * WIND_SPEED_ABOVE  - küləyin sürəti həddən çox (məs: 20 m/s-dən çox)
 */
public enum ConditionType {
    TEMPERATURE_ABOVE,
    TEMPERATURE_BELOW,
    WIND_SPEED_ABOVE
}
