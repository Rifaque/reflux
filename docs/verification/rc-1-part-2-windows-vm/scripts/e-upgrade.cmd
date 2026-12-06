@echo off
call Q:\common.cmd
set R=%L%\e.txt
echo === E: Beta 3's published installer, then this one over it > %R%
call Q:\close.cmd %R%
start "" /wait "%APP%\unins000.exe" /VERYSILENT /SUPPRESSMSGBOXES /NORESTART /LOG=%L%\e-uninstall.log
echo uninstall exit %ERRORLEVEL% >> %R%
certutil -hashfile Q:\beta3-release-setup.exe SHA256 >> %R%
start "" /wait Q:\beta3-release-setup.exe /VERYSILENT /SUPPRESSMSGBOXES /NORESTART /LOG=%L%\e-beta3.log
echo beta3 install exit %ERRORLEVEL% >> %R%
start "" "%APP%\Reflux.exe"
timeout /t 40 /nobreak > nul
call Q:\state.cmd %R%
call Q:\close.cmd %R%
start "" /wait Q:\reflux-0.9.0-beta.3-windows-x64-setup.exe /VERYSILENT /SUPPRESSMSGBOXES /NORESTART /LOG=%L%\e-over.log
echo over-install exit %ERRORLEVEL% >> %R%
start "" "%APP%\Reflux.exe"
timeout /t 40 /nobreak > nul
call Q:\state.cmd %R%
copy /y "%DATA%\reflux.log" %L%\e-reflux.log > nul
echo === E done >> %R%
