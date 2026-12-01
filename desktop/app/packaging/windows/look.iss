// Reflux's controls, painted on Windows' own (docs/product/DESIGN.md): every button, switch, field, and progress bar is
// still the native control, with its keyboard, focus, name, and state for a screen reader; only what it looks like is ours.
// With a high-contrast theme, or /NOSTYLE, nothing here is done and Windows' own look is what is shown.

const
  PAGE = $0B0A0A;         // design/Tokens.kt, as Windows orders a colour (blue, green, red)
  SURFACE = $201D1D;
  TEXT_PRIMARY = $F6F5F5;
  TEXT_SECONDARY = $B8B2B2;
  TEXT_TERTIARY = $8C8585;
  TEXT_ERROR = $8080F0;

  LOOK_PRIMARY = 1;
  LOOK_QUIET = 2;
  LOOK_SWITCH = 3;
  LOOK_PROGRESS = 4;
  LOOK_FRAME = 5;
  LOOK_EDIT = 6;

  WM_SETFOCUS = $0007;
  WM_KILLFOCUS = $0008;
  WM_ENABLE = $000A;
  WM_PAINT = $000F;
  WM_ERASEBKGND = $0014;
  WM_SETTEXT = $000C;
  WM_PRINTCLIENT = $0318;
  WM_NCDESTROY = $0082;
  WM_GETFONT = $0031;
  WM_UPDATEUISTATE = $0128;
  WM_QUERYUISTATE = $0129;
  WM_MOUSEMOVE = $0200;
  WM_MOUSELEAVE = $02A3;
  BM_GETCHECK = $00F0;
  BM_GETSTATE = $00F2;
  PBM_SETPOS = $0402;
  PBM_GETRANGE = $0407;
  PBM_GETPOS = $0408;

type
  TPaint = record
    DC: NativeInt;
    Erase: LongBool;
    Area: TRect;
    Restore: LongBool;
    Update: LongBool;
    Reserved: array[0..7] of Longint;
  end;
  TGdiplusStart = record
    Version: Cardinal;
    Callback: NativeInt;
    NoThread: LongBool;
    NoCodecs: LongBool;
  end;

function SetWindowSubclass(Window: NativeInt; Proc: NativeInt; Id, Data: NativeInt): Integer; external 'SetWindowSubclass@comctl32.dll stdcall';
function RemoveWindowSubclass(Window: NativeInt; Proc: NativeInt; Id: NativeInt): LongBool; external 'RemoveWindowSubclass@comctl32.dll stdcall';
function DefSubclassProc(Window: NativeInt; Msg: Cardinal; W, L: NativeInt): NativeInt; external 'DefSubclassProc@comctl32.dll stdcall';
function BeginPaint(Window: NativeInt; var Paint: TPaint): NativeInt; external 'BeginPaint@user32.dll stdcall';
function EndPaint(Window: NativeInt; var Paint: TPaint): LongBool; external 'EndPaint@user32.dll stdcall';
function GetClientRect(Window: NativeInt; var R: TRect): LongBool; external 'GetClientRect@user32.dll stdcall';
function InvalidateRect(Window: NativeInt; R: NativeInt; Erase: LongBool): LongBool; external 'InvalidateRect@user32.dll stdcall';
function GetFocusedWindow: NativeInt; external 'GetFocus@user32.dll stdcall';
function IsWindowEnabled(Window: NativeInt): Integer; external 'IsWindowEnabled@user32.dll stdcall';
function GetCursorPos(var P: TPoint): Integer; external 'GetCursorPos@user32.dll stdcall';
function ScreenToClient(Window: NativeInt; var P: TPoint): LongBool; external 'ScreenToClient@user32.dll stdcall';
function WindowFromPoint(X, Y: Integer): NativeInt; external 'WindowFromPoint@user32.dll stdcall';
function GetWindowText(Window: NativeInt; Text: String; Count: Integer): Integer; external 'GetWindowTextW@user32.dll stdcall';
function DrawText(DC: NativeInt; Text: String; Count: Integer; var R: TRect; Format: Cardinal): Integer; external 'DrawTextW@user32.dll stdcall';
function FillRect(DC: NativeInt; var R: TRect; Brush: NativeInt): Integer; external 'FillRect@user32.dll stdcall';
function CreateSolidBrush(Color: Cardinal): NativeInt; external 'CreateSolidBrush@gdi32.dll stdcall';
function CreateCompatibleDC(DC: NativeInt): NativeInt; external 'CreateCompatibleDC@gdi32.dll stdcall';
function CreateCompatibleBitmap(DC: NativeInt; W, H: Integer): NativeInt; external 'CreateCompatibleBitmap@gdi32.dll stdcall';
function SelectObject(DC, Item: NativeInt): NativeInt; external 'SelectObject@gdi32.dll stdcall';
function DeleteObject(Item: NativeInt): LongBool; external 'DeleteObject@gdi32.dll stdcall';
function DeleteDC(DC: NativeInt): LongBool; external 'DeleteDC@gdi32.dll stdcall';
function BitBlt(DC: NativeInt; X, Y, W, H: Integer; Source: NativeInt; SX, SY: Integer; Rop: Cardinal): LongBool; external 'BitBlt@gdi32.dll stdcall';
function SetTextColor(DC: NativeInt; Color: Cardinal): Cardinal; external 'SetTextColor@gdi32.dll stdcall';
function SetBkMode(DC: NativeInt; Mode: Integer): Integer; external 'SetBkMode@gdi32.dll stdcall';
function DwmSetWindowAttribute(Window: NativeInt; Attribute: Cardinal; var Value: Cardinal; Size: Cardinal): Integer; external 'DwmSetWindowAttribute@dwmapi.dll stdcall delayload';

