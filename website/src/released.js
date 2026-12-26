// Whether a version is out, from the publication records (release/published/*.json through release-data.mjs), never
// typed on a page: the site shows a feature as current only once a build that has it can be downloaded
// (the Phase 4 brief: "Nothing is published as a current feature on the website until it is in a downloadable build").
import release from './generated/release.json'
import { releasedIn } from '../scripts/release-lib.mjs'

/** Nothing about Beta 3 is on the site until its record is (or a later one): adding the record switches it on. */
export const BETA3 = '0.9.0-beta.3'
export const beta3Out = releasedIn(release.published, BETA3)

/** Beta 4: a plan on every page until its record exists. */
export const BETA4 = '0.9.0-beta.4'
export const beta4Out = releasedIn(release.published, BETA4)

/** Beta 5, in the same way. */
export const BETA5 = '0.9.0-beta.5'
export const beta5Out = releasedIn(release.published, BETA5)
