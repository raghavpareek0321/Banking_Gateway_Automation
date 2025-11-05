# Banking Gateway REST Assured (SDD)

This project automates the 4-step SDD flow (Token → Upload → Notify → Download) against the UAT Banking Gateway.

## Import in Eclipse
1. **File → Import → Existing Maven Projects**.
2. Choose this folder and finish. Maven will download dependencies.

## How to run
```bash
mvn -q -DskipTests=false test
```
or from Eclipse: right-click `testng.xml` → **Run As → TestNG Suite**.

## Environments
- `src/test/resources/uat.env.json` — mirrors the provided Postman env (SCT/PAIN001 defaults).
- `src/test/resources/uat-sdd.env.json` — overrides for SDD/PAIN008 (used by default via `testng.xml`).

You can switch environments by editing `src/test/resources/testng.xml` parameter `envFile`.

## Where to place real files
- Replace `sample-files/SDD_PAIN008_sample.xml` with a valid pain.008 document when needed.

## Notes
- Endpoints, headers and body shapes mirror the Postman collection.
- The suite generates a unique `s3-file-path` key and reuses it across steps.
