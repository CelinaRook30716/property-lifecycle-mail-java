package com.example.propertymail;

import java.io.IOException;

public final class LifecycleMailService {
    private final InfraiEmailClient client;

    public LifecycleMailService(InfraiEmailClient client) { this.client = client; }

    public String maintenanceDecision(String priority, String requestId) {
        if ("urgent".equals(priority)) return "inspection-reminder";
        return "maintenance-received";
    }

    public String registerMaintenance(String tenantEmail, String requestId, String priority)
            throws IOException, InterruptedException {
        String template = maintenanceDecision(priority, requestId) + "-" + requestId;
        client.createTemplate(template, "Maintenance request " + requestId,
                "<p>Your maintenance request " + requestId + " is recorded.</p>");
        return client.send(tenantEmail, "Maintenance request " + requestId,
                "<p>Your maintenance request " + requestId + " is recorded.</p>");
    }
}
