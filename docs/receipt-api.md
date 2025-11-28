# Receipt API

The `fastexcel-test` module now exposes a lightweight Spring Boot based REST layer that demonstrates how multiple long-running receipt generations can be orchestrated without blocking HTTP callers.

## Overview

* `POST /api/receipts/single` – Triggers a single business-type receipt export (PDF).
* `POST /api/receipts/multi` – Triggers a page-driven export for multiple business types (ZIP by default).
* `GET /api/receipts/{hash}` – Returns the latest status snapshot for the request hash (success and failure counts, cache hit flag and download URL when available).
* `GET /api/receipts/{hash}/artifact` – Streams the generated artifact (PDF or ZIP).

Both `POST` endpoints accept validated DTOs that describe a business type plus arbitrary filters. Each submission is hashed so the same inputs map to the same request hash; when a caller resubmits with matching counts the cached result is returned immediately. Every response also triggers the asynchronous `ReceiptNotificationClient`, allowing the rest of the system to continue emitting push-style callbacks while clients poll.

## Request contracts

### POST /api/receipts/single

```json
{
  "businessType": "INVOICE",
  "filters": {
    "month": "2024-05",
    "region": "EAST"
  }
}
```

### POST /api/receipts/multi

```json
{
  "zipArtifact": true,
  "businessTypes": [
    {
      "businessType": "INVOICE",
      "filters": {"month": "2024-05", "region": "EAST"}
    },
    {
      "businessType": "SETTLEMENT",
      "filters": {"month": "2024-05", "channel": "WEB"}
    }
  ]
}
```

## Response payload

All status endpoints return the same structure:

```json
{
  "requestHash": "12ab...",
  "status": "COMPLETED",
  "totalCount": 2,
  "successCount": 2,
  "failureCount": 0,
  "cacheHit": false,
  "downloadUrl": "/api/receipts/12ab.../artifact",
  "lastUpdatedAt": "2024-05-29T12:34:56Z"
}
```

`downloadUrl` is provided only when the artifact is ready. The URL resolves to PDF for the single flow and ZIP for the multi flow (unless `zipArtifact=false`).

## Status + artifact polling

1. Submit the receipt payload and store the returned `requestHash`.
2. Poll `GET /api/receipts/{hash}` until `status` changes to `COMPLETED` or `FAILED`.
3. Once `downloadUrl` is present, call `GET /api/receipts/{hash}/artifact` to stream the file (content disposition headers are set for direct downloads).

Because results are cached per hash, re-submitting identical payloads will respond instantly (`cacheHit=true`) without regenerating the document, while still calling the notification client.
