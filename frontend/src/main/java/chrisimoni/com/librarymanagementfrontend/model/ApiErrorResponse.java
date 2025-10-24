package chrisimoni.com.librarymanagementfrontend.model;

import java.io.IOException;

public class ApiErrorResponse extends IOException {
    private final int statusCode;
    private final String apiMessage;

    public ApiErrorResponse(int statusCode, String apiMessage) {
        super("API call failed with status " + statusCode + ": " + apiMessage);
        this.statusCode = statusCode;
        this.apiMessage = apiMessage;
    }

    public int getStatusCode() {
        return statusCode;
    }

    public String getApiMessage() {
        return apiMessage;
    }
}
