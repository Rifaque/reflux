// What Setup does to the computer (docs/release/RELEASE.md, "The Windows installer"): where it will and will not install,
// waiting for a Reflux that is open, and updating so that a setup that does not finish leaves the Reflux that was there.

const
  UNINSTALL_KEY = 'Software\Microsoft\Windows\CurrentVersion\Uninstall\{{#AppGuid}}_is1';
  ASIDE = '.previous';

  MODE_NEW = 0;
  MODE_UPDATE = 1;
  MODE_AGAIN = 2;
  MODE_OLDER = 3;

var
  Mode: Integer;
  OldFolder, OldVersion: String;
  MovedAside, Finished: Boolean;

function CreateFileW(Name: String; Access, Share: Cardinal; Security: NativeInt; Disposition, Flags: Cardinal; Template: NativeInt): NativeInt; external 'CreateFileW@kernel32.dll stdcall';
function CloseHandle(Handle: NativeInt): LongBool; external 'CloseHandle@kernel32.dll stdcall';

// Where Reflux keeps its library and settings (DesktopEnvironment.kt): never a place to install into, never touched.
function DataFolder: String;
begin
  Result := GetEnv('REFLUX_HOME');
  if Result = '' then Result := ExpandConstant('{localappdata}\Reflux');
  Result := RemoveBackslashUnlessRoot(ExpandFileName(Result));
end;

function Within(const Path, Folder: String): Boolean;
begin
  Result := CompareText(Copy(AddBackslash(Path), 1, Length(AddBackslash(Folder))), AddBackslash(Folder)) = 0;
end;

function IsRefluxFolder(const Folder: String): Boolean;
begin
  Result := FileExists(AddBackslash(Folder) + '{#ManifestName}') or FileExists(AddBackslash(Folder) + ASIDE + '\{#ManifestName}');
end;

function IsEmptyFolder(const Folder: String): Boolean;
var
  Found: TFindRec;
begin
  Result := True;
  if FindFirst(AddBackslash(Folder) + '*', Found) then
    try
      repeat
        if (Found.Name <> '.') and (Found.Name <> '..') then Result := False;
      until not Result or not FindNext(Found);
    finally
      FindClose(Found);
    end;
end;

// Why Reflux is not installed into a folder, in a sentence; nothing where it can be.
function FolderProblem(const Wanted: String): String;
var
  Folder: String;
begin
  Result := '';
  Folder := RemoveBackslashUnlessRoot(ExpandFileName(Wanted));
  if Within(Folder, DataFolder) or Within(DataFolder, Folder) then
    Result := 'Reflux keeps your library there, so it can''t be installed there. Choose another folder.'
  else if (OldFolder <> '') and (CompareText(Folder, OldFolder) <> 0) then
    Result := 'Reflux is already installed in ' + OldFolder + '. Uninstall it first to move it; your library stays.'
  else if FileExists(Folder) then
    Result := 'That is a file. Choose a folder.'
  else if DirExists(Folder) and not IsRefluxFolder(Folder) and not IsEmptyFolder(Folder) then
    Result := 'That folder has other files in it. Choose an empty folder, or a new one.';
end;

// A program that is running cannot be opened to be written to; nothing is written.
function InUse(const Path: String): Boolean;
var
  Handle: NativeInt;
  Tries: Integer;
begin
  Result := False;
  for Tries := 1 to 3 do begin
    if not FileExists(Path) then exit;
    Handle := CreateFileW(Path, $40000000, 7, 0, 3, 0, 0);
    Result := (Handle = -1) and (DLLGetLastError = 32);
    if Handle <> -1 then CloseHandle(Handle);
    if not Result then exit;
    Sleep(250);   // a virus scanner's look at it is over by then; a running Reflux is not
  end;
end;

// Whether the Reflux in this folder is open. Another copy, elsewhere, is not in the way.
function RefluxIsOpen(const Folder: String): Boolean;
begin
  Result := InUse(AddBackslash(Folder) + '{#Exe}') or InUse(AddBackslash(Folder) + 'runtime\bin\server\jvm.dll') or
    InUse(AddBackslash(Folder) + 'app\resources\libmpv-2.dll');
end;

function InitializeSetup: Boolean;
var
  Installed, Mine: Int64;
  Number, OldExe: String;
