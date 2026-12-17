package com.example.propertymail;

public final class LifecycleMailServiceTest {
    public static void main(String[] args) {
        LifecycleMailService service = new LifecycleMailService(null);
        check("inspection-reminder".equals(service.maintenanceDecision("urgent", "MR-7")));
        check("maintenance-received".equals(service.maintenanceDecision("normal", "MR-7")));
        System.out.println("Lifecycle decision test passed");
    }

    private static void check(boolean condition) {
        if (!condition) throw new AssertionError("maintenance priority decision changed");
    }
}
