@echo off
call Q:\common.cmd
set R=%L%\c.txt
echo === C: close Reflux, uninstall silently > %R%
call Q:\close.cmd %R%
tasklist /fi "imagename eq Reflux.exe" >> %R% 2>&1
call Q:\state.cmd %R%
start "" /wait "%APP%\unins000.exe" /VERYSILENT /SUPPRESSMSGBOXES /NORESTART /LOG=%L%\c-uninstall.log
echo uninstall exit %ERRORLEVEL% >> %R%
timeout /t 5 /nobreak > nul
call Q:\state.cmd %R%
echo === D: reinstall, the kept library >> %R%
start "" /wait Q:\reflux-0.9.0-beta.3-windows-x64-setup.exe /VERYSILENT /SUPPRESSMSGBOXES /NORESTART /LOG=%L%\d-reinstall.log
echo reinstall exit %ERRORLEVEL% >> %R%
start "" "%APP%\Reflux.exe"
timeout /t 40 /nobreak > nul
call Q:\state.cmd %R%
copy /y "%DATA%\reflux.log" %L%\d-reflux.log > nul
echo === C and D done >> %R%
