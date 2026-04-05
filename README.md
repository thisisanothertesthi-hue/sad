# PathMaker

Paper plugin for **1.21.8** that records coordinate messages from your `/coords` command and saves them in the exact format:

```text
(-26,70,-76),(-34,70,-73),(-40,70,-70),(-47,70,-71)
```

## Commands

```text
/pathmaker start <pathname>
/pathmaker stop
/pathmaker resume
/pathmaker create <pathname>
/pathmaker cancel
/pathmaker status
```

## How it works

1. Run `/pathmaker start mypath`
2. Manually run `/coords` whenever you want to add a point
3. Run `/pathmaker stop`
4. Run `/pathmaker create mypath`

Saved file location:

```text
plugins/PathMaker/paths/mypath.txt
```

## GitHub Actions build

This repo does **not** require the Gradle wrapper.
The included workflow installs Gradle in GitHub Actions and runs:

```bash
gradle build --no-daemon
```

## Dependencies used

- Paper API `1.21.8-R0.1-SNAPSHOT`
- ProtocolLib `5.3.0`