begin
  Result := True;
  Mode := MODE_NEW;
  if not RegQueryStringValue(HKCU, UNINSTALL_KEY, 'Inno Setup: App Path', OldFolder) then exit;
  OldFolder := RemoveBackslashUnlessRoot(OldFolder);
  if not IsRefluxFolder(OldFolder) then begin
    Log('The Reflux that was in ' + OldFolder + ' is not there any more');
    OldFolder := '';
    exit;
  end;
  RegQueryStringValue(HKCU, UNINSTALL_KEY, 'DisplayVersion', OldVersion);
  Mode := MODE_UPDATE;
  // After an update that never ended, the Reflux that is installed is the one it set aside.
  OldExe := AddBackslash(OldFolder) + '{#Exe}';
  if FileExists(AddBackslash(OldFolder) + ASIDE + '\{#ManifestName}') and FileExists(AddBackslash(OldFolder) + ASIDE + '\{#Exe}') then
    OldExe := AddBackslash(OldFolder) + ASIDE + '\{#Exe}';
  // The package versions, which order every build (docs/release/VERSIONING.md): the installed executable's, and this one's.
  if StrToVersion('{#PackageVersion}.0', Mine) and GetVersionNumbersString(OldExe, Number) and StrToVersion(Number, Installed) then begin
    if ComparePackedVersion(Mine, Installed) = 0 then Mode := MODE_AGAIN
    else if ComparePackedVersion(Mine, Installed) < 0 then Mode := MODE_OLDER;
    Log('Installed in ' + OldFolder + ': ' + OldVersion + ' (' + Number + '); this is {#AppVersion} ({#PackageVersion}); mode ' + IntToStr(Mode));
  end else
    Log('The version of the Reflux in ' + OldFolder + ' cannot be read; treated as an update');
end;

function OlderAllowed: Boolean;
var
  N: Integer;
begin
  Result := False;
  for N := 1 to ParamCount do
    if CompareText(ParamStr(N), '/ALLOWDOWNGRADE') = 0 then Result := True;
end;

