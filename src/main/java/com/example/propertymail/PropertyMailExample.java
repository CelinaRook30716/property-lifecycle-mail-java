package com.example.propertymail;

public final class PropertyMailExample {
    public static void main(String[] args) throws Exception {
        String key = System.getenv("INFRAI_API_KEY");
        String recipient = System.getenv("DEMO_EMAIL_TO");
        if (key == null || recipient == null) throw new IllegalStateException("INFRAI_API_KEY and DEMO_EMAIL_TO are required");
        LifecycleMailService service = new LifecycleMailService(new InfraiEmailClient(key));
        String result = service.registerMaintenance(recipient, "MR-1001", "urgent");
        System.out.println(result);
    }
}
