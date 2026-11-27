# Monorepo integration notes

This repository is a git submodule of `openbimrl` at `OpenBimRL-Schema/`.

## Local schema extensions

- Rebased on RUB `8a1365c` (clusters, debug, uuid, hidden, descriptions).
- `schema/OpenBimRL.xsd` keeps optional `<Script language="…">` on `NodeType` and `typeHint` / `collectionType` on `OutputType`.
- Java types under `src/` are generated from `schema/OpenBimRL_Extension.xsd` (`mvn jaxb2:xjc`). `OpenBimRLReader` accepts `OpenBIMRL` and `openBIMRLType` and rejects a bare `BIMRule` root.
- Bazel module: `MODULE.bazel` + `BUILD.bazel` (`//:openbimrl_api`).

Engine consumes this via `bazel_dep(name = "openbimrl_schema")` + `local_path_override`.
