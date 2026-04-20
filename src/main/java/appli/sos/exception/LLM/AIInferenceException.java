package appli.sos.exception.LLM;

public class AIInferenceException extends RuntimeException {
    public AIInferenceException(String message) {
        super(message);
    }
    public AIInferenceException(String message, Throwable cause) {
        super(message, cause);
    }
}
