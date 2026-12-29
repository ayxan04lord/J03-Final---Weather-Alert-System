package az.ayxan.weather.exception;

public class ExternalWeatherApiException extends RuntimeException {

    public ExternalWeatherApiException(String message) {
        super(message);
    }

    public ExternalWeatherApiException(String message, Throwable cause) {
        super(message, cause);
    }
}