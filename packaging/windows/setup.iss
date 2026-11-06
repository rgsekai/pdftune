[Setup]
AppName=PdfCraft
AppVersion=0.18.1
DefaultDirName={autopf}\PdfCraft
DefaultGroupName=PdfCraft
UninstallDisplayIcon={app}\pdfcraft.exe
Compression=lzma2
SolidCompression=yes
OutputDir=dist-installer
OutputBaseFilename=PdfCraft-Setup-x64
ArchitecturesInstallIn64BitMode=x64compatible
PrivilegesRequired=lowest

[Tasks]
Name: "desktopicon"; Description: "{cm:CreateDesktopIcon}"; GroupDescription: "{cm:AdditionalIcons}"; Flags: unchecked

[Files]
Source: "..\..\target\release\pdfcraft.exe"; DestDir: "{app}"; Flags: ignoreversion
Source: "..\..\assets\app-icon\pdfcraft.ico"; DestDir: "{app}"; Flags: ignoreversion

[Icons]
Name: "{group}\PdfCraft"; Filename: "{app}\pdfcraft.exe"; IconFilename: "{app}\pdfcraft.ico"
Name: "{autodesktop}\PdfCraft"; Filename: "{app}\pdfcraft.exe"; IconFilename: "{app}\pdfcraft.ico"; Tasks: desktopicon

[Run]
Filename: "{app}\pdfcraft.exe"; Description: "{cm:LaunchProgram,PdfCraft}"; Flags: nowait postinstall skipifsilent