// A line of an install manifest, if it is a file's place inside the folder and nothing else.
function Listed(const Line: String): Boolean;
begin
  Result := (Line <> '') and (Copy(Line, 1, 1) <> '#') and (Pos('..', Line) = 0) and (Pos(':', Line) = 0) and (Copy(Line, 1, 1) <> '\');
end;

// Removes the folders a file was in, upwards, as long as they are empty.
procedure PruneAbove(const Folder, Path: String);
var
  Up: String;
begin
  Up := ExtractFileDir(Path);
  while (Length(Up) > Length(Folder)) and Within(Up, Folder) do begin
    if not RemoveDir(Up) then exit;
    Up := ExtractFileDir(Up);
  end;
end;

// Moves the files a manifest names from one folder to another on the same drive. What is there already in the way is replaced.
function MoveListed(const Names: TArrayOfString; const Source, Target: String): String;
var
  N: Integer;
begin
  Result := '';
  for N := 0 to GetArrayLength(Names) - 1 do
    if Listed(Names[N]) and FileExists(AddBackslash(Source) + Names[N]) then begin
      ForceDirectories(ExtractFileDir(AddBackslash(Target) + Names[N]));
      DeleteFile(AddBackslash(Target) + Names[N]);
      if RenameFile(AddBackslash(Source) + Names[N], AddBackslash(Target) + Names[N]) then
        PruneAbove(Source, AddBackslash(Source) + Names[N])
      else begin
        Log('Cannot move ' + AddBackslash(Source) + Names[N]);
        if Result = '' then Result := Names[N];
      end;
    end;
end;

// The files an update replaces are set aside first, in {app}\.previous, and only those the last setup listed: so that a
// setup that stops, for any reason, puts them back, and one that finishes leaves nothing of the old version (its names
// carry hashes, so most are not simply written over). Anything else in the folder is left alone.
procedure PutBack(const Folder: String);
var
  Names: TArrayOfString;
  Old: String;
begin
  Old := AddBackslash(Folder) + ASIDE;
  if not LoadStringsFromFile(AddBackslash(Old) + '{#ManifestName}', Names) then exit;
  Log('Putting the files of the installed Reflux back');
  MoveListed(Names, Old, Folder);
  RemoveDir(Old);
end;

// Deletes what Setup was in the middle of writing into a folder when the computer stopped (its own names for it).
procedure DropHalf(const Folder: String);
var
  Found: TFindRec;
begin
  if FindFirst(AddBackslash(Folder) + 'is-??????????.tmp', Found) then
    try
      repeat
        if (Found.Attributes and FILE_ATTRIBUTE_DIRECTORY) = 0 then DeleteFile(AddBackslash(Folder) + Found.Name);
      until not FindNext(Found);
    finally
      FindClose(Found);
    end;
end;

function SetAside(const Folder: String): String;
var
  Names: TArrayOfString;
  Old: String;
  N: Integer;
begin
  Result := '';
  Old := AddBackslash(Folder) + ASIDE;
  // A list in there is an update that never ended (the computer stopped): the Reflux it set aside is still the one to go
  // back to, and what is listed in the folder itself is only as much as it had copied.
  if LoadStringsFromFile(AddBackslash(Old) + '{#ManifestName}', Names) then begin
    Log('An update did not finish here before');
    MovedAside := True;
    if not FileExists(AddBackslash(Folder) + '{#ManifestName}') then begin
      Result := MoveListed(Names, Folder, Old);
      exit;
    end;
    if LoadStringsFromFile(AddBackslash(Folder) + '{#ManifestName}', Names) then
      for N := 0 to GetArrayLength(Names) - 1 do
        if Listed(Names[N]) then begin
          DropHalf(ExtractFileDir(AddBackslash(Folder) + Names[N]));
          if DeleteFile(AddBackslash(Folder) + Names[N]) then PruneAbove(Folder, AddBackslash(Folder) + Names[N]);
        end;
    exit;
  end;
  if not LoadStringsFromFile(AddBackslash(Folder) + '{#ManifestName}', Names) then exit;
  ForceDirectories(Old);
  MovedAside := True;
  // The list goes first, so that what was set aside always says what is in it.
  if not RenameFile(AddBackslash(Folder) + '{#ManifestName}', AddBackslash(Old) + '{#ManifestName}') then begin
    Result := '{#ManifestName}';
    exit;
  end;
  Result := MoveListed(Names, Folder, Old);
  if Result = '' then Log('The files of the installed Reflux are set aside in ' + Old);
end;

// The new Reflux is there. The list goes first here too: without one, what is left is only something to delete.
procedure DropAside(const Folder: String);
begin
  DeleteFile(AddBackslash(Folder) + ASIDE + '\{#ManifestName}');
  if DirExists(AddBackslash(Folder) + ASIDE) and not DelTree(AddBackslash(Folder) + ASIDE, True, True, True) then
    Log('Some files of the previous Reflux could not be deleted from ' + AddBackslash(Folder) + ASIDE);
end;

// The last word before anything is written, for a setup with windows and a silent one alike.
function PrepareToInstall(var NeedsRestart: Boolean): String;
var
  Folder: String;
begin
  Result := '';
  Folder := RemoveBackslashUnlessRoot(ExpandConstant('{app}'));
  if WizardSilent and (Mode = MODE_OLDER) and not OlderAllowed then
    Result := 'Reflux ' + OldVersion + ' is installed, and this is an older one ({#AppVersion}), which may not open the newer one''s library. Nothing was changed. To install it anyway, add /ALLOWDOWNGRADE.';
  if Result = '' then Result := FolderProblem(Folder);
  if (Result = '') and RefluxIsOpen(Folder) then
    Result := 'Reflux is open. Close it, then run setup again. Nothing was changed.';
  if Result = '' then begin
    Result := SetAside(Folder);
    if Result <> '' then begin
      PutBack(Folder);
      MovedAside := False;
      Result := 'A file of the installed Reflux can''t be replaced (' + Result + '). Close anything that is using it and try again. Nothing was changed.';
    end;
  end;
  if Result <> '' then Log('Not installing: ' + Result);
end;

procedure CurStepChanged(CurStep: TSetupStep);
begin
  if CurStep = ssPostInstall then begin
    Finished := True;
    DropAside(ExpandConstant('{app}'));
  end;
end;

procedure DeinitializeSetup;
begin
  if MovedAside and not Finished then PutBack(ExpandConstant('{app}'));
  StopLook;
end;

function InitializeUninstall: Boolean;
begin
  Result := True;
  while RefluxIsOpen(ExpandConstant('{app}')) do begin
    Log('Reflux is open');
    if UninstallSilent or (MsgBox('Reflux is open. Close it, then choose Retry.', mbInformation, MB_RETRYCANCEL) <> IDRETRY) then begin
      Result := False;
      exit;
    end;
  end;
end;
