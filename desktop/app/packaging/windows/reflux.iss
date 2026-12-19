; The Windows installer (docs/release/RELEASE.md, "The Windows installer"), built by :desktop:app:packageWindowsInstaller,
; which gives it everything that is not written here: the version, the package version, the identity, and the unpacked
; Windows archive it carries. Nothing here declares a version.
;
; It installs for one person, asks for no administrator, and adds no service, task, startup entry, or telemetry. What it
; installs is the archive's contents, byte for byte, with a list of them (install-manifest.txt) and Setup's own uninstaller.

#ifndef SourceDir
  #error Built by Gradle: ./gradlew :desktop:app:packageWindowsInstaller
#endif
#if DecodeVer(Ver) != InnoVersion
  #error This is not the pinned Inno Setup (inno-setup.properties): python -I tools/release/inno_setup.py
#endif

#define Name "Reflux"
#define Exe "Reflux.exe"
#define Site "https://reflux.rsxdevelops.dev"
#define ManifestName "install-manifest.txt"

[Setup]
; Fixed for the life of the product: what makes a newer installer an update (the same identifier the build's upgradeUuid has).
AppId={{{#AppGuid}}
AppName={#Name}
AppVersion={#AppVersion}
AppVerName={#Name} {#AppVersion}
AppPublisher={#Publisher}
AppPublisherURL={#Site}
AppSupportURL={#Site}/support
AppUpdatesURL={#Site}/download
AppCopyright={#Copyright}
VersionInfoVersion={#PackageVersion}
VersionInfoProductVersion={#PackageVersion}
VersionInfoProductTextVersion={#AppVersion}
VersionInfoDescription={#Name} Setup
OutputDir={#OutputDir}
OutputBaseFilename={#OutputName}

; One person's, with no administrator.
PrivilegesRequired=lowest
DefaultDirName={localappdata}\Programs\{#Name}
UsePreviousAppDir=yes
UsePreviousTasks=yes
DirExistsWarning=no
DisableWelcomePage=no
DisableDirPage=no
DisableProgramGroupPage=yes
DisableReadyPage=yes
; 64-bit Windows 10 and 11, as the app. Setup itself is 32-bit, so that another Windows is answered in words.
ArchitecturesAllowed=x64compatible
ArchitecturesInstallIn64BitMode=x64compatible
SetupArchitecture=x86
MinVersion=10.0
; Reflux is never closed for the person: the script asks them to (RefluxIsOpen).
CloseApplications=no
RestartApplications=no
RestartIfNeededByRun=no
SetupLogging=yes
UninstallLogging=yes

UninstallDisplayName={#Name}
UninstallDisplayIcon={app}\{#Exe}
SetupIconFile={#PackagingDir}\reflux.ico

; The same files pack to the same bytes: fixed file times, as in the archive, and one order.
TouchDate=1980-01-01
TouchTime=00:00
TimeStampsInUTC=yes
Compression=lzma2/max
SolidCompression=yes
LZMAUseSeparateProcess=yes
LZMANumBlockThreads=1

; Reflux's look: the page's colour and the backgrounds here, the controls in look.iss.
WizardStyle=modern dark hidebevels
WizardSizePercent=150,150
WizardKeepAspectRatio=yes
WizardBackColor=#0a0a0b
WizardBackImageFile={#PackagingDir}\windows\assets\hero-*.png
WizardImageFile=
WizardSmallImageFile=

[Messages]
SetupAppTitle=Reflux Setup
SetupWindowTitle=Reflux Setup
ExitSetupTitle=Leave setup?
ExitSetupMessage=Setup isn't finished. If you leave now, nothing on this PC is changed.%n%nLeave setup?
StatusCreateDirs=Getting ready
StatusExtractFiles=Copying Reflux
StatusCreateIcons=Adding shortcuts
StatusSavingUninstall=Finishing
StatusRollback=Putting things back
DiskSpaceWarningTitle=Not enough space
DiskSpaceWarning=Reflux needs %1 KB, and this drive has %2 KB free.%n%nInstall here anyway?
InvalidPath=That isn't a folder Reflux can be installed in. Enter a full path with a drive letter, such as C:\Apps\Reflux.
InvalidDrive=That drive isn't there, or can't be used. Choose another one.
OnlyOnTheseArchitectures=Reflux needs 64-bit Windows 10 or 11.
WinVersionTooLowError=Reflux needs Windows 10 or 11.
SetupAborted=Setup didn't finish.%n%nNothing that was on this PC before has been changed. Try again, or see {#Site}/support.
CannotContinue=Go back to try again, or leave setup.
ConfirmUninstall=Remove Reflux from this PC?%n%nYour library and settings stay on this PC, in %%LOCALAPPDATA%%\Reflux, and your media isn't touched.
UninstalledAll=Reflux was removed.%n%nYour library and settings are still in %%LOCALAPPDATA%%\Reflux. If you don't want them, you can delete that folder.
UninstalledMost=Reflux was removed, but some files in its folder could not be deleted. You can delete them yourself.%n%nYour library and settings are still in %%LOCALAPPDATA%%\Reflux.

[Tasks]
Name: "startmenu"; Description: "Add to the Start menu"
Name: "desktopicon"; Description: "Add a desktop shortcut"; Flags: unchecked

[Files]
; The wizard's backgrounds before everything else, so that its window does not wait for the rest to be unpacked.
Source: "{#PackagingDir}\windows\assets\page-*.png"; Flags: dontcopy
Source: "{#PackagingDir}\windows\assets\hero-*.png"; Flags: dontcopy
; The list first, so that a computer that stops halfway still has the names of everything that may have been put there.
Source: "{#Manifest}"; DestDir: "{app}"; DestName: "{#ManifestName}"; Flags: ignoreversion touch
Source: "{#SourceDir}\*"; DestDir: "{app}"; Flags: ignoreversion recursesubdirs touch

[Icons]
; No AppUserModelID: the app sets none, so Windows knows it by its executable, and a pin, its window, and these are one.
Name: "{autoprograms}\{#Name}"; Filename: "{app}\{#Exe}"; WorkingDir: "{app}"; Comment: "Your media, played well"; Tasks: startmenu
Name: "{autodesktop}\{#Name}"; Filename: "{app}\{#Exe}"; WorkingDir: "{app}"; Comment: "Your media, played well"; Tasks: desktopicon

[UninstallRun]
; The task a person's notifications made (BG-03): nothing of Reflux remains scheduled once it is uninstalled (AC-BG-03-2). Ending in an error where there is none is harmless.
Filename: "{sys}\schtasks.exe"; Parameters: "/Delete /TN ""Reflux\Background check"" /F"; Flags: runhidden; RunOnceId: "RemoveBackgroundCheck"

[Registry]
; SRC-08: Reflux is offered under "Open with" for video files and is never made the default: the person chooses that. Per user, removed on uninstall.
Root: HKCU; Subkey: "Software\Classes\Applications\{#Exe}\shell\open\command"; ValueType: string; ValueData: """{app}\{#Exe}"" ""%1"""; Flags: uninsdeletekey
Root: HKCU; Subkey: "Software\Classes\Applications\{#Exe}"; ValueType: string; ValueName: "FriendlyAppName"; ValueData: "{#Name}"; Flags: uninsdeletekey
Root: HKCU; Subkey: "Software\Classes\Applications\{#Exe}\SupportedTypes"; ValueType: string; ValueName: ".mkv"; ValueData: ""; Flags: uninsdeletekey
Root: HKCU; Subkey: "Software\Classes\Applications\{#Exe}\SupportedTypes"; ValueType: string; ValueName: ".mp4"; ValueData: ""; Flags: uninsdeletekey
Root: HKCU; Subkey: "Software\Classes\Applications\{#Exe}\SupportedTypes"; ValueType: string; ValueName: ".m4v"; ValueData: ""; Flags: uninsdeletekey
Root: HKCU; Subkey: "Software\Classes\Applications\{#Exe}\SupportedTypes"; ValueType: string; ValueName: ".mov"; ValueData: ""; Flags: uninsdeletekey
Root: HKCU; Subkey: "Software\Classes\Applications\{#Exe}\SupportedTypes"; ValueType: string; ValueName: ".avi"; ValueData: ""; Flags: uninsdeletekey
Root: HKCU; Subkey: "Software\Classes\Applications\{#Exe}\SupportedTypes"; ValueType: string; ValueName: ".wmv"; ValueData: ""; Flags: uninsdeletekey
Root: HKCU; Subkey: "Software\Classes\Applications\{#Exe}\SupportedTypes"; ValueType: string; ValueName: ".webm"; ValueData: ""; Flags: uninsdeletekey
Root: HKCU; Subkey: "Software\Classes\Applications\{#Exe}\SupportedTypes"; ValueType: string; ValueName: ".ts"; ValueData: ""; Flags: uninsdeletekey
Root: HKCU; Subkey: "Software\Classes\Applications\{#Exe}\SupportedTypes"; ValueType: string; ValueName: ".m2ts"; ValueData: ""; Flags: uninsdeletekey
Root: HKCU; Subkey: "Software\Classes\Applications\{#Exe}\SupportedTypes"; ValueType: string; ValueName: ".mts"; ValueData: ""; Flags: uninsdeletekey
Root: HKCU; Subkey: "Software\Classes\Applications\{#Exe}\SupportedTypes"; ValueType: string; ValueName: ".mpg"; ValueData: ""; Flags: uninsdeletekey
Root: HKCU; Subkey: "Software\Classes\Applications\{#Exe}\SupportedTypes"; ValueType: string; ValueName: ".mpeg"; ValueData: ""; Flags: uninsdeletekey
Root: HKCU; Subkey: "Software\Classes\Applications\{#Exe}\SupportedTypes"; ValueType: string; ValueName: ".flv"; ValueData: ""; Flags: uninsdeletekey
Root: HKCU; Subkey: "Software\Classes\Applications\{#Exe}\SupportedTypes"; ValueType: string; ValueName: ".ogv"; ValueData: ""; Flags: uninsdeletekey
Root: HKCU; Subkey: "Software\Classes\Applications\{#Exe}\SupportedTypes"; ValueType: string; ValueName: ".3gp"; ValueData: ""; Flags: uninsdeletekey
Root: HKCU; Subkey: "Software\Classes\Applications\{#Exe}\SupportedTypes"; ValueType: string; ValueName: ".divx"; ValueData: ""; Flags: uninsdeletekey
Root: HKCU; Subkey: "Software\Classes\Applications\{#Exe}\SupportedTypes"; ValueType: string; ValueName: ".vob"; ValueData: ""; Flags: uninsdeletekey
Root: HKCU; Subkey: "Software\Classes\Applications\{#Exe}\SupportedTypes"; ValueType: string; ValueName: ".asf"; ValueData: ""; Flags: uninsdeletekey
Root: HKCU; Subkey: "Software\Classes\.mkv\OpenWithList\{#Exe}"; ValueType: none; Flags: uninsdeletekey
Root: HKCU; Subkey: "Software\Classes\.mp4\OpenWithList\{#Exe}"; ValueType: none; Flags: uninsdeletekey
Root: HKCU; Subkey: "Software\Classes\.m4v\OpenWithList\{#Exe}"; ValueType: none; Flags: uninsdeletekey
Root: HKCU; Subkey: "Software\Classes\.mov\OpenWithList\{#Exe}"; ValueType: none; Flags: uninsdeletekey
Root: HKCU; Subkey: "Software\Classes\.avi\OpenWithList\{#Exe}"; ValueType: none; Flags: uninsdeletekey
Root: HKCU; Subkey: "Software\Classes\.wmv\OpenWithList\{#Exe}"; ValueType: none; Flags: uninsdeletekey
Root: HKCU; Subkey: "Software\Classes\.webm\OpenWithList\{#Exe}"; ValueType: none; Flags: uninsdeletekey
Root: HKCU; Subkey: "Software\Classes\.ts\OpenWithList\{#Exe}"; ValueType: none; Flags: uninsdeletekey
Root: HKCU; Subkey: "Software\Classes\.m2ts\OpenWithList\{#Exe}"; ValueType: none; Flags: uninsdeletekey
Root: HKCU; Subkey: "Software\Classes\.mts\OpenWithList\{#Exe}"; ValueType: none; Flags: uninsdeletekey
Root: HKCU; Subkey: "Software\Classes\.mpg\OpenWithList\{#Exe}"; ValueType: none; Flags: uninsdeletekey
Root: HKCU; Subkey: "Software\Classes\.mpeg\OpenWithList\{#Exe}"; ValueType: none; Flags: uninsdeletekey
Root: HKCU; Subkey: "Software\Classes\.flv\OpenWithList\{#Exe}"; ValueType: none; Flags: uninsdeletekey
Root: HKCU; Subkey: "Software\Classes\.ogv\OpenWithList\{#Exe}"; ValueType: none; Flags: uninsdeletekey
Root: HKCU; Subkey: "Software\Classes\.3gp\OpenWithList\{#Exe}"; ValueType: none; Flags: uninsdeletekey
Root: HKCU; Subkey: "Software\Classes\.divx\OpenWithList\{#Exe}"; ValueType: none; Flags: uninsdeletekey
Root: HKCU; Subkey: "Software\Classes\.vob\OpenWithList\{#Exe}"; ValueType: none; Flags: uninsdeletekey
Root: HKCU; Subkey: "Software\Classes\.asf\OpenWithList\{#Exe}"; ValueType: none; Flags: uninsdeletekey

[UninstallDelete]
; Only there if a computer stopped during an update (the files that update moved aside).
Type: filesandordirs; Name: "{app}\.previous"

[Code]
#include "look.iss"
#include "install.iss"
#include "pages.iss"
