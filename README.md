# NovaLauncher

NovaLauncher is a personal Android launcher project for Minecraft: Java Edition, based on a pinned ZalithLauncher2 source revision and developed with a distinct identity.

## Current status

The repository currently builds an **arm64 debug bootstrap APK** from the pinned upstream source. NovaLauncher has its own dark violet theme, animated background, home screen and start animation. "Unofficial Modified Version" is shown on the start screen and on the home screen. The Nova-specific optimization features are not implemented yet.

Nova sources live in [`nova/`](nova): `nova/overlay` is copied onto the upstream app and `nova/patches` changes upstream files. `scripts/apply-nova-branding.py` applies both during the build.

A source-level audit found that the pinned upstream already contains:
- Fabric and Forge loader installation code.
- Modrinth and CurseForge provider/search code.
- An in-launcher mod search screen and installed-mod manager.
- Mod metadata readers and modpack import/export paths.

NovaLauncher should reuse and test these existing flows instead of reimplementing them blindly. See [docs/upstream-feature-audit.md](docs/upstream-feature-audit.md).

## Build

A pull request or a push to `main` starts the **Bootstrap Android APK** workflow automatically. You can also open the [Actions tab](https://github.com/tyuk6469/NovaLauncher/actions), select the workflow, and press **Run workflow**.

When the run succeeds:
1. Open the completed workflow run.
2. Scroll to **Artifacts**.
3. Download the `NovaLauncher-Debug-…-arm64-v8a.apk` file (sign in to GitHub first; it is the APK itself, not a zip).

The APK keeps the debug application id and signing key, so it updates an installed copy, but it is built with the optimised settings of the upstream release (R8, not debuggable). A successful CI build confirms compilation and artifact upload, not installation or runtime compatibility on a physical phone.

## Upstream source and license

Source: https://github.com/ZalithLauncher/ZalithLauncher2  
Pinned revision: `7d4f31af01d8a0f6b86e6cc59ff846c24d7bb579`  
Local path: `upstream/ZalithLauncher2`

The upstream project is licensed under GPL-3.0 and includes additional branding requirements for modified redistributions. Preserve copyright/license notices, use a distinct name, and clearly label modified builds as unofficial.

## Development priorities

1. Keep the pinned arm64 debug build reproducible.
2. Trace and test the existing home screen, version management, Fabric/Forge installation, and mod management flows.
3. Implement the Nova home screen and branding in the actual app.
4. Reuse existing Modrinth search/install and installed-mod management where they meet the specification; fill only verified gaps.
5. Verify CurseForge API authorization and terms before depending on it.
6. Add the optional Optimization Pack with compatibility checks, clear ownership, and rollback-safe downloads.
7. Test installation, launch, existing instances, and multiplayer on a real Android device.

See [NOVALAUNCHER_SPEC.md](NOVALAUNCHER_SPEC.md), [DEVELOPMENT_PLAN.md](DEVELOPMENT_PLAN.md), and [docs/AI_COLLABORATION.md](docs/AI_COLLABORATION.md). Features are marked complete only after implementation and verification.