// GDI+, for edges without steps. Its floating-point parameters are given as the bits of the number (Bits): Setup is 32-bit,
// where a parameter is four bytes on the stack whatever it holds.
function GdiplusStartup(var Token: NativeInt; var Start: TGdiplusStart; Output: NativeInt): Integer; external 'GdiplusStartup@gdiplus.dll stdcall';
procedure GdiplusShutdown(Token: NativeInt); external 'GdiplusShutdown@gdiplus.dll stdcall';
function GdipCreateFromHDC(DC: NativeInt; var G: NativeInt): Integer; external 'GdipCreateFromHDC@gdiplus.dll stdcall';
function GdipDeleteGraphics(G: NativeInt): Integer; external 'GdipDeleteGraphics@gdiplus.dll stdcall';
function GdipSetSmoothingMode(G: NativeInt; Mode: Integer): Integer; external 'GdipSetSmoothingMode@gdiplus.dll stdcall';
function GdipSetPixelOffsetMode(G: NativeInt; Mode: Integer): Integer; external 'GdipSetPixelOffsetMode@gdiplus.dll stdcall';
function GdipCreatePath(Mode: Integer; var P: NativeInt): Integer; external 'GdipCreatePath@gdiplus.dll stdcall';
function GdipDeletePath(P: NativeInt): Integer; external 'GdipDeletePath@gdiplus.dll stdcall';
function GdipAddPathArc(P: NativeInt; X, Y, W, H, Start, Sweep: Longint): Integer; external 'GdipAddPathArc@gdiplus.dll stdcall';
function GdipClosePathFigure(P: NativeInt): Integer; external 'GdipClosePathFigure@gdiplus.dll stdcall';
function GdipCreateSolidFill(Color: Cardinal; var B: NativeInt): Integer; external 'GdipCreateSolidFill@gdiplus.dll stdcall';
function GdipDeleteBrush(B: NativeInt): Integer; external 'GdipDeleteBrush@gdiplus.dll stdcall';
function GdipFillPath(G, B, P: NativeInt): Integer; external 'GdipFillPath@gdiplus.dll stdcall';

var
  Styled: Boolean;
  Gdiplus: NativeInt;
  Painter: NativeInt;
  Frame: TPanel;
  Painted: array of NativeInt;
  BigUnit: Integer;

// A length of the page's layout: 745 units across, at whatever scale the window has (the backgrounds are drawn in the same).
function U(N: Integer): Integer;
begin
  Result := (N * BigUnit + 372) div 745;
end;

// The bits of a number of 0 or more, as a 32-bit float.
function Bits(X: Double): Longint;
var
  E: Integer;
begin
  Result := 0;
  if X <= 0 then exit;
  E := 127;
  while X >= 2 do begin X := X / 2; E := E + 1; end;
  while X < 1 do begin X := X * 2; E := E - 1; end;
  Result := E * 8388608 + Round((X - 1) * 8388608);
