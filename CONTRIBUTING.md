# Contributing to SGrSpecifications

This repository contains the SmartGridready XML schema (`SchemaDatabase/`) and the XML instances that are published in
the [SmartGridready library](https://library.smartgridready.ch): generic attributes, functional profiles, product
descriptions (EIDs) and communicator descriptions (`XMLInstances/`).

The specification itself is documented on the
[SmartGridready documentation site](https://smartgridready.github.io/docs/index.html), in particular:

- [Functional Profiles](https://smartgridready.github.io/docs/content/functional-profiles.html)
- [Product Description File (EID)](https://smartgridready.github.io/docs/content/product-description-file.html)

> **Merging to `master` publishes.** Every added, modified, deleted or renamed file on `master` is uploaded to
> `https://library.smartgridready.ch/<path>`. Repository paths are therefore public URLs. Renaming or moving a file
> changes its URL.

## File naming

Functional profiles:

```
FP_[specificationOwnerIdentification]_[FunctionalProfileCategory]_[FunctionalProfileType]_[levelOfOperation]_[major].[minor].xml
```

Product descriptions (EIDs):

```
SGr_[LevelOfOperation]_[ManufacturerId]_[DeclarationId]_[Manufacturer]_[ProductName]_V[major].[minor].xml
SGr_[LevelOfOperation]_[ManufacturerId]_[DeclarationId]_[Manufacturer]_[ProductName]_[Interface]_V[major].[minor].xml
```

- `LevelOfOperation`: 2 digits with leading `0`, without `m` (e.g. `04` for level 4 or 4m, `00` for m).
- `ManufacturerId` / `DeclarationId`: assigned by the SmartGridready declaration office, `mmmm` / `dddd` if not yet known.
- `Manufacturer` / `ProductName`: short, if possible one word each.
- The first two parts of `versionNumber` in the EID must match the version in the file name.

See the documentation site for details.

## Versions and release notes

- Record every change in the file's `releaseNotes/changeLog` (version, date, author, comment) and keep its `state`
  (`Draft`, `Review`, `Published`, `Revoked`) up to date.
- Published functional profiles do not change. To publish a new version, add a new file with the new version in its
  name. Older versions stay in place, and outdated functional profiles are set to `Revoked` instead of being deleted.
- When a functional profile changes, every EID that embeds it must stay consistent with it.

## Schema and XML conventions

### Naming

- camelCase for elements, attributes and tags.
- UpperCamelCase for `simpleType` and `complexType` names in the XSD.
- No abbreviations in general, but trivial ones are fine (e.g. `Ms` for milliseconds).
- The same things have the same names.
- Use meaningful names that can be understood.
- If an element holds a value with a unit, use the unit as suffix (e.g. `timeToLiveMs` for milliseconds).

### `minOccurs` / `maxOccurs`

- Omit the defaults (`minOccurs="1"`, `maxOccurs="1"`).
- Attribute order: `name`, `type`, `maxOccurs`, `minOccurs`.

### Formatting

- 2 spaces for indentation, no tabs.
- Lines should be shorter than 120 characters.
- One `<element>`, `<sequence>`, … per line.
- If a tag spans multiple lines, `<tag>` and `</tag>` are on separate lines.

### Elements vs. attributes

As a rule of thumb, relevant data goes into elements and meta data into attributes. If in doubt, ask yourself whether
significant information would be lost if all attributes were stripped from the XML. If yes, use an element; if no, an
attribute is fine.

### Namespace

All schemas use the namespace `http://www.smartgridready.com/ns/V0/`. Use it as the default namespace in the XML
instances.

### Schema compliance

XML instances must always be valid against the schema. No invalid XML on `master`.

## Validation

The validator in `tools/validator` parses all XML instances against the XSDs and cross-checks generic attributes,
functional profiles and EIDs. It requires JDK 11 or newer:

```bash
cd tools/validator
./gradlew run        # Windows: .\gradlew.bat run
```

Lines starting with `==>` are findings, lines starting with `-->` are informational. A file that is not valid against
the schema stops the run. Run the validator before opening a pull request.
