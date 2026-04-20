package appli.sos.exception.LLM;

public class LLMTimeoutException extends RuntimeException {
    public LLMTimeoutException(String message) {
        super(message);
    }
}