end;

// A rounded rectangle, by its left, top, right, and bottom. The colour is alpha, red, green, blue.
procedure Rounded(G: NativeInt; L, T, R, B, Radius: Double; Color: Cardinal);
var
  Path, Brush: NativeInt;
  D: Longint;
begin
  if (R - L) < Radius * 2 then Radius := (R - L) / 2;
  if (B - T) < Radius * 2 then Radius := (B - T) / 2;
  if Radius <= 0 then exit;
  D := Bits(Radius * 2);
  if GdipCreatePath(0, Path) <> 0 then exit;
  GdipAddPathArc(Path, Bits(L), Bits(T), D, D, Bits(180), Bits(90));
  GdipAddPathArc(Path, Bits(R - Radius * 2), Bits(T), D, D, Bits(270), Bits(90));
  GdipAddPathArc(Path, Bits(R - Radius * 2), Bits(B - Radius * 2), D, D, 0, Bits(90));
  GdipAddPathArc(Path, Bits(L), Bits(B - Radius * 2), D, D, Bits(90), Bits(90));
  GdipClosePathFigure(Path);
  if GdipCreateSolidFill(Color, Brush) = 0 then begin
    GdipFillPath(G, Brush, Path);
    GdipDeleteBrush(Brush);
  end;
  GdipDeletePath(Path);
end;

function PointerOver(Window: NativeInt): Boolean;
var
  P: TPoint;
begin
  Result := (GetCursorPos(P) <> 0) and (WindowFromPoint(P.X, P.Y) = Window);
end;

function TextOf(Window: NativeInt): String;
var
  N: Integer;
