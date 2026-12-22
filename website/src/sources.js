// The kinds of place Reflux reads from, as the published build supports them (docs/engineering/ARCHITECTURE.md). One list
// for the home page and Sources.
export const SOURCES = [
  {
    id: 'folders', short: 'Folders', name: 'Folders on your device',
    line: 'On your computer, phone, tablet, or TV, and the drives plugged into it.',
    what: 'A folder on your computer, phone, tablet, or TV, or on a drive plugged into it.',
    reads: 'The names of your files and folders, the technical details inside each film, and artwork and subtitles kept beside it.',
    keeps: 'The files stay exactly as they are. Reflux keeps its own notes about them on this device.',
    how: 'Windows and Linux: choose a folder. Android phones and tablets: the system picker grants one folder at a time, read-only. TVs: Reflux shows the device’s storage and you choose with the remote.',
    limits: 'On Android 13 and later TVs, artwork kept beside your videos (poster.jpg, fanart.jpg) is not read; Reflux uses your servers’ artwork or its own designed look.',
  },
  {
    id: 'jellyfin', short: 'Jellyfin', name: 'Jellyfin',
    line: 'Its libraries, direct streams, and your progress kept in step both ways.',
    what: 'Your Jellyfin server’s libraries, with what the server knows about each title.',
    reads: 'The server’s libraries, titles, descriptions, artwork, and what you have watched.',
    keeps: 'The server stays in charge of its files and users. Reflux writes back only your place and what you have watched.',
    how: 'Add it by its address and sign in. Your password is used once and never kept; Reflux keeps the session in the system’s credential store where there is one.',
    limits: 'Watched and resume positions go both ways. When a device cannot play a file, the server converts only what it must. Removing the server signs this device out of it.',
  },
  {
    id: 'plex', short: 'Plex', name: 'Plex',
    line: 'Sign in with your Plex account, a token, or nothing on a trusted network.',
    what: 'Your Plex Media Server’s films and shows, with descriptions, cast, and progress.',
    reads: 'The server’s film and show libraries, with their descriptions, cast, artwork, and what you have watched.',
    keeps: 'The server stays in charge of its files and users. Reflux writes back only your place and what you have watched.',
    how: 'Sign in with your Plex account, use a Plex token, or connect without either where your server lets your network in.',
    limits: 'Plays files directly; Reflux does not ask Plex to convert. What a device cannot play is said.',
  },
  {
    id: 'smb', short: 'SMB', name: 'Windows and NAS shares (SMB)',
    line: 'Windows and NAS shares, read-only, streamed without copying.',
    what: 'A shared folder on a PC or a NAS.',
    reads: 'File names, the technical details inside each film, and artwork kept beside it.',
    keeps: 'The share stays as it is: Reflux never writes to it.',
    how: 'Add it by its address (\\\\nas\\Media or //nas/Media) with a user name and password if it has them.',
    limits: 'Read-only. Files are streamed to the player, not copied.',
  },
  {
    id: 'webdav', short: 'WebDAV', name: 'Web shares (WebDAV)',
    line: 'A NAS, Nextcloud, or any web server that serves files.',
    what: 'A NAS, Nextcloud, or any web server that shares files over WebDAV.',
    reads: 'File listings, the technical details inside each film, and artwork kept beside it.',
    keeps: 'The share stays as it is: Reflux never writes to it.',
    how: 'Add it by its address, with a user name and password if it asks.',
    limits: 'Read-only. Reflux only reads listings and files at the address you gave it.',
  },
]
