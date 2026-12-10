// Whether a version is out, from the publication records (release/published/*.json through release-data.mjs), never
// typed on a page: the site shows a feature as current only once a build that has it can be downloaded
// (the Phase 4 brief: "Nothing is published as a current feature on the website until it is in a downloadable build").
import release from './generated/release.json'
import { releasedIn } from '../scripts/release-lib.mjs'

/** Nothing about Beta 3 is on the site until its record is (or a later one): adding the record switches it on. */
export const BETA3 = '0.9.0-beta.3'
export const beta3Out = releasedIn(release.published, BETA3)

/** The release candidate: nothing says it is out until its record is in release/published/. */
export const RC1 = '1.0.0-rc.1'
export const rc1Out = releasedIn(release.published, RC1)
