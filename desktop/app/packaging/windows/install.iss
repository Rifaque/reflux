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
  MovedAside, Finished, Repairing: Boolean;
  // What was chosen, in the window or with /OPERATION=: update, repair, reinstall, or nothing said (install, or whatever fits).
  Operation: String;
  // The files a repair found missing or changed, by their place in the folder, in lower case.
  Wrong: TStringList;
  Told: Integer;
  // The title of the page that is shown while Setup looks before it writes, and stays where it cannot go on.
  ProblemTitle, FailWords: TNewStaticText;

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
  else if DirExists(Folder) and not IsRefluxFolder(Folder) and not IsEmptyFolder(Folder) and (OldFolder = '') then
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

// Asked by a Reflux that is closing for its update (/AFTERCLOSE=1, DesktopInstaller.kt): Setup waits for it, up to a minute, and opens
// Reflux when it has ended, the new one or, where it was not installed, the one that was there, which tells of it.
function AfterClose: Boolean;
begin
  Result := ExpandConstant('{param:AFTERCLOSE|}') = '1';
end;

procedure WaitUntilClosed(const Folder: String);
var
  Tries: Integer;
begin
  for Tries := 1 to 60 do begin
    if not RefluxIsOpen(Folder) then exit;
    Sleep(250);
  end;
end;

// What is here and what came of it, for the script that runs Setup in a terminal (tools/install/install.ps1): lines of name=value
// in the file /REPORT= names. Without one, nothing is written.
// The command reads it meanwhile, and a file that is being read cannot be written: then it is tried again, for up to 2 s (B-308).
procedure Report(const Name, Value: String);
var
  Path: String;
  Attempt: Integer;
