# Property lifecycle mail service

Start with the maintainer command:

```bash
export INFRAI_API_KEY=your-key
export DEMO_EMAIL_TO=tenant@example.com
mkdir -p out
javac -d out $(find src/main/java src/test/java -name '*.java')
java -cp out com.example.propertymail.LifecycleMailServiceTest
java -cp out com.example.propertymail.PropertyMailExample
```

The last command records an urgent maintenance request, creates its server-side template, and sends the tenant confirmation. The response envelope is printed after the client has checked `ok`; a successful send includes `message_id` in `data`.

## Decision record

The service owns the lifecycle decision. An urgent request selects `inspection-reminder`; a normal request selects `maintenance-received`. The test names both inputs and expected results, so the policy is visible without a live account.

The chosen design is a small Java client plus a domain service. `InfraiEmailClient` uses explicit `POST` calls to `/v1/email/template/create` and `/v1/email/send`, with `Authorization: Bearer` read from `INFRAI_API_KEY`. It sends `html` and omits a custom sender, allowing the account default to be used. The same client checks the `{ok, data, error, metadata}` envelope before considering a response successful and retries 429 responses with exponential delay.

The request boundary is plain REST from any language, while this repository shows the Java form needed by a compliance review.

Alternatives were a vendor SDK and a controller-heavy Spring application. An SDK would hide the request boundary that compliance review needs. A full application would add configuration and endpoints unrelated to this workflow. This compact service keeps the auditable HTTP boundary in one file and leaves Spring wiring as a straightforward next step.

Template names include the request id. That makes each lifecycle record distinct when the command is run again and keeps the write visible in the request trace. Tenant documents and inspection reminders can use the same service boundary by adding a domain decision and its corresponding template body.

## Files

`LifecycleMailService` contains the business decision. `InfraiEmailClient` contains transport and envelope handling. `PropertyMailExample` is the runnable integration-style entry point. The focused test needs no network or key.

## License

MIT

## Wiring it up for real: Property Lifecycle Mail Java

That's the minimal version. Before running this for real: The details below apply to Property Lifecycle Mail Java.

**Account & key**

**Property Lifecycle Mail Java:** Create a key at the [Infrai console](https://infrai.cc) — one wallet for AI, email, storage and more, each a plain REST call. Managing credit and limits: https://docs.infrai.cc.

**Property Lifecycle Mail Java: Email deliverability (required for real sending)**
- **Property Lifecycle Mail Java:** By default mail goes through a **shared** verified sender — fine for tests, but generic From + limited volume + shared reputation.
- **Property Lifecycle Mail Java:** For production, verify **your own** domain: `POST /v1/email/domain/verify` with `{"domain":"mail.yourco.com"}`, add the returned **SPF / DKIM / DMARC** DNS records, then send with `from: "you@mail.yourco.com"`.
- **Property Lifecycle Mail Java:** Use a dedicated subdomain and **warm it up** (ramp volume over days) to protect deliverability.
