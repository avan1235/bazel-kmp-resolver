# Contributing

## Release instructions

> Tag format is `^[0-9]+\.[0-9]+\.[0-9]+(-[0-9A-Za-z]+([.-][0-9A-Za-z]+)*)?$`

- Trigger https://github.com/JetBrains/bazel-kmp-resolver/actions/workflows/publish.yml manually setting the version in
  the tag input field
    - OR, push a tag using `git` CLI directly
- That will trigger a CI that will create a new immutable release with the relevant artifacts attached.
- The release binaries report the tag as their version (`--version`), any other build reports `dev`.
- The manifest has no schema version: rules_kotlin pins a release by version and sha256, and is upgraded together with
  it. A release changing the manifest or the command line is a new minor version, adopted by rules_kotlin in the change
  that bumps its pin.
