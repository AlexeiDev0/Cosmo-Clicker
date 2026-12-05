# Test branch review — 5 December 2026

Branch: `codex/phone-rewards-flat-style-20261205`.

The original planet, space backgrounds, case art, launcher assets, and older store screenshots remain in the project. The new phone captures are in `Google-Play-Upload/phone-screenshots-2026-12-05/`; they show the build before the latest menu changes and must not be used as final store screenshots.

## In this prototype

- The first screen points to a free daily gift when one is available. Goals shows the debris reward and a free case; every seventh claim gives a rare case and one prestige point. No ad is required for the daily gift.
- The shop has four categories. Optional debris ads are at the end of Upgrades; optional case ads are at the end of Cases, below the case information. The reward icon appears beside each offer.
- Settings groups gameplay preferences, privacy and ads, and app information.
- The existing Distress Signal event is enabled as the single trial event alongside the existing merchant event. A wrong beacon costs no debris or progress. Safe salvage pays once; rescue has a 60% chance to pay twice after ten seconds. Events remain spaced by the existing two to four minute interval.
- Drone movement and exhaust animation, and the eight frame case animation, remain active. Reduced motion is respected.
- The proposed audience is age 7 and older. The bundled policy is version 12 in English, Russian, and Spanish. The in-app link targets the public policy Site.
- Shop categories now show two visual product cards per row on phones. One optional ad reward row is placed after the products in each category; cases display their odds in the info dialog. The compact cards emphasize art and a short effect over long copy.

## Before a Play release

Review the first session, reward pacing, event readability, and all four shop categories on a phone. Capture final screenshots from the reviewed build. The existing signed 1.21.0 AAB predates this branch and must be rebuilt after review. Update the Play Console target audience and Families declarations for children, and verify the configured advertising SDK and production ads against current Play requirements.
