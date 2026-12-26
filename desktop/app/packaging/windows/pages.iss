// The pages a person sees: welcome, where to install, closing a Reflux that is open, an older version, installing, done.
// Their words are here; what they look like is look.iss, and what they decide is install.iss.

var
  Heroes, Plains: TArrayOfGraphic;
  OpenPage: TWizardPage;
  OpenWords, FolderWords, SpaceWords, CountWords: TNewStaticText;
  StartMenuSwitch, DesktopSwitch: TNewCheckBox;
  OpenButton, CloseButton, RepairButton, ReinstallButton, UninstallButton: TNewButton;
  InstallingTitle, FinishedWords: TNewStaticText;
  Chosen: String;
  Shown: Boolean;

function Pictures(const Stem: String): TArrayOfGraphic;
var
  Widths: TArrayOfString;
  N: Integer;
  One: TPngImage;
begin
  Widths := ['745', '995', '1243', '1590', '2038'];
  SetLength(Result, 5);
  for N := 0 to 4 do begin
    ExtractTemporaryFile(Stem + '-' + Widths[N] + '.png');
    One := TPngImage.Create;
    One.LoadFromFile(ExpandConstant('{tmp}\') + Stem + '-' + Widths[N] + '.png');
    Result[N] := One;
  end;
end;

procedure Background(const Hero: Boolean);
begin
  // With Windows' own look there is no background to set.
  if not Styled then exit;
  if Hero then WizardSetBackImage(Heroes, True, True, 255)
  else WizardSetBackImage(Plains, True, True, 255);
end;

function WidthOf(Button: TNewButton): Integer;
var
  Ruler: TBitmap;
  Words: String;
begin
  Words := Button.Caption;
  StringChangeEx(Words, '&', '', True);
  Ruler := TBitmap.Create;
  try
    Ruler.Canvas.Font.Assign(Button.Font);
    Result := Ruler.Canvas.TextWidth(Words) + U(52);
  finally
    Ruler.Free;
  end;
  if Result < U(96) then Result := U(96);
end;

// The row of buttons, from the left under the text: what the page is for first. Returns where the next one goes.
function Place(Button: TNewButton; Left: Integer): Integer;
var
  W: Integer;
begin
  Result := Left;
  if not Button.Visible then exit;
  W := WidthOf(Button);
  Button.SetBounds(Left, U(450), W, U(46));
  Result := Left + W + U(4);
end;

procedure PlaceButtons;
var
  Left: Integer;
begin
  // A button's own edge is three units inside it (its focus ring's room): the fill lines up with the text.
  Left := U(53);
  Left := Place(OpenButton, Left);
  Left := Place(WizardForm.NextButton, Left);
  Left := Place(CloseButton, Left);
  Left := Place(RepairButton, Left);
  Left := Place(ReinstallButton, Left);
  Left := Place(UninstallButton, Left);
  Left := Place(WizardForm.BackButton, Left);
  Left := Place(WizardForm.CancelButton, Left);
end;

procedure Dress(Button: TNewButton; Look: Integer);
begin
  Button.Font.Name := 'Segoe UI Semibold';
  Button.Font.Size := 10;
  Paint(Button, Look);
end;

procedure UpdateSpace;
var
  Free, Total: Int64;
  Drive: String;
begin
  Drive := ExtractFileDrive(WizardForm.DirEdit.Text);
  SpaceWords.Caption := 'Needs about ' + IntToStr((StrToInt64('{#SourceBytes}') + 1048575) div 1048576) + ' MB.';
  if (Drive <> '') and GetSpaceOnDisk64(Drive, Free, Total) then
    SpaceWords.Caption := SpaceWords.Caption + ' ' + IntToStr(Free div 1073741824) + ' GB free.';
end;

procedure FolderChanged(Sender: TObject);
begin
  FolderWords.Visible := False;
  SpaceWords.Visible := True;
  UpdateSpace;
end;

procedure OpenClicked(Sender: TObject);
var
  Code: Integer;
begin
  if not Exec(ExpandConstant('{app}\{#Exe}'), '', ExpandConstant('{app}'), SW_SHOWNORMAL, ewNoWait, Code) then
    Log('Reflux could not be opened: ' + SysErrorMessage(Code));
  WizardForm.NextButton.OnClick(WizardForm.NextButton);
end;

procedure CloseClicked(Sender: TObject);
begin
  WizardForm.NextButton.OnClick(WizardForm.NextButton);
end;

procedure RepairClicked(Sender: TObject);
begin
  Chosen := 'repair';
  WizardForm.NextButton.OnClick(WizardForm.NextButton);
end;

procedure ReinstallClicked(Sender: TObject);
begin
  Chosen := 'reinstall';
  WizardForm.NextButton.OnClick(WizardForm.NextButton);
end;

// Reflux's own uninstaller, the one in Windows' settings: it asks first, and says what stays.
procedure UninstallClicked(Sender: TObject);
var
  Code: Integer;
begin
  if Exec(Uninstaller, '', '', SW_SHOWNORMAL, ewNoWait, Code) then WizardForm.Close
  else MsgBox('The uninstaller could not be started. Uninstall Reflux in Windows Settings, under Apps.', mbError, MB_OK);
end;

function NewButton(const Caption: String; Clicked: TNotifyEvent): TNewButton;
begin
  Result := TNewButton.Create(WizardForm);
  Result.Parent := WizardForm;
  Result.Caption := Caption;
  Result.OnClick := Clicked;
  Result.Visible := False;
end;

function NewSwitch(const Caption: String; Top: Integer): TNewCheckBox;
begin
  Result := TNewCheckBox.Create(WizardForm);
  Result.Parent := WizardForm.SelectDirPage;
  Result.Caption := Caption;
  Result.Font.Name := 'Segoe UI';
  Result.Font.Size := 10;
  Result.SetBounds(U(52), U(Top), U(420), U(34));
end;

procedure Full(Control: TControl);
begin
  Control.SetBounds(0, 0, WizardForm.ClientWidth, U(440));
end;

procedure BuildWelcome;
var
  Title, Words: TNewStaticText;
begin
  WizardForm.WelcomeLabel1.Visible := False;
  WizardForm.WelcomeLabel2.Visible := False;
  WizardForm.WizardBitmapImage.Visible := False;
  case Mode of
    MODE_NEW: begin
      Title := Headline(WizardForm.WelcomePage, 150, 'Your media,'#13#10'played well.', 30);
      Words := Say(WizardForm.WelcomePage, 56, 0, 344, 'Films and shows from your folders, network shares, Jellyfin and Plex, in one library. No account needed.', 'Segoe UI', 11, TEXT_SECONDARY);
    end;
    MODE_UPDATE: begin
      Title := Headline(WizardForm.WelcomePage, 150, 'Update Reflux', 30);
      Words := Say(WizardForm.WelcomePage, 56, 0, 344, 'From ' + OldVersion + ' to {#AppVersion}. Your library and settings stay as they are.', 'Segoe UI', 11, TEXT_SECONDARY);
    end;
    MODE_AGAIN: begin
      Title := Headline(WizardForm.WelcomePage, 150, 'Reflux is already'#13#10'installed', 30);
      Words := Say(WizardForm.WelcomePage, 56, 0, 344, 'This is the version you have. Repair puts back files that are missing or changed; Reinstall replaces them all. Your library and settings stay as they are.', 'Segoe UI', 11, TEXT_SECONDARY);
    end;
  else
    Title := Headline(WizardForm.WelcomePage, 150, 'This is an'#13#10'older Reflux', 30);
    Words := Say(WizardForm.WelcomePage, 56, 0, 344, 'You have ' + OldVersion + '; this is {#AppVersion}. An older Reflux may not open a newer one''s library. If it can''t, it says so and changes nothing in it.', 'Segoe UI', 11, TEXT_SECONDARY);
  end;
  Title.Width := U(390);
  Title.AdjustHeight;
  Words.Top := Title.Top + Title.Height + U(16);
  Say(WizardForm.WelcomePage, 56, 396, 360, '{#AppVersion}  ·  Free software, GPL-3.0-or-later', 'Segoe UI', 9, TEXT_TERTIARY);
end;

procedure BuildFolder;
var
  Name: TNewStaticText;
  Top: Integer;
begin
  WizardForm.SelectDirLabel.Visible := False;
  WizardForm.SelectDirBrowseLabel.Visible := False;
  WizardForm.SelectDirBitmapImage.Visible := False;
  WizardForm.DiskSpaceLabel.Visible := False;
  Headline(WizardForm.SelectDirPage, 122, 'Install Reflux', 22);
  Name := Say(WizardForm.SelectDirPage, 56, 172, 600, 'Folder', 'Segoe UI Semibold', 10, TEXT_SECONDARY);
  Name.FocusControl := WizardForm.DirEdit;
  Frame := TPanel.Create(WizardForm);
  Frame.Parent := WizardForm.SelectDirPage;
  Frame.BevelOuter := bvNone;
  Frame.TabStop := False;
  Frame.SetBounds(U(56), U(198), U(506), U(44));
  Frame.Visible := Styled;
  WizardForm.DirEdit.Font.Name := 'Segoe UI';
  WizardForm.DirEdit.Font.Size := 10;
  if Styled then begin
    WizardForm.DirEdit.StyleElements := [];
    WizardForm.DirEdit.BorderStyle := bsNone;
    WizardForm.DirEdit.Color := SURFACE;
    WizardForm.DirEdit.Font.Color := TEXT_PRIMARY;
    WizardForm.DirEdit.AutoSize := False;
    WizardForm.DirEdit.SetBounds(U(72), U(211), U(474), U(22));
  end else
    WizardForm.DirEdit.SetBounds(U(56), U(206), U(506), WizardForm.DirEdit.Height);
  // A screen reader names a field by the words just before it.
  WizardForm.DirEdit.BringToFront;
  Name.BringToFront;
  WizardForm.DirEdit.OnChange := @FolderChanged;
  WizardForm.DirBrowseButton.Caption := 'B&rowse';
  WizardForm.DirBrowseButton.SetBounds(U(567), U(197), U(125), U(46));
  Top := 250;
  SpaceWords := Say(WizardForm.SelectDirPage, 56, Top, 633, ' ', 'Segoe UI', 9, TEXT_TERTIARY);
  FolderWords := Say(WizardForm.SelectDirPage, 56, Top, 633, ' ', 'Segoe UI', 9, TEXT_ERROR);
  FolderWords.Height := U(40);
  FolderWords.Visible := False;
  StartMenuSwitch := NewSwitch('Add to the &Start menu', 296);
  DesktopSwitch := NewSwitch('Add a &desktop shortcut', 332);
  Say(WizardForm.SelectDirPage, 56, 396, 633, 'For you only, with no administrator. Your library is kept apart, in ' + DataFolder + '.', 'Segoe UI', 9, TEXT_TERTIARY);
end;

procedure BuildOpen;
var
  Title: TNewStaticText;
begin
  OpenPage := CreateCustomPage(wpSelectTasks, 'Reflux is open', '');
  Title := Headline(OpenPage.Surface, 150, 'Reflux is open', 30);
  OpenWords := Say(OpenPage.Surface, 56, 0, 420, '', 'Segoe UI', 11, TEXT_SECONDARY);
  OpenWords.Top := Title.Top + Title.Height + U(16);
  OpenWords.Height := U(100);
end;

procedure BuildInstalling;
begin
  WizardForm.FilenameLabel.Visible := False;
  InstallingTitle := Headline(WizardForm.InstallingPage, 150, 'Reinstalling Reflux', 30);
  WizardForm.StatusLabel.AutoSize := False;
  if Styled then WizardForm.StatusLabel.StyleElements := [seClient, seBorder];
  WizardForm.StatusLabel.Font.Name := 'Segoe UI';
  WizardForm.StatusLabel.Font.Size := 11;
  if Styled then WizardForm.StatusLabel.Font.Color := TEXT_SECONDARY;
  WizardForm.StatusLabel.SetBounds(U(56), U(212), U(500), U(26));
  CountWords := Say(WizardForm.InstallingPage, 589, 212, 100, ' ', 'Segoe UI', 11, TEXT_SECONDARY);
  CountWords.Alignment := taRightJustify;
  CountWords.Height := U(26);
  WizardForm.ProgressGauge.SetBounds(U(56), U(250), U(633), U(8));
end;

procedure BuildProblem;
begin
  WizardForm.PreparingErrorBitmapImage.Visible := False;
  WizardForm.PreparingLabel.Visible := False;
  ProblemTitle := Headline(WizardForm.PreparingPage, 150, 'Reflux wasn''t reinstalled', 30);
  FailWords := Say(WizardForm.PreparingPage, 56, 218, 560, ' ', 'Segoe UI', 11, TEXT_SECONDARY);
  FailWords.Height := U(160);
end;

procedure BuildFinished;
var
  Title, Words: TNewStaticText;
begin
  WizardForm.FinishedHeadingLabel.Visible := False;
  WizardForm.FinishedLabel.Visible := False;
  WizardForm.WizardBitmapImage2.Visible := False;
  Title := Headline(WizardForm.FinishedPage, 150, 'Reflux is ready', 30);
  Title.Width := U(390);
  Title.AdjustHeight;
  Words := Say(WizardForm.FinishedPage, 56, 0, 344, 'Point it at a folder or a server, and it does the rest.', 'Segoe UI', 11, TEXT_SECONDARY);
  if Mode <> MODE_NEW then Words.Caption := 'Version {#AppVersion}. Your library and settings are as you left them.';
  Words.Top := Title.Top + Title.Height + U(16);
  Words.AdjustHeight;
  FinishedWords := Words;
end;

// The pages after the first say what was chosen there.
procedure SayOperation;
begin
  if Operation = 'repair' then begin
    InstallingTitle.Caption := 'Repairing Reflux';
    ProblemTitle.Caption := 'Reflux wasn''t repaired';
  end else if Operation = 'reinstall' then begin
    InstallingTitle.Caption := 'Reinstalling Reflux';
    ProblemTitle.Caption := 'Reflux wasn''t reinstalled';
  end else if Mode = MODE_UPDATE then begin
    InstallingTitle.Caption := 'Updating Reflux';
    ProblemTitle.Caption := 'Reflux wasn''t updated';
  end else begin
    InstallingTitle.Caption := 'Installing Reflux';
    ProblemTitle.Caption := 'Reflux wasn''t installed';
  end;
  if Repairing then begin
    if Wrong.Count = 0 then FinishedWords.Caption := 'Every file is as it should be. Your library and settings are as you left them.'
    else if Wrong.Count = 1 then FinishedWords.Caption := '1 file was missing or changed, and is right again. Your library and settings are as you left them.'
    else FinishedWords.Caption := IntToStr(Wrong.Count) + ' files were missing or changed, and are right again. Your library and settings are as you left them.';
    FinishedWords.AdjustHeight;
  end;
end;

procedure InitializeWizard;
begin
  StartLook;
  if Styled then begin
    Heroes := Pictures('hero');
    Plains := Pictures('page');
  end;
  WizardForm.MainPanel.Visible := False;
  WizardForm.Bevel.Visible := False;
  WizardForm.Bevel1.Visible := False;
  WizardForm.BeveledLabel.Visible := False;
  Full(WizardForm.OuterNotebook);
  Full(WizardForm.InnerNotebook);
  OpenButton := NewButton('&Open Reflux', @OpenClicked);
  CloseButton := NewButton('&Close', @CloseClicked);
  RepairButton := NewButton('&Repair', @RepairClicked);
  ReinstallButton := NewButton('Rein&stall', @ReinstallClicked);
  UninstallButton := NewButton('U&ninstall', @UninstallClicked);
  BuildWelcome;
  BuildFolder;
  BuildOpen;
  BuildInstalling;
  BuildProblem;
  BuildFinished;
  // Tab goes through a page as it is read: what is on it, then its buttons.
  WizardForm.OuterNotebook.TabOrder := 0;
  OpenButton.TabOrder := 1;
  WizardForm.NextButton.TabOrder := 2;
  CloseButton.TabOrder := 3;
  RepairButton.TabOrder := 4;
  ReinstallButton.TabOrder := 5;
  UninstallButton.TabOrder := 6;
  WizardForm.BackButton.TabOrder := 7;
  WizardForm.CancelButton.TabOrder := 8;
  WizardForm.DirEdit.TabOrder := 0;
  WizardForm.DirBrowseButton.TabOrder := 1;
  StartMenuSwitch.TabOrder := 2;
  DesktopSwitch.TabOrder := 3;
end;

function ShouldSkipPage(PageID: Integer): Boolean;
begin
  Result := False;
  if PageID = wpSelectDir then Result := Mode <> MODE_NEW
  else if PageID = wpSelectTasks then begin
    Result := True;
    if not WizardSilent and Shown then begin
      if StartMenuSwitch.Checked then WizardSelectTasks('startmenu') else WizardSelectTasks('!startmenu');
      if DesktopSwitch.Checked then WizardSelectTasks('desktopicon') else WizardSelectTasks('!desktopicon');
    end;
  end else if PageID = OpenPage.ID then
    // A silent setup is answered by PrepareToInstall.
    Result := WizardSilent or not RefluxIsOpen(WizardDirValue);
end;

function NextButtonClick(CurPageID: Integer): Boolean;
var
  Problem: String;
begin
  Result := True;
  if WizardSilent then exit;
  if CurPageID = wpWelcome then begin
    // The main button is Update, or over the same version Repair.
    Operation := Chosen;
    if (Operation = '') and (Mode = MODE_AGAIN) then Operation := 'repair';
    Chosen := '';
  end;
  if CurPageID = wpSelectDir then begin
    Problem := FolderProblem(WizardForm.DirEdit.Text);
    if Problem <> '' then begin
      SpaceWords.Visible := False;
      FolderWords.Caption := Problem;
      FolderWords.Visible := True;
      WizardForm.ActiveControl := WizardForm.DirEdit;
      Result := False;
    end;
  end else if CurPageID = OpenPage.ID then begin
    Result := not RefluxIsOpen(WizardDirValue);
    if not Result then OpenWords.Caption := 'It is still open. Close its window, let it finish, and try again.';
  end;
end;

procedure CurInstallProgressChanged(CurProgress, MaxProgress: Integer);
var
  Part: Double;
begin
  if MaxProgress <= 0 then exit;
  Part := CurProgress;
  CountWords.Caption := IntToStr(Round(Part * 100 / MaxProgress)) + ' %';
  if Round(Part * 100 / MaxProgress) >= Told + 5 then begin
    Told := Round(Part * 100 / MaxProgress);
    Report('progress', IntToStr(Told));
  end;
end;

procedure CurPageChanged(CurPageID: Integer);
begin
  if CurPageID = wpSelectDir then begin
    if not Shown then begin
      StartMenuSwitch.Checked := True;
      Shown := True;
    end;
    UpdateSpace;
  end;
  SayOperation;
  RepairButton.Visible := (CurPageID = wpWelcome) and (Mode = MODE_UPDATE);
  ReinstallButton.Visible := (CurPageID = wpWelcome) and ((Mode = MODE_UPDATE) or (Mode = MODE_AGAIN));
  UninstallButton.Visible := (CurPageID = wpWelcome) and (Mode <> MODE_NEW);
  Background((CurPageID = wpWelcome) or (CurPageID = wpFinished));
  if (CurPageID = wpWelcome) or (CurPageID = wpSelectDir) or (CurPageID = OpenPage.ID) then WizardForm.NextButton.Visible := True;
  // Over a newer Reflux, going on is the step that may leave the library unopenable: Enter cancels there, and Install
  // anyway must be chosen (B-154). Everywhere else Enter goes on, as before.
  WizardForm.NextButton.Default := not ((CurPageID = wpWelcome) and (Mode = MODE_OLDER));
  WizardForm.CancelButton.Default := not WizardForm.NextButton.Default;
  if (CurPageID = wpWelcome) and (Mode = MODE_OLDER) and not WizardSilent then WizardForm.ActiveControl := WizardForm.CancelButton;
  case CurPageID of
    wpWelcome:
      case Mode of
        MODE_NEW: WizardForm.NextButton.Caption := '&Continue';
        MODE_UPDATE: WizardForm.NextButton.Caption := '&Update';
        MODE_AGAIN: WizardForm.NextButton.Caption := '&Repair';
      else
        WizardForm.NextButton.Caption := '&Install anyway';
      end;
    wpSelectDir: WizardForm.NextButton.Caption := '&Install';
    wpPreparing: begin
      // Shown only with a reason not to go on: the ways are back, to try again, and out.
      WizardForm.NextButton.Visible := False;
      FailWords.Caption := WizardForm.PreparingLabel.Caption;
      WizardForm.PreparingLabel.Visible := False;
      WizardForm.PreparingErrorBitmapImage.Visible := False;
    end;
    // A silent setup presses Next itself, and only where it is there to be pressed.
    wpFinished: if not WizardSilent then begin
      WizardForm.NextButton.Visible := False;
      OpenButton.Visible := True;
      CloseButton.Visible := True;
      OpenButton.Default := True;
      CloseButton.Cancel := True;
      WizardForm.ActiveControl := OpenButton;
    end;
  end;
  if CurPageID = OpenPage.ID then begin
    OpenWords.Caption := 'Close it, then go on. Setup never closes it for you, so nothing you are watching is cut off.';
    WizardForm.NextButton.Caption := '&Try again';
  end;
  WizardForm.CancelButton.Caption := 'Cancel';
  WizardForm.BackButton.Caption := '&Back';
  Dress(WizardForm.NextButton, LOOK_PRIMARY);
  Dress(OpenButton, LOOK_PRIMARY);
  Dress(CloseButton, LOOK_QUIET);
  Dress(RepairButton, LOOK_QUIET);
  Dress(ReinstallButton, LOOK_QUIET);
  Dress(UninstallButton, LOOK_QUIET);
  Dress(WizardForm.BackButton, LOOK_QUIET);
  Dress(WizardForm.CancelButton, LOOK_QUIET);
  Dress(WizardForm.DirBrowseButton, LOOK_QUIET);
  Paint(StartMenuSwitch, LOOK_SWITCH);
  Paint(DesktopSwitch, LOOK_SWITCH);
  Paint(Frame, LOOK_FRAME);
  Paint(WizardForm.DirEdit, LOOK_EDIT);
  Paint(WizardForm.ProgressGauge, LOOK_PROGRESS);
  PlaceButtons;
end;

procedure CancelButtonClick(CurPageID: Integer; var Cancel, Confirm: Boolean);
begin
  // Nothing is there to lose yet, so nothing is asked.
  Confirm := CurPageID = wpInstalling;
end;