begin
  Result := StringOfChar(#0, 512);
  N := GetWindowText(Window, Result, 512);
  Result := Copy(Result, 1, N);
end;

procedure PaintButton(Window, DC, G: NativeInt; W, H, Look: Integer);
var
  State, Keys: NativeInt;
  Pressed, Over, Ring, Enabled: Boolean;
  Area: TRect;
  Edge, Fill, Ink: Cardinal;
begin
  State := SendMessage(Window, BM_GETSTATE, 0, 0);
  Keys := SendMessage(Window, WM_QUERYUISTATE, 0, 0);
  Enabled := IsWindowEnabled(Window) <> 0;
  Pressed := (State and 4) <> 0;
  Over := PointerOver(Window);
  // The ring is for input that needs one: Windows hides it until the keyboard is used.
  Ring := (GetFocusedWindow = Window) and ((Keys and 1) = 0);
  Edge := U(3);
  if Look = LOOK_PRIMARY then begin
    Ink := PAGE;
    if not Enabled then begin Fill := $14FFFFFF; Ink := TEXT_TERTIARY; end
    else if Pressed then Fill := $CCF5F5F6
    else if Over or Ring then Fill := $FFF5F5F6
    else Fill := $E6F5F5F6;
  end else begin
    Ink := TEXT_PRIMARY;
    if not Enabled then begin Fill := $0AFFFFFF; Ink := TEXT_TERTIARY; end
    else if Pressed then Fill := $38FFFFFF
    else if Over or Ring then Fill := $24FFFFFF
    else Fill := $14FFFFFF;
  end;
  if Ring then begin
    Rounded(G, 0, 0, W, H, H / 2, $FFFFFFFF);
    Rounded(G, U(2), U(2), W - U(2), H - U(2), H / 2 - U(2), $FF0A0A0B);
    Edge := U(4);
  end;
  Rounded(G, Edge, Edge, W - Edge, H - Edge, H / 2 - Edge, Fill);
  SetTextColor(DC, Ink);
  Area.Left := 0; Area.Top := 0; Area.Right := W; Area.Bottom := H;
  if (Keys and 2) <> 0 then Edge := $100000 else Edge := 0;   // DT_HIDEPREFIX
  DrawText(DC, TextOf(Window), -1, Area, Edge or $25);         // DT_CENTER, DT_VCENTER, DT_SINGLELINE
end;

procedure PaintSwitch(Window, DC, G: NativeInt; W, H: Integer);
var
  Keys: NativeInt;
  TrackW, TrackH, Top, Knob: Double;
  Area: TRect;
  Hide: Cardinal;
begin
  Keys := SendMessage(Window, WM_QUERYUISTATE, 0, 0);
  TrackW := U(38); TrackH := U(22); Top := (H - TrackH) / 2;
  if (GetFocusedWindow = Window) and ((Keys and 1) = 0) then begin
    Rounded(G, 0, Top - U(4), TrackW + U(8), Top + TrackH + U(4), TrackH, $FFFFFFFF);
    Rounded(G, U(2), Top - U(2), TrackW + U(6), Top + TrackH + U(2), TrackH, $FF0A0A0B);
  end;
  Knob := TrackH - U(6);
  if SendMessage(Window, BM_GETCHECK, 0, 0) = 1 then begin
    Rounded(G, U(4), Top, U(4) + TrackW, Top + TrackH, TrackH / 2, $FFF5F5F6);
    Rounded(G, U(4) + TrackW - U(3) - Knob, Top + U(3), U(4) + TrackW - U(3), Top + U(3) + Knob, Knob / 2, $FF0A0A0B);
  end else begin
    if PointerOver(Window) then Hide := $38FFFFFF else Hide := $24FFFFFF;
    Rounded(G, U(4), Top, U(4) + TrackW, Top + TrackH, TrackH / 2, Hide);
    Rounded(G, U(7), Top + U(3), U(7) + Knob, Top + U(3) + Knob, Knob / 2, $FFB2B2B8);
  end;
  SetTextColor(DC, TEXT_PRIMARY);
  Area.Left := U(4) + Round(TrackW) + U(14); Area.Top := 0; Area.Right := W; Area.Bottom := H;
  if (Keys and 2) <> 0 then Hide := $100000 else Hide := 0;
  DrawText(DC, TextOf(Window), -1, Area, Hide or $24);
end;

procedure PaintProgress(Window, G: NativeInt; W, H: Integer);
var
  Most, Now: NativeInt;
  Full: Double;
begin
  Most := SendMessage(Window, PBM_GETRANGE, 0, 0);
  Now := SendMessage(Window, PBM_GETPOS, 0, 0);
  Rounded(G, 0, 0, W, H, H / 2, $24FFFFFF);
  if (Most > 0) and (Now > 0) then begin
    Full := W;
    Full := Full * Now / Most;
    if Full < H then Full := H;
    Rounded(G, 0, 0, Full, H, H / 2, $FFF5F5F6);
  end;
end;

procedure PaintFrame(G: NativeInt; W, H: Integer);
var
  Edge: Cardinal;
begin
  if GetFocusedWindow = WizardForm.DirEdit.Handle then Edge := $FFF5F5F6 else Edge := $24FFFFFF;
  Rounded(G, 0, 0, W, H, U(12), Edge);
  if Edge = $24FFFFFF then Rounded(G, 1, 1, W - 1, H - 1, U(12) - 1, $FF0A0A0B);
  Rounded(G, U(1) + 1, U(1) + 1, W - U(1) - 1, H - U(1) - 1, U(12) - U(1), $FF1D1D20);
end;

procedure PaintControl(Window, Target: NativeInt; Look: Integer);
var
  R: TRect;
  DC, Picture, OldPicture, OldFont, Brush, G: NativeInt;
begin
  GetClientRect(Window, R);
  DC := CreateCompatibleDC(Target);
  Picture := CreateCompatibleBitmap(Target, R.Right, R.Bottom);
  OldPicture := SelectObject(DC, Picture);
  Brush := CreateSolidBrush(PAGE);
  FillRect(DC, R, Brush);
  DeleteObject(Brush);
  SetBkMode(DC, 1);
  OldFont := SelectObject(DC, SendMessage(Window, WM_GETFONT, 0, 0));
  if GdipCreateFromHDC(DC, G) = 0 then begin
    GdipSetSmoothingMode(G, 4);
    GdipSetPixelOffsetMode(G, 4);
    case Look of
      LOOK_PRIMARY, LOOK_QUIET: PaintButton(Window, DC, G, R.Right, R.Bottom, Look);
      LOOK_SWITCH: PaintSwitch(Window, DC, G, R.Right, R.Bottom);
      LOOK_PROGRESS: PaintProgress(Window, G, R.Right, R.Bottom);
      LOOK_FRAME: PaintFrame(G, R.Right, R.Bottom);
    end;
    GdipDeleteGraphics(G);
  end;
  BitBlt(Target, 0, 0, R.Right, R.Bottom, DC, 0, 0, $00CC0020);
  SelectObject(DC, OldFont);
  SelectObject(DC, OldPicture);
  DeleteObject(Picture);
  DeleteDC(DC);
end;

function ControlProc(Window: NativeInt; Msg: Cardinal; W, L: NativeInt; Id, Look: NativeInt): NativeInt;
var
  Paint: TPaint;
begin
  if (Look <> LOOK_EDIT) and (Msg = WM_PAINT) then begin
    BeginPaint(Window, Paint);
    PaintControl(Window, Paint.DC, Look);
    EndPaint(Window, Paint);
    Result := 0;
    exit;
  end;
  if (Look <> LOOK_EDIT) and (Msg = WM_PRINTCLIENT) then begin
    PaintControl(Window, W, Look);
    Result := 0;
    exit;
  end;
  if (Look <> LOOK_EDIT) and (Msg = WM_ERASEBKGND) then begin
    Result := 1;
    exit;
  end;
  Result := DefSubclassProc(Window, Msg, W, L);
  case Msg of
    WM_SETFOCUS, WM_KILLFOCUS:
      if Look = LOOK_EDIT then InvalidateRect(Frame.Handle, 0, False) else InvalidateRect(Window, 0, False);
    WM_ENABLE, WM_SETTEXT, WM_UPDATEUISTATE, WM_MOUSELEAVE, BM_GETCHECK + 1, BM_GETSTATE + 1, PBM_SETPOS, WM_MOUSEMOVE:
      if Look <> LOOK_EDIT then InvalidateRect(Window, 0, False);
    WM_NCDESTROY:
      RemoveWindowSubclass(Window, Painter, 1);
  end;
end;

procedure Paint(Control: TWinControl; Look: Integer);
var
  N: Integer;
begin
  if not Styled then exit;
  if SetWindowSubclass(Control.Handle, Painter, 1, Look) <> 0 then begin
    for N := 0 to GetArrayLength(Painted) - 1 do
      if Painted[N] = Control.Handle then exit;
    N := GetArrayLength(Painted);
    SetArrayLength(Painted, N + 1);
    Painted[N] := Control.Handle;
  end;
  InvalidateRect(Control.Handle, 0, False);
end;

procedure StartLook;
var
  Start: TGdiplusStart;
  N: Integer;
  Color: Cardinal;
begin
  BigUnit := WizardForm.ClientWidth;
  Styled := not HighContrastActive;
  for N := 1 to ParamCount do
    if CompareText(ParamStr(N), '/NOSTYLE') = 0 then Styled := False;
  if not Styled then exit;
  Start.Version := 1;
  if GdiplusStartup(Gdiplus, Start, 0) <> 0 then begin
    Styled := False;
    exit;
  end;
  Painter := CreateCallback(@ControlProc);
  // The title bar in the page's colour, where Windows can (11).
  Color := PAGE;
  try
    DwmSetWindowAttribute(WizardForm.Handle, 35, Color, 4);
  except
  end;
end;

// Before the script's code goes away, nothing of Windows' may still call it.
procedure StopLook;
var
  N: Integer;
begin
  if not Styled then exit;
  for N := 0 to GetArrayLength(Painted) - 1 do RemoveWindowSubclass(Painted[N], Painter, 1);
  SetArrayLength(Painted, 0);
  Styled := False;
  if Gdiplus <> 0 then GdiplusShutdown(Gdiplus);
end;

function Say(Parent: TWinControl; Left, Top, Width: Integer; const Text, Face: String; Size: Integer; Color: TColor): TNewStaticText;
begin
  Result := TNewStaticText.Create(WizardForm);
  Result.Parent := Parent;
  Result.AutoSize := False;
  Result.WordWrap := True;
  Result.ShowAccelChar := False;
  if Styled then Result.StyleElements := [seClient, seBorder];
  Result.Font.Name := Face;
  Result.Font.Size := Size;
  if Styled then Result.Font.Color := Color;
  Result.SetBounds(U(Left), U(Top), U(Width), U(20));
  Result.Caption := Text;
  Result.AdjustHeight;
end;

function Headline(Parent: TWinControl; Top: Integer; const Text: String; Size: Integer): TNewStaticText;
begin
  Result := Say(Parent, 56, Top, 633, Text, 'Segoe UI Semibold', Size, TEXT_PRIMARY);
end;
