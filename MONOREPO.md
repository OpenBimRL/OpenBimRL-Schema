# Monorepo integration notes

This repository is a git submodule of `openbimrl` at `OpenBimRL-Schema/`.

It contains the OpenBimRL XSD only. RUB removed the generated Java API and the
document reader from this repo; the engine keeps that model and reads documents
itself.

## Local schema extensions

- Rebased on RUB `8a1365c` (clusters, debug, uuid, hidden, descriptions).
- `schema/OpenBimRL.xsd` keeps optional `<Script language="…">` on `NodeType` and `typeHint` / `collectionType` on `OutputType`.
