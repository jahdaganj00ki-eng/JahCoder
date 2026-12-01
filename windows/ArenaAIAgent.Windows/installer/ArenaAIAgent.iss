; Inno Setup Skript für ArenaAIAgent (D8: portable .exe + Installer).
; Erwartet den Publish-Ordner unter ..\publish\win-x64 (dotnet publish, unpackaged).
; Build: ISCC.exe ArenaAIAgent.iss  ->  ..\installer-out\ArenaAIAgent-Setup.exe

#define MyAppName "Arena AI Agent"
#define MyAppVersion "0.1.0"
#define MyAppExe "ArenaAIAgent.Windows.exe"

[Setup]
AppId={{8F3A6C2E-1B2D-4E5A-9C3B-7A1D2E4F6B90}
AppName={#MyAppName}
AppVersion={#MyAppVersion}
AppPublisher=Arena AI Agent
DefaultDirName={autopf}\ArenaAIAgent
DefaultGroupName={#MyAppName}
DisableProgramGroupPage=yes
OutputDir=..\installer-out
OutputBaseFilename=ArenaAIAgent-Setup
Compression=lzma2
SolidCompression=yes
WizardStyle=modern
ArchitecturesAllowed=x64compatible
ArchitecturesInstallIn64BitMode=x64compatible
PrivilegesRequired=admin

[Languages]
Name: "english"; MessagesFile: "compiler:Default.isl"
Name: "german";  MessagesFile: "compiler:Languages\German.isl"

[Tasks]
Name: "desktopicon"; Description: "{cm:CreateDesktopIcon}"; GroupDescription: "{cm:AdditionalIcons}"

[Files]
Source: "..\publish\win-x64\*"; DestDir: "{app}"; Flags: ignoreversion recursesubdirs createallsubdirs

[Icons]
Name: "{group}\{#MyAppName}"; Filename: "{app}\{#MyAppExe}"
Name: "{group}\{cm:UninstallProgram,{#MyAppName}}"; Filename: "{uninstallexe}"
Name: "{autodesktop}\{#MyAppName}"; Filename: "{app}\{#MyAppExe}"; Tasks: desktopicon

[Run]
Filename: "{app}\{#MyAppExe}"; Description: "{cm:LaunchProgram,{#MyAppName}}"; Flags: nowait postinstall skipifsilent