begin
  Path := ExpandConstant('{param:REPORT|}');
  if Path = '' then exit;
  for Attempt := 1 to 80 do begin
    if SaveStringToFile(Path, Utf8Encode(Name + '=' + Value) + #13#10, True) then exit;
    Sleep(25);
  end;
end;

// The uninstaller Windows runs for Reflux: its entry has it in quotation marks, with /LOG after it.
function Uninstaller: String;
begin
  if not RegQueryStringValue(HKCU, UNINSTALL_KEY, 'UninstallString', Result) then Result := '';
  if Copy(Result, 1, 1) = '"' then begin
    Delete(Result, 1, 1);
    if Pos('"', Result) > 0 then Result := Copy(Result, 1, Pos('"', Result) - 1);
  end;
end;

// Finds out what is installed, and how its version compares with this one.
procedure FindInstalled;
var
  Installed, Mine: Int64;
  Number, OldExe: String;
begin
  Mode := MODE_NEW;
  if not RegQueryStringValue(HKCU, UNINSTALL_KEY, 'Inno Setup: App Path', OldFolder) then exit;
  OldFolder := RemoveBackslashUnlessRoot(OldFolder);
  // One whose list was lost is still Reflux's own folder: Windows says so, and its uninstaller is there. A repair puts all of it back.
  if not IsRefluxFolder(OldFolder) and not FileExists(Uninstaller) then begin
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
  end else if CompareText(OldVersion, '{#AppVersion}') = 0 then
    Mode := MODE_AGAIN   // its program is missing or broken, and Windows remembers which version it was
  else
    Log('The version of the Reflux in ' + OldFolder + ' cannot be read; treated as an update');
end;

function InitializeSetup: Boolean;
begin
  Result := True;
  FindInstalled;
  Operation := Lowercase(ExpandConstant('{param:OPERATION|}'));
  case Mode of
    MODE_NEW: Report('state', 'new');
    MODE_UPDATE: Report('state', 'update');
    MODE_AGAIN: Report('state', 'same');
  else
    Report('state', 'older');
  end;
  Report('version', '{#AppVersion}');
  Report('installed', OldVersion);
  Report('folder', OldFolder);
  Result := Operation <> 'status';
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

// Compares what is installed with what this Setup carries. Only with the same version is that a repair.
procedure FindWrong(const Folder: String);
var
  Lines: TArrayOfString;
  N: Integer;
  Name, Sum: String;
begin
  Wrong := TStringList.Create;
  ExtractTemporaryFile('install-sums.txt');
  LoadStringsFromFile(ExpandConstant('{tmp}\install-sums.txt'), Lines);
  for N := 0 to GetArrayLength(Lines) - 1 do begin
    Name := Copy(Lines[N], 67, Length(Lines[N]));
    if Name = '' then continue;
    Sum := '';
    try
      if FileExists(AddBackslash(Folder) + Name) then Sum := GetSHA256OfFile(AddBackslash(Folder) + Name);
    except
      Log('Cannot read ' + Name + ': ' + GetExceptionMessage);
    end;
    if CompareText(Sum, Copy(Lines[N], 1, 64)) <> 0 then begin
      Log('Missing or changed: ' + Name);
      Wrong.Add(Lowercase(Name));
    end;
  end;
  Report('wrong', IntToStr(Wrong.Count));
end;

// Asked for each file: a repair writes only the ones that are wrong.
function IsWanted: Boolean;
var
  Name: String;
begin
  Result := True;
  if not Repairing then exit;
  Name := Lowercase(CurrentFilename);
  StringChangeEx(Name, '{app}\', '', True);
  Result := Wrong.IndexOf(Name) >= 0;
end;

// Why what was asked for cannot be done to what is here; nothing where it can.
function OperationProblem: String;
begin
  Result := '';
  if (Operation <> '') and (Operation <> 'update') and (Operation <> 'repair') and (Operation <> 'reinstall') and (Operation <> 'install') then
    Result := 'Setup does not know the operation "' + Operation + '".'
  else if (Mode = MODE_NEW) and (Operation <> '') and (Operation <> 'install') then
    Result := 'Reflux is not installed here.'
  else if WizardSilent and (Operation = 'update') and (Mode = MODE_AGAIN) then
    Result := 'Reflux {#AppVersion} is installed already. There is nothing to update.'
  else if WizardSilent and (Operation = 'install') and (Mode <> MODE_NEW) then
    Result := 'Reflux ' + OldVersion + ' is installed already. Choose to update, repair, reinstall or uninstall it. Nothing was changed.';
end;

// The last word before anything is written, for a setup with windows and a silent one alike.
function PrepareToInstall(var NeedsRestart: Boolean): String;
var
  Folder, NotDone: String;
begin
  NotDone := ProblemTitle.Caption;
  ProblemTitle.Caption := 'Getting ready';
  if (Operation = 'repair') and (Mode = MODE_AGAIN) then ProblemTitle.Caption := 'Checking every file';
  FailWords.Caption := ' ';
  WizardForm.Update;
  Folder := RemoveBackslashUnlessRoot(ExpandConstant('{app}'));
  Result := OperationProblem;
  if (Result = '') and WizardSilent and (Mode = MODE_OLDER) and not OlderAllowed then
    Result := 'Reflux ' + OldVersion + ' is installed, and this is an older one ({#AppVersion}), which may not open the newer one''s library. Nothing was changed. To install it anyway, add /ALLOWDOWNGRADE.';
  if Result = '' then Result := FolderProblem(Folder);
  if (Result = '') and AfterClose then WaitUntilClosed(Folder);
  if (Result = '') and RefluxIsOpen(Folder) then
    if AfterClose then Result := 'Another program was using Reflux''s files. Nothing was changed. Close it, or wait a moment, and try again.'
    else Result := 'Reflux is open. Close it, then run setup again. Nothing was changed.';
  // One that an interrupted update left in pieces is not repaired but put there whole, which is what setting aside is for.
  Repairing := (Result = '') and (Operation = 'repair') and (Mode = MODE_AGAIN) and not DirExists(AddBackslash(Folder) + ASIDE);
  if Repairing then
    FindWrong(Folder)
  else if Result = '' then begin
    Result := SetAside(Folder);
    if Result <> '' then begin
      PutBack(Folder);
      MovedAside := False;
      Result := 'A file of the installed Reflux can''t be replaced (' + Result + '). Close anything that is using it and try again. Nothing was changed.';
    end;
  end;
  if Result <> '' then begin
    ProblemTitle.Caption := NotDone;
    Log('Not installing: ' + Result);
    Report('problem', Result);
  end;
end;

procedure CurStepChanged(CurStep: TSetupStep);
begin
  if CurStep = ssPostInstall then begin
    Finished := True;
    DropAside(ExpandConstant('{app}'));
    Report('done', ExpandConstant('{app}'));
  end;
end;

procedure DeinitializeSetup;
var
  Code: Integer;
begin
  if MovedAside and not Finished then PutBack(ExpandConstant('{app}'));
  if AfterClose and (OldFolder <> '') and not Exec(AddBackslash(OldFolder) + '{#Exe}', '', OldFolder, SW_SHOWNORMAL, ewNoWait, Code) then
    Log('Reflux could not be opened again: ' + SysErrorMessage(Code));
  StopLook;
end;

function InitializeUninstall: Boolean;
begin
  Result := True;
  while RefluxIsOpen(ExpandConstant('{app}')) do begin
    Log('Reflux is open');
    if UninstallSilent or (MsgBox('Reflux is open. Close it, then try again.', mbInformation, MB_RETRYCANCEL) <> IDRETRY) then begin
      Result := False;
      exit;
    end;
  end;
end;
