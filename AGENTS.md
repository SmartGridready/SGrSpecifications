# AGENTS.md

This file provides guidance to AI agents when working with code in this repository.

## What this repository is

The SmartGridready (SGr) specification repository: XML schemas (XSD) plus the XML instance files that describe building automation devices.
It is mostly data/specification, not application code. The only executable code is a Java validator in `tools/validator`.

**Merging to `master` publishes.** `.github/workflows/push-changes-to-sgr-server.yml` uploads every added/modified/deleted/renamed file to `https://library.smartgridready.ch/<path>`, so repo paths are public library URLs. Renaming or moving files changes those URLs (renames are uploaded as new files; the old path is not removed).

## Validation

There is no lint or test suite. The validator parses all XML instances against the XSDs and cross-checks them:

```bash
cd tools/validator
./gradlew run        # Windows: .\gradlew.bat run
```

- Requires JDK 11+. The build generates JAXB classes (package `com.smartgridready.ns.v0`) from `SchemaDatabase/SGr` via the xjc plugin, so schema changes are picked up on the next run.
- Output goes to stdout. Lines starting with `==>` are findings (e.g. `==> no matching FP for <type>@<category>`, `==> no matching generic attribute X`). Lines with `-->` are informational counts. A schema-invalid file throws and stops the run.
- You cannot validate a single file. It always scans the whole `XMLInstances/` tree, using paths relative to `tools/validator` (`SPEC_PATH = "../../"`).

## Architecture

### Schemas: `SchemaDatabase/SGr/`
All schemas use one namespace, `http://www.smartgridready.com/ns/V0/`. `SGrIncluder.xsd` includes the per-area `Includer.xsd` files:
- `Generic/`: shared base types, `DataPoint`, `FunctionalProfile`, `GenericAttribute`, and the enumerations for FP category and level of operation.
- `Product/`: `DeviceFrame` (`Product.xsd`) and one interface schema per transport: Modbus, REST API, Messaging (MQTT etc.), Contact, Generic.
- `FunctionalProfile/`: `FunctionalProfileFrame`.
- `Communicator/`: `CommunicatorFrame`.

### Instances: `XMLInstances/`
These are the three layers the validator cross-references:
1. `GenericAttributes/*.xml`: `GenericAttributeFrame` definitions, keyed by `name`.
2. `FuncProfiles/*.xml`: standardized functional profiles (FP), keyed by `functionalProfileType@functionalProfileCategory` plus version and level of operation. Generic attributes an FP uses must exist in layer 1.
3. `ExtInterfaces/*.xml`: product descriptions (EIDs, `DeviceFrame`). Each EID has one interface (Modbus/REST/Messaging/Contact/Generic) that embeds **copies** of FPs plus transport-specific data point configuration. The validator checks that each embedded FP matches a published FP (identity and version), and that its data points and generic attributes match that FP.
4. `Communicators/*.xml`: communicator descriptions (`CommunicatorFrame`).

`xsl/` holds the XSLT and CSS that render the XMLs in the library website. Every instance references it with `<?xml-stylesheet type="text/xsl" href="/xsl/SGr.xsl"?>`, and `xsi:schemaLocation` uses a relative path to the XSD (`../../SchemaDatabase/SGr/...`).

When you change an FP, any EID that embeds it has to stay consistent with it. Re-run the validator after edits.

### Conventions (see `CONTRIBUTING.md`)
- EID file names: `SGr_[LevelOfOperation 2 digits]_[ManufacturerId|mmmm]_[DeclarationId|dddd]_[Manufacturer]_[ProductName]_V[major].[minor].xml`. The first two parts of `versionNumber` must match the file name.
- FP file names: `FP_[specificationOwnerId]_[Category]_[Type]_[levelOfOperation]_[major].[minor].xml`.
- Placeholders in EIDs that are filled in when a device is instantiated use double braces, e.g. `{{ipaddress}}`.
- Sub data points are named `Main.Sub` (e.g. `Voltage.Precision`).
- Each file records its history in `releaseNotes/changeLog` (version, date, author, comment) and a `state` (e.g. Draft, Review, Published, Revoked). Add a changeLog entry when you change a file.
- To publish a new version, add a new file with the new version in its name. Older versions stay in place, and outdated FPs are set to the Revoked state rather than deleted.

Detailed element-level docs are on the SmartGridready documentation site (source: the `SmartGridready/SmartGridready.github.io` repository), e.g. https://smartgridready.github.io/docs/content/product-description-file.html and https://smartgridready.github.io/docs/content/functional-profiles.html. Schema and XML conventions are in `CONTRIBUTING.md`.

### Dynamic tariffs: `DynamicTariff/`
This part is separate from the XML schema. It holds JSON Schemas and OpenAPI templates for VSE-compatible dynamic grid tariffs (v1 for 2026, v2 for 2027), and changes are tracked in `DynamicTariff/CHANGELOG.md`. The DynamicTariff EIDs in `XMLInstances/ExtInterfaces/SGr_00_mmmm_dddd_DynamicTariff_*` are REST API products that consume these APIs.